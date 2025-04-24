FROM eclipse-temurin:21.0.7_6-jdk-alpine-3.21 AS dependencies
WORKDIR /app
COPY ./mvnw ./
COPY ./.mvn ./.mvn
COPY ./pom.xml .
RUN ./mvnw dependency:go-offline


FROM eclipse-temurin:21.0.7_6-jdk-alpine-3.21 AS builder
WORKDIR /app
COPY --from=dependencies /root/.m2 /root/.m2
COPY . .
RUN ./mvnw package -DskipTests

FROM eclipse-temurin:21.0.7_6-jdk-alpine-3.21 AS runner
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]




