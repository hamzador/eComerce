#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
WORKDIR="${TMPDIR:-/tmp}/ecom-shop-tests"
LIB="$WORKDIR/lib"
OUT="$WORKDIR/out"
SRC="$ROOT/app/src/main/java"
TEST_SRC="$ROOT/app/src/test/java"

rm -rf "$WORKDIR"
mkdir -p "$LIB" "$OUT"

download() {
  local url="$1"
  local dest="$2"
  if command -v curl >/dev/null 2>&1; then
    curl -fsSL "$url" -o "$dest"
  else
    wget -q "$url" -O "$dest"
  fi
}

download "https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar" "$LIB/junit-4.13.2.jar"
download "https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar" "$LIB/hamcrest-core-1.3.jar"
download "https://repo1.maven.org/maven2/org/json/json/20240303/json-20240303.jar" "$LIB/json-20240303.jar"

CP="$LIB/junit-4.13.2.jar:$LIB/hamcrest-core-1.3.jar:$LIB/json-20240303.jar"

find "$SRC/mobildev/iosm/com/ecom/data" "$SRC/mobildev/iosm/com/ecom/Model" \
  "$TEST_SRC/mobildev/iosm/com/ecom/data" \
  -name '*.java' ! -name 'SharedPrefsPersistence.java' ! -name 'SessionPrefs.java' \
  > "$WORKDIR/sources.txt"

javac -encoding UTF-8 -cp "$CP" -d "$OUT" @"$WORKDIR/sources.txt"

java -cp "$OUT:$CP" org.junit.runner.JUnitCore mobildev.iosm.com.ecom.data.ShopRepositoryTest
