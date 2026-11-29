
#!/bin/sh

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

SUCCESS_COUNT=0
FAILED_COUNT=0
SUCCESS_LIST=""
FAILED_LIST=""

echo "========================================"
echo "       MCPlugins - Build All"
echo "========================================"

TEMP_FILE=$(mktemp)

find "$ROOT_DIR" \
    -type d -name ".*" -prune -o \
    -type f -name "build.sh" -print | sort > "$TEMP_FILE"

while IFS= read -r BUILD_SCRIPT; do
    PLUGIN_DIR=$(dirname "$BUILD_SCRIPT")
    PLUGIN_NAME=$(basename "$PLUGIN_DIR")

    echo
    echo "========================================"
    echo "Building: $PLUGIN_NAME"
    echo "========================================"

    if (cd "$PLUGIN_DIR" && sh ./build.sh); then
        echo "[SUCCESS] $PLUGIN_NAME"
        SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
        SUCCESS_LIST="${SUCCESS_LIST}
  [OK] $PLUGIN_NAME"
    else
        echo "[FAILED] $PLUGIN_NAME"
        FAILED_COUNT=$((FAILED_COUNT + 1))
        FAILED_LIST="${FAILED_LIST}
  [ERROR] $PLUGIN_NAME"
    fi

done < "$TEMP_FILE"

rm -f "$TEMP_FILE"

echo
echo "========================================"
echo "             BUILD SUMMARY"
echo "========================================"

echo "Successful: $SUCCESS_COUNT"
echo "$SUCCESS_LIST"

echo
echo "Failed: $FAILED_COUNT"
echo "$FAILED_LIST"

echo

if [ "$FAILED_COUNT" -gt 0 ]; then
    echo "Some plugins failed to compile."
    exit 1
fi

echo "All plugins compiled successfully!"
exit 0
