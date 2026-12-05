# ---------- Build ----------
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -q -DskipTests package

# ---------- Runtime ----------
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S studentspend && adduser -S studentspend -G studentspend

WORKDIR /app
COPY --from=build /app/target/studentspend-1.0.0.jar app.jar
RUN mkdir -p /app/data && chown -R studentspend:studentspend /app

USER studentspend
EXPOSE 8080

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
