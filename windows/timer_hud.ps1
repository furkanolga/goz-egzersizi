param(
    [int]$BaseSeconds = 25,
    [string]$BonusMode = "random",
    [int]$BonusSeconds = 20,
    [switch]$Force
)

$ErrorActionPreference = "SilentlyContinue"

# 1. Check pause flag unless forced test
$PauseFile = Join-Path $env:USERPROFILE ".goz_egzersizi_paused"
if ((-not $Force) -and (Test-Path $PauseFile)) {
    exit 0
}

# 2. Prevent overlapping windows using a named mutex
$createdNew = $false
$mutex = New-Object System.Threading.Mutex($true, "Global\GozEgzersiziTimerHudMutex", [ref]$createdNew)
if (-not $createdNew) {
    exit 0
}

Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

# Win32 idle input detection + non-activating floating dark window
Add-Type @"
using System;
using System.Runtime.InteropServices;
using System.Windows.Forms;

public static class IdleDetector {
    [StructLayout(LayoutKind.Sequential)]
    struct LASTINPUTINFO {
        public uint cbSize;
        public uint dwTime;
    }

    [DllImport("user32.dll")]
    static extern bool GetLastInputInfo(ref LASTINPUTINFO plii);

    public static uint GetIdleSeconds() {
        LASTINPUTINFO lii = new LASTINPUTINFO();
        lii.cbSize = (uint)Marshal.SizeOf(lii);
        if (!GetLastInputInfo(ref lii)) return 0;
        uint elapsedTicks = (uint)Environment.TickCount - lii.dwTime;
        return elapsedTicks / 1000;
    }
}

public class NonActivatingForm : Form {
    [DllImport("Gdi32.dll", EntryPoint = "CreateRoundRectRgn")]
    public static extern IntPtr CreateRoundRectRgn(
        int nLeftRect, int nTopRect, int nRightRect, int nBottomRect,
        int nWidthEllipse, int nHeightEllipse
    );

    [DllImport("user32.dll")]
    public static extern bool ReleaseCapture();

    [DllImport("user32.dll")]
    public static extern int SendMessage(IntPtr hWnd, int Msg, int wParam, int lParam);

    protected override bool ShowWithoutActivation {
        get { return true; }
    }

    protected override CreateParams CreateParams {
        get {
            CreateParams cp = base.CreateParams;
            // WS_EX_TOPMOST (0x00000008) | WS_EX_TOOLWINDOW (0x00000080) | WS_EX_NOACTIVATE (0x08000000)
            cp.ExStyle |= 0x08000088;
            return cp;
        }
    }
}
"@ -ReferencedAssemblies System.Windows.Forms, System.Drawing

# 3. Skip silently if user has been away from keyboard/mouse for >= 5 minutes (300s)
if (-not $Force) {
    $idleSec = [IdleDetector]::GetIdleSeconds()
    if ($idleSec -ge 300) {
        $mutex.ReleaseMutex()
        exit 0
    }
}

# Exercise texts (matching macOS version)
$BaseRule = @{
    Eyebrow = "GÖZ EGZERSİZİ ZAMANI (5 SN HAZIRLIK + 20 SN ODAK)"
    Title   = "20-20-20 Kuralı"
    Body    = "20-20-20 Kuralı: Bilgisayar veya telefon başında çalışırken 20 dakikada bir gözlerinizi ekrandan ayırıp yaklaşık 6 metre (20 feet) ilerideki bir noktaya 20 saniye odaklanın."
}

$BonusExercises = @(
    @{
        Eyebrow = "EK EGZERSİZ • GÖZ KURULUĞU ÖNLEME"
        Title   = "Bilinçli Göz Kırpma"
        Body    = "Ekran karşısında göz kırpma sayısı azalır. Gözlerinizi nazikçe tam kapatıp birkaç saniye bekleyin ve ardından açın. Yaklaşık her 10 saniyede bir kırpmaya çalışın."
    },
    @{
        Eyebrow = "EK EGZERSİZ • ODAK ESNEKLİĞİ"
        Title   = "Yakın ve Uzak Odaklanma"
        Body    = "Yakınınızdaki bir nesneye (örneğin kalem ucu veya parmağınız) birkaç saniye odaklanın. Ardından daha uzaktaki bir nesneye geçin."
    },
    @{
        Eyebrow = "EK EGZERSİZ • GÖZ KASLARI ESNETME"
        Title   = "Dört Yönlü Göz Hareketi"
        Body    = "Başınızı sabit tutarak gözlerinizi yukarı, aşağı, sağa ve sola yavaşça çevirin. Her yönde birkaç saniye durup setler arasında gözlerinizi kapatın."
    }
)

