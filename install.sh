#!/usr/bin/env bash
set -euo pipefail

echo "=== PRISM Cafe POS — Install ==="

cd "$(dirname "$0")"

# Ensure data directory exists
mkdir -p data

# Pre-compile the project (this warms the sbt cache for fast boot)
echo "--- Resolving dependencies ---"
sbt -batch -Dsbt.log.noformat=true update

echo "--- Compiling project ---"
sbt -batch -Dsbt.log.noformat=true compile

echo ""
echo "=== Install complete ==="
echo "Run the server: sbt -batch run"
echo "Then visit http://localhost:9000"
echo "Demo login: cenius@cenius.ai / cenius"
