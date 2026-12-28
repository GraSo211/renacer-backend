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

# Solo hace falta el JRE para correr: imagen más chica, se baja más rápido al despertar.
FROM eclipse-temurin:21.0.7_6-jre-alpine-3.21 AS runner
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
# La app escucha en server.port (3000 en application.yml).
EXPOSE 3000
# Instancia gratis de Koyeb (poca CPU, 512 MB): opciones para que la JVM arranque más rápido
# y no se pase de memoria. TieredStopAtLevel=1 acelera el arranque a costa de algo de rendimiento.
ENV JAVA_TOOL_OPTIONS="-XX:TieredStopAtLevel=1 -XX:+UseSerialGC -XX:MaxRAMPercentage=70 -Xss512k -XX:+ExitOnOutOfMemoryError"
ENTRYPOINT ["java", "-jar", "app.jar"]
