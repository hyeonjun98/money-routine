pipeline {
    agent any

    triggers {
        pollSCM('H/5 * * * *')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Backend Build') {
            steps {
                dir('be') {
                    script {
                        def isRelease = env.GIT_BRANCH == 'release' || env.GIT_BRANCH == 'origin/release'
                        if (isRelease) {
                            withCredentials([
                                string(credentialsId: 'DB_PASSWORD',      variable: 'DB_PW'),
                                string(credentialsId: 'JWT_SECRET_KEY',   variable: 'JWT_KEY'),
                                string(credentialsId: 'REDIS_PASSWORD',   variable: 'REDIS_PW'),
                                string(credentialsId: 'SSAFY_API_KEY',    variable: 'SSAFY_KEY'),
                                string(credentialsId: 'GMS_API_KEY',      variable: 'GMS_KEY')
                            ]) {
                                sh '''
                                    docker build \
                                        --build-arg DB_PASSWORD="${DB_PW}" \
                                        --build-arg JWT_SECRET_KEY="${JWT_KEY}" \
                                        --build-arg REDIS_PASSWORD="${REDIS_PW}" \
                                        --build-arg SSAFY_API_KEY="${SSAFY_KEY}" \
                                        --build-arg GMS_API_KEY="${GMS_KEY}" \
                                        -t backend-image:latest .
                                '''
                            }
                        } else {
                            sh 'docker build -t backend-image:latest .'
                        }
                    }
                }
            }
        }

        stage('Frontend Build') {
            steps {
                dir('fe') {
                    script {
                        def isRelease = env.GIT_BRANCH == 'release' || env.GIT_BRANCH == 'origin/release'
                        if (isRelease) {
                            withCredentials([
                                string(credentialsId: 'NEXT_PUBLIC_API_URL', variable: 'API_URL')
                            ]) {
                                sh '''
                                    docker build \
                                        --build-arg NEXT_PUBLIC_API_URL="${API_URL}" \
                                        -t frontend-image:latest .
                                '''
                            }
                        } else {
                            sh 'docker build -t frontend-image:latest .'
                        }
                    }
                }
            }
        }

        stage('Deploy') {
            when {
                expression {
                    return env.GIT_BRANCH == 'release' || env.GIT_BRANCH == 'origin/release'
                }
            }
            steps {
                withCredentials([
                    string(credentialsId: 'DB_PASSWORD',         variable: 'DB_PW'),
                    string(credentialsId: 'JWT_SECRET_KEY',      variable: 'JWT_KEY'),
                    string(credentialsId: 'REDIS_PASSWORD',      variable: 'REDIS_PW'),
                    string(credentialsId: 'SSAFY_API_KEY',       variable: 'SSAFY_KEY'),
                    string(credentialsId: 'GMS_API_KEY',         variable: 'GMS_KEY'),
                    string(credentialsId: 'NEXT_PUBLIC_API_URL', variable: 'API_URL')
                ]) {
                    sh '''
                        echo "DB_PASSWORD=${DB_PW}" > .env
                        echo "JWT_SECRET_KEY=${JWT_KEY}" >> .env
                        echo "REDIS_PASSWORD=${REDIS_PW}" >> .env
                        echo "SSAFY_API_KEY=${SSAFY_KEY}" >> .env
                        echo "GMS_API_KEY=${GMS_KEY}" >> .env
                        echo "NEXT_PUBLIC_API_URL=${API_URL}" >> .env

                        /usr/bin/docker compose up -d --remove-orphans spring-api frontend
                    '''
                }
            }
        }
    }

    post {
        success {
            script {
                def isRelease = env.GIT_BRANCH == 'release' || env.GIT_BRANCH == 'origin/release'
                def message = isRelease
                    ? "✅ 배포 성공: ${env.JOB_NAME} #${env.BUILD_NUMBER}"
                    : "✅ 빌드 성공: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.GIT_BRANCH})"
                try {
                    mattermostSend(color: 'good', message: message + "\n${env.BUILD_URL}")
                } catch (e) { echo "Mattermost 알림 실패" }
            }
        }
        failure {
            script {
                def isRelease = env.GIT_BRANCH == 'release' || env.GIT_BRANCH == 'origin/release'
                def message = isRelease
                    ? "❌ 배포 실패: ${env.JOB_NAME} #${env.BUILD_NUMBER}"
                    : "❌ 빌드 실패: ${env.JOB_NAME} #${env.BUILD_NUMBER} (${env.GIT_BRANCH})"
                try {
                    mattermostSend(color: 'danger', message: message + "\n${env.BUILD_URL}")
                } catch (e) { echo "Mattermost 알림 실패" }
            }
        }
    }
}