function Play-GentleSound([string]$Kind) {
    try {
        $mediaDir = Join-Path $env:WINDIR "Media"
        $wavFile = switch ($Kind) {
            "start"      { Join-Path $mediaDir "Windows Notify System Generic.wav" }
            "transition" { Join-Path $mediaDir "Windows Notify System Generic.wav" }
            "finish"     { Join-Path $mediaDir "Windows Proximity Notification.wav" }
            default      { Join-Path $mediaDir "notify.wav" }
        }
        if (Test-Path $wavFile) {
            $player = New-Object System.Media.SoundPlayer($wavFile)
            $player.Play()
        } else {
            [System.Media.SystemSounds]::Asterisk.Play()
        }
    } catch {}
}

function Pick-BonusExercise {
    $stateFile = Join-Path $env:TEMP "goz_egzersizi_last_bonus.txt"
    $lastIdx = -1
    if (Test-Path $stateFile) {
        [int]::TryParse((Get-Content $stateFile -Raw).Trim(), [ref]$lastIdx) | Out-Null
    }
    $candidates = @()
    for ($i = 0; $i -lt $BonusExercises.Count; $i++) {
        if ($i -ne $lastIdx) { $candidates += $i }
    }
    $chosen = $candidates[(Get-Random -Minimum 0 -Maximum $candidates.Count)]
    Set-Content -Path $stateFile -Value "$chosen" -NoNewline
    return $BonusExercises[$chosen]
}

$hasBonus = $false
if ($BonusMode -eq "always") {
    $hasBonus = $true
} elseif ($BonusMode -eq "never") {
    $hasBonus = $false
} else {
    $hasBonus = ((Get-Random -Minimum 0 -Maximum 100) -lt 50)
}

# 1. Asama HER ZAMAN tam 25 saniye (5 sn hazirlik + 20 sn odak), kesinti yapilmaz
$stage1Seconds = $BaseSeconds
$stage2Seconds = if ($hasBonus) { $BonusSeconds } else { 0 }
$bonusItem = if ($hasBonus) { Pick-BonusExercise } else { $null }

$script:currentStage = 1
$script:stageTotal = $stage1Seconds
$script:remaining = $stage1Seconds
$script:exitCode = 0

# Build dark rounded floating HUD Form
[System.Windows.Forms.Application]::EnableVisualStyles()
$form = New-Object NonActivatingForm
$form.FormBorderStyle = [System.Windows.Forms.FormBorderStyle]::None
$form.ShowInTaskbar = $false
$form.TopMost = $true
$form.Width = 470
$form.Height = 310
$form.BackColor = [System.Drawing.Color]::FromArgb(23, 28, 36)
$form.Opacity = 0.96

$screen = [System.Windows.Forms.Screen]::PrimaryScreen.WorkingArea
$form.StartPosition = [System.Windows.Forms.FormStartPosition]::Manual
$form.Location = New-Object System.Drawing.Point(
    [int]($screen.Left + ($screen.Width - $form.Width) / 2),
    [int]($screen.Top + ($screen.Height - $form.Height) * 0.28)
)
$form.Region = [System.Drawing.Region]::FromHrgn(
    [NonActivatingForm]::CreateRoundRectRgn(0, 0, $form.Width, $form.Height, 26, 26)
)

$dragHandler = {
    if ($_.Button -eq [System.Windows.Forms.MouseButtons]::Left) {
        [NonActivatingForm]::ReleaseCapture() | Out-Null
        [NonActivatingForm]::SendMessage($form.Handle, 0xA1, 0x2, 0) | Out-Null
    }
}
$form.Add_MouseDown($dragHandler)

# Subtle border painting
$form.Add_Paint({
    $pen = New-Object System.Drawing.Pen([System.Drawing.Color]::FromArgb(48, 255, 255, 255), 1.5)
    $_.Graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $_.Graphics.DrawRectangle($pen, 1, 1, $form.Width - 3, $form.Height - 3)
    $pen.Dispose()
})

