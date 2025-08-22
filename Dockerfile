# Stage 1: Build the application using Maven and Amazon Corretto JDK 21
FROM amazoncorretto:21-alpine-jdk AS build
WORKDIR /app
COPY . .

# Add execute permissions to the mvnw script
RUN chmod +x ./mvnw

# Now, run the build
RUN ./mvnw clean package -DskipTests

# Stage 2: Create the final, lightweight image using the JRE
FROM amazoncorretto:21-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","app.jar"]