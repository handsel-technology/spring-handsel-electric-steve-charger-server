FROM eclipse-temurin:21-jre

WORKDIR /app

COPY target/steve.war app.war
COPY src/main/resources/application-docker.properties /app/steve.properties

EXPOSE 8180

ENTRYPOINT ["java","-jar","/app/app.war"]
