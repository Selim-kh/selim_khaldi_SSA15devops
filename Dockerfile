# Image d'exécution : le jar est construit avant par Maven (étape "Build & Test Maven" du pipeline)
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
