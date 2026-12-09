
pipeline {
    agent any

    options {
        skipDefaultCheckout()
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        PATH = "${JAVA_HOME}/bin:${env.PATH}"
        APP_NAME = 'devops-dashboard'
    }

    stages {

        stage('Git Checkout') {
            steps {
                echo 'Cloning GitHub Repository'

                git branch: 'main',
                    url: 'https://github.com/Nikhil-Suryawanshi07/devops-dashboard.git'
            }
        }

        stage('Verify Tools') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'git --version'
            }
        }

        stage('Build') {
            steps {
                echo 'Compiling Java Application'
                sh 'mvn clean compile'
            }
        }

        stage('Testing') {
            steps {
                echo 'Running Unit Tests'
                sh 'mvn test'
            }
        }

        stage('Package') {
            steps {
                echo 'Creating JAR File'
                sh 'mvn package -DskipTests'
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }
    }

    post {
        success {
            echo 'Pipeline Successfully Completed'
        }

        failure {
            echo 'Pipeline Failed'
        }

        always {
            echo 'Pipeline Execution Finished'
        }
    }
}

