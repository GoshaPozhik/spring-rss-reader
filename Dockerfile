FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -q clean package -DskipTests

FROM tomcat:10.1-jre17-temurin
ENV DB_URL=jdbc:postgresql://db:5432/rss_reader
ENV DB_USERNAME=rss_user
ENV DB_PASSWORD=rss_password

RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/spring-rss-reader.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
