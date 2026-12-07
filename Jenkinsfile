pipeline {
    agent any

    environment {
        REGISTRY   = 'localhost:5000'          // registre Docker privé (conteneur "registry" sur la VM)
        IMAGE      = 'backend-app'
        TAG        = 'latest'
        NETWORK    = 'devops-net'              // réseau Docker partagé par mysql et backend-app
        DB_NAME    = 'test_db'
        DB_PASS    = 'root'
        DOCKERHUB_IMAGE = 'sloumakhaldi/backend-app'   // dépôt public sur Docker Hub
    }

    stages {

        stage('Git') {
            steps {
                checkout scm
            }
        }

        stage('Build & Test Maven') {
            steps {
                // compile, lance les tests (base H2 en mémoire) et produit target/*.jar
                sh 'mvn -B clean package'
            }
            post {
                success {
                    archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
                }
            }
        }

        stage('SonarQube Analysis') {
            steps {
                // "SonarQube" = nom du serveur déclaré dans Manage Jenkins > System > SonarQube servers
                withSonarQubeEnv('SonarQube') {
                    sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=spring-boot-devops -Dsonar.projectName=spring-boot-devops'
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

        stage('Docker Build') {
            steps {
                sh 'docker build -t ${IMAGE}:${TAG} .'
            }
        }

        stage('Docker Push') {
            steps {
                // identifiants du registre stockés dans Jenkins (ID : registry-creds)
                withCredentials([usernamePassword(credentialsId: 'registry-creds',
                                                  usernameVariable: 'REG_USER',
                                                  passwordVariable: 'REG_PASS')]) {
                    sh 'echo "$REG_PASS" | docker login ${REGISTRY} -u "$REG_USER" --password-stdin'
                }
                sh 'docker tag ${IMAGE}:${TAG} ${REGISTRY}/${IMAGE}:${TAG}'
                sh 'docker push ${REGISTRY}/${IMAGE}:${TAG}'
            }
        }

        stage('Docker Push Docker Hub') {
            steps {
                // identifiants Docker Hub stockés dans Jenkins (ID : dockerhub-credentials)
                withCredentials([usernamePassword(credentialsId: 'dockerhub-credentials',
                                                  usernameVariable: 'DH_USER',
                                                  passwordVariable: 'DH_PASS')]) {
                    sh 'echo "$DH_PASS" | docker login -u "$DH_USER" --password-stdin'
                }
                sh 'docker tag ${IMAGE}:${TAG} ${DOCKERHUB_IMAGE}:${TAG}'
                sh 'docker tag ${IMAGE}:${TAG} ${DOCKERHUB_IMAGE}:${BUILD_NUMBER}'
                sh 'docker push ${DOCKERHUB_IMAGE}:${TAG}'
                sh 'docker push ${DOCKERHUB_IMAGE}:${BUILD_NUMBER}'
            }
        }

        stage('Déploiement MySQL') {
            steps {
                sh 'docker network inspect ${NETWORK} >/dev/null 2>&1 || docker network create ${NETWORK}'
                sh '''
                    if [ "$(docker ps -q -f name=^mysql$)" ]; then
                        echo "Le conteneur mysql tourne déjà"
                    elif [ "$(docker ps -aq -f name=^mysql$)" ]; then
                        docker start mysql
                    else
                        docker run -d --name mysql \
                          --network ${NETWORK} \
                          -e MYSQL_ROOT_PASSWORD=${DB_PASS} \
                          -e MYSQL_DATABASE=${DB_NAME} \
                          -v mysql-data:/var/lib/mysql \
                          --restart unless-stopped \
                          mysql:8.0
                    fi
                '''
                // attendre que MySQL accepte les connexions TCP (le 1er démarrage peut être long)
                timeout(time: 15, unit: 'MINUTES') {
                    sh 'until docker exec mysql mysql -uroot -p${DB_PASS} -h127.0.0.1 -e "SELECT 1" >/dev/null 2>&1; do echo "MySQL pas encore prêt..."; sleep 10; done'
                }
            }
        }

        stage('Déploiement backend-app') {
            steps {
                // 1. arrêter et supprimer l'ancien conteneur s'il existe
                sh 'docker stop backend-app || true'
                sh 'docker rm backend-app || true'
                // 2. récupérer l'image publiée dans le registre
                sh 'docker pull ${REGISTRY}/${IMAGE}:${TAG}'
                // 3. lancer le nouveau conteneur
                sh '''
                    docker run -d --name backend-app \
                      --network ${NETWORK} \
                      -p 8090:8080 \
                      -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/${DB_NAME}?createDatabaseIfNotExist=true" \
                      -e SPRING_DATASOURCE_USERNAME=root \
                      -e SPRING_DATASOURCE_PASSWORD=${DB_PASS} \
                      --restart unless-stopped \
                      ${REGISTRY}/${IMAGE}:${TAG}
                '''
            }
        }

        stage('Vérification') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    sh 'until docker logs backend-app 2>&1 | grep -q "Started BackendApplication"; do echo "Backend en cours de démarrage..."; sleep 10; done'
                }
                sh 'docker ps'
                sh 'docker logs backend-app'
                sh 'curl -s http://localhost:8090/entreprise/all'
            }
        }
    }

    post {
        always {
            sh 'docker logout ${REGISTRY} || true'
            sh 'docker logout || true'
        }
        success {
            echo 'Pipeline CD terminé : backend-app est déployé sur http://192.168.33.10:8090'
        }
    }
}
