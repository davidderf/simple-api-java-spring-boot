# syntax=docker/dockerfile:1

# ---- Build stage: full JDK + Maven wrapper, produces the jar ----
FROM eclipse-temurin:27-jdk AS build
WORKDIR /src

# Copy the build definition first so this layer is reused when only code changes.
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY src src

# Tests run in CI before the image is built, so skip them here.
# The cache mount keeps downloaded Maven dependencies between local builds.
RUN --mount=type=cache,target=/root/.m2 \
    sh mvnw -B -DskipTests package \
 && cp target/*.jar app.jar

# ---- Run stage: JRE only, no source code or build tools ----
FROM eclipse-temurin:27-jre
WORKDIR /app

# Don't run the app as root inside the container.
RUN groupadd --system app && useradd --system --gid app app
USER app

COPY --from=build /src/app.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
