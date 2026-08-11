#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$ROOT/target/test-classes"
rm -rf "$ROOT/target"
mkdir -p "$BUILD"
mapfile -t MAIN_SOURCES < <(find "$ROOT/src/main/java" -name '*.java' | sort)
mapfile -t TEST_SOURCES < <(find "$ROOT/src/test/java" -name '*.java' | sort)
javac --release 21 -d "$BUILD" "${MAIN_SOURCES[@]}" "${TEST_SOURCES[@]}"
java -cp "$BUILD" com.natwest.banking.AllTests
