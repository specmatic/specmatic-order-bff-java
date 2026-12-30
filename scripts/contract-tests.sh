#!/bin/sh
# Builds the application and runs the contract tests in Docker Compose, locally and in CI.
set -eu
cd "$(dirname "$0")/.."

# Without -p, a COMPOSE_PROJECT_NAME in the environment or .env could make the cleanup delete another stack
compose="docker compose -p order-bff-contract-test -f compose.contract-test.yml"
timer=""
trap 'kill $timer 2>/dev/null || :; $compose down --volumes --remove-orphans' EXIT
trap 'exit 130' INT TERM # Some shells skip the cleanup otherwise

# Otherwise Docker creates these as root on Linux
mkdir -p build/reports/specmatic "$HOME/.specmatic"

./gradlew assemble
$compose build
(sleep 600; $compose stop suite) >/dev/null 2>&1 & # Stops a stuck run after 10 minutes, which fails it
timer=$!
$compose up --exit-code-from suite suite || { $compose logs app; exit 1; }
