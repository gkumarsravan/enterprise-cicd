FROM icr.io/appcafe/open-liberty:24.0.0.12-full-java8-openj9-ubi

COPY --chown=1001:0 docker/liberty/server.xml /config/server.xml
COPY --chown=1001:0 application/target/employee-management.war /config/apps/employee-management.war

RUN configure.sh

EXPOSE 9080 9443
