# Imagen para desplegar en Render (o cualquier servicio que acepte Docker)
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY . .
RUN chmod +x gradlew && ./gradlew installDist --no-daemon

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/build/install/alertas-api /app
EXPOSE 8080
CMD ["/app/bin/alertas-api"]
