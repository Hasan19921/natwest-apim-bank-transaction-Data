#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$ROOT/target/classes"
rm -rf "$BUILD"
mkdir -p "$BUILD"
mapfile -t SOURCES < <(find "$ROOT/src/main/java" -name '*.java' | sort)
javac --release 21 -d "$BUILD" "${SOURCES[@]}"
java -cp "$BUILD" com.natwest.banking.Main "${1:-8080}"
