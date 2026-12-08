FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package

FROM tomcat:10.1-jdk21-temurin

RUN rm -rf "${CATALINA_HOME}/webapps/"*
COPY --from=build /workspace/target/inkwell.war "${CATALINA_HOME}/webapps/ROOT.war"
COPY docker-entrypoint.sh /usr/local/bin/inkwell-entrypoint
RUN chmod +x /usr/local/bin/inkwell-entrypoint

ENV INKWELL_UPLOAD_DIR=/data/inkwell-uploads
EXPOSE 8080

ENTRYPOINT ["/usr/local/bin/inkwell-entrypoint"]
