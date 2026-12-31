FROM eclipse-temurin:21-jdk AS montagem
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN ./mvnw -q -B dependency:go-offline
COPY src src
RUN ./mvnw -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system bomservico && mkdir dados && chown bomservico dados
COPY --from=montagem /app/target/bomservico.jar .
USER bomservico
VOLUME /app/dados
EXPOSE 8080
CMD ["java", "-jar", "bomservico.jar"]
