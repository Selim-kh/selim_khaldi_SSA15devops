// Pipeline CI/CD unique : regroupe "selim khaldi_pipeline" (main) et "spring-boot-devops"
// Maven + tests -> SonarQube + Quality Gate -> images Docker -> registre privé + Docker Hub
// -> déploiement docker compose (MySQL + backend + frontend) -> vérification
pipeline {
    agent any

    environment {
        // ID des identifiants Docker Hub créés dans Jenkins (Manage Jenkins > Credentials)
        DOCKERHUB_CREDS = credentials('dockerhub-credentials')
        DOCKERHUB_USER  = "${DOCKERHUB_CREDS_USR}"   // utilisé par docker-compose.yml pour nommer les images
        TAG             = "${BUILD_NUMBER}"
        REGISTRY        = 'localhost:5000'           // registre Docker privé (conteneur "registry" sur la VM)
        SERVICES        = 'backend frontend'
    }

    stages {

        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                // compile, lance les tests (base H2 en mémoire) et produit backend/target/*.jar
                dir('backend') {
                    sh 'mvn -B clean package'
                }
            }
            post {
                success {
                    archiveArtifacts artifacts: 'backend/target/*.jar', fingerprint: true
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                // "SonarQube" = nom du serveur déclaré dans Manage Jenkins > System > SonarQube servers
                dir('backend') {
                    withSonarQubeEnv('SonarQube') {
                        sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=spring-boot-devops -Dsonar.projectName=spring-boot-devops'
                    }
                }
            }
        }

        stage('Quality Gate') {
            steps {
                // attend le verdict de SonarQube (envoyé par le webhook) et arrête le pipeline s'il est rouge
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Build Docker images') {
            steps {
                // Construit backend + frontend (Dockerfiles multi-stage : Maven et npm tournent dans Docker)
                sh 'docker compose build'
            }
        }

        stage('Push registre privé') {
            steps {
                // identifiants du registre stockés dans Jenkins (ID : registry-creds)
                withCredentials([usernamePassword(credentialsId: 'registry-creds',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh 'echo "$REG_PASS" | docker login $REGISTRY -u "$REG_USER" --password-stdin'
                }
                sh '''
                    for s in $SERVICES; do
                      docker tag  $DOCKERHUB_USER/gestion-projets-$s:$TAG $REGISTRY/gestion-projets-$s:$TAG
                      docker tag  $DOCKERHUB_USER/gestion-projets-$s:$TAG $REGISTRY/gestion-projets-$s:latest
                      docker push $REGISTRY/gestion-projets-$s:$TAG
                      docker push $REGISTRY/gestion-projets-$s:latest
                    done
                '''
            }
        }

        stage('Push Docker Hub') {
            steps {
                sh 'echo "$DOCKERHUB_CREDS_PSW" | docker login -u "$DOCKERHUB_CREDS_USR" --password-stdin'
                sh 'docker compose push backend frontend'
                // Ajoute aussi le tag "latest"
                sh '''
                    for s in $SERVICES; do
                      docker tag  $DOCKERHUB_USER/gestion-projets-$s:$TAG $DOCKERHUB_USER/gestion-projets-$s:latest
                      docker push $DOCKERHUB_USER/gestion-projets-$s:latest
                    done
                '''
            }
        }

        stage('Déploiement (docker compose)') {
            steps {
                // MySQL (avec healthcheck) puis backend puis frontend, sur le réseau app-network
                sh 'docker compose up -d'
                sh 'docker compose ps'
            }
        }

        stage('Vérification') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    sh 'until docker logs app-backend 2>&1 | grep -q "Started BackendApplication"; do echo "Backend en cours de démarrage..."; sleep 10; done'
                }
                sh 'curl -sf http://localhost:8089/entreprise/all'
                sh 'curl -sf -o /dev/null http://localhost:4200 && echo "Frontend OK"'
            }
        }
    }

    post {
        always {
            sh 'docker logout $REGISTRY || true'
            sh 'docker logout || true'
        }
        success {
            echo 'Pipeline terminé : backend sur http://192.168.33.10:8089 , frontend sur http://192.168.33.10:4200'
        }
    }
}
