# build part
# compile Java code into a .jar
# use maven 3.9 + JDK 21 as the build environment
FROM maven:3.9-eclipse-temurin-21 AS build

ARG SERVICE_PATH
ARG SERVICE_PORT

WORKDIR /app


COPY ${SERVICE_PATH}/pom.xml ./pom.xml

# download all dependencies (cached unless pom.xml changes)
RUN mvn dependency:go-offline -B

# copy the source code
COPY ${SERVICE_PATH}/src ./src

# package the app into a .jar nnd skipping tests step
RUN mvn package -DskipTests -B


# run part
FROM eclipse-temurin:21-jre
ARG SERVICE_PORT

# create a non-root user for security
RUN addgroup --system spring && adduser --system --ingroup spring spring

# switch to the non-root user
USER spring:spring

# set working directory
WORKDIR /app

# copy the .jar from the build stage
# the filename comes from Maven's output (artifactId + version from pom.xml)
COPY --from=build /app/target/*.jar app.jar

# we must expose the port of service is a mandatory in subject
EXPOSE ${SERVICE_PORT}

# start the Spring Boot app
# JAVA_OPTS allows passing JVM flags at runtime
ENTRYPOINT ["sh", "-c", "java ${JAVA_OPTS} -jar app.jar"]
