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

The tests need Docker.

## Contract tests and linting

[Specmatic](https://docs.specmatic.io) tests this service against its OpenAPI spec as part of `./gradlew build`. It runs in a container and mocks the Order API and Kafka from their specs. To run only the contract tests:

```shell
./gradlew test --tests '*ContractTest'
```

To lint the OpenAPI specs:

```shell
./scripts/lint-specs.sh
```

* Settings are in [specmatic.yaml](specmatic.yaml) and [specmatic-linter.yaml](specmatic-linter.yaml).
* Test requests are in `specs/product_search_bff_v6_examples`, and Order API mock responses are in `specs/api_order_v5_examples`.
* HTML reports are in `build/reports/specmatic`: `test/html`, `stub/html`, `async/stub/html` and `lint/openapi/html`.
* In CI, contract test failures fail the build and lint violations don't.
* The suite is capped with `maxTestRequestCombinations` to fit Specmatic's trial license. With a license, put it in `~/.specmatic` locally and in a `SPECMATIC_LICENSE_CONTENT` secret in CI, then remove the cap.
