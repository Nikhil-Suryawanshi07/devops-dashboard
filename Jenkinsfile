
pipeline {
    agent any

    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
    }

    environment {
        JAVA_HOME = '/usr/lib/jvm/java-17-openjdk-amd64'
        PATH = "${JAVA_HOME}/bin:${env.PATH}"

        APP_NAME = 'devops-dashboard'
        AWS_REGION = 'us-east-1'
        AWS_ACCOUNT_ID = '362676066525'

        ECR_REGISTRY = "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"
        IMAGE_TAG = "${BUILD_NUMBER}"
        IMAGE_URI = "${ECR_REGISTRY}/${APP_NAME}:${IMAGE_TAG}"
    }

    stages {

        stage('Git Checkout') {
            steps {
                git branch: 'main',
                    url: 'https://github.com/Nikhil-Suryawanshi07/devops-dashboard.git'
            }
        }

        stage('Verify Tools') {
            steps {
                sh 'java -version'
                sh 'mvn -version'
                sh 'git --version'
                sh 'docker --version'
                sh 'aws --version'
            }
        }

        stage('Build') {
            steps {
                sh 'mvn clean compile'
            }
        }

        stage('Testing') {
            steps {
                sh 'mvn test'
            }

            post {
                always {
                    junit '**/target/surefire-reports/*.xml'
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    sh '''
                        mvn org.sonarsource.scanner.maven:sonar-maven-plugin:5.1.0.4751:sonar \
                        -Dsonar.projectKey=devops-dashboard \
                        -Dsonar.projectName=devops-dashboard
                    '''
                }
            }
        }

        stage('Quality Gate') {
            steps {
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Package') {
            steps {
                sh 'mvn package -DskipTests'
            }
        }

        stage('Archive Artifact') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar',
                                 fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker Image'

                sh '''
                    docker build -t "$IMAGE_URI" .
                '''
            }
        }

        stage('ECR Login') {
            steps {
                echo 'Authenticating with AWS ECR'

                sh '''
                    aws ecr get-login-password --region "$AWS_REGION" | \
                    docker login --username AWS \
                    --password-stdin "$ECR_REGISTRY"
                '''
            }
        }

        stage('Push to ECR') {
            steps {
                echo 'Pushing Docker Image to ECR'

                sh 'docker push "$IMAGE_URI"'
            }
        }

        stage('Deploy to EC2') {
            steps {
                echo 'Deploying Application'

                sh '''
                    docker pull "$IMAGE_URI"

                    if docker container inspect "$APP_NAME" >/dev/null 2>&1; then
                        docker rm -f "$APP_NAME"
                    fi

                    docker run -d \
                        --name "$APP_NAME" \
                        --restart unless-stopped \
                        -p 8081:8081 \
                        "$IMAGE_URI"
                '''
            }
        }

        stage('Health Check') {
            steps {
                sh '''
                    for i in $(seq 1 30); do
                        if curl -fsS http://localhost:8081/actuator/health | grep -q '"status":"UP"'; then
                            echo "Application is healthy"
                            exit 0
                        fi

                        sleep 5
                    done

                    docker logs "$APP_NAME"
                    exit 1
                '''
            }
        }
    }

    post {
        success {
            echo 'CI/CD Pipeline Successfully Completed'
        }

        failure {
            echo 'CI/CD Pipeline Failed'
        }

        always {
            sh 'docker logout "$ECR_REGISTRY" || true'
            echo 'Pipeline Execution Finished'
        }
    }
}

