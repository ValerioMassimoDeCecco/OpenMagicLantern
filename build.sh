#!/usr/bin/env bash
# build.sh - Compila l'APK debug di OpenMagicLantern
# Eseguire dalla radice del progetto con: ./build.sh
#
# Lo script scarica automaticamente cio' che manca, senza che serva
# impostare a mano JAVA_HOME / ANDROID_HOME:
#   - JDK compatibile con Gradle 8.11.1 (Java 17-23; consigliata JDK 21):
#     se JAVA_HOME, PATH o le installazioni comuni non ne hanno una
#     valida, scarica Eclipse Temurin 21 in .tools/jdk-21.
#     NOTA: una JDK troppo nuova (es. Java 25) viene ignorata per
#     questa build, perche' Gradle 8.11.1 la rifiuta.
#   - Android SDK: usa ANDROID_HOME / ANDROID_SDK_ROOT / sdk.dir in
#     local.properties / la posizione di default del sistema; se
#     mancano platforms;android-36 o build-tools;36.0.0 li installa
#     con sdkmanager (scaricando i command-line tools da Google, e
#     accettando le licenze). Se non esiste nessuno SDK, ne crea
#     uno in .tools/android-sdk.
#   - Gradle 8.11.1 e le dipendenze Maven: gia' scaricati dal wrapper.
#
# Variabili utili per forzare percorsi esistenti:
#   JAVA_HOME, ANDROID_HOME

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Dimensioni supportate / versioni richieste (da app/build.gradle.kts)
JAVA_MIN=17
JAVA_MAX=23
JDK_DOWNLOAD=21
SDK_PLATFORM=36
BUILD_TOOLS_VERSION=36.0.0

TOOLS_DIR="$SCRIPT_DIR/.tools"
JDK21_DIR="$TOOLS_DIR/jdk-21"
DOWNLOADS_DIR="$TOOLS_DIR/downloads"

mkdir -p "$DOWNLOADS_DIR"

echo "================================================"
echo "  OpenMagicLantern - Build APK Debug"
echo "================================================"
echo ""

# ------------------------------------------------------------------
# Utility
# ------------------------------------------------------------------

# Stampa la major version di un eseguibile java (es. 21), o fallisce.
java_major_of() {
    local java_bin="$1" version major
    version="$("$java_bin" -version 2>&1 | sed -n 's/.*"\([0-9][0-9.]*\)".*/\1/p' | head -n 1)" || true
    [ -n "${version:-}" ] || return 1
    if [ "${version#1.}" != "$version" ]; then
        major="$(printf '%s' "$version" | cut -d. -f2)"
    else
        major="$(printf '%s' "$version" | cut -d. -f1)"
    fi
    case "$major" in
        ''|*[!0-9]*) return 1 ;;
    esac
    printf '%s\n' "$major"
}

is_compatible_major() {
    [ -n "${1:-}" ] && [ "$1" -ge "$JAVA_MIN" ] && [ "$1" -le "$JAVA_MAX" ]
}

# Vero se "$1" e' una home JDK con Java compatibile con Gradle 8.11.1.
is_compatible_jdk() {
    local home="${1:-}" major
    [ -n "$home" ] && [ -x "$home/bin/java" ] || return 1
    major="$(java_major_of "$home/bin/java")" || return 1
    is_compatible_major "$major"
}

resolve_path() {
    if command -v python3 >/dev/null 2>&1; then
        python3 -c 'import os,sys; print(os.path.realpath(sys.argv[1]))' "$1" 2>/dev/null && return 0
    fi
    readlink -f "$1" 2>/dev/null || printf '%s\n' "$1"
}

# download_file URL DEST
download_file() {
    local url="$1" dest="$2"
    mkdir -p "$(dirname "$dest")"
    if command -v curl >/dev/null 2>&1; then
        curl -fL --progress-bar -o "$dest" "$url"
    elif command -v wget >/dev/null 2>&1; then
        wget -O "$dest" "$url"
    else
        echo "ERRORE: servono curl o wget per scaricare le dipendenze." >&2
        return 1
    fi
}

