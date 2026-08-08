FROM amazoncorretto:21-alpine3.21 AS builder

WORKDIR /workspace

COPY . .

RUN sed -i 's/\r$//' gradlew \
    && chmod +x gradlew \
    && ./gradlew clean shadowJar --no-daemon


FROM amazoncorretto:21-alpine3.21

WORKDIR /app

COPY --from=builder \
    /workspace/build/libs/idp-1.0.0-SNAPSHOT-all.jar \
    /app/idp.jar

ENV HOST=0.0.0.0
ENV PORT=8090

EXPOSE 8090

CMD ["java", "-jar", "/app/idp.jar"]
