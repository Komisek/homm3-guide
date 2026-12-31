#!/bin/bash
#
# common.sh - helpers shared by build-apk.sh and build-release.sh (sourced, not run)
#

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m'

info() { echo -e "${BLUE}[INFO]${NC} $1"; }
success() { echo -e "${GREEN}[OK]${NC} $1"; }
warning() { echo -e "${YELLOW}[WARNING]${NC} $1"; }
error() { echo -e "${RED}[ERROR]${NC} $1" >&2; exit 1; }

banner() {
    echo ""
    echo "=============================================================="
    echo "   $1"
    echo "=============================================================="
    echo ""
}

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

# Finds JDK 17+ and the Android SDK, exports JAVA_HOME / ANDROID_HOME, writes local.properties.
setup_toolchain() {
    if [ -z "${JAVA_HOME:-}" ]; then
        if [ -x "$HOME/jdks/jdk-17/bin/java" ]; then
            JAVA_HOME="$HOME/jdks/jdk-17"
        elif command -v java >/dev/null 2>&1; then
            JAVA_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v java)")")")"
        else
            error "JDK 17+ is required. Install a JDK and set JAVA_HOME. See docs/building.md."
        fi
        warning "JAVA_HOME was not set, using: $JAVA_HOME"
    fi
    export JAVA_HOME
    local java_version
    java_version="$("$JAVA_HOME/bin/java" -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)"
    if ! [ "${java_version:-0}" -ge 17 ] 2>/dev/null; then
        error "JDK 17+ is required, found: ${java_version:-unknown} ($JAVA_HOME)"
    fi

    if [ -z "${ANDROID_HOME:-}" ]; then
        if [ -n "${ANDROID_SDK_ROOT:-}" ]; then
            ANDROID_HOME="$ANDROID_SDK_ROOT"
        elif [ -d "$HOME/Android/Sdk" ]; then
            ANDROID_HOME="$HOME/Android/Sdk"
        elif [ -d "/usr/local/android-sdk" ]; then
            ANDROID_HOME="/usr/local/android-sdk"
        fi
    fi
    if [ -z "${ANDROID_HOME:-}" ] || [ ! -d "$ANDROID_HOME" ]; then
        error "Android SDK not found. Set ANDROID_HOME. See docs/building.md."
    fi
    export ANDROID_HOME
    export ANDROID_SDK_ROOT="$ANDROID_HOME"
    [ -d "$ANDROID_HOME/platforms/android-36" ] ||
        warning "Platform 36 not found. Install it: sdkmanager --install 'platforms;android-36'"

    [ -f gradle/wrapper/gradle-wrapper.jar ] || error "gradle-wrapper.jar is missing, the checkout is damaged."

    if [ ! -f local.properties ]; then
        echo "sdk.dir=$ANDROID_HOME" > local.properties
        success "Created local.properties"
    elif ! grep -q '^sdk\.dir=' local.properties; then
        echo "sdk.dir=$ANDROID_HOME" >> local.properties
    fi
    success "JDK $java_version, Android SDK: $ANDROID_HOME"
}

# No picture, page or font may get into an APK, see docs/pictures.md. A few tiny images of AndroidX are the only ones.
check_no_pictures() {
    local entries found
    entries="$("$JAVA_HOME/bin/jar" tvf "$1")" || error "Cannot read the APK: $1"
    found="$(awk '$1 > 2048' <<<"$entries" | grep -iE '\.(png|jpe?g|webp|gif|bmp|avif|heic|pdf|svg|ttf|otf|zip)$' || true)"
    [ -z "$found" ] || error "The APK holds pictures or documents that must not be in it:
$found"
    success "No pictures of the game in the APK"
}

read_version_name() {
    grep -E 'versionName\s*=' app/build.gradle.kts | head -n 1 | sed -E 's/.*"([^"]+)".*/\1/'
}
