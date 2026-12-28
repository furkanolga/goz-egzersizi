#!/bin/zsh
# Göz Egzersizi Hatırlatıcı - Çift Tıklanabilir Mac Kurulum Aracı

SRC_DIR="${0:A:h}"

# İndirilen diğer dosyalardaki macOS karantina etiketini temizle (Kontrol dosyası uyarı vermesin)
/usr/bin/xattr -cr "$SRC_DIR" >/dev/null 2>&1 || true

/bin/chmod +x "$SRC_DIR/kurulum.sh" "$SRC_DIR/run_reminder.sh" "$SRC_DIR/goz_kontrol.sh" "$SRC_DIR/Goz_Hatirlatici_Kontrol.command"

"$SRC_DIR/kurulum.sh"

# Canlı örnek sayacı başlat ve onay kutusu göster
"$HOME/Library/Application Support/GozEgzersizi/run_reminder.sh" --force 25 always >/dev/null 2>&1 &

/usr/bin/osascript -e 'display dialog "Kurulum başarıyla tamamlandı! Bundan sonra Mac açıkken her 20 dakikada bir 25 saniyelik göz egzersizi sayacı otomatik açılacak.\n\nFilm izlerken duraklatmak isterseniz klasördeki Goz_Hatirlatici_Kontrol dosyasına çift tıklayabilirsiniz." with title "Göz Egzersizi Kuruldu" buttons {"Tamam"} default button "Tamam"' >/dev/null 2>&1 || true
