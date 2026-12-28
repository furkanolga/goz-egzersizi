# Göz Egzersizi Hatırlatıcı (macOS Aracı)

Çalışmanızı bölecek ara uyarılar çıkarmaz. Yalnızca **20 dakikada bir** hafif bir başlangıç sesi ve macOS bildirimiyle birlikte ekranda yüzen bir sayaç penceresi açar. Pencere klavye odağını çalmaz, tam ekran Brave sekmelerinin üzerinde bile görünür ve kapalıyken **0 MB RAM** tüketir.

## Çalışma Mantığı (İki Aşamalı Akış)
1. **Temel Mola:** Her 20 dakikada bir standart olarak **20 20 20 Kuralı** metniyle açılır (ek egzersiz olmayan molalarda 25 saniye sürer ve biter).
2. **Arkasından Gelen Rastgele Ek Egzersiz:** Yaklaşık iki molada bir (%50 olasılıkla), ilk 20 saniyelik uzak odaklanma tamamlandığında hafif bir geçiş sesi çalar ve **aynı pencere içinde** aşağıdaki üç egzersizden biri (bir öncekiyle aynı olmayacak şekilde) **15 saniyelik** kısa bir ikinci aşama olarak ekrana gelir:
   * **Bilinçli Göz Kırpma**
   * **Yakın ve Uzak Odaklanma**
   * **Dört Yönlü Göz Hareketi**

Böylece iki uzun metin asla aynı anda ekrana yığılmaz ve 20 dakikalık çalışma sürenizin ortasında ekstra bir bölünme yaşanmaz.

## Dosyalar ve Kullanım
* `Goz_Hatirlatici_Kontrol.command`: Finder üzerinden çift tıklayarak testi başlatabileceğiniz, film ya da sunum sırasında duraklatabileceğiniz veya yeniden açabileceğiniz kontrol kısayolu.
* `kurulum.sh`: macOS `launchd` servisini kurar ve her 20 dakikada bir otomatik çalışmasını sağlar.
* `goz_kontrol.sh`: Terminal üzerinden kontrol aracı (`test`, `durdur`, `baslat`, `durum`, `kaldir`).
* `timer_hud.js`: macOS yerleşik AppKit arayüzü ile geri sayım penceresi ve sesli bildirim.
* `run_reminder.sh`: Bilgisayar 5 dakikadan uzun süredir boşta değilse sayacı tetikleyen ve "5 dk Ertele" seçeneğini yöneten betik.
