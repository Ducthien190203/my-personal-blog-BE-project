# Stage 1: Build the application with Gradle
FROM gradle:8.5-jdk17 AS build
WORKDIR /home/gradle/src

# Copy build configuration
COPY build.gradle settings.gradle gradlew gradlew.bat ./
COPY gradle ./gradle

# Copy the rest of the source code
COPY src ./src

# Build the application, creating the executable JAR
RUN gradle build --no-daemon -x test

# Stage 2: Create the final, lightweight image
FROM eclipse-temurin:17-jre-jammy

# Set a working directory
WORKDIR /app

# Copy the executable JAR from the build stage
COPY --from=build /home/gradle/src/build/libs/*.jar app.jar

# Expose the port the application will run on
EXPOSE 8080

# Command to run the application
ENTRYPOINT ["java","-jar","/app/app.jar"]
