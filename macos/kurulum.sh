#!/bin/zsh
# Göz Egzersizi Hatırlatıcı - Kurulum Betiği (20 dakikada bir otomatik çalışma)

set -e

SRC_DIR="${0:A:h}"
APP_SUPPORT_DIR="$HOME/Library/Application Support/GozEgzersizi"
PLIST_DIR="$HOME/Library/LaunchAgents"
PLIST_LABEL="com.furkanolga.gozegzersizi"
PLIST_PATH="$PLIST_DIR/$PLIST_LABEL.plist"
UID_NUM=$(/usr/bin/id -u)

mkdir -p "$APP_SUPPORT_DIR"
mkdir -p "$PLIST_DIR"

cp "$SRC_DIR/timer_hud.js" "$APP_SUPPORT_DIR/timer_hud.js"
cp "$SRC_DIR/run_reminder.sh" "$APP_SUPPORT_DIR/run_reminder.sh"
chmod +x "$APP_SUPPORT_DIR/run_reminder.sh"

cat > "$PLIST_PATH" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>Label</key>
    <string>$PLIST_LABEL</string>
    <key>ProgramArguments</key>
    <array>
        <string>/bin/zsh</string>
        <string>$APP_SUPPORT_DIR/run_reminder.sh</string>
    </array>
    <key>StartInterval</key>
    <integer>1200</integer>
    <key>RunAtLoad</key>
    <false/>
    <key>ProcessType</key>
    <string>Interactive</string>
    <key>StandardOutPath</key>
    <string>/tmp/gozegzersizi.log</string>
    <key>StandardErrorPath</key>
    <string>/tmp/gozegzersizi.err</string>
</dict>
</plist>
EOF

# Eski servisi temizle ve yenisini yükle
/bin/launchctl bootout "gui/$UID_NUM/$PLIST_LABEL" >/dev/null 2>&1 || true
rm -f "$HOME/.goz_egzersizi_paused"
/bin/launchctl bootstrap "gui/$UID_NUM" "$PLIST_PATH"

echo "Kurulum tamamlandı: Göz egzersizi hatırlatıcısı her 20 dakikada bir (1200 sn) aktif."
