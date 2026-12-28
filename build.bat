@echo off
REM build.bat - Compila l'APK debug di OpenMagicLantern
REM Eseguire dalla radice del progetto con: build.bat
REM
REM Lo script scarica automaticamente cio' che manca, senza che serva
REM impostare a mano JAVA_HOME / ANDROID_HOME:
REM   - JDK compatibile con Gradle 8.11.1 (Java 17-23; consigliata JDK 21):
REM     se JAVA_HOME/ PATH o le installazioni comuni non ne hanno una
REM     valida, scarica Eclipse Temurin 21 in .tools\jdk-21.
REM     NOTA: una JDK troppo nuova (es. Java 25, che fa fallire la build
REM     con "What went wrong: 25.x") viene ignorata per questa build.
REM   - Android SDK: usa ANDROID_HOME / ANDROID_SDK_ROOT / la posizione
REM     di default (%LOCALAPPDATA%\Android\Sdk); se mancano
REM     platforms;android-36 o build-tools;36.0.0 li installa con
REM     sdkmanager (scaricando i command-line tools da Google e
REM     accettando le licenze). Se non esiste nessuno SDK, ne crea
REM     uno in .tools\android-sdk.
REM   - Gradle 8.11.1 e le dipendenze Maven: gia' scaricati dal wrapper.
REM
REM Variabili utili per forzare percorsi esistenti: JAVA_HOME, ANDROID_HOME

setlocal EnableDelayedExpansion

cd /d "%~dp0"

REM --- Rileva se lo script e' stato avviato con doppio clic (senza
REM --- una console gia' aperta). In tal caso, tieni aperta la
REM --- finestra alla fine con 'pause' per poter leggere l'output.
set "AUTO_CLOSE=0"
echo %cmdcmdline% | findstr /i /c:"%~nx0" >nul 2>&1 && set "AUTO_CLOSE=1"

REM --- Costanti (devono corrispondere a app\build.gradle.kts) ---
set "JAVA_MIN=17"
set "JAVA_MAX=23"
set "JDK_DOWNLOAD=21"
set "SDK_PLATFORM=36"
set "BUILD_TOOLS_VERSION=36.0.0"

set "TOOLS_DIR=%~dp0.tools"
set "JDK21_DIR=%TOOLS_DIR%\jdk-21"
set "DOWNLOADS_DIR=%TOOLS_DIR%\downloads"
if not exist "%DOWNLOADS_DIR%" mkdir "%DOWNLOADS_DIR%" >nul 2>&1

echo ================================================
echo   OpenMagicLantern - Build APK Debug
echo ================================================
echo.

call :ensure_jdk
if errorlevel 1 goto :err

call :ensure_android_sdk
if errorlevel 1 goto :err

echo.
echo JAVA_HOME = %JAVA_HOME%
"%JAVA_HOME%\bin\java" -version 2>&1 | findstr /i "version"
echo ANDROID_HOME = %ANDROID_HOME%

REM --- Verifica Gradle wrapper ---
if not exist "gradlew.bat" (
    echo ERRORE: gradlew.bat non trovato.
    goto :err
)
echo Gradle wrapper trovato.

echo.
echo Avvio compilazione...
echo ------------------------------------------------

set PATH=%JAVA_HOME%\bin;%PATH%

call gradlew.bat :app:testDebugUnitTest :app:assembleDebug

if errorlevel 1 (
    echo.
    echo ERRORE: build fallito.
    goto :err
)

echo.
echo -----------------------------------------------
echo Build completata con successo!
echo APK: app\build\outputs\apk\debug\app-debug.apk
echo ================================================
goto :end

:err
echo.
echo ================================================
echo  Build fallito. Verifica i prerequisiti e riprova.
echo ================================================
if "%AUTO_CLOSE%"=="1" pause
exit /b 1

:end
if "%AUTO_CLOSE%"=="1" pause
endlocal
exit /b 0

REM ================================================================
REM  Subroutine
REM ================================================================