# extract_archive ARCHIVIO DESTDIR
extract_archive() {
    local archive="$1" dest="$2"
    mkdir -p "$dest"
    case "$archive" in
        *.tar.gz|*.tgz)
            tar -xzf "$archive" -C "$dest"
            ;;
        *.zip)
            if command -v unzip >/dev/null 2>&1; then
                unzip -q -o "$archive" -d "$dest"
            elif command -v python3 >/dev/null 2>&1; then
                python3 -m zipfile -e "$archive" "$dest"
            else
                echo "ERRORE: per estrarre gli zip servono unzip o python3." >&2
                return 1
            fi
            ;;
        *)
            echo "ERRORE: formato archivio non supportato: $archive" >&2
            return 1
            ;;
    esac
}

# Cerca in un albero estratto il file */MARKER e stampa la home
# (la cartella due livelli sopra, es. .../bin/java -> la JDK home).
find_home_in_tree() {
    local root="$1" marker="$2" found
    found="$(find "$root" -type f -path "*/$marker" 2>/dev/null | head -n 1)"
    [ -n "$found" ] || return 1
    dirname "$(dirname "$found")"
}

# ------------------------------------------------------------------
# JDK
# ------------------------------------------------------------------
ensure_jdk() {
    echo "--- Verifica JDK (Java $JAVA_MIN-$JAVA_MAX per Gradle 8.11.1; consigliata JDK $JDK_DOWNLOAD) ---"

    # a) JDK 21 scaricata in un run precedente.
    if is_compatible_jdk "$JDK21_DIR"; then
        JAVA_HOME="$JDK21_DIR"
        echo "JDK locale gia' presente: $JAVA_HOME (Java $(java_major_of "$JAVA_HOME/bin/java"))"
        return 0
    fi

    # b) JAVA_HOME esistente, se compatibile.
    if [ -n "${JAVA_HOME:-}" ]; then
        if is_compatible_jdk "$JAVA_HOME"; then
            echo "Uso JAVA_HOME esistente: $JAVA_HOME (Java $(java_major_of "$JAVA_HOME/bin/java"))"
            return 0
        fi
        echo "ATTENZIONE: JAVA_HOME=${JAVA_HOME} non e' compatibile con Gradle 8.11.1"
        echo "(serve Java $JAVA_MIN-$JAVA_MAX; una JDK piu' nuova, es. Java 25, fa fallire la build)."
        echo "Lo ignoro per questa build."
    fi

    # c) Installazioni comuni (Android Studio/JBR, distro, SDKMAN, ...)
    local d
    for d in \
        "$HOME/.local/opt/jdk-21" \
        "$HOME/.local/opt/"jdk-21* \
        "$HOME/.sdkman/candidates/java/21"* \
        "$HOME/.sdkman/candidates/java/17"* \
        /usr/lib/jvm/*21* \
        /usr/lib/jvm/*17* \
        /usr/lib/jvm/*23* \
        /opt/jdk-21* \
        /opt/java/*21* \
        "$HOME/Library/Java/JavaVirtualMachines/"*"/Contents/Home" \
        /Library/Java/JavaVirtualMachines/*"/Contents/Home" \
        /opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home \
        /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
        "/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
        "$HOME/.local/opt/"jdk-17* \
        ; do
        if is_compatible_jdk "$d"; then
            JAVA_HOME="$d"
            echo "Trovata JDK installata: $JAVA_HOME (Java $(java_major_of "$JAVA_HOME/bin/java"))"
            return 0
        fi
    done

    # d) java sulla PATH, se compatibile.
    if command -v java >/dev/null 2>&1; then
        local major bin resolved derived
        major="$(java_major_of "$(command -v java)")" || major=""
        if is_compatible_major "$major"; then
            bin="$(command -v java)"
            resolved="$(resolve_path "$bin")"
            derived="$(dirname "$(dirname "$resolved")")"
            if [ -x "$derived/bin/java" ]; then
                JAVA_HOME="$derived"
            else
                JAVA_HOME=""
            fi
            echo "Uso il java sulla PATH (Java $major)."
            return 0
        fi
        echo "ATTENZIONE: il java sulla PATH e' Java ${major:-?}, incompatibile con Gradle 8.11.1: lo ignoro."
    fi

    # e) Download di Eclipse Temurin 21 nella cartella di progetto.
    local raw_os raw_arch api_os api_arch url archive extract_tmp jdk_home
    raw_os="$(uname -s)"
    raw_arch="$(uname -m)"
    case "$raw_os" in
        Linux)  api_os="linux" ;;
        Darwin) api_os="mac" ;;
        *) echo "ERRORE: sistema operativo non supportato: $raw_os" >&2; return 1 ;;
    esac
    case "$raw_arch" in
        x86_64|amd64)   api_arch="x64" ;;
        arm64|aarch64)  api_arch="aarch64" ;;
        *) echo "ERRORE: architettura non supportata: $raw_arch" >&2; return 1 ;;
    esac
    url="https://api.adoptium.net/v3/binary/latest/${JDK_DOWNLOAD}/ga/${api_os}/${api_arch}/jdk/hotspot/normal/eclipse"
    archive="${DOWNLOADS_DIR}/jdk${JDK_DOWNLOAD}-${api_os}-${api_arch}.tar.gz"

    echo "Nessuna JDK compatibile trovata: scarico Eclipse Temurin ${JDK_DOWNLOAD}..."
    echo "  URL: $url"
    if ! download_file "$url" "$archive"; then
        echo "ERRORE: download della JDK fallito." >&2
        return 1
    fi

    extract_tmp="$TOOLS_DIR/.jdk-extract"
    rm -rf "$extract_tmp"
    mkdir -p "$extract_tmp"
    extract_archive "$archive" "$extract_tmp"
    if ! jdk_home="$(find_home_in_tree "$extract_tmp" "bin/java")"; then
        echo "ERRORE: bin/java non trovato nell'archivio scaricato." >&2
        return 1
    fi
    rm -rf "$JDK21_DIR"
    mv "$jdk_home" "$JDK21_DIR"
    rm -rf "$extract_tmp"
    chmod +x "$JDK21_DIR/bin/"* 2>/dev/null || true

    if ! is_compatible_jdk "$JDK21_DIR"; then
        echo "ERRORE: la JDK scaricata in $JDK21_DIR non risulta valida/compatibile." >&2
        return 1
    fi
    JAVA_HOME="$JDK21_DIR"
    echo "JDK ${JDK_DOWNLOAD} scaricata: $JAVA_HOME (Java $(java_major_of "$JAVA_HOME/bin/java"))"
}

# ------------------------------------------------------------------
# Android SDK
# ------------------------------------------------------------------

# sdk.dir da local.properties (con gli escape delle Java properties rimossi).
sdk_dir_from_local_properties() {
    [ -f "local.properties" ] || return 0
    local line value
    line="$(grep -E '^sdk\.dir=' local.properties 2>/dev/null | head -n 1)" || true
    [ -n "$line" ] || return 0
    value="${line#sdk.dir=}"
    value="${value%$'\r'}"
    value="${value//\\:/:}"
    value="${value//\\\\/\\}"
    printf '%s\n' "$value"
}

default_sdk_dir() {
    case "$(uname -s)" in
        Darwin) printf '%s\n' "$HOME/Library/Android/sdk" ;;
        *)      printf '%s\n' "$HOME/Android/Sdk" ;;
    esac
}

# Allinea sdk.dir in local.properties (ha precedenza su ANDROID_HOME per AGP).
update_local_properties() {
    local sdk_root="$1" tmp
    tmp="$(mktemp)"
    if [ -f "local.properties" ]; then
        grep -v '^sdk\.dir=' local.properties > "$tmp" || true
    fi
    printf 'sdk.dir=%s\n' "$sdk_root" >> "$tmp"
    mv "$tmp" local.properties
}

ensure_android_sdk() {
    echo "--- Verifica Android SDK (platforms;android-$SDK_PLATFORM, build-tools;$BUILD_TOOLS_VERSION) ---"

    local sdk_root=""
    if [ -n "${ANDROID_HOME:-}" ]; then
        sdk_root="$ANDROID_HOME"
    elif [ -n "${ANDROID_SDK_ROOT:-}" ]; then
        sdk_root="$ANDROID_SDK_ROOT"
    else
        sdk_root="$(sdk_dir_from_local_properties)"
        if [ -z "$sdk_root" ] && [ -d "$HOME/.local/opt/android-sdk" ]; then
            sdk_root="$HOME/.local/opt/android-sdk"
        fi
        if [ -z "$sdk_root" ] && [ -d "$(default_sdk_dir)" ]; then
            sdk_root="$(default_sdk_dir)"
        fi
        if [ -z "$sdk_root" ]; then
            sdk_root="$TOOLS_DIR/android-sdk"
            echo "Nessuno SDK trovato: verra' creato in $sdk_root"
        fi
    fi
    # niente barra finale
    while [ "${#sdk_root}" -gt 1 ] && [ "${sdk_root%/}" != "$sdk_root" ]; do
        sdk_root="${sdk_root%/}"
    done

    if ! mkdir -p "$sdk_root" 2>/dev/null || [ ! -w "$sdk_root" ]; then
        if [ "$sdk_root" != "$TOOLS_DIR/android-sdk" ]; then
            echo "ATTENZIONE: $sdk_root non e' creabile/scrivibile: uso un SDK locale in $TOOLS_DIR/android-sdk"
            sdk_root="$TOOLS_DIR/android-sdk"
            mkdir -p "$sdk_root"
        fi
    fi

    ANDROID_HOME="$sdk_root"
    ANDROID_SDK_ROOT="$sdk_root"
    export ANDROID_HOME ANDROID_SDK_ROOT
    echo "ANDROID_HOME = $ANDROID_HOME"

    local platform_jar="$sdk_root/platforms/android-$SDK_PLATFORM/android.jar"
    local build_tools_bin="$sdk_root/build-tools/$BUILD_TOOLS_VERSION/aapt2"
    local need_platform=0 need_build_tools=0
    [ -f "$platform_jar" ] || need_platform=1
    [ -f "$build_tools_bin" ] || need_build_tools=1

    if [ "$need_platform" -eq 0 ] && [ "$need_build_tools" -eq 0 ]; then
        echo "Android SDK gia' completo (platforms;android-$SDK_PLATFORM e build-tools;$BUILD_TOOLS_VERSION presenti)."
        update_local_properties "$sdk_root"
        return 0
    fi

    # Serve sdkmanager: se manca, scarica gli Android command-line tools.
    local sdkmanager="$sdk_root/cmdline-tools/latest/bin/sdkmanager"
    if [ ! -x "$sdkmanager" ]; then
        local raw_os raw_arch ct_suffix v url archive extract_tmp ct_home downloaded=0
        raw_os="$(uname -s)"
        raw_arch="$(uname -m)"
        case "$raw_os-$raw_arch" in
            Linux-*)            ct_suffix="linux" ;;
            Darwin-arm64)       ct_suffix="mac_arm64" ;;
            Darwin-x86_64)      ct_suffix="mac_x86_64" ;;
            *) echo "ERRORE: sistema non supportato per i command-line tools: $raw_os-$raw_arch" >&2; return 1 ;;
        esac

        echo "sdkmanager non trovato in $sdk_root: scarico gli Android command-line tools..."
        for v in 15859902 11076708; do
            url="https://dl.google.com/android/repository/commandlinetools-${ct_suffix}-${v}_latest.zip"
            archive="${DOWNLOADS_DIR}/commandlinetools-${ct_suffix}-${v}.zip"
            echo "  URL: $url"
            if download_file "$url" "$archive"; then
                downloaded=1
                break
            fi
        done
        if [ "$downloaded" -eq 0 ] && [ "${ct_suffix#mac}" != "$ct_suffix" ]; then
            # Vecchi pacchetti macOS: un unico zip 'mac' invece di mac_arm64/mac_x86_64.
            for v in 15859902 11076708; do
                url="https://dl.google.com/android/repository/commandlinetools-mac-${v}_latest.zip"
                archive="${DOWNLOADS_DIR}/commandlinetools-mac-${v}.zip"
                echo "  URL: $url"
                if download_file "$url" "$archive"; then
                    downloaded=1
                    break
                fi
            done
        fi
        if [ "$downloaded" -eq 0 ]; then
            echo "ERRORE: download dei command-line tools fallito (controlla la connessione)." >&2
            return 1
        fi

        extract_tmp="$TOOLS_DIR/.cmdtools-extract"
        rm -rf "$extract_tmp"
        mkdir -p "$extract_tmp"
        extract_archive "$archive" "$extract_tmp"
        if ! ct_home="$(find_home_in_tree "$extract_tmp" "bin/sdkmanager")"; then
            echo "ERRORE: sdkmanager non trovato nell'archivio scaricato." >&2
            return 1
        fi
        mkdir -p "$sdk_root/cmdline-tools"
        rm -rf "$sdk_root/cmdline-tools/latest"
        mv "$ct_home" "$sdk_root/cmdline-tools/latest"
        rm -rf "$extract_tmp"
        chmod +x "$sdk_root/cmdline-tools/latest/bin/"* 2>/dev/null || true
        sdkmanager="$sdk_root/cmdline-tools/latest/bin/sdkmanager"
    fi

    local pkgs="" pkg_count=0
    if [ "$need_platform" -eq 1 ]; then
        pkgs="$pkgs platforms;android-$SDK_PLATFORM"; pkg_count=$((pkg_count + 1))
    fi
    if [ "$need_build_tools" -eq 1 ]; then
        pkgs="$pkgs build-tools;$BUILD_TOOLS_VERSION"; pkg_count=$((pkg_count + 1))
    fi

    if [ "$pkg_count" -gt 0 ]; then
        echo "Installazione pacchetti SDK mancanti:${pkgs}"
        # Accetta tutte le licenze rispondendo 'y' a ogni prompt.
        yes | "$sdkmanager" --sdk_root="$sdk_root" --licenses >/dev/null 2>&1 || true
        # shellcheck disable=SC2086  # $pkgs va diviso in parole (lista pacchetti)
        yes | "$sdkmanager" --sdk_root="$sdk_root" $pkgs || true
    fi

    if [ ! -f "$platform_jar" ] || [ ! -f "$build_tools_bin" ]; then
        echo "ERRORE: installazione SDK non riuscita. File attesi ma mancanti:" >&2
        [ -f "$platform_jar" ] || echo "  $platform_jar" >&2
        [ -f "$build_tools_bin" ] || echo "  $build_tools_bin" >&2
        return 1
    fi

    echo "Android SDK pronto: $sdk_root"
    update_local_properties "$sdk_root"
}

# ------------------------------------------------------------------
# Main
# ------------------------------------------------------------------
ensure_jdk
# Esporta subito: sdkmanager (chiamato da ensure_android_sdk) usa JAVA_HOME.
export JAVA_HOME
ensure_android_sdk

echo ""
echo "JAVA_HOME = ${JAVA_HOME:-<java sulla PATH>}"
if [ -n "${JAVA_HOME:-}" ]; then
    "$JAVA_HOME/bin/java" -version 2>&1 | head -n 1
    export JAVA_HOME
    export PATH="$JAVA_HOME/bin:$PATH"
fi
echo "ANDROID_HOME = $ANDROID_HOME"

if [ ! -x "./gradlew" ]; then
    echo "ERRORE: gradlew non trovato o non eseguibile."
    exit 1
fi
echo "Gradle wrapper trovato."

echo ""
echo "Avvio compilazione..."
echo "------------------------------------------------"

./gradlew :app:testDebugUnitTest :app:assembleDebug

echo ""
echo "------------------------------------------------"
echo "Build completata con successo!"
echo "APK: app/build/outputs/apk/debug/app-debug.apk"
echo "================================================"
