# Soru Pusulası

LGS, YKS (TYT) ve KPSS genel yetenek için çevrimdışı matematik ve mantık çalışması. Her sınavda altışar soruluk 10 set bulunur. 150 metin 14 kalıbın farklı sayısal ve bağlamsal çeşitleridir. 30 ek soru ayrı yazılmıştır. Resmî sınav sorusu veya yerleştirme puanı içermez.

## Günlük hedef ve konu tekrarı

Ana sayfada her sınav için ayrı hedef belirleyebilirsin. **Hedefi değiştir** ile 6, 12, 18 veya 30 soru seç. Başlangıç hedefi 12 sorudur. Sayaç, cihazın yerel tarihine göre bugün tamamladığın denemelerdeki ve tekrar turlarındaki tüm cevapları sayar. Aynı soruyu tekrar çözmek de hedefe katkı sağlar. Yarım bırakılan turlar kaydedilmez.

**Yanlış defterim** ekranı, seçili sınavın henüz düzeltilmemiş yanlışlarını konuya göre gruplar. En çok yanlışın kalan konu ilk sıradadır. Tek konu seçebilir veya **Karma tekrar** ile konulardan sırayla birer soru alabilirsin. Her tur en fazla altı sorudur. Turun sonunda doğru çözdüğün sorular defterden çıkar. Tekrarlar ana sayfadaki 10 setlik ilerlemeyi değiştirmez.

## Çalıştırma

Android Studio'da bu klasörü açın. SDK 37, Gradle 9.6 ve Android Studio'nun JBR 25 ortamı ile hazırlanan projede Gradle eşitlemesinden sonra app ve Android 9 veya üzeri bir cihaz seçip Run düğmesine basın. Windows için alternatif derleme komutu `gradlew.bat :app:assembleDebug`. APK çıktısı `app/build/outputs/apk/debug/app-debug.apk`. Uygulama için internet, üyelik veya Python gerekmez.

## Sunumda dene

1. LGS seçip ilk denemeye gir. İlk soruda 40 doğru yanıttır. Bilerek farklı yanıt seçip çözümü göster.
2. Altı soruyu tamamla ve sonuç ekranını aç. Yalnız tamamlanan setler kaydedilir.
3. Sonuç ekranında **Yanlışlarımı çalış** düğmesine dokun. Bir konu seç veya karma tekrar başlat. Doğru yanıtlananlar tekrar tamamlandığında silinir.
4. Geçmişte set başına doğru, yanlış ve neti göster. Ortalama doğruluk, tekrarlar dahil her oturumun yüzdesinin aritmetik ortalamasıdır.
5. Tüm setlerden YKS-3 kodunu seçip QR görselini kaydet. Başka bir cihazda aynı uygulama varsa uygun QR okuyucuyla bağlantıyı aç veya YKS-3 kodunu elle gir. Uygulama içinde kamera tarayıcısı yoktur.

## Ders ile bağlantısı

| Hafta | Örnekteki konu | Projedeki karşılığı |
|---|---|---|
| 2 | Değişkenler, tür dönüşümü, biçimlendirme | Oturum.kt içindeki toIntOrNull ve ondalık net biçimi |
| 3 | Array, List, Set, Map | MainActivity.kt sınav listesi, tamamlanan setler, kayıtlı soru kimlikleri |
| 4 | Koşullar, döngüler, ortalama | Banka.kt üretim döngüleri, Kayit.kt kayıt okuma ve geçmiş ekranı |
| 5 | Parametreli fonksiyonlar ve Pair | Oturum.coz, Oturum.net ve Banka.getir |
| 6 | Hesap makinesi, findViewById, tıklama | XML kök görünümü, Button dinleyicileri ve net hesabı |
| 10 | RoomExample başlangıç ekranı | Activity, XML ve ekran kenar boşlukları. Kayıtlar Android SQLiteOpenHelper ile tutulur. Room kullanılmadı. |
| 12–13 | Fragment, Intent, QR, görsel kaydetme | Calisma Fragment, KodActivity, PNG kaydı, paylaşım ve set bağlantısı. QR görselleri geliştirme sırasında üretilir. |

Kaynaklar app/src/main/java/tr/sorupusulasi içindedir. Çözüm geçmişi ve yanlış listesi cihazda tutulur. Kaldırma veya uygulama verilerini temizleme kayıtları siler.

## Testler

Kotlin/JVM ile Banka.kt, Oturum.kt, Yorum.kt ve tests/Kontrol.kt dosyalarını birlikte derleyip tr.sorupusulasi.KontrolKt sınıfını çalıştırın. Test, kimlikleri, metin tekrarlarını, seçenek sayılarını, doğru yanıtın seçeneklerde bir kez geçtiğini, örnek netleri, kodları, konu gruplarını, karma tekrarı ve yerel gün sınırlarını denetler. Her çözümün matematiksel doğruluğunu tek başına kanıtlamaz.

tests/kodlar.py geliştirme sırasında OpenCV ile 30 sabit QR dosyası üretir ve her birinin geri okunan adresini doğrular. Sadece set kimliğini paylaşır, öğrencinin sonuçlarını taşımaz.