$lblEyebrow = New-Object System.Windows.Forms.Label
$lblEyebrow.Text = $BaseRule.Eyebrow
$lblEyebrow.Font = New-Object System.Drawing.Font("Segoe UI", 8.5, [System.Drawing.FontStyle]::Bold)
$lblEyebrow.ForeColor = [System.Drawing.Color]::FromArgb(245, 199, 107)
$lblEyebrow.TextAlign = [System.Drawing.ContentAlignment]::MiddleCenter
$lblEyebrow.SetBounds(20, 16, 430, 20)
$lblEyebrow.Add_MouseDown($dragHandler)
$form.Controls.Add($lblEyebrow)

$lblTitle = New-Object System.Windows.Forms.Label
$lblTitle.Text = $BaseRule.Title
$lblTitle.Font = New-Object System.Drawing.Font("Segoe UI", 14.5, [System.Drawing.FontStyle]::Bold)
$lblTitle.ForeColor = [System.Drawing.Color]::White
$lblTitle.TextAlign = [System.Drawing.ContentAlignment]::MiddleCenter
$lblTitle.SetBounds(20, 36, 430, 30)
$lblTitle.Add_MouseDown($dragHandler)
$form.Controls.Add($lblTitle)

$lblCountdown = New-Object System.Windows.Forms.Label
$lblCountdown.Text = "$($script:remaining)"
$lblCountdown.Font = New-Object System.Drawing.Font("Segoe UI", 38, [System.Drawing.FontStyle]::Bold)
$lblCountdown.ForeColor = [System.Drawing.Color]::FromArgb(115, 224, 173)
$lblCountdown.TextAlign = [System.Drawing.ContentAlignment]::MiddleCenter
$lblCountdown.SetBounds(20, 66, 430, 72)
$lblCountdown.Add_MouseDown($dragHandler)
$form.Controls.Add($lblCountdown)

$lblBody = New-Object System.Windows.Forms.Label
$lblBody.Text = $BaseRule.Body
$lblBody.Font = New-Object System.Drawing.Font("Segoe UI", 9.75, [System.Drawing.FontStyle]::Regular)
$lblBody.ForeColor = [System.Drawing.Color]::FromArgb(235, 238, 242)
$lblBody.TextAlign = [System.Drawing.ContentAlignment]::MiddleCenter
$lblBody.SetBounds(26, 140, 418, 66)
$lblBody.Add_MouseDown($dragHandler)
$form.Controls.Add($lblBody)

$lblHint = New-Object System.Windows.Forms.Label
$lblHint.Text = if ($hasBonus) {
    "25 sn sonunda bildirim çalacak ve kısa ek egzersize geçilecek."
} else {
    "25 sn sonunda bitiş bildirimi ve sesi çalacak."
}
$lblHint.Font = New-Object System.Drawing.Font("Segoe UI", 8.75, [System.Drawing.FontStyle]::Regular)
$lblHint.ForeColor = [System.Drawing.Color]::FromArgb(158, 199, 242)
$lblHint.TextAlign = [System.Drawing.ContentAlignment]::MiddleCenter
$lblHint.SetBounds(26, 210, 418, 22)
$lblHint.Add_MouseDown($dragHandler)
$form.Controls.Add($lblHint)

# Custom slim progress track & bar
$trackPanel = New-Object System.Windows.Forms.Panel
$trackPanel.BackColor = [System.Drawing.Color]::FromArgb(45, 53, 66)
$trackPanel.SetBounds(38, 238, 394, 6)
$form.Controls.Add($trackPanel)

$fillPanel = New-Object System.Windows.Forms.Panel
$fillPanel.BackColor = [System.Drawing.Color]::FromArgb(115, 224, 173)
$fillPanel.SetBounds(0, 0, 0, 6)
$trackPanel.Controls.Add($fillPanel)

function New-DarkButton([string]$Text, [int]$X) {
    $btn = New-Object System.Windows.Forms.Button
    $btn.Text = $Text
    $btn.Font = New-Object System.Drawing.Font("Segoe UI", 9.5, [System.Drawing.FontStyle]::Regular)
    $btn.ForeColor = [System.Drawing.Color]::White
    $btn.BackColor = [System.Drawing.Color]::FromArgb(42, 49, 62)
    $btn.FlatStyle = [System.Windows.Forms.FlatStyle]::Flat
    $btn.FlatAppearance.BorderColor = [System.Drawing.Color]::FromArgb(75, 86, 105)
    $btn.FlatAppearance.BorderSize = 1
    $btn.SetBounds($X, 258, 122, 34)
    return $btn
}

