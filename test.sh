#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")"
mkdir -p bin
mapfile -t sources < <(find src test -name '*.java' -print)
javac -cp "lib/*" -d bin "${sources[@]}"
java -cp "bin:lib/*" LoginControllerBlackBoxTest
java -cp "bin:lib/*" SignupControllerBlackBoxTest
java -cp "bin:lib/*" StudentActivityControllerBlackBoxTest