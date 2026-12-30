#!/usr/bin/env bash
# Lints the OpenAPI specifications with Specmatic. Needs only Docker.
# Exits with a nonzero status if a specification has error-level violations.
set -euo pipefail
cd "$(dirname "${BASH_SOURCE[0]}")/.."

# Otherwise Docker creates these as root on Linux.
mkdir -p build/reports/specmatic "$HOME/.specmatic"

# One run for all the specifications, because each run replaces the HTML report.
docker run --rm -e SPECMATIC_LICENSE_CONTENT \
  -v "$HOME/.specmatic:/root/.specmatic:ro" \
  -v "$PWD:/usr/src/app" -w /usr/src/app \
  specmatic/enterprise \
  lint specs/product_search_bff_v6.yaml specs/api_order_v5.yaml --config specmatic-linter.yaml
