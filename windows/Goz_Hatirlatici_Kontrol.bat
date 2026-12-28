@echo off
chcp 65001 >nul
setlocal

set "SRC_DIR=%~dp0"
set "INSTALL_DIR=%LOCALAPPDATA%\GozEgzersizi"
set "PAUSE_FILE=%USERPROFILE%\.goz_egzersizi_paused"
set "TASK_NAME=GozEgzersiziHatirlatici"

:: Kullanici ZIP dosyasini ayiklamadan tikladiysa ve henuz kurulu degilse uyar
if not exist "%SRC_DIR%timer_hud.ps1" (
    if not exist "%INSTALL_DIR%\timer_hud.ps1" (
        powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Add-Type -AssemblyName System.Windows.Forms; [System.Windows.Forms.MessageBox]::Show('Lutfen once indirilen ZIP dosyasina sag tiklayip ''Tumunu Ayikla'' (Extract All) secenegine basin, ardindan disari cikan klasordeki Kurulum.bat dosyasini calistirin.', 'Goz Egzersizi Uyarisi', 'OK', 'Warning') | Out-Null"
        exit /b 1
    )
)

:MENU
cls
echo =====================================================
echo      GOZ EGZERSIZI HATIRLATICI (WINDOWS KONTROL)
echo =====================================================
echo.

schtasks /Query /TN "%TASK_NAME%" >nul 2>&1
if %ERRORLEVEL% NEQ 0 (
    echo  Durum: HENUZ KURULMADI
) else (
    if exist "%PAUSE_FILE%" (
        echo  Durum: DURAKLATILDI ^(Film ve sunum modu^)
    ) else (
        echo  Durum: AKTIF ^(Her 20 dakikada bir calisiyor^)
    )
)

echo.
echo  [1] Kur veya Yeniden Etkinlestir ^(20 dakikada bir^)
echo  [2] Simdi Test Et ^(25 sn 20-20-20 + 20 sn Ek Egzersiz^)
echo  [3] Gecici Duraklat
echo  [4] Sistemden Tamamen Kaldir
echo  [5] Cikis
echo.
set /p CHOICE="Seciminiz (1-5): "

if "%CHOICE%"=="1" (
    call "%SRC_DIR%Kurulum.bat" --no-popup
    echo.
    echo Hatirlatici aktif edildi.
    timeout /t 2 >nul
    goto MENU
)
if "%CHOICE%"=="2" (
    if exist "%INSTALL_DIR%\timer_hud.ps1" (
        powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command "Start-Process -FilePath 'powershell.exe' -WindowStyle Hidden -ArgumentList '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File \"%INSTALL_DIR%\timer_hud.ps1\" -BaseSeconds 25 -BonusMode always -Force'"
    ) else (
        powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command "Start-Process -FilePath 'powershell.exe' -WindowStyle Hidden -ArgumentList '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File \"%SRC_DIR%timer_hud.ps1\" -BaseSeconds 25 -BonusMode always -Force'"
    )
    echo.
    echo Test penceresi acildi.
    timeout /t 2 >nul
    goto MENU
)
if "%CHOICE%"=="3" (
    type nul > "%PAUSE_FILE%"
    echo.
    echo Hatirlatici gecici olarak duraklatildi.
    timeout /t 2 >nul
    goto MENU
)
if "%CHOICE%"=="4" (
    schtasks /Delete /F /TN "%TASK_NAME%" >nul 2>&1
    if exist "%PAUSE_FILE%" del /F /Q "%PAUSE_FILE%"
    if exist "%INSTALL_DIR%" rmdir /S /Q "%INSTALL_DIR%"
    echo.
    echo Sistemden tamamen kaldirildi.
    timeout /t 2 >nul
    goto MENU
)
if "%CHOICE%"=="5" exit /b 0
goto MENU
