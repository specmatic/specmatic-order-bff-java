#!/bin/sh
# Lints the OpenAPI specifications with Specmatic, locally and in CI. Fails on error-level violations.
# The linter doesn't support AsyncAPI, so specs/kafka.yaml isn't included.
set -eu
cd "$(dirname "$0")/.."

# Otherwise Docker creates these as root on Linux
mkdir -p build/reports/specmatic "$HOME/.specmatic"

docker run --rm -e SPECMATIC_LICENSE_CONTENT -v "$HOME/.specmatic:/root/.specmatic:ro" \
  -v "$PWD:/usr/src/app" -w /usr/src/app specmatic/enterprise \
  lint specs/product_search_bff_v6.yaml specs/api_order_v5.yaml --config specmatic-linter.yaml
