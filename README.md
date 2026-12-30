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

## Lint and contract tests

Both commands use [Specmatic](https://docs.specmatic.io) and need Docker. The contract tests also need JDK 17 to build the application.

```shell
./scripts/lint-specs.sh
./scripts/contract-tests.sh
```

The contract tests start the BFF and a Kafka broker in Docker Compose, mock the Order API from its spec, and test the BFF against its own spec. Settings are in `specmatic.yaml`, and example data is in `src/test/resources/specmatic`. HTML reports are written to `build/reports/specmatic`.

CI runs both. Contract test failures fail the build, but lint violations are only reported.

The suite is capped to fit Specmatic's trial limit of 200 tests. To run all of it, [get a license](https://docs.specmatic.io/enterprise_onboarding/license_key#user-licenses), put it in `~/.specmatic`, add it to CI as the secret `SPECMATIC_LICENSE_CONTENT`, and remove `maxTestRequestCombinations` from `specmatic.yaml`.
