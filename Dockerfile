# syntax=docker/dockerfile:1

# --- build: compile and assemble the application distribution ---
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Wrapper + build scripts first so dependency resolution can cache.
COPY gradlew ./
COPY gradle ./gradle
COPY build.gradle.kts settings.gradle.kts gradle.properties ./
RUN chmod +x gradlew

COPY src ./src
# installDist (from the application plugin) produces bin/ + lib/ under
# build/install/kudget — a runnable distribution, no fat-jar plugin needed.
RUN ./gradlew installDist --no-daemon

# --- runtime: JRE only, no build tooling ---
FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app

RUN groupadd -r kudget && useradd -r -g kudget kudget
COPY --from=build --chown=kudget:kudget /app/build/install/kudget ./

USER kudget
EXPOSE 8080
CMD ["./bin/kudget"]
