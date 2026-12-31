#!/bin/bash
#
# build-apk.sh - builds the debug APK of the HoMM3 Board Game Guide (unofficial)
#
# Runs the unit tests, builds the debug APK and copies it to
# dist/homm3-guide-debug.apk. Everything happens on this machine.
#
# Usage:
#   ./scripts/build-apk.sh
#
# Needs JDK 17+ and the Android SDK with platform 36. JAVA_HOME and ANDROID_HOME are
# used when set; otherwise the script looks in the usual places.
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=scripts/common.sh
source "$SCRIPT_DIR/common.sh"
cd "$PROJECT_ROOT"

banner "HoMM3 Board Game Guide (unofficial) - debug build"
setup_toolchain

info "Running unit tests and building the debug APK..."
./gradlew testDebugUnitTest assembleDebug --console=plain
success "Tests passed, build finished"

APK_SOURCE="app/build/outputs/apk/debug/app-debug.apk"
APK_DEST="dist/homm3-guide-debug.apk"
[ -f "$APK_SOURCE" ] || error "APK not found: $APK_SOURCE"
check_no_pictures "$APK_SOURCE"
mkdir -p dist
cp "$APK_SOURCE" "$APK_DEST"

banner "Debug build complete"
echo "  APK:     $APK_DEST"
echo "  Size:    $(du -h "$APK_DEST" | cut -f1)"
echo "  Version: $(read_version_name)"
echo ""
echo "  Install: adb install -r $APK_DEST"
echo ""
