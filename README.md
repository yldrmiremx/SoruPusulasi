# Soru Pusulası

Soru Pusulası, LGS, YKS (TYT) ve KPSS Genel Yetenek için matematik ve mantık çalışabileceğin bir Android uygulamasıdır. Kısa denemelerle hangi konularda zorlandığını görebilir, yanlışlarını tekrar çözebilir ve takıldığın adımı Türkçe açıklaması için yerel yapay zekâ öğretmenine sorabilirsin.

Her sınavda altışar soruluk 10 set bulunur. Toplam 180 sorunun 150'si 14 kalıbın farklı sayı ve bağlamlarla hazırlanmış çeşitleridir. 30 akıl yürütme sorusu ayrıca yazılmıştır. Sorular alıştırma amaçlıdır. Uygulama resmî sınav veya yerleştirme puanı hesaplamaz.

## İlk çalışma nasıl yapılır?

1. Ana ekranda **LGS**, **YKS** veya **KPSS** seç. **Denemeye başla** ile altı soruluk bir set aç.
2. Önce soruyu kendin çöz. Başlamakta zorlanırsan **İpucu al** ile konuya uygun bir yöntem gör. Örneğin oran sorularında önce bir payın değerini bulmayı deneyebilirsin.
3. Bir şık seçtiğinde doğru yanıt ve kayıtlı çözüm açılır. **Yapay zekâ öğretmenine sor** ile aynı çözümü farklı ifadelerle okuyabilirsin. Öğretmen kurulumu aşağıda anlatılıyor.
4. Son sorudan sonra **Sonucumu gör** düğmesine dokun. Yanlışın varsa **Tekrar önerisi** o turda en çok hata yaptığın konuyu ve bir çalışma ipucunu gösterir.
5. **Yanlışlarımı çalış** ile eksiklerini tekrar et. Daha sonra ana ekrandan **Çalışma geçmişim** bölümünü açarak tamamladığın turları karşılaştır.

**Net hesabı** LGS için doğru sayısından yanlış sayısının üçte birini, YKS ve KPSS için dörtte birini çıkarır. Örneğin 5 doğru ve 1 yanlış LGS'de 4,67 net, YKS ve KPSS'de 4,75 net eder. Öğretmenin ürettiği metin puanlamayı değiştirmez.

## Öğretmene kendi sorunu yaz

Ana ekranda **Öğretmene sor · Kendi sorunu yaz** düğmesine dokun. En fazla 1.200 karakterlik sorunu yazıp **Gönder** seçeneğini kullan. Yanıt oluşturuldukça ekranda görünür. **Yeni soru** ile bağımsız bir soru daha sorabilirsin. Önceki mesajlar modele gönderilmediği için her soruda gerekli bilgileri yeniden belirt.

Örneğin “12 × 7 kaç eder? Çarpımı iki parçaya ayırarak göster.” diye sorabilirsin. Sonucu 10 × 7 + 2 × 7 = 70 + 14 = 84 işlemiyle kontrol edebilirsin. Serbest sorular günlük hedefe veya deneme sonucuna eklenmez.

Deneme sorularında uygulama modele konuyu, kayıtlı çözümü ve doğru sonucu verir. Açıklamadaki sayıları ve son değeri kayıtlı bilgilerle karşılaştırır. Denetim başarısız olursa kayıtlı çözüm gösterilir. Bu kontrol tüm mantık hatalarını yakalayamaz. Serbest sorularda cevap anahtarı yoktur. Özellikle işlem adımlarını kendin de doğrula.

## Günlük hedef ve konu tekrarı

Ana sayfada her sınav için ayrı hedef belirleyebilirsin. **Hedefi değiştir** ile 6, 12, 18 veya 30 soru seç. Başlangıç hedefi 12 sorudur. Sayaç, cihazın yerel tarihine göre bugün tamamladığın denemelerdeki ve tekrar turlarındaki tüm cevapları sayar. Aynı soruyu tekrar çözmek de hedefe katkı sağlar. Yarım bırakılan turlar kaydedilmez.

