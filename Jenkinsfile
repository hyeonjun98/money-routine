pipeline {
    agent any

    triggers {
        pollSCM('H/5 * * * *')
    }

    environment {
        DEPLOY_DIR = '/home/ubuntu/S14P21C201'
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend Build') {
            steps {
                withCredentials([
                    string(credentialsId: 'DB_PASSWORD',      variable: 'DB_PASSWORD'),
                    string(credentialsId: 'JWT_SECRET_KEY',   variable: 'JWT_SECRET_KEY'),
                    string(credentialsId: 'REDIS_PASSWORD',   variable: 'REDIS_PASSWORD'),
                    string(credentialsId: 'SSAFY_API_KEY',    variable: 'SSAFY_API_KEY'),
                    string(credentialsId: 'GMS_API_KEY',      variable: 'GMS_API_KEY')
                ]) {
                    dir('be') {
                        sh '''
                            chmod +x gradlew
                            docker build \
                                --build-arg DB_PASSWORD=$DB_PASSWORD \
                                --build-arg JWT_SECRET_KEY=$JWT_SECRET_KEY \
                                --build-arg REDIS_PASSWORD=$REDIS_PASSWORD \
                                --build-arg SSAFY_API_KEY=$SSAFY_API_KEY \
                                --build-arg GMS_API_KEY=$GMS_API_KEY \
                                -t backend-image:latest .
                        '''
                    }
                }
            }
        }

        stage('Frontend Build') {
            steps {
                withCredentials([
                    string(credentialsId: 'NEXT_PUBLIC_API_URL', variable: 'NEXT_PUBLIC_API_URL')
                ]) {
                    dir('fe') {
                        sh '''
                            docker build \
                                --build-arg NEXT_PUBLIC_API_URL=$NEXT_PUBLIC_API_URL \
                                -t frontend-image:latest .
                        '''
                    }
                }
            }
        }

        stage('Deploy') {
            when {
                branch 'release'
            }
            steps {
                withCredentials([
                    string(credentialsId: 'DB_PASSWORD',         variable: 'DB_PASSWORD'),
                    string(credentialsId: 'JWT_SECRET_KEY',      variable: 'JWT_SECRET_KEY'),
                    string(credentialsId: 'REDIS_PASSWORD',      variable: 'REDIS_PASSWORD'),
                    string(credentialsId: 'SSAFY_API_KEY',       variable: 'SSAFY_API_KEY'),
                    string(credentialsId: 'GMS_API_KEY',         variable: 'GMS_API_KEY'),
                    string(credentialsId: 'NEXT_PUBLIC_API_URL', variable: 'NEXT_PUBLIC_API_URL')
                ]) {
                    sh '''
                        mkdir -p $DEPLOY_DIR
                        cp docker-compose.yml $DEPLOY_DIR/docker-compose.yml

                        cat > $DEPLOY_DIR/.env << EOF
DB_PASSWORD=$DB_PASSWORD
JWT_SECRET_KEY=$JWT_SECRET_KEY
REDIS_PASSWORD=$REDIS_PASSWORD
SSAFY_API_KEY=$SSAFY_API_KEY
GMS_API_KEY=$GMS_API_KEY
NEXT_PUBLIC_API_URL=$NEXT_PUBLIC_API_URL
EOF

                        cd $DEPLOY_DIR
                        docker-compose up -d --remove-orphans spring-api frontend
                    '''
                }
            }
        }
    }

    post {
        success {
            mattermostSend(
                color: 'good',
                message: "✅ 배포 성공: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.BRANCH_NAME})\n${env.BUILD_URL}"
            )
        }
        failure {
            mattermostSend(
                color: 'danger',
                message: "❌ 배포 실패: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.BRANCH_NAME})\n${env.BUILD_URL}"
            )
        }
    }
}
