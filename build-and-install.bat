@echo off
setlocal

echo ================================================
echo   Auto Totem - build + install
echo ================================================
echo.

where java >nul 2>nul
if errorlevel 1 (
    echo [BLAD] Nie znaleziono Javy. Zainstaluj JDK 21 z:
    echo   https://adoptium.net/temurin/releases/?version=21
    echo Potem uruchom ten plik ponownie.
    pause
    exit /b 1
)

where gradle >nul 2>nul
if errorlevel 1 (
    echo [BLAD] Nie znaleziono Gradle w systemie.
    echo.
    echo To jedyna rzecz, ktora trzeba zainstalowac recznie - jeden raz,
    echo potem znika ten problem na zawsze dla kazdego innego moda tez.
    echo.
    echo 1. Wejdz na: https://gradle.org/install/
    echo 2. Pobierz "Binary-only" ZIP (najnowsza wersja)
    echo 3. Rozpakuj np. do C:\gradle
    echo 4. Dodaj C:\gradle\bin do zmiennej PATH:
    echo    - Szukaj w Windows: "Edytuj zmienne srodowiskowe"
    echo    - Zmienne systemowe - Path - Edytuj - Nowy
    echo    - Wklej: C:\gradle\bin
    echo    - OK wszedzie, zamknij to okno CALKOWICIE
    echo 5. Otworz NOWE okno (dwuklik na ten plik ponownie)
    echo.
    pause
    exit /b 1
)

echo [1/3] Buduje mod - to moze potrwac kilka minut za pierwszym razem...
echo.
call gradle build

if errorlevel 1 (
    echo.
    echo ================================================
    echo [BLAD] Build sie nie udal. Skopiuj czerwony blad
    echo powyzej i wklej go w czacie.
    echo ================================================
    pause
    exit /b 1
)

echo.
echo [2/3] Build OK. Szukam .minecraft...

set MODS_DIR=%APPDATA%\.minecraft\mods

if not exist "%MODS_DIR%" (
    echo [BLAD] Nie znalazlem folderu %MODS_DIR%
    echo Znajdz swoj folder mods recznie i skopiuj tam plik z:
    echo   build\libs\autototem-1.2.0.jar
    pause
    exit /b 1
)

echo [3/3] Kopiuje jar do %MODS_DIR%...
copy /Y "build\libs\autototem-1.2.0.jar" "%MODS_DIR%\autototem-1.2.0.jar"

if errorlevel 1 (
    echo [BLAD] Nie udalo sie skopiowac pliku. Zrob to recznie:
    echo   build\libs\autototem-1.2.0.jar  -^>  %MODS_DIR%
    pause
    exit /b 1
)

echo.
echo ================================================
echo   GOTOWE. Mod zainstalowany w:
echo   %MODS_DIR%\autototem-1.2.0.jar
echo.
echo   Pamietaj: Fabric API tez musi tam byc (osobny jar,
echo   pobierz z modrinth.com jesli jeszcze nie masz).
echo ================================================
pause
