# Stage 1: Build
FROM maven:3.9.6-eclipse-temurin-21 AS builder
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests

# Stage 2: Run
FROM eclipse-temurin:21-jdk
ENV TZ=Asia/Singapore

RUN groupadd -g 1001 mpa && \
    useradd -u 1001 -g mpa -m -s /bin/bash mpauser

WORKDIR /app
RUN mkdir -p /app && chown -R mpauser:mpa /app

#COPY --from=builder /app/target/"minesweeper-0.0.1-SNAPSHOT".jar app.jar
#RUN chown mpauser:mpa /app/app.jar

COPY --from=builder /app/appl/"minesweeper-0.0.1-SNAPSHOT".jar app.jar
RUN chown mpauser:mpa /app/app.jar

USER mpauser
EXPOSE 9071

ENTRYPOINT ["java", "-jar", "app.jar"]
