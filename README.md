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

[Specmatic](https://docs.specmatic.io) checks the specifications and tests this service against them. Both commands need Docker, and the contract tests also need JDK 17.

```shell
./scripts/lint-specs.sh
./scripts/contract-tests.sh
```

`lint-specs.sh` lints the two OpenAPI specs with the rules in `specmatic-linter.yaml`. `contract-tests.sh` builds the service, then runs it in Docker Compose with a Kafka broker and a Specmatic mock of the Order API. It publishes no ports and removes its containers afterwards. Reports are written to `build/reports/specmatic`.

* `specmatic.yaml`: the test and mock settings.
* `src/test/resources/specmatic/bff`: example requests sent to this service.
* `src/test/resources/specmatic/order-api`: example responses from the mocked Order API.

CI runs both commands. Lint violations don't fail the build, but contract test failures do.

The full suite exceeds the 200 invocations of Specmatic's trial license, so `maxTestRequestCombinations` in `specmatic.yaml` limits it. To run the full suite, [get a license](https://docs.specmatic.io/enterprise_onboarding/license_key#user-licenses), put it in `~/.specmatic`, add its content to CI as a secret (GitHub) or masked variable (GitLab) named `SPECMATIC_LICENSE_CONTENT`, and remove that setting.
