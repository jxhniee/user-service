FROM eclipse-temurin:17-jre
WORKDIR /app
COPY build/libs/myApp.jar myApp.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "myApp.jar"]