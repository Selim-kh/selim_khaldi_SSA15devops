pipeline {
    agent any

    environment {
        // ID des identifiants Docker Hub créés dans Jenkins (Manage Jenkins > Credentials)
        DOCKERHUB_CREDS = credentials('dockerhub-credentials')
        DOCKERHUB_USER  = "${DOCKERHUB_CREDS_USR}"
        TAG             = "${BUILD_NUMBER}"
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build Docker images') {
            steps {
                // Construit backend + frontend (Dockerfiles multi-stage : Maven et npm tournent dans Docker)
                sh 'docker compose build'
            }
        }

        stage('Push Docker Hub') {
            steps {
                sh 'echo "$DOCKERHUB_CREDS_PSW" | docker login -u "$DOCKERHUB_CREDS_USR" --password-stdin'
                sh 'docker compose push backend frontend'
                // Ajoute aussi le tag "latest"
                sh '''
                    for s in backend frontend; do
                      docker tag  $DOCKERHUB_USER/gestion-projets-$s:$TAG $DOCKERHUB_USER/gestion-projets-$s:latest
                      docker push $DOCKERHUB_USER/gestion-projets-$s:latest
                    done
                '''
            }
        }

        stage('Deploy (docker compose)') {
            steps {
                sh 'docker compose up -d'
                sh 'docker compose ps'
            }
        }
    }

    post {
        always {
            sh 'docker logout || true'
        }
    }
}
