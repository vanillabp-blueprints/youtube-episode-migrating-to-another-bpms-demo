# The web applications of Camunda 7, taken from the "Camunda Platform Run" distribution of the
# Community Edition (Apache License 2.0), which is downloaded while this image is built.
FROM alpine:3 AS unpack
ADD https://downloads.camunda.cloud/release/camunda-bpm/run/7.24/camunda-bpm-run-7.24.0.zip /tmp/run.zip
RUN unzip -q /tmp/run.zip -d /camunda

FROM eclipse-temurin:21-jre
COPY --from=unpack /camunda /camunda
COPY default.yml /camunda/configuration/default.yml
# the distribution brings no JDBC driver for PostgreSQL
ADD --chmod=644 https://repo1.maven.org/maven2/org/postgresql/postgresql/42.7.13/postgresql-42.7.13.jar /camunda/configuration/userlib/
WORKDIR /camunda
CMD ["bash", "internal/run.sh", "start", "--webapps", "--rest"]
