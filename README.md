# Göz Egzersizi Hatırlatıcı (macOS, Windows, Android)

Uzun süre ekran karşısında okuma, araştırma ve yazım yaparken oluşan dijital göz yorgunluğunu azaltmak için geliştirilmiş çok hafif, reklamsız ve açık kaynaklı bir hatırlatma aracıdır. **macOS**, **Windows 10 ve 11** ve **Android telefon ile tabletlerde** aynı iki aşamalı egzersiz mantığıyla çalışır.

## Hazır İndirme Paketleri

Bilgisayarınıza veya telefonunuza herhangi bir yazılım geliştirme aracı kurmanıza gerek yoktur. Sağ taraftaki **[Releases (Sürümler)](../../releases/latest)** bölümünden cihazınıza uygun hazır paketi tek tıkla indirebilirsiniz:

* **Android Telefon ve Tablet:** `GozEgzersizi-Android.apk` (Yaklaşık 1.5 MB boyutunda saf Android uygulaması)
* **Windows 10 ve 11 PC:** `Goz_Egzersizi_Windows.zip` (Ek program gerektirmeyen yerleşik görev paketi)
* **macOS (MacBook ve iMac):** `Goz_Egzersizi_Mac.zip` (Yerleşik sistem zamanlayıcısı paketi)

---

## Egzersiz Akışı Nasıl Çalışır?

Çalışma odaklanmanızı bozmamak için ara saatlerde rastgele uyarılar çıkarmaz ve yalnızca **20 dakikada bir** devreye girer:

1. **Birinci Aşama (20 20 20 Kuralı ve 25 Saniye Sayaç):**
   Her mola istisnasız **25 saniye** (ekrandan başınızı kaldırmanız için 5 saniye hazırlık payı ve 20 saniye en az 6 metre uzağa odaklanma süresi) sayar. Süre dolduğunda ekrana bakmak zorunda kalmamanız için her koşulda sesli bildirim çalar.
2. **İkinci Aşama (Arkasından Gelen Rastgele Ek Egzersiz):**
   Uyarı körlüğünü önlemek ve göz çevresi kaslarını farklı yönlerden dinlendirmek amacıyla yaklaşık iki molada bir (%50 olasılıkla), ilk 25 saniye tamamlandığı anda **aynı pencere içinde** aşağıdaki üç ek egzersizden biri 20 saniye süreyle açılır (aynı ek egzersiz üst üste iki kez tekrar etmez):
   * **Bilinçli Göz Kırpma:** Ekran karşısında azalan göz kırpma sayısını dengelemek ve göz kuruluğunu önlemek için gözleri nazikçe tam kapatıp açma egzersizi.
   * **Yakın ve Uzak Odaklanma:** Yakındaki bir noktadan uzaktaki bir noktaya geçiş yaparak göz içi odak kaslarını esnetme egzersizi.
   * **Dört Yönlü Göz Hareketi:** Başı sabit tutarak yukarı, aşağı, sağa ve sola bakışlarla göz çevresi kaslarını esnetme egzersizi.

---

## Platformlara Göre Özellikler

| Özellik | macOS | Windows 10 ve 11 | Android Telefon ve Tablet |
| :--- | :--- | :--- | :--- |
| **Molalar Arası Bellek Tüketimi** | `0 MB` (`launchd`) | `0 MB` (Görev Zamanlayıcısı) | Ultra hafif ön plan servisi |
| **Klavye Odağını Koruma** | Yazı yazmayı bölmez | Yazı yazmayı bölmez | Yüzen şeffaf kart arayüzü |
| **Akıllı Boşta Kalma Algısı** | 5 dk dokunulmazsa çalmaz | 5 dk dokunulmazsa çalmaz | Ekran kilitliyken saymaz ve ötmez |
| **Erteleme ve Duraklatma** | 5 dk ertele ve film modu | 5 dk ertele ve film modu | 5 dk ertele ve film modu |

---

## Kurulum Rehberi

### 1. Android Telefon ve Tablet Kurulumu
1. **[Releases](../../releases/latest)** sayfasından `GozEgzersizi-Android.apk` dosyasını telefonunuza veya tabletinize indirip dokunarak kurun.
2. Uygulamayı açtığınızda bildirim iznini onaylayın. Koruma servisi otomatik olarak başlar ve **yalnızca ekran açıkken** 20 dakikayı sayar. Telefonunuzu kilitlediğiniz anda sayaç sıfırlanır ve cebinizdeyken pil tüketmez.
3. **Önemli Not:** Samsung, Xiaomi ve benzeri cihazlarda pil tasarrufu sisteminin sayacı uyutmaması için kurulumdan sonra bir kez **Uygulama Bilgileri > Pil** menüsünden **Kısıtlama Yok** seçeneğini işaretleyin.

### 2. Windows 10 ve 11 Kurulumu
1. İndirdiğiniz `Goz_Egzersizi_Windows.zip` dosyasına sağ tıklayıp **Tümünü Ayıkla** seçeneğine basın.
2. Çıkan klasördeki **`Kurulum.bat`** dosyasına çift tıklayın. İlk açılışta mavi Windows koruma ekranı çıkarsa **Ek bilgi** ve ardından **Yine de çalıştır** seçeneğine basmanız yeterlidir.
3. Film izlerken veya sunum yaparken geçici olarak duraklatmak, yeniden başlatmak ya da sistemden tamamen kaldırmak için **`Goz_Hatirlatici_Kontrol.bat`** dosyasına çift tıklayın.

### 3. macOS Kurulumu
1. İndirdiğiniz `Goz_Egzersizi_Mac.zip` dosyasına çift tıklayarak klasörü dışarı çıkarın.
2. Klasör içindeki **`Kurulum.command`** dosyasına sağ tıklayıp **Aç** seçeneğine basın. Mac güvenlik uyarısı verip açmazsa **Sistem Ayarları > Gizlilik ve Güvenlik** ekranının en altına inip **Yine de Aç** düğmesine bir kez basmanız yeterlidir.
3. Film izlerken duraklatmak, yeniden başlatmak veya test etmek için **`Goz_Hatirlatici_Kontrol.command`** dosyasına çift tıklayın.

---

## Klasör Yapısı

* `macos/` : macOS yerleşik AppKit (`osascript` JavaScript köprüsü) ve `launchd` kaynak dosyaları.
* `windows/` : Windows Görev Zamanlayıcısı ve PowerShell Windows Forms kaynak dosyaları.
* `android/` : Saf Kotlin ve sıfır dış bağımlılıkla yazılmış Android kaynak kodu.
* `.github/workflows/android-apk.yml` : İmzalı Android APK ve platform ZIP paketlerini bulutta otomatik derleyen GitHub Actions iş akışı.
