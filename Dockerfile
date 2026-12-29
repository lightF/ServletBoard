FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /project
COPY pom.xml .
COPY src src
RUN mvn -B clean package
FROM tomcat:10.1-jdk17-temurin
COPY --from=build /project/target/ServletBoard.war /usr/local/tomcat/webapps/
