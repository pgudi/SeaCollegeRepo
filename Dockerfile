FROM eclipse-temurin:21
WORKDIR /app
COPY target/spring-sgmanagement-0.0.1-SNAPSHOT.war app.war
EXPOSE 9090
CMD ["java", "-jar","app.war"]