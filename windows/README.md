# Göz Egzersizi Hatırlatıcı (Windows 10 ve 11 Sürümü)

Ek program, Python veya üçüncü parti kütüphane gerektirmez. Her Windows 10 ve Windows 11 bilgisayarda yerleşik bulunan **Görev Zamanlayıcısı** ve **PowerShell Windows Forms** altyapısıyla çalışır. Molalar arasında arka planda **0 MB RAM** tüketir ve siyah konsol penceresi açıp kapatmaz.

## Kurulum ve Kullanım (WhatsApp Paylaşımına Uygun)
1. İndirilen ZIP dosyasına sağ tıklayıp **Tümünü Ayıkla** seçeneğine basın (ayıklamadan doğrudan ZIP içinden tıklanırsa kurulum aracı otomatik Türkçe uyarı verir).
2. **`Kurulum.bat`** dosyasına çift tıklayın. Mavi Windows SmartScreen uyarısı çıkarsa **Ek bilgi** ve ardından **Yine de çalıştır** seçeneğine basın. Kurulum internet güvenlik engelini (`Unblock-File`) otomatik kaldırır, hem prizde hem dizüstü bilgisayar pilinde her 20 dakikada bir çalışacak görevi kaydeder ve doğrulama için örnek sayaç penceresini açar.
3. Film izlerken duraklatmak, yeniden açmak, test etmek veya sistemden tamamen kaldırmak için **`Goz_Hatirlatici_Kontrol.bat`** dosyasına çift tıklayın.

## Özellikler
* **Klavye Odağını Çalmaz:** Yazı yazarken pencere ekranda belirse bile tuş vuruşlarınız kesilmez (`WS_EX_NOACTIVATE`).
* **Hareketsizlik Algılama:** Klavye ve fareye 5 dakikadan uzun süredir dokunulmadıysa bilgisayar başında olmadığınızı anlar ve sessizce pas geçer.
* **İki Aşamalı Akış:** Her mola istisnasız **25 saniyelik** (5 sn hazırlık + 20 sn odak) `20 20 20` sayacıyla başlar ve süre dolduğunda yeni egzersiz gelse de gelmese de sesli bildirim verir. Yaklaşık iki molada bir (%50 olasılıkla) bu 25 saniyenin hemen arkasından aynı pencere içinde 20 saniyelik rastgele bir ek egzersiz (Bilinçli Göz Kırpma, Yakın ve Uzak Odaklanma veya Dört Yönlü Göz Hareketi) gösterilir.
