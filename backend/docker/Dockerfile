# Build context harus folder backend/ (jalankan: docker build -f docker/Dockerfile -t ironfight-backend .)

FROM gradle:8.10-jdk21 AS build
WORKDIR /src
COPY . .
RUN gradle buildFatJar --no-daemon

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY --from=build /src/build/libs/server-all.jar /app/server.jar
ENV JAVA_HEAP=1536
EXPOSE 8080
# Shell form agar ${JAVA_HEAP} diexpand. exec menjaga sinyal diterima oleh JVM.
ENTRYPOINT ["sh", "-c", "exec java -Xms128M -Xmx${JAVA_HEAP}M -jar /app/server.jar"]
