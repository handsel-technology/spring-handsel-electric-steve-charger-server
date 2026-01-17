FROM amazoncorretto:21

WORKDIR /app

COPY target/steve.war app.war
COPY src/main/resources/application-prod.properties /app/steve.properties

EXPOSE 8180

ENTRYPOINT ["java","-jar","/app/app.war", "--spring.profiles.active=prod"]
