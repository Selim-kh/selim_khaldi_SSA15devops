# spring-boot-devops

Backend **Spring Boot** (gestion d'entreprises, équipes et projets) conteneurisé avec Docker et déployé automatiquement par un pipeline **Jenkins** (CI/CD).

## Pipeline

```
Git → Jenkins → Build & Test Maven → Docker Build → Docker Push → Déploiement MySQL → Déploiement backend-app → Vérification avec logs
```

| Étape | Ce qu'elle fait |
|---|---|
| Git | Récupère le code depuis le dépôt |
| Build & Test Maven | `mvn -B clean package` : compile, lance les tests (H2 en mémoire), produit le jar |
| Docker Build | `docker build -t backend-app:latest .` |
| Docker Push | Connexion au registre privé avec le credential Jenkins `registry-creds`, puis `docker push localhost:5000/backend-app:latest` |
| Déploiement MySQL | Lance le conteneur `mysql` sur le réseau `devops-net` avec un volume persistant, et attend qu'il soit prêt |
| Déploiement backend-app | Arrête/supprime l'ancien conteneur, `docker pull` de l'image publiée, `docker run` du nouveau conteneur `backend-app` |
| Vérification | Attend "Started BackendApplication", puis `docker ps` et `docker logs backend-app` |

## Prérequis sur la machine Jenkins

- Docker installé, utilisateur `jenkins` dans le groupe `docker`
- Maven et Java 17+
- Un registre Docker privé sur `localhost:5000` (conteneur `registry:2` avec authentification htpasswd)
- Un credential Jenkins **Username with password** avec l'ID `registry-creds`

## Accès

- API : `http://192.168.33.10:8090/entreprise/all`

## Endpoints

| Ressource | Base URL |
|---|---|
| Entreprise | `/entreprise` (`/all`, `/get/{id}`, `/add`, `/update`, `/delete/{id}`) |
| Équipe | `/equipe` |
| Projet | `/projet` |
| Projet détaillé | `/projet-detaille` |
Test pipeline Mon Dec  7 02:23:51 PM UTC 2026
