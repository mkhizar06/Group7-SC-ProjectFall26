#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
mkdir -p bin
mapfile -t sources < <(find src -name '*.java' -print)
javac -cp "lib/*" -d bin "${sources[@]}"
exec java -cp "bin:lib/*" Main