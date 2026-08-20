# =============================================================================
# Stage 1 — build the fat JAR
#
# ubi8/openjdk-17 is Red Hat's *builder* image: it ships a JDK and Maven.
# (ubi8/openjdk-17-runtime, the only OpenJDK stream on the sandbox, ships
# neither -- which is why S2I could never compile this project.)
# Using registry.access.redhat.com avoids Docker Hub rate limits entirely.
# =============================================================================
FROM registry.access.redhat.com/ubi8/openjdk-17:latest AS build

WORKDIR /build

# Copy the POM alone first. If dependencies haven't changed, this layer is
# cached and the (slow) dependency download is skipped on rebuilds -- the same
# trick your Jenkins agent got for free by keeping a warm ~/.m2.
COPY --chown=185:0 pom.xml .
RUN mvn -B -q dependency:go-offline

COPY --chown=185:0 src ./src
RUN mvn -B clean package -DskipTests

# =============================================================================
# Stage 2 — runtime
#
# The runtime image has no compiler and no Maven, so the final image is much
# smaller and has less attack surface. This is the whole point of multi-stage.
# =============================================================================
FROM registry.access.redhat.com/ubi8/openjdk-17-runtime:latest

# run-java.sh launches whatever JAR it finds here.
COPY --from=build /build/target/catalog-service-*.jar /deployments/catalog-service.jar

# --- OpenShift permission model -------------------------------------------
# Under the restricted-v2 SCC, the container runs as a RANDOM high UID that is
# not in /etc/passwd. That UID is always a member of group 0, so anything the
# app must read has to be group-readable and group-owned by root.
# Set the group bit, not the user bit -- assuming a specific UID is exactly
# what breaks stock Docker Hub images on OpenShift.
USER root
RUN chown 185:0 /deployments/catalog-service.jar && \
    chmod g=u /deployments/catalog-service.jar
USER 185

# Documentation only -- OpenShift's Service decides the real port. The app
# reads ${PORT:8080} so it honours whatever the platform injects.
EXPOSE 8080

ENV JAVA_APP_JAR=/deployments/catalog-service.jar \
    JAVA_OPTS_APPEND="-XX:MaxRAMPercentage=70.0"

ENTRYPOINT ["/opt/jboss/container/java/run/run-java.sh"]
