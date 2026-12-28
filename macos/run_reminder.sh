#!/bin/zsh
# Göz Egzersizi Hatırlatıcı - Tetikleyici Betik (Yalnızca 20 dakikada bir çalışır)

SCRIPT_DIR="${0:A:h}"
PAUSE_FILE="$HOME/.goz_egzersizi_paused"
FORCE_MODE="${1:-}"
DURATION="${2:-25}"
BONUS_MODE="${3:-random}"

# 1. Duraklatılmışsa ve zorunlu test değilse çık
if [[ "$FORCE_MODE" != "--force" && -f "$PAUSE_FILE" ]]; then
    exit 0
fi

# 2. Halihazırda ekranda açık bir sayaç varsa üst üste açma
if /usr/bin/pgrep -f "osascript -l JavaScript .*timer_hud\.js" >/dev/null 2>&1; then
    exit 0
fi

# 3. Kullanıcı 5 dakikadan (300 sn) uzun süredir bilgisayara dokunmadıysa (zaten ekrandan uzaktaysa) çalma
if [[ "$FORCE_MODE" != "--force" ]]; then
    IDLE_SEC=$(/usr/sbin/ioreg -c IOHIDSystem 2>/dev/null | /usr/bin/awk '/HIDIdleTime/ {print int($NF/1000000000); exit}')
    if [[ -n "$IDLE_SEC" && "$IDLE_SEC" -ge 300 ]]; then
        exit 0
    fi
fi

# 4. Egzersiz sayacını başlat
/usr/bin/osascript -l JavaScript "$SCRIPT_DIR/timer_hud.js" "$DURATION" "$BONUS_MODE"
EXIT_CODE=$?

# 5. Kullanıcı "5 dk Ertele" (kod 42) seçtiyse 300 saniye sonra tekrar hatırlat
if [[ "$EXIT_CODE" -eq 42 ]]; then
    ( /bin/sleep 300 && "$SCRIPT_DIR/run_reminder.sh" --force "$DURATION" "$BONUS_MODE" ) >/dev/null 2>&1 &
fi

exit 0