$btnSnooze = New-DarkButton "5 dk Ertele" 105
$btnSnooze.Add_Click({
    $script:exitCode = 42
    $form.Close()
})
$form.Controls.Add($btnSnooze)

$btnSkip = New-DarkButton "Atla" 243
$btnSkip.Add_Click({
    $script:exitCode = 0
    $form.Close()
})
$form.Controls.Add($btnSkip)

# Optional system tray balloon notification
$notify = New-Object System.Windows.Forms.NotifyIcon
$notify.Icon = [System.Drawing.SystemIcons]::Information
$notify.Visible = $true
$notify.BalloonTipTitle = "Göz Egzersizi Zamanı (20-20-20)"
$notify.BalloonTipText = "Yaklaşık 6 metre ilerideki bir noktaya odaklanın. Sayaç başladı."
$notify.ShowBalloonTip(4000)

Play-GentleSound "start"

$timer = New-Object System.Windows.Forms.Timer
$timer.Interval = 1000
$timer.Add_Tick({
    $script:remaining -= 1

    if ($script:remaining -gt 0) {
        $lblCountdown.Text = "$($script:remaining)"
        $progressRatio = ($script:stageTotal - $script:remaining) / [double]$script:stageTotal
        $fillPanel.Width = [int](394 * $progressRatio)
        return
    }

    if (($script:currentStage -eq 1) -and ($script:remaining -eq 0)) {
        Play-GentleSound "transition"

        if ($hasBonus -and ($null -ne $bonusItem)) {
            $notify.BalloonTipTitle = "20-20-20 Tamamlandı • Ek Egzersiz: $($bonusItem.Title)"
            $notify.BalloonTipText = "Şimdi $stage2Seconds saniyelik ek egzersiz başladı."
            $notify.ShowBalloonTip(4000)

            $script:currentStage = 2
            $script:stageTotal = $stage2Seconds
            $script:remaining = $stage2Seconds

            $accentBlue = [System.Drawing.Color]::FromArgb(140, 209, 250)
            $lblEyebrow.Text = $bonusItem.Eyebrow
            $lblEyebrow.ForeColor = $accentBlue
            $lblTitle.Text = $bonusItem.Title
            $lblCountdown.Text = "$($script:remaining)"
            $lblCountdown.ForeColor = $accentBlue
            $lblBody.Text = $bonusItem.Body
            $lblHint.Text = "Ek egzersiz aktif. İsterseniz Atla düğmesiyle hemen kapatabilirsiniz."
            $fillPanel.BackColor = $accentBlue
            $fillPanel.Width = 0
            return
        } else {
            $notify.BalloonTipTitle = "Göz Egzersizi Tamamlandı"
            $notify.BalloonTipText = "Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
            $notify.ShowBalloonTip(3500)

            $lblCountdown.Text = "✓"
            $lblHint.Text = "Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
            $fillPanel.Width = 394
            return
        }
    }

    if (($script:currentStage -eq 2) -and ($script:remaining -eq 0)) {
        Play-GentleSound "finish"
        $notify.BalloonTipTitle = "Ek Egzersiz Tamamlandı"
        $notify.BalloonTipText = "Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
        $notify.ShowBalloonTip(3500)

        $lblCountdown.Text = "✓"
        $lblHint.Text = "Harika! Gözleriniz dinlendi, çalışmaya dönebilirsiniz."
        $fillPanel.Width = 394
        return
    }

    $timer.Stop()
    $form.Close()
})

$form.Add_Shown({ $timer.Start() })
[void]$form.ShowDialog()

$timer.Dispose()
$notify.Visible = $false
$notify.Dispose()
$mutex.ReleaseMutex()

# Snooze 5 minutes if user clicked "5 dk Ertele"
if ($script:exitCode -eq 42) {
    $selfPath = $MyInvocation.MyCommand.Path
    $cmd = "Start-Sleep -Seconds 300; & '$selfPath' -BaseSeconds $BaseSeconds -BonusMode '$BonusMode' -Force"
    Start-Process -FilePath "powershell.exe" -ArgumentList "-NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -Command `"$cmd`"" -WindowStyle Hidden
}

exit 0
