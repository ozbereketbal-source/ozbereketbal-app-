# Öz Bereket Bal uygulaması: sürüm 1.1.0 değişiklikleri

## Uygulamada yapılanlar

1. **Yeni ikon.** Bal altını petek içinde bal damlası. Varsayılan Android robotunun yerini aldı. Bildirimlerde de "i" işareti yerine damla görünür. Play Store için 512x512 ikon: `play-store-ikon-512.png`.
2. **Doğru isim.** Telefonda, bildirimlerde ve asistanın selamında artık "Öz Bereket Bal" yazıyor.
3. **Geri tuşu.** Ballar, Fırsatlar veya Sepet'teyken geri tuşu önce Vitrin'e döner. Uygulama hemen kapanmaz.
4. **Bize Ulaşın kartı (Vitrin'in en altı).** WhatsApp hatlarına ve Instagram'a dokununca ilgili uygulama açılır. Numaralar katalogdan gelir.
5. **Duyuru bandı.** Sunucudaki `duyuru` (ör. yeni hasat) artık Vitrin'de görünüyor. Önceden gönderiliyor ama gösterilmiyordu.
6. **Laboratuvar analizleri bölümü.** Katalogdaki `analizler` listesi doluysa Vitrin'de "Rapor 1, Rapor 2…" düğmeleri çıkar. Şu an liste boş olduğu için görünmüyor.
7. **Ödeme öncesi yasal onay.** Sepette, ödemeden önce işaretlenmesi zorunlu bir onay kutusu var. Yanında sözleşme, teslimat/iade ve KVKK sayfalarına bağlantılar var. Onay, ödeme isteğinde `sozlesmeOnay: true` olarak sunucuya gider.
8. **Yönetici alanı gizlendi.** Müşteriler artık "Panel Şifresi" kutusunu görmüyor. Açmak için Sepet'te en alttaki **"Bildirim Ayarları" başlığına art arda 7 kez dokunun**. Giriş yapınca alan açık kalır. Material You ve "Arka plan kontrolü" düğmesi de bu alana taşındı.
9. **Metinler katalogdan geliyor.** Kargo vaadi (100 ₺ / 2.500 ₺) ve "Altı çeşit" yazıları artık sunucudaki değerlerden ve ürün sayısından hesaplanıyor. Sunucuda fiyatı değiştirirseniz uygulamadaki yazı da güncellenir.
10. **Türkçe büyük harf düzeltmesi.** "KRISTALLEŞME" yerine "KRİSTALLEŞME" yazıyor, ay isimleri de doğru çıkıyor.
11. **Marka renkleri sabit.** Telefon duvar kağıdı renkleri (Material You) artık varsayılan olarak kapalı. Uygulama her telefonda kendi bal renkleriyle görünür.
12. **Form kolaylığı.** Telefon alanında rakam klavyesi, e-posta alanında @ klavyesi açılır.
13. **Yayın sürümü hazır.** Küçültme (R8) açık, sürüm 1.1.0 (versionCode 2), Play Store imzası için ayar eklendi.

## Derleme

```
nix-shell
gradle :androidApp:assembleDebug        # telefonda denemek için (androidApp/build/outputs/apk/debug/)
```

### Play Store sürümü (bir kez yapılacak hazırlık)

```
nix-shell
keytool -genkeypair -v -keystore ozbereketbal-yayin.jks -keyalg RSA -keysize 2048 -validity 10000 -alias ozbereketbal
cp keystore.properties.ornek keystore.properties     # sonra içine şifreleri yazın
gradle :androidApp:bundleRelease                     # androidApp/build/outputs/bundle/release/androidApp-release.aab
```

`ozbereketbal-yayin.jks` dosyasını ve şifreleri güvenli bir yere yedekleyin. Bu anahtar kaybolursa Play Store'daki uygulamayı bir daha güncelleyemezsiniz.

Release sürümünü yüklemeden önce telefonda bir kez deneyin. Özellikle katalog, sepet ve ödeme ekranları açılıyor mu kontrol edin, çünkü küçültme açıldı.

## Sunucu tarafında yapılması gerekenler (PHP, bu zip'te yok)

- `api/mobil/katalog.php` → `magaza.ad` değerini "Özbereketbal" yerine "Öz Bereket Bal" yapın.
- `api/mobil/katalog.php` → `analizler` listesine laboratuvar raporlarının tam bağlantılarını ekleyin (ör. `https://ozbereketbal.com/gorseller/analiz-cam-2026.pdf`).
- `api/mobil/odeme.php` → gelen `sozlesmeOnay` değerini siparişle birlikte (tarih/saatle) kaydedin. Müşterinin bilgilendirildiğini ispatlamak satıcıya düşer.
- Sitede (`yasal.html`) ayrı bir **Ön Bilgilendirme Formu** bölümü yok. Ekleyince katalogda `magaza.onBilgilendirmeUrl` alanını gönderin; uygulama bağlantıyı kendiliğinden gösterir.
- Bağlantıları değiştirmek isterseniz katalogda `sozlesmeUrl`, `teslimatIadeUrl`, `kvkkUrl` alanlarını gönderebilirsiniz. Göndermezseniz `yasal.html` içindeki mevcut bölümler açılır.
