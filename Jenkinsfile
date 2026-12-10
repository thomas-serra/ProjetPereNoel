pipeline {
    agent any

    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {
        stage('Vérification environnement') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'java --version && mvn --version'
                    } else {
                        bat 'java --version && mvn --version'
                    }
                }
            }
        }

        stage('Build, Tests & Couverture') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B clean verify'
                    } else {
                        bat 'mvn -B clean verify'
                    }
                }
            }
        }
    }

    post {
        always {
            junit testResults: '**/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
            archiveArtifacts artifacts: 'target/site/jacoco/**, target/*.jar', allowEmptyArchive: true
        }
    }
}
