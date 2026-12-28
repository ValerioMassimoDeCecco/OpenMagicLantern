# OpenMagicLantern

Magic Lantern — ricostruzione nativa in **Jetpack Compose + Material 3** dell'app
per il controllo di strisce LED Bluetooth (originale "Magic Lantern" / ELK).

Questo repository contiene **solo il codice sorgente**. Non sono incluse APK né
release binari: l'app va compilata localmente seguendo le istruzioni sotto.

## Stack

- Linguaggio: Kotlin + Java 17
- UI: Android Jetpack Compose + Material 3 (material3 1.5.0)
- Tema: `material-color-utilities` TonalSpot, font Figtree (400/600)
- Database: SQLite `SmartLed.db` v3 (schema invariato rispetto all'originale)
- BLE: servizi `BluetoothLEService`, `PlayService`, `AudioRecorderService`,
  `RecorderService`, `YyyService` (portati dall'APK decompilato)
- Build: AGP 8.10.1, Kotlin 2.4.21, Gradle 8.11.1

## Prerequisiti

Nessuno da installare a mano — `build.sh` (Linux/macOS) e `build.bat`
(Windows) scaricano automaticamente ciò che manca:

- **JDK**: viene usata una JDK con Java 17–23 (consigliata **21**) se già
  presente (`JAVA_HOME`, `PATH`, installazioni comuni); altrimenti viene
  scaricata **Eclipse Temurin 21** in `.tools/jdk-21/`. Una JDK fuori
  range (es. Java 25, che Gradle 8.11.1 rifiuta) viene ignorata per la
  build, senza modificare le variabili di sistema.
- **Android SDK**: vengono usati `ANDROID_HOME` / `ANDROID_SDK_ROOT` /
  `sdk.dir` in `local.properties` / la posizione di default del sistema;
  se mancano `platforms/android-36` e `build-tools/36.0.0`, vengono
  installati con `sdkmanager` (che viene scaricato da Google se assente,
  con accettazione automatica delle licenze). Se non esiste nessuno SDK,
  ne viene creato uno in `.tools/android-sdk/`.
- **Gradle 8.11.1** e le dipendenze Maven: scaricati dal wrapper incluso.

I download finiscono in `.tools/` (gitignored) e vengono riusati ai run
successivi. Le variabili `JAVA_HOME`/`ANDROID_HOME` restano comunque
supportate per forzare toolchain esistenti — in tal caso impostale prima
di ogni build, es.:

```bash
export JAVA_HOME=/home/valerio/.local/opt/jdk-21
export ANDROID_HOME=/home/valerio/.local/opt/android-sdk
export PATH="$JAVA_HOME/bin:$PATH"
```

## Build e test

Dalla radice del progetto:

```bash
# Compila i test unitari e l'APK debug
./gradlew :app:testDebugUnitTest :app:assembleDebug

# Solo i test
./gradlew :app:testDebugUnitTest

# Solo l'APK
./gradlew :app:assembleDebug
```

L'APK risultante si trova in:

```
app/build/outputs/apk/debug/app-debug.apk
```

## Configurazione build (app/build.gradle.kts)

- `compileSdk = 36`, `buildToolsVersion = "36.0.0"`
- `minSdk = 32`, `targetSdk = 36`
- `versionCode = 154`, `versionName = "6.11.15"`
- `namespace = "wl.smartled.rgb"`
- `buildConfig = true`
- `testOptions.unitTests.isIncludeAndroidResources = true`

## Dipendenze principali

- `androidx.compose:compose-bom:2025.12.01`
- `androidx.activity:activity-compose:1.12.4`
- `androidx.lifecycle:lifecycle-*:2.10.0`
- `androidx.core:core-ktx:1.17.0`
- `com.materialkolor:material-color-utilities:4.1.1`
- `com.google.code.gson:gson:2.13.1`
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2`
- `androidx.compose.material:material-icons-extended`
- JUnit 4.13.2 + `kotlinx-coroutines-test:1.10.2` per i test

## Cosa NON è in questo repository

- **Nessuna APK**: l'apk non viene commitata né pubblicata nelle release.
- **Nessuna telemetry**: gli endpoint `lotus.elkled.com:8082` (`GET_STATE`,
  `POST_CONTENT`) e le classi `ConnectDeviceUtil`/`StateInfo`/`DataDetail`
  sono stati rimossi.
- **Nessun OKHttp, XXPermissions, DialogX, Glide**: sostituiti con API
  standard Android.

## Struttura

```
app/src/main/java/com/easylink/colorful/   # logica portata dall'APK (Java)
app/src/main/java/wl/smartled/rgb/          # UI Compose (Kotlin)
app/src/main/res/                           # risorse, layout, localizzazione EN/IT
app/src/test/                               # test unitari JVM
```

## Licenza

Il codice di ricostruzione è rilasciato sotto la licenza indicata nel file
`LICENSE` (se presente). Il font Figtree è distribuito sotto SIL OFL
(`app/src/main/assets/OFL-Figtree.txt`).

## Note

- Non è disponibile hardware BLE reale in questo ambiente di build: i test
  coprono la logica pura (tema, tab, stato colore); il comportamento BLE
  hardware non è stato testato end-to-end.
- Per installare su dispositivo: `adb install -r
  app/build/outputs/apk/debug/app-debug.apk` (richiede `adb` e
  `USB debugging` attivo sul dispositivo).