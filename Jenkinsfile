pipeline {
    agent any

    tools {
        maven 'Maven3.10'
    }

    options {
        skipDefaultCheckout()
    }

    stages {
        stage('Checkout') {
            steps {
                deleteDir()
                checkout scm
            }
        }

        stage('Test') {
            steps {
                script {
                    if (isUnix()) {
                        sh 'mvn -B clean test'
                    } else {
                        bat 'mvn -B clean test'
                    }
                }
            }
        }
    }

    post {
        always {
            archiveArtifacts artifacts: 'target/allure-results/**'
            allure commandline: 'Allure-2.46', reportBuildPolicy: 'ALWAYS',
                   results: [[path: 'target/allure-results']]
        }
    }
}