REM --- :get_java_major "path\java.exe"  -> imposta JAVA_MAJOR ---
:get_java_major
set "JAVA_MAJOR="
set "JAVA_VERSION_RAW="
if "%~1"=="" goto :eof
if not exist "%~1" goto :eof
for /f "usebackq tokens=1-3 delims= " %%A in (`"%~1" -version 2^>^&1`) do (
    if /i "%%B"=="version" if "!JAVA_VERSION_RAW!"=="" set "JAVA_VERSION_RAW=%%C"
)
if not defined JAVA_VERSION_RAW goto :eof
set "JAVA_VERSION_RAW=%JAVA_VERSION_RAW:"=%"
for /f "tokens=1,2 delims=." %%A in ("%JAVA_VERSION_RAW%") do (
    if "%%A"=="1" (set "JAVA_MAJOR=%%B") else (set "JAVA_MAJOR=%%A")
)
goto :eof

REM --- :is_compatible_major  -> imposta COMPATIBLE=0/1 ---
:is_compatible_major
set "COMPATIBLE=0"
if not defined JAVA_MAJOR goto :eof
if %JAVA_MAJOR% geq %JAVA_MIN% if %JAVA_MAJOR% leq %JAVA_MAX% set "COMPATIBLE=1"
goto :eof

REM --- :download URL DEST ---
:download
if exist "%~2" del /q "%~2" >nul 2>&1
where curl.exe >nul 2>&1
if errorlevel 1 goto :download_powershell
curl.exe -fL -o "%~2" "%~1"
if errorlevel 1 exit /b 1
goto :eof
:download_powershell
echo curl non trovato: uso PowerShell per scaricare %~1
powershell -NoProfile -ExecutionPolicy Bypass -Command "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; Invoke-WebRequest -Uri '%~1' -OutFile '%~2'"
if errorlevel 1 exit /b 1
goto :eof

REM --- :extract_zip ARCHIVIO DESTDIR ---
:extract_zip
if not exist "%~2" mkdir "%~2" >nul 2>&1
where tar.exe >nul 2>&1
if errorlevel 1 goto :extract_zip_powershell
tar -xf "%~1" -C "%~2"
if errorlevel 1 exit /b 1
goto :eof
:extract_zip_powershell
echo tar non trovato: uso PowerShell per estrarre %~1
powershell -NoProfile -ExecutionPolicy Bypass -Command "Expand-Archive -LiteralPath '%~1' -DestinationPath '%~2' -Force"
if errorlevel 1 exit /b 1
goto :eof

REM --- :ensure_jdk ---
:ensure_jdk
echo --- Verifica JDK ^(Java %JAVA_MIN%-%JAVA_MAX% per Gradle 8.11.1; consigliata JDK %JDK_DOWNLOAD%^) ---

REM a) JDK scaricata in un run precedente in .tools\jdk-21
call :get_java_major "%JDK21_DIR%\bin\java.exe"
call :is_compatible_major
if "%COMPATIBLE%"=="1" goto :jdk_use_local
goto :jdk_check_env

:jdk_use_local
set "JAVA_HOME=%JDK21_DIR%"
echo JDK locale gia' presente: %JAVA_HOME% ^(Java %JAVA_MAJOR%^)
exit /b 0

REM b) JAVA_HOME esistente, se compatibile
:jdk_check_env
if not defined JAVA_HOME goto :jdk_check_path
call :get_java_major "%JAVA_HOME%\bin\java.exe"
call :is_compatible_major
if "%COMPATIBLE%"=="1" goto :jdk_use_env
echo ATTENZIONE: JAVA_HOME=%JAVA_HOME% non e' compatibile con Gradle 8.11.1
echo ^(serve Java %JAVA_MIN%-%JAVA_MAX%; una JDK piu' nuova, es. Java 25, fa fallire la build^).
echo Lo ignoro per questa build ^(resta invariata fuori da questo script^).
set "JAVA_HOME="
goto :jdk_check_path

:jdk_use_env
echo Uso JAVA_HOME esistente: %JAVA_HOME% ^(Java %JAVA_MAJOR%^)
exit /b 0

REM c) java sulla PATH, se compatibile
:jdk_check_path
set "_JAVA_EXE="
for /f "usebackq delims=" %%P in (`where java.exe 2^>nul`) do if not defined _JAVA_EXE set "_JAVA_EXE=%%P"
if not defined _JAVA_EXE goto :jdk_check_common
call :get_java_major "%_JAVA_EXE%"
call :is_compatible_major
if not "%COMPATIBLE%"=="1" goto :jdk_path_incompat
for %%D in ("%_JAVA_EXE%") do set "_JAVA_BIN_DIR=%%~dpD"
set "JAVA_HOME=%_JAVA_BIN_DIR:~0,-4%"
echo Uso il java sulla PATH: %_JAVA_EXE% ^(Java %JAVA_MAJOR%^)
exit /b 0

