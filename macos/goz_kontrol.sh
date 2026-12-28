#!/bin/zsh
# Göz Egzersizi Hatırlatıcı - Kontrol ve Aç/Kapat Aracı

SRC_DIR="${0:A:h}"
APP_SUPPORT_DIR="$HOME/Library/Application Support/GozEgzersizi"
PAUSE_FILE="$HOME/.goz_egzersizi_paused"
PLIST_LABEL="com.furkanolga.gozegzersizi"
PLIST_PATH="$HOME/Library/LaunchAgents/$PLIST_LABEL.plist"
UID_NUM=$(/usr/bin/id -u)

RUNNER="$APP_SUPPORT_DIR/run_reminder.sh"
if [[ ! -x "$RUNNER" ]]; then
    RUNNER="$SRC_DIR/run_reminder.sh"
fi

get_status() {
    if ! /bin/launchctl print "gui/$UID_NUM/$PLIST_LABEL" >/dev/null 2>&1; then
        echo "KURULU_DEGIL"
    elif [[ -f "$PAUSE_FILE" ]]; then
        echo "DURAKLATILDI"
    else
        echo "AKTIF"
    fi
}

ACTION="${1:-menu}"

case "$ACTION" in
    test)
        # Test modunda hem 20 sn 20-20-20 hem de arkasından gelen ek egzersizi görebilmek için always kullanılır
        "$RUNNER" --force "${2:-25}" "${3:-always}" &
        echo "Test sayacı başlatıldı."
        ;;
    durdur|pause)
        touch "$PAUSE_FILE"
        echo "Göz egzersizi hatırlatıcısı duraklatıldı."
        ;;
    baslat|resume)
        rm -f "$PAUSE_FILE"
        if [[ "$(get_status)" == "KURULU_DEGIL" ]]; then
            "$SRC_DIR/kurulum.sh"
        fi
        echo "Göz egzersizi hatırlatıcısı aktif (20 dakikada bir)."
        ;;
    durum|status)
        echo "Durum: $(get_status)"
        ;;
    kaldir|uninstall)
        /bin/launchctl bootout "gui/$UID_NUM/$PLIST_LABEL" >/dev/null 2>&1 || true
        rm -f "$PLIST_PATH" "$PAUSE_FILE"
        rm -rf "$APP_SUPPORT_DIR"
        echo "Göz egzersizi hatırlatıcısı sistemden tamamen kaldırıldı."
        ;;
    menu|*)
        STATUS="$(get_status)"
        if [[ "$STATUS" == "AKTIF" ]]; then
            STATUS_TEXT="Durum: AKTİF (Her 20 dakikada bir çalışıyor)"
            TOGGLE_BTN="Duraklat"
        elif [[ "$STATUS" == "DURAKLATILDI" ]]; then
            STATUS_TEXT="Durum: DURAKLATILDI (Film ve sunum modu)"
            TOGGLE_BTN="Yeniden Başlat"
        else
            STATUS_TEXT="Durum: Henüz kurulmadı"
            TOGGLE_BTN="Kur ve Başlat"
        fi

        CHOICE=$(/usr/bin/osascript -e "button returned of (display dialog \"$STATUS_TEXT\" with title \"Göz Egzersizi Kontrol\" buttons {\"Kapat\", \"$TOGGLE_BTN\", \"Şimdi Test Et\"} default button \"Şimdi Test Et\")" 2>/dev/null || echo "Kapat")

        if [[ "$CHOICE" == "Şimdi Test Et" ]]; then
            "$RUNNER" --force 25 always >/dev/null 2>&1 &
        elif [[ "$CHOICE" == "Duraklat" ]]; then
            touch "$PAUSE_FILE"
            /usr/bin/osascript -e 'display notification "Hatırlatıcı geçici olarak duraklatıldı." with title "Göz Egzersizi"' >/dev/null 2>&1 || true
        elif [[ "$CHOICE" == "Yeniden Başlat" || "$CHOICE" == "Kur ve Başlat" ]]; then
            rm -f "$PAUSE_FILE"
            if [[ "$STATUS" == "KURULU_DEGIL" ]]; then
                "$SRC_DIR/kurulum.sh"
            fi
            /usr/bin/osascript -e 'display notification "Hatırlatıcı her 20 dakikada bir çalışacak şekilde aktif." with title "Göz Egzersizi"' >/dev/null 2>&1 || true
        fi
        ;;
esac
