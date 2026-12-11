# Stage 1: Build the WAR with Maven and Java 21
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests -B

# Stage 2: Run on Tomcat 10.1 with Java 21
FROM tomcat:10.1-jdk21-temurin
WORKDIR /usr/local/tomcat

# Remove default webapps and deploy as ROOT.war
RUN rm -rf webapps/ROOT webapps/docs webapps/examples
COPY --from=build /app/target/inkwell.war webapps/ROOT.war

# Create upload directory for cover images
RUN mkdir -p /usr/local/tomcat/inkwell-uploads
ENV INKWELL_UPLOAD_DIR=/usr/local/tomcat/inkwell-uploads

EXPOSE 8080
CMD ["catalina.sh", "run"]
