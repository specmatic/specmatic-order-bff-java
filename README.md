# Spring Boot Order BFF

A Spring Boot BFF (Backend for Frontend) written in Kotlin. It serves a product and order API to frontend clients, calls the Order API over HTTP, and exchanges messages over Kafka.

## Specifications

* [BFF API](specs/product_search_bff_v6.yaml): the OpenAPI spec for this service.
* [Order API](specs/api_order_v5.yaml): the OpenAPI spec for the service this BFF calls.
* [Kafka](specs/kafka.yaml): the AsyncAPI spec for the product queries topic.

## Run

Requires JDK 17, a running Order API and a Kafka broker.

```shell
./gradlew bootRun
```

On Windows, use `gradlew`. The service listens on port 8080.

| Variable | Default |
|---|---|
| `ORDER_API_URL` | `http://localhost:8090` |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` |

## Build and test

```shell
./gradlew build
```
