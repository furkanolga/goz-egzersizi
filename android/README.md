# Göz Egzersizi Hatırlatıcı (Android Telefon ve Tablet Sürümü)

MacBook cihazınıza 15 GB boyutunda Android Studio kurmanıza gerek kalmadan GitHub sunucularında ücretsiz olarak derlenip doğrudan Android telefon ve tabletlere kurulabilen hafif (~1.5 MB) saf Kotlin uygulamasıdır.

## Telefon ve Tablette Nasıl Çalışır?
* **Yalnızca Ekran Açıkken Sayar:** Arka plan servisi (`ScreenTimerService`), cihazın ekran kilidini izler. Yalnızca ekran açık ve kullanımda olduğunda 20 dakikayı sayar. Ekranı kapattığınız anda sayacı durdurup sıfırlar ve böylece telefon cebinizdeyken veya tablet çantanızdayken pil tüketmez ve gereksiz bildirim göndermez.
* **İki Aşamalı Egzersiz Kartı:** 20 dakikalık kesintisiz ekran kullanımı dolduğunda sesli bildirim gönderir ve ekranda yüzen koyu renkli egzersiz kartını açar. İlk aşamada `20 20 20` kuralı her zaman tam **25 saniye** (5 sn hazırlık + 20 sn odak) çalışır ve süre dolduğunda yeni egzersiz gelse de gelmese de bildirim sesi çalar. Yaklaşık iki molada bir ilk 25 saniyenin hemen arkasından 20 saniyelik rastgele bir ek egzersiz (Bilinçli Göz Kırpma, Yakın ve Uzak Odaklanma veya Dört Yönlü Göz Hareketi) aynı pencerede devam eder.
* **Tablet ve Telefon Uyumlu:** Hem dikey telefon ekranlarına hem de yatay/dikey Android tablet ekranlarına otomatik uyum sağlar.

## Bilgisayarı Yormadan Ücretsiz APK Alma Adımları (GitHub Actions)
1. GitHub hesabınızda yeni bir depo (repository) açın (örneğin `goz-egzersizi`).
2. Bu klasörü (`goz_egzersizi_android`) GitHub deponuza yükleyin (`git init`, `git add .`, `git commit -m "ilk surum"`, `git push`).
   * *Not:* `.github/workflows/android-apk.yml` gizli klasörünün de yüklendiğinden emin olun (Terminal üzerinden `git add .` komutu gizli `.github` klasörünü otomatik ekler).
3. GitHub deponuzun üst menüsündeki **Actions** sekmesine tıklayın.
4. **Android APK Uretici** işleminin yaklaşık 2 dakika içinde yeşil tik ile tamamlandığını göreceksiniz.
5. Tamamlanan işleme tıklayıp sayfanın altındaki **Artifacts** bölümünden **`GozEgzersizi-Android-APK`** dosyasını indirin, içindeki `GozEgzersizi-Android.apk` dosyasını Android telefonunuza veya tabletinize gönderip dokunarak kurun.
