@echo off
REM build.bat - Compila l'APK debug di OpenMagicLantern
REM Eseguire da la radice del progetto con: build.bat
REM
REM Prerequisiti:
REM   - JDK 21 (variabile JAVA_HOME)
REM   - Android SDK 36 (variabile ANDROID_HOME)
REM   - Gradle 8.11.1 (wrapper incluso)

setlocal EnableDelayedExpansion

cd /d "%~dp0"

REM --- Rileva se lo script e' stato avviato con doppio clic (senza
REM --- una console gia' aperta). In tal caso, tieni aperta la
REM --- finestra alla fine con 'pause' per poter leggere l'output.
set "AUTO_CLOSE=0"
echo %cmdcmdline% | findstr /i /c:"%~nx0" >nul 2>&1 && set "AUTO_CLOSE=1"

echo ================================================
echo   OpenMagicLantern - Build APK Debug
echo ================================================
echo.

REM --- Verifica JAVA_HOME ---
if not defined JAVA_HOME (
    echo ERRORE: JAVA_HOME non e' impostato.
    echo Esempio: set JAVA_HOME=C:\Program Files\Java\jdk-21
    goto :err
)
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERRORE: JAVA_HOME non punta a una JDK valida: %JAVA_HOME%
    goto :err
)
echo JAVA_HOME = %JAVA_HOME%
"%JAVA_HOME%\bin\java" -version 2>&1 | findstr /i "version"

REM --- Verifica ANDROID_HOME ---
if not defined ANDROID_HOME (
    echo ERRORE: ANDROID_HOME non e' impostato.
    echo Esempio: set ANDROID_HOME=C:\Android\Sdk
    goto :err
)
if not exist "%ANDROID_HOME%" (
    echo ERRORE: ANDROID_HOME non esiste: %ANDROID_HOME%
    goto :err
)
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

if %errorlevel% neq 0 (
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
