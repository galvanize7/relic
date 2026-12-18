#!/usr/bin/env bash
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../../../.." && pwd)"
cd "$REPO_ROOT"

FAILED=0

echo "=== [1/4] Checking :core-engine pure-JVM isolation ==="
if [[ -d "core-engine/src" ]]; then
  if grep -rnE '^\s*import\s+(android|androidx)\.' core-engine/src --include='*.kt' --include='*.java'; then
    echo "FAIL: :core-engine must not import android.* or androidx.*"
    FAILED=1
  else
    echo "PASS: :core-engine has zero Android/AndroidX imports."
  fi
else
  echo "SKIP: core-engine/src not created yet (pending M1 #1)."
fi

echo ""
echo "=== [2/4] Checking UI cleanliness invariants ==="
if [[ -d "app/src/main" ]]; then
  FORBIDDEN_PATTERN='STAGE[[:space:]]+([1-9]|1[0-4])\b|STAGE[[:space:]]+CLEARED|FINAL[[:space:]]+STAGE|BROADWAY[[:space:]]+BONUS'
  if grep -rniE "$FORBIDDEN_PATTERN" app/src/main --include='*.kt' --include='*.xml' --include='*.json'; then
    echo "FAIL: Forbidden UI string found in app/src/main (see AGENTS.md)."
    FAILED=1
  else
    echo "PASS: No forbidden stage labels or board banners found."
  fi
else
  echo "SKIP: app/src/main not created yet (pending M1 #1)."
fi

echo ""
echo "=== [3/4] Running Gradle tests & debug APK build ==="
if [[ -x "./gradlew" ]]; then
  if ! ./gradlew :core-engine:test :app:assembleDebug; then
    echo "FAIL: Gradle test or debug build failed."
    FAILED=1
  else
    echo "PASS: Gradle :core-engine:test and :app:assembleDebug succeeded."
  fi
elif [[ -f "./gradlew" ]]; then
  if ! bash ./gradlew :core-engine:test :app:assembleDebug; then
    echo "FAIL: Gradle test or debug build failed."
    FAILED=1
  else
    echo "PASS: Gradle :core-engine:test and :app:assembleDebug succeeded."
  fi
else
  echo "SKIP: Gradle scaffold pending (M1 #1)."
fi

echo ""
echo "=== [4/4] Checking debug APK size budget (20 MB soft limit) ==="
APK_FOUND=0
if [[ -d "app/build/outputs/apk/debug" ]]; then
  for apk in app/build/outputs/apk/debug/*.apk; do
    [[ -f "$apk" ]] || continue
    APK_FOUND=1
    SIZE_BYTES="$(wc -c < "$apk" | tr -d '[:space:]')"
    SIZE_MB="$(awk -v b="$SIZE_BYTES" 'BEGIN { printf "%.2f", b / (1024 * 1024) }')"
    echo "APK: $apk (${SIZE_MB} MB)"
    if (( SIZE_BYTES > 20 * 1024 * 1024 )); then
      echo "WARN: Debug APK exceeds 20 MB soft budget. Optimize assets via city-pack-pipeline."
    fi
  done
fi
if (( APK_FOUND == 0 )); then
  echo "SKIP: No debug APK present yet."
fi

echo ""
if (( FAILED != 0 )); then
  echo "android-verify: FAILED"
  exit 1
fi
echo "android-verify: OK"
