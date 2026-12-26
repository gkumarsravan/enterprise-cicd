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
                    scp -o StrictHostKeyChecking=no application/target/employee-management.war root@${APP_NODE}:${LIBERTY_APPS_DIR}/
                """
            }
        }

        stage('HTTPS Smoke Test via Apache Proxy') {
            steps {
                sh """
                    sleep 5
                    HEALTH_JSON=\$(curl -k -f -s --retry 10 --retry-delay 2 --retry-all-errors https://${WEB_NODE}/ems/health)
                    echo "Health response: \$HEALTH_JSON"
                    echo "\$HEALTH_JSON" | grep '"status":"UP"'

                    EMP_JSON=\$(curl -k -f -s --retry 5 --retry-delay 2 --retry-all-errors https://${WEB_NODE}/ems/api/employees)
                    echo "Employees response: \$EMP_JSON"
                    echo "\$EMP_JSON" | grep 'Alice Rao'
                """
            }
        }
    }
}