**Yanlış defterim** ekranı, seçili sınavın henüz düzeltilmemiş yanlışlarını konuya göre gruplar. En çok yanlışın kalan konu ilk sıradadır. Tek konu seçebilir veya **Karma tekrar** ile konulardan sırayla birer soru alabilirsin. Her tur en fazla altı sorudur. Turun sonunda doğru çözdüğün sorular defterden çıkar. Tekrarlar ana sayfadaki 10 setlik ilerlemeyi değiştirmez.

## Android uygulamasını çalıştırma

Android Studio'da `settings.gradle.kts` dosyasının bulunduğu klasörü aç. Android SDK 37'yi kur ve Gradle eşitlemesini tamamla. Proje Gradle 9.6 kullanır. **app** yapılandırmasını ve Android 9 veya üzeri bir emülatör ya da cihaz seçip **Run** düğmesine bas.

Windows PowerShell'de proje klasöründen APK oluşturmak için aşağıdaki komutu çalıştır.

```powershell
.\gradlew.bat :app:assembleDebug
```

Çıktı dosyası `app/build/outputs/apk/debug/app-debug.apk` konumundadır. İlk derlemede bağımlılıkların indirilmesi gerekebilir. Denemeler, ipuçları, kayıtlı çözümler, hedefler ve yanlış defteri kurulumdan sonra çevrimdışı çalışır.

## Yerel öğretmeni kurma (Windows ve Android emülatörü)

Öğretmen isteğe bağlıdır. **Model bilgisayarda çalışır ve APK'ya dahil değildir.** Bilgisayarda [Ollama](https://ollama.com/download/windows) ve Android SDK Platform-Tools bulunmalıdır. İlk model indirmesi yaklaşık 1,4 GB veri kullanır.

1. Ollama'yı aç. PowerShell'de aşağıdaki komutlarla modeli indir ve listede bulunduğunu doğrula.

   ```powershell
   ollama pull qwen3:1.7b
   ollama list
   ```

2. Android Studio'dan tek bir emülatör başlat ve **Run** ile uygulamayı yükle.
3. Proje klasöründeki [OgretmeniBaslat.cmd](OgretmeniBaslat.cmd) dosyasına çift tıkla. Betik varsayılan Windows kurulum yollarını kullanır. Ollama'yı kontrol eder, modelin varlığını doğrular, ADB bağlantısını kurar ve uygulamayı açar. Emülatör yeniden başladığında bu adımı tekrarla.
4. **Kendi sorunu yaz** alanında “12 × 7 kaç eder?” sorusunu dene. İlk yanıt model belleğe yüklenirken gecikebilir.

### Bağlantı sorunlarını giderme

Uygulama emülatörün `127.0.0.1:11434` adresine istek gönderir. ADB bu isteği bilgisayardaki Ollama'ya iletir. SDK farklı bir konumdaysa aşağıdaki yolu değiştir. Birden fazla cihaz bağlıysa `-e` yerine `-s emulator-5554` gibi listede gördüğün cihaz kimliğini kullan.

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
Invoke-RestMethod http://127.0.0.1:11434/api/tags
& $adb -e reverse tcp:11434 tcp:11434
& $adb -e reverse --list
```

- Cihaz listesi boşsa emülatörün açılmasını bekle. Durumun `device` olduğunu kontrol et.
- Model listesi açılmıyorsa Ollama'yı başlat. 11434 portu zaten kullanılıyorsa ikinci bir sunucu başlatmadan önce çalışan servisi kontrol et.
- Listede `qwen3:1.7b` yoksa indirme komutunu tekrar çalıştır. Yönlendirme listesinde `tcp:11434 tcp:11434` görünmelidir.
- Çalışma sonunda bağlantıyı kaldırmak için `& $adb -e reverse --remove tcp:11434` komutunu kullan.

**Gizlilik** — Öğretmene yazdığın metin bilgisayardaki Ollama servisine iletilir. Kişisel bilgi paylaşma. Uygulama model yanıtlarını çalışma geçmişine kaydetmez. Bu kurulumda bilgisayarı yerel ağa açman veya bir bulut API anahtarı girmen gerekmez.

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
