FROM maven:3.9-eclipse-temurin-17 AS build
ARG MODULE
WORKDIR /src
COPY pom.xml .
COPY sharely-common sharely-common
COPY sharely-core sharely-core
COPY sharely-payment sharely-payment
COPY sharely-rating sharely-rating
COPY sharely-notify sharely-notify
RUN mvn -B -q -pl sharely-${MODULE} -am -DskipTests package \
 && cp sharely-${MODULE}/target/sharely-${MODULE}-1.0.0.jar /app.jar

FROM eclipse-temurin:17-jre
RUN useradd --system --uid 10001 sharely
USER sharely
COPY --from=build /app.jar /app/app.jar
ENV JAVA_OPTS="-Xmx192m -XX:MaxMetaspaceSize=128m"
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
