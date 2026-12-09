# ---------- Stage 1: build the jar ----------
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copy the Maven wrapper and pom first, so dependencies are cached
COPY .mvn/ .mvn
COPY mvnw pom.xml ./
# Fix Windows line endings in mvnw, then make it executable
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw dependency:go-offline -B

# Now copy the source code and build
COPY src ./src
RUN ./mvnw package -DskipTests -B

# ---------- Stage 2: run the jar ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]