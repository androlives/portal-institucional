FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
# Valores fictícios só para o build: os segredos reais entram em tempo de execução, pelo env_file do Compose.
RUN OFICINA_ADMIN_SENHA=build OFICINA_JWT_CHAVE=build mvn -B -q package -DskipTests

FROM eclipse-temurin:21-jre
RUN useradd --system --create-home app && mkdir /dados && chown app /dados
WORKDIR /app
COPY --from=build /build/target/quarkus-app/ ./
USER app
EXPOSE 8080
# Grava a JWK simétrica (mesma chave do .env) para o SmallRye validar os tokens, depois inicia o Quarkus.
ENTRYPOINT ["sh", "-c", "printf '{\"kty\":\"oct\",\"alg\":\"HS256\",\"k\":\"%s\"}' \"$OFICINA_JWT_CHAVE\" > /tmp/oficina-jwt.jwk && exec java -jar quarkus-run.jar"]
