FROM gradle:jdk21 AS build
WORKDIR /app
COPY settings.gradle build.gradle gradle.properties ./
COPY src ./src
RUN gradle clean build --no-daemon -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/libs/*.jar /app/app.jar
ENV PORT=8082
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]