:jdk_path_incompat
echo ATTENZIONE: il java sulla PATH ^(%_JAVA_EXE%^) e' Java %JAVA_MAJOR%, incompatibile con Gradle 8.11.1: lo ignoro.

REM d) Installazioni comuni di JDK 21/17/23 (incl. JBR di Android Studio)
:jdk_check_common
for %%D in (
    "%ProgramFiles%\Android\Android Studio\jbr"
    "%ProgramFiles%\Eclipse Adoptium\jdk-21*"
    "%ProgramFiles%\Java\jdk-21*"
    "%ProgramFiles%\Microsoft\jdk-21*"
    "%ProgramFiles%\Amazon Corretto\jdk21*"
    "%ProgramFiles%\Zulu\zulu-21*"
    "%ProgramFiles%\Eclipse Adoptium\jdk-23*"
    "%ProgramFiles%\Java\jdk-23*"
    "%ProgramFiles%\Eclipse Adoptium\jdk-17*"
    "%ProgramFiles%\Java\jdk-17*"
    "%ProgramFiles%\Microsoft\jdk-17*"
    "%ProgramFiles%\Amazon Corretto\jdk17*"
    "%USERPROFILE%\.local\opt\jdk-21"
) do (
    if exist "%%~D\bin\java.exe" (
        call :get_java_major "%%~D\bin\java.exe"
        call :is_compatible_major
        if "!COMPATIBLE!"=="1" if not defined JAVA_HOME (
            set "JAVA_HOME=%%~D"
            echo Trovata JDK installata: %%~D
        )
    )
)
if defined JAVA_HOME goto :jdk_use_found
goto :jdk_download

:jdk_use_found
call :get_java_major "%JAVA_HOME%\bin\java.exe"
echo Uso JAVA_HOME: %JAVA_HOME% ^(Java %JAVA_MAJOR%^)
exit /b 0

REM e) Download di Eclipse Temurin 21 nella cartella di progetto
:jdk_download
echo Nessuna JDK compatibile trovata: scarico Eclipse Temurin %JDK_DOWNLOAD%...
set "_JDK_ARCH=x64"
if /i "%PROCESSOR_ARCHITECTURE%"=="ARM64" set "_JDK_ARCH=aarch64"
if /i "%PROCESSOR_ARCHITECTURE%"=="x86" if /i "%PROCESSOR_ARCHITEW6432%"=="ARM64" set "_JDK_ARCH=aarch64"
set "_JDK_URL=https://api.adoptium.net/v3/binary/latest/%JDK_DOWNLOAD%/ga/windows/%_JDK_ARCH%/jdk/hotspot/normal/eclipse"
set "_JDK_ZIP=%DOWNLOADS_DIR%\jdk%JDK_DOWNLOAD%-windows-%_JDK_ARCH%.zip"
echo   URL: %_JDK_URL%
call :download "%_JDK_URL%" "%_JDK_ZIP%"
if errorlevel 1 goto :jdk_failed
call :extract_zip "%_JDK_ZIP%" "%TOOLS_DIR%\_jdk_extract"
if errorlevel 1 goto :jdk_failed
set "_FOUND_JDK_HOME="
for /r "%TOOLS_DIR%\_jdk_extract" %%F in (java.exe) do if not defined _FOUND_JDK_HOME if exist "%%F" set "_FOUND_JDK_HOME=%%~dpF"
if not defined _FOUND_JDK_HOME goto :jdk_failed
set "_FOUND_JDK_HOME=%_FOUND_JDK_HOME:~0,-4%"
if exist "%JDK21_DIR%" rmdir /s /q "%JDK21_DIR%"
move "%_FOUND_JDK_HOME%" "%JDK21_DIR%" >nul
if errorlevel 1 goto :jdk_failed
rdmdir /s /q "%TOOLS_DIR%\_jdk_extract" >nul 2>&1
call :get_java_major "%JDK21_DIR%\bin\java.exe"
call :is_compatible_major
if not "%COMPATIBLE%"=="1" goto :jdk_failed
set "JAVA_HOME=%JDK21_DIR%"
echo JDK %JDK_DOWNLOAD% scaricata: %JAVA_HOME% ^(Java %JAVA_MAJOR%^)
exit /b 0

