FROM amazoncorretto:17.0.21-alpine

RUN apk add --no-cache git curl bash jq && \
    rm -rf /var/cache/apk/*

SHELL ["/bin/bash", "-c"]

WORKDIR /app

EXPOSE 8080

COPY build/libs/order-bff-java-all.jar /app/order-bff.jar

CMD java -jar order-bff.jar
