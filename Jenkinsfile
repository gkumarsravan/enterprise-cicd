pipeline {
    agent any

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-1.8.0-openjdk'
        PATH = "/usr/lib/jvm/java-1.8.0-openjdk/bin:${env.PATH}"
        APP_NODE = '192.168.174.130'
        WEB_NODE = '192.168.174.131'
        LIBERTY_APPS_DIR = '/opt/ibm/wlp/usr/servers/emsServer/apps'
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
                    sh 'java -version'
                    sh 'mvn clean verify'
                }
            }
            post {
                always {
                    junit allowEmptyResults: true, testResults: 'application/target/surefire-reports/*.xml'
                    archiveArtifacts artifacts: 'application/target/employee-management.war', fingerprint: true
                }
            }
        }

        stage('Deploy to WebSphere Liberty') {
            steps {
                sh """
                    scp -o StrictHostKeyChecking=no application/target/employee-management.war root@${APP_NODE}:/tmp/employee-management.war
                    ssh -o StrictHostKeyChecking=no root@${APP_NODE} "mv -f /tmp/employee-management.war ${LIBERTY_APPS_DIR}/employee-management.war"
                """
            }
        }

        stage('HTTPS Smoke Test via Apache Proxy') {
            steps {
                sh '''
                    sleep 8
                    for i in $(seq 1 15); do
                        HEALTH_JSON=$(curl -k -s "https://${WEB_NODE}/ems/health" || true)
                        EMP_JSON=$(curl -k -s "https://${WEB_NODE}/ems/api/employees" || true)
                        if echo "$HEALTH_JSON" | grep -q '"status":"UP"' && echo "$EMP_JSON" | grep -q 'Alice Rao'; then
                            echo "Health response: $HEALTH_JSON"
                            echo "Employees response: $EMP_JSON"
                            exit 0
                        fi
                        echo "Waiting for Liberty reload & DB verification ($i/15)..."
                        sleep 2
                    done
                    echo "Smoke test timed out. Last health: $HEALTH_JSON | Last employees: $EMP_JSON"
                    exit 1
                '''
            }
        }
    }
}