:jdk_failed
echo ERRORE: download/installazione della JDK fallito ^(controlla la connessione^).
exit /b 1

REM --- :ensure_android_sdk ---
:ensure_android_sdk
echo.
echo --- Verifica Android SDK ^(platforms;android-%SDK_PLATFORM%, build-tools;%BUILD_TOOLS_VERSION%^) ---

if defined ANDROID_HOME if "!ANDROID_HOME:~-1!"=="\" set "ANDROID_HOME=!ANDROID_HOME:~0,-1!"
if defined ANDROID_SDK_ROOT if "!ANDROID_SDK_ROOT:~-1!"=="\" set "ANDROID_SDK_ROOT=!ANDROID_SDK_ROOT:~0,-1!"

if defined ANDROID_HOME goto :sdk_root_ready
if defined ANDROID_SDK_ROOT goto :sdk_use_root_var
if exist "%LOCALAPPDATA%\Android\Sdk" goto :sdk_use_default
if exist "%USERPROFILE%\.local\opt\android-sdk" goto :sdk_use_localopt
set "ANDROID_HOME=%TOOLS_DIR%\android-sdk"
echo Nessuno SDK trovato: verra' creato in %ANDROID_HOME%
goto :sdk_root_ready

:sdk_use_root_var
set "ANDROID_HOME=%ANDROID_SDK_ROOT%"
goto :sdk_root_ready

:sdk_use_default
set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
goto :sdk_root_ready

:sdk_use_localopt
set "ANDROID_HOME=%USERPROFILE%\.local\opt\android-sdk"
goto :sdk_root_ready

:sdk_root_ready
if not exist "%ANDROID_HOME%" mkdir "%ANDROID_HOME%" >nul 2>&1
if exist "%ANDROID_HOME%" goto :sdk_dir_ok
if /i "%ANDROID_HOME%"=="%TOOLS_DIR%\android-sdk" goto :sdk_failed
echo ATTENZIONE: %ANDROID_HOME% non e' creabile/scrivibile: uso un SDK locale in %TOOLS_DIR%\android-sdk
set "ANDROID_HOME=%TOOLS_DIR%\android-sdk"
if not exist "%ANDROID_HOME%" mkdir "%ANDROID_HOME%" >nul 2>&1
if exist "%ANDROID_HOME%" goto :sdk_dir_ok
goto :sdk_failed

:sdk_dir_ok
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
echo ANDROID_HOME = %ANDROID_HOME%

set "_NEED_PLATFORM="
set "_NEED_BUILDTOOLS="
if exist "%ANDROID_HOME%\platforms\android-%SDK_PLATFORM%\android.jar" echo platforms;android-%SDK_PLATFORM% presente.
if not exist "%ANDROID_HOME%\platforms\android-%SDK_PLATFORM%\android.jar" set "_NEED_PLATFORM=1"
if not exist "%ANDROID_HOME%\platforms\android-%SDK_PLATFORM%\android.jar" echo platforms;android-%SDK_PLATFORM% mancante: verra' installata.
if exist "%ANDROID_HOME%\build-tools\%BUILD_TOOLS_VERSION%\aapt2.exe" echo build-tools;%BUILD_TOOLS_VERSION% presente.
if not exist "%ANDROID_HOME%\build-tools\%BUILD_TOOLS_VERSION%\aapt2.exe" set "_NEED_BUILDTOOLS=1"
if not exist "%ANDROID_HOME%\build-tools\%BUILD_TOOLS_VERSION%\aapt2.exe" echo build-tools;%BUILD_TOOLS_VERSION% mancante: verra' installata.

