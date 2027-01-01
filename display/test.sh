#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
build_dir=$(mktemp -d)
trap 'rm -rf "$build_dir"' EXIT
javac -d "$build_dir" app/src/main/java/ie/solaslive/display/PlaylistRules.java app/src/main/java/ie/solaslive/display/CloudContracts.java tests/CoreTest.java
java -cp "$build_dir" CoreTest
