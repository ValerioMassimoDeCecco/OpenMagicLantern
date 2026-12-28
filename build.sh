#!/usr/bin/env bash
# build.sh - Compila l'APK debug di OpenMagicLantern
# Eseguire da la radice del progetto con: ./build.sh
#
# Prerequisiti:
#   - JDK 21 (esportato in JAVA_HOME)
#   - Android SDK 36 (esportato in ANDROID_HOME)
#   - Gradle 8.11.1 (wrapper incluso)

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

echo "================================================"
echo "  OpenMagicLantern - Build APK Debug"
echo "================================================"
echo ""

# --- Verifica JAVA_HOME ---
if [ -z "${JAVA_HOME:-}" ]; then
    echo "ERRORE: JAVA_HOME non è impostato."
    echo "Esempio: export JAVA_HOME=/usr/lib/jvm/java-21-openjdk"
    exit 1
fi
if [ ! -x "$JAVA_HOME/bin/java" ]; then
    echo "ERRORE: JAVA_HOME non punta a una JDK valida: $JAVA_HOME"
    exit 1
fi
echo "JAVA_HOME = $JAVA_HOME"
"$JAVA_HOME/bin/java" -version 2>&1 | head -1

# --- Verifica ANDROID_HOME ---
if [ -z "${ANDROID_HOME:-}" ]; then
    echo "ERRORE: ANDROID_HOME non è impostato."
    echo "Esempio: export ANDROID_HOME=/opt/android-sdk"
    exit 1
fi
if [ ! -d "$ANDROID_HOME" ]; then
    echo "ERRORE: ANDROID_HOME non esiste: $ANDROID_HOME"
    exit 1
fi
echo "ANDROID_HOME = $ANDROID_HOME"

# --- Verifica Gradle wrapper ---
if [ ! -x "./gradlew" ]; then
    echo "ERRORE: gradlew non trovato o non eseguibile."
    exit 1
fi
echo "Gradle wrapper trovato."

export PATH="$JAVA_HOME/bin:$PATH"

echo ""
echo "Avvio compilazione..."
echo "------------------------------------------------"

./gradlew :app:testDebugUnitTest :app:assembleDebug

echo ""
echo "------------------------------------------------"
echo "Build completata con successo!"
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
echo "================================================"
