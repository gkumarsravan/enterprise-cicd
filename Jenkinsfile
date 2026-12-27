pipeline {
    agent any

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-1.8.0-openjdk'
        PATH      = "/usr/lib/jvm/java-1.8.0-openjdk/bin:${env.PATH}"
        APP_HOST  = '192.168.174.130'
        WEB_HOST  = '192.168.174.131'
        K8S_HOST  = '192.168.174.132'
        WLP_APPS  = '/opt/ibm/wlp/usr/servers/emsServer/apps'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & JUnit 5 Tests') {
            steps {
                dir('application') {
                    sh 'mvn -B clean verify'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'application/target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'application/target/employee-management.war', fingerprint: true
                }
            }
        }

        stage('Deploy to Standalone Open Liberty') {
            steps {
                sh '''
                    set -e
                    scp -o StrictHostKeyChecking=no application/target/employee-management.war root@${APP_HOST}:/tmp/employee-management.war
                    ssh -o StrictHostKeyChecking=no root@${APP_HOST} "mv -f /tmp/employee-management.war ${WLP_APPS}/employee-management.war"
                '''
            }
        }

        stage('Standalone HTTPS Smoke Test') {
            steps {
                sh '''
                    set -e
                    sleep 8
                    for i in $(seq 1 15); do
                        HEALTH=$(curl -k -sf https://${WEB_HOST}/ems/health || true)
                        EMPLOYEES=$(curl -k -sf https://${WEB_HOST}/ems/api/employees || true)
                        if echo "$HEALTH" | grep -q '"status":"UP"' && echo "$EMPLOYEES" | grep -q 'Alice Rao'; then
                            echo "Standalone HTTPS endpoint verified: $HEALTH"
                            exit 0
                        fi
                        sleep 4
                    done
                    echo "Standalone HTTPS smoke test failed"
                    exit 1
                '''
            }
        }

        stage('Build & Load Container Image') {
            steps {
                sh '''
                    set -e
                    IMAGE_TAG="localhost/ems-liberty:1.0.${BUILD_NUMBER}"
                    if command -v docker >/dev/null 2>&1; then
                        docker build -f docker/liberty/Dockerfile -t "${IMAGE_TAG}" .
                        docker save "${IMAGE_TAG}" -o "/tmp/ems-liberty-${BUILD_NUMBER}.tar"
                    else
                        podman build -f docker/liberty/Dockerfile -t "${IMAGE_TAG}" .
                        podman save "${IMAGE_TAG}" -o "/tmp/ems-liberty-${BUILD_NUMBER}.tar"
                    fi

                    scp -o StrictHostKeyChecking=no "/tmp/ems-liberty-${BUILD_NUMBER}.tar" root@${K8S_HOST}:"/tmp/ems-liberty-${BUILD_NUMBER}.tar"
                    rm -f "/tmp/ems-liberty-${BUILD_NUMBER}.tar"

                    ssh -o StrictHostKeyChecking=no root@${K8S_HOST} "
                        minikube image load /tmp/ems-liberty-${BUILD_NUMBER}.tar &&
                        rm -f /tmp/ems-liberty-${BUILD_NUMBER}.tar
                    "
                '''
            }
        }

        stage('Deploy & Verify on Kubernetes') {
            steps {
                sh '''
                    set -e
                    IMAGE_TAG="localhost/ems-liberty:1.0.${BUILD_NUMBER}"
                    ssh -o StrictHostKeyChecking=no root@${K8S_HOST} "
                        kubectl -n enterprise-ems set image deployment/ems-liberty ems-liberty=${IMAGE_TAG} &&
                        kubectl -n enterprise-ems rollout status deployment/ems-liberty --timeout=180s
                    "

                    for i in $(seq 1 15); do
                        HEALTH=$(curl -sf http://${K8S_HOST}:30090/ems/health || true)
                        EMPLOYEES=$(curl -sf http://${K8S_HOST}:30090/ems/api/employees || true)
                        if echo "$HEALTH" | grep -q '"status":"UP"' && echo "$EMPLOYEES" | grep -q 'Alice Rao'; then
                            echo "Kubernetes deployment verified: $HEALTH"
                            exit 0
                        fi
                        sleep 4
                    done
                    echo "Kubernetes smoke test failed"
                    exit 1
                '''
            }
        }
    }
}