if not defined _NEED_PLATFORM if not defined _NEED_BUILDTOOLS goto :sdk_complete

REM Serve sdkmanager: se manca, scarica gli Android command-line tools.
if exist "%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat" goto :sdk_have_manager

echo sdkmanager non trovato in %ANDROID_HOME%: scarico gli Android command-line tools...
set "_SDK_DL_OK="
for %%V in (15859902 11076708) do (
    if not defined _SDK_DL_OK (
        set "_CMD_ZIP=%DOWNLOADS_DIR%\commandlinetools-win-%%V.zip"
        echo   URL: https://dl.google.com/android/repository/commandlinetools-win-%%V_latest.zip
        call :download "https://dl.google.com/android/repository/commandlinetools-win-%%V_latest.zip" "!_CMD_ZIP!"
        if not errorlevel 1 set "_SDK_DL_OK=1"
    )
)
if not defined _SDK_DL_OK goto :sdk_failed
call :extract_zip "%_CMD_ZIP%" "%TOOLS_DIR%\_cmdtools_extract"
if errorlevel 1 goto :sdk_failed
set "_CT_HOME="
for /r "%TOOLS_DIR%\_cmdtools_extract" %%F in (sdkmanager.bat) do if not defined _CT_HOME if exist "%%F" set "_CT_HOME=%%~dpF"
if not defined _CT_HOME goto :sdk_failed
set "_CT_HOME=%_CT_HOME:~0,-4%"
if not exist "%ANDROID_HOME%\cmdline-tools" mkdir "%ANDROID_HOME%\cmdline-tools" >nul 2>&1
if exist "%ANDROID_HOME%\cmdline-tools\latest" rmdir /s /q "%ANDROID_HOME%\cmdline-tools\latest"
move "%_CT_HOME%" "%ANDROID_HOME%\cmdline-tools\latest" >nul
if errorlevel 1 goto :sdk_failed
rdmdir /s /q "%TOOLS_DIR%\_cmdtools_extract" >nul 2>&1

:sdk_have_manager
set "_PKGS="
if defined _NEED_PLATFORM set "_PKGS=%_PKGS% platforms;android-%SDK_PLATFORM%"
if defined _NEED_BUILDTOOLS set "_PKGS=%_PKGS% build-tools;%BUILD_TOOLS_VERSION%"
echo Installazione pacchetti SDK mancanti:%_PKGS%
REM Accetta tutte le licenze rispondendo 'y' a ogni prompt.
(for /l %%I in (1,1,100) do echo y) | call "%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="%ANDROID_HOME%" --licenses >nul 2>&1
(for /l %%I in (1,1,100) do echo y) | call "%ANDROID_HOME%\cmdline-tools\latest\bin\sdkmanager.bat" --sdk_root="%ANDROID_HOME%" %_PKGS%
if exist "%ANDROID_HOME%\platforms\android-%SDK_PLATFORM%\android.jar" if exist "%ANDROID_HOME%\build-tools\%BUILD_TOOLS_VERSION%\aapt2.exe" goto :sdk_complete
echo ERRORE: installazione dei pacchetti SDK non riuscita.
exit /b 1

:sdk_complete
call :write_local_properties
echo Android SDK pronto: %ANDROID_HOME% ^(platforms;android-%SDK_PLATFORM%, build-tools;%BUILD_TOOLS_VERSION%^)
exit /b 0

:sdk_failed
echo ERRORE: download/installazione dell'Android SDK fallito ^(controlla la connessione^).
exit /b 1

REM --- :write_local_properties ---
:write_local_properties
REM sdk.dir in local.properties ha precedenza su ANDROID_HOME per il
REM plugin Android: riallineo il file (gitignored) allo SDK scelto.
set "_SDK_ESCAPED=%ANDROID_HOME:\=\\%"
set "_SDK_ESCAPED=%_SDK_ESCAPED::=\:%"
>local.properties echo sdk.dir=%_SDK_ESCAPED%
goto :eof
