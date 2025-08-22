# Stage 1: Build the application using Maven and Amazon Corretto JDK 21
FROM amazoncorretto:21-alpine-jdk AS build
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

# Stage 2: Create the final, lightweight image using the JRE
FROM amazoncorretto:21-alpine-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]