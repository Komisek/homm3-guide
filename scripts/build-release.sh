#!/bin/bash
#
# build-release.sh - builds the signed release APK of the HoMM3 Board Game Guide (unofficial)
#
# Runs the unit tests, builds assembleRelease (R8, resource shrinking) and copies the APK to
# dist/homm3-guide-<versionName>.apk. It does not publish anything.
#
# Signing is required. Provide either keystore.properties in the repository root
# (see keystore.properties.example) or the environment variables
#   HOMM3_GUIDE_KEYSTORE, HOMM3_GUIDE_STORE_PASSWORD, HOMM3_GUIDE_KEY_ALIAS, HOMM3_GUIDE_KEY_PASSWORD
# (they win over the file). The keystore must live outside this repository.
#
# Usage:
#   ./scripts/build-release.sh
#

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=scripts/common.sh
source "$SCRIPT_DIR/common.sh"
cd "$PROJECT_ROOT"

banner "HoMM3 Board Game Guide (unofficial) - signed release build"
setup_toolchain

read_property() {
    if [ -f keystore.properties ]; then
        { grep -E "^$1=" keystore.properties || true; } | tail -n 1 | cut -d'=' -f2- |
            tr -d '\r' | sed 's/^[[:space:]]*//;s/[[:space:]]*$//'
    fi
}

STORE_FILE="${HOMM3_GUIDE_KEYSTORE:-$(read_property storeFile)}"
STORE_PASSWORD="${HOMM3_GUIDE_STORE_PASSWORD:-$(read_property storePassword)}"
KEY_ALIAS="${HOMM3_GUIDE_KEY_ALIAS:-$(read_property keyAlias)}"
KEY_PASSWORD="${HOMM3_GUIDE_KEY_PASSWORD:-$(read_property keyPassword)}"

if [ -z "$STORE_FILE" ] || [ -z "$STORE_PASSWORD" ] || [ -z "$KEY_ALIAS" ] || [ -z "$KEY_PASSWORD" ]; then
    error "Release signing is not configured.

Copy keystore.properties.example to keystore.properties and fill in
  storeFile, storePassword, keyAlias, keyPassword
or export
  HOMM3_GUIDE_KEYSTORE, HOMM3_GUIDE_STORE_PASSWORD, HOMM3_GUIDE_KEY_ALIAS, HOMM3_GUIDE_KEY_PASSWORD

See docs/building.md."
fi

[[ "$STORE_FILE" == /* ]] || STORE_FILE="$PROJECT_ROOT/$STORE_FILE"
[ -f "$STORE_FILE" ] || error "Keystore file not found: $STORE_FILE"
case "$(readlink -f "$STORE_FILE")" in
    "$PROJECT_ROOT"/*) warning "The keystore lies inside the repository folder. Move it outside." ;;
esac
success "Release signing is configured"

VERSION_NAME="$(read_version_name)"
[ -n "$VERSION_NAME" ] || error "Could not read versionName from app/build.gradle.kts"
info "Version: $VERSION_NAME"

info "Running unit tests and building the release APK..."
./gradlew testDebugUnitTest assembleRelease --console=plain
success "Tests passed, build finished"

APK_SOURCE="app/build/outputs/apk/release/app-release.apk"
[ -f "$APK_SOURCE" ] || error "Signed APK not found: $APK_SOURCE (an unsigned APK means the signing values were not accepted)"

APKSIGNER="$(ls -d "$ANDROID_HOME"/build-tools/*/apksigner 2>/dev/null | sort -V | tail -n 1 || true)"
if [ -n "$APKSIGNER" ]; then
    "$APKSIGNER" verify "$APK_SOURCE" || error "apksigner could not verify the signature"
    success "Signature verified"
fi
check_no_pictures "$APK_SOURCE"

mkdir -p dist
APK_DEST="dist/homm3-guide-${VERSION_NAME}.apk"
cp "$APK_SOURCE" "$APK_DEST"

banner "Release build complete"
echo "  APK:     $APK_DEST"
echo "  Size:    $(du -h "$APK_DEST" | cut -f1)"
echo "  Version: $VERSION_NAME"
echo "  SHA-256: $(sha256sum "$APK_DEST" | cut -d' ' -f1)"
echo ""
echo "  Publishing is a manual step (GitHub Releases). See docs/building.md."
echo ""
