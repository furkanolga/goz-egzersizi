@echo off
chcp 65001 >nul
setlocal

set "SRC_DIR=%~dp0"
set "INSTALL_DIR=%LOCALAPPDATA%\GozEgzersizi"
set "TASK_NAME=GozEgzersiziHatirlatici"

:: 1. Kullanici ZIP dosyasini ayiklamadan dogrudan ZIP icinden tikladiysa uyar
if not exist "%SRC_DIR%timer_hud.ps1" (
    powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Add-Type -AssemblyName System.Windows.Forms; [System.Windows.Forms.MessageBox]::Show('Lutfen once indirilen ZIP dosyasina sag tiklayip ''Tumunu Ayikla'' (Extract All) secenegine basin, ardindan disari cikan klasordeki Kurulum.bat dosyasini calistirin.', 'Goz Egzersizi Kurulum Uyarisi', 'OK', 'Warning') | Out-Null"
    exit /b 1
)

:: 2. WhatsApp / Tarayici kaynakli internet guvenlik engelini (Zone.Identifier) kaldir
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Get-ChildItem -LiteralPath '%SRC_DIR%' -File | Unblock-File -ErrorAction SilentlyContinue"

if not exist "%INSTALL_DIR%" mkdir "%INSTALL_DIR%"
copy /Y "%SRC_DIR%timer_hud.ps1" "%INSTALL_DIR%\timer_hud.ps1" >nul
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Unblock-File -LiteralPath '%INSTALL_DIR%\timer_hud.ps1' -ErrorAction SilentlyContinue"

if exist "%USERPROFILE%\.goz_egzersizi_paused" del /F /Q "%USERPROFILE%\.goz_egzersizi_paused"

:: 3. Hem prizde hem laptop pilinde siyah konsol penceresi acmadan her 20 dakikada bir calisacak gorevi kaydet
powershell.exe -NoProfile -ExecutionPolicy Bypass -Command ^
  "$installFile = Join-Path $env:LOCALAPPDATA 'GozEgzersizi\timer_hud.ps1';" ^
  "$osBuild = [Environment]::OSVersion.Version.Build;" ^
  "if ($osBuild -ge 17763) {" ^
  "  $action = New-ScheduledTaskAction -Execute 'conhost.exe' -Argument ('--headless powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File \"' + $installFile + '\"');" ^
  "} else {" ^
  "  $action = New-ScheduledTaskAction -Execute 'powershell.exe' -Argument ('-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File \"' + $installFile + '\"');" ^
  "}" ^
  "$trigger = New-ScheduledTaskTrigger -Once -At (Get-Date).AddMinutes(20) -RepetitionInterval (New-TimeSpan -Minutes 20) -RepetitionDuration (New-TimeSpan -Days 3650);" ^
  "$settings = New-ScheduledTaskSettingsSet -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -StartWhenAvailable -MultipleInstances IgnoreNew -ExecutionTimeLimit (New-TimeSpan -Minutes 5);" ^
  "Register-ScheduledTask -TaskName '%TASK_NAME%' -Action $action -Trigger $trigger -Settings $settings -Force | Out-Null"

if %ERRORLEVEL% EQU 0 (
    echo Kurulum tamamlandi: Goz Egzersizi Hatirlaticisi her 20 dakikada bir calisacak.
) else (
    echo Yedek kurulum yontemi deneniyor...
    schtasks /Create /F /SC MINUTE /MO 20 /TN "%TASK_NAME%" /TR "powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File \"%INSTALL_DIR%\timer_hud.ps1\"" >nul
)

if "%~1"=="" (
    echo.
    echo Ornek egzersiz sayaci aciliyor...
    powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command "Start-Process -FilePath 'powershell.exe' -WindowStyle Hidden -ArgumentList '-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File \"%INSTALL_DIR%\timer_hud.ps1\" -BaseSeconds 25 -BonusMode always -Force'"
    powershell.exe -NoProfile -ExecutionPolicy Bypass -Command "Add-Type -AssemblyName System.Windows.Forms; [System.Windows.Forms.MessageBox]::Show('Kurulum basariyla tamamlandi! Bundan sonra bilgisayar acikken her 20 dakikada bir 25 saniyelik goz egzersizi sayaci otomatik acilacak. Film izlerken duraklatmak isterseniz Goz_Hatirlatici_Kontrol dosyasına cift tiklayabilirsiniz.', 'Goz Egzersizi Kuruldu', 'OK', 'Information') | Out-Null"
)
endlocal
