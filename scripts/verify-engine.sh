#!/usr/bin/env bash
# Compiles and tests the framework-free parts of the backend with the JDK only:
#   package com.qadam.engine (scoring + recommendation) and four pure security classes.
# On a normal PC the real command is:  cd backend && mvn test     (real JUnit 5 + Spring tests)
# In a sandbox without JUnit jars this script uses a tiny shim (scripts/junit-shim) that supports only
# the few assertions our tests use. It is NOT the real JUnit: it just lets us run the same test files.
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$ROOT/backend/src"
OUT="${TMPDIR:-/tmp}/qadam-pure-out"
rm -rf "$OUT"; mkdir -p "$OUT"
MAIN=$(find "$SRC/main/java/com/qadam/engine" -name '*.java'; echo "$SRC/main/java/com/qadam/security/PasswordPolicy.java" "$SRC/main/java/com/qadam/security/SlidingWindowRateLimiter.java" "$SRC/main/java/com/qadam/security/ResetTokens.java" "$SRC/main/java/com/qadam/security/GoogleTokenValidator.java")
TESTS=$(find "$SRC/test/java/com/qadam/engine" "$SRC/test/java/com/qadam/security" -name '*.java')
javac --release 21 -Xlint:all -d "$OUT" $MAIN
JUNIT="$(find /usr/share/java /opt -name 'junit-platform-console-standalone*.jar' 2>/dev/null | head -1)"
if [ -n "$JUNIT" ]; then
  javac --release 21 -cp "$OUT:$JUNIT" -d "$OUT" $TESTS
  java -jar "$JUNIT" --class-path "$OUT" --scan-classpath "$OUT" --disable-banner
else
  echo "(real JUnit not found: using the shim runner)"
  javac --release 21 -d "$OUT" $(find "$ROOT/scripts/junit-shim" -name '*.java')
  javac --release 21 -cp "$OUT" -d "$OUT" $TESTS
  java -cp "$OUT" ShimRunner com.qadam.engine.EngineTest com.qadam.engine.SubjectMatcherTest com.qadam.engine.SimilarityEngineTest com.qadam.engine.ClassSummaryEngineTest com.qadam.security.ResetAndGoogleTest com.qadam.security.SecurityHelpersTest
fi
