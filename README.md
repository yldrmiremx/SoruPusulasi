# Soru Pusulası 1.1

**LGS, YKS ve KPSS için altı soruluk denemeler, adım adım çözümler ve kişisel tekrar listeleri sunan bir Android uygulaması.** Bir turu tamamlayınca netini görür, yanlışlarını konuya göre çalışır ve son yedi gündeki ilerlemeni takip edersin.

**Kotlin** · **Android Studio** · **SQLite** · **Android 9 ve üzeri**

[Kurulum](#kurulum) · [İlk deneme](#ilk-deneme) · [Öğretmene Sor](#öğretmene-sor) · [Kaynak kod](#kaynak-kod) · [Teknik sorular ve demo](SUNUM.md)

| Sınav | İçerik | Set | Soru | Alıştırma neti |
|---|---|---:|---:|---|
| LGS | Matematik ve mantık | 10 | 60 | Doğru − yanlış / 3 |
| YKS | TYT sayısal alıştırmaları | 10 | 60 | Doğru − yanlış / 4 |
| KPSS | Genel Yetenek | 10 | 60 | Doğru − yanlış / 4 |

180 sorunun 150’si 14 kalıbın farklı sayı ve bağlamlarla oluşturulan çeşitleri, 30’u ayrı yazılmış akıl yürütme sorularıdır. Uygulama resmî sınav puanı hesaplamaz.

## Kurulum

### Android Studio ile açma

1. GitHub’da **Code → Download ZIP** seç. ZIP’e sağ tıklayıp **Tümünü ayıkla**. Alternatif olarak Android Studio’da **Get from VCS** ile `https://github.com/yldrmiremx/SoruPusulasi.git` adresini kullan.
2. Android Studio’da **File → Open** ile **`settings.gradle.kts`, `gradlew.bat` ve `app` klasörünü birlikte gördüğün proje kökünü** seç. ZIP’i açınca iç içe iki klasör oluştuysa içtekini aç.
3. **Tools → SDK Manager** bölümünde Android SDK Platform 37 ve Android SDK Platform-Tools bileşenlerini kontrol et. İlk Gradle eşitlemesinde internet gerekir. Proje Gradle Wrapper 9.6.0, Android Gradle Plugin 9.4.1 ve Gradle için JDK 25 kullanır.
4. **Tools → Device Manager → Create Virtual Device** ile bir telefon seç. Android 9 (API 28) veya daha yeni bir sistem görüntüsü kullan. Örneğin **Medium Phone / API 37** ile başlayabilirsin.
5. Gradle eşitlemesi tamamlanınca üst çubukta **app** yapılandırmasını ve cihazı seç. Yeşil **▶ Run** düğmesine bas. Ana ekranda LGS, YKS ve KPSS sekmeleri görünür.

> İlk denemeyi hemen açabilirsin. Ollama kurulumu yalnızca bilgisayardaki yapay zekâ modelinden açıklama almak için gerekir.

<details>
<summary>Windows’ta komutla APK oluşturma</summary>

Proje kökünde PowerShell aç. JDK ve Android SDK yollarının yapılandırılmış olduğundan emin ol.

```powershell
.\gradlew.bat :app:assembleDebug
```

Çıktı `app/build/outputs/apk/debug/app-debug.apk` konumundadır. Gradle Wrapper depoda yer alır. Ayrıca Gradle kurman gerekmez.

</details>

## İlk deneme

1. **LGS → Tüm setler ve QR paylaşımı → LGS-1** yolunu izle. İlk soruda **İpucu al** ile oran yöntemini gör.
2. **Favorilere ekle** düğmesine dokun ve bir şık seç. Beyaz ve mavi boncuk sayıları arasındaki 10 boncukluk fark iki paya karşılık gelir. Bir pay 5, sekiz pay **40** boncuk eder.
3. Altı soruyu tamamlayıp **Sonucumu gör** düğmesine bas. Örneğin beş doğru ve bir yanlış, LGS’de 4,67 net, YKS ve KPSS’de 4,75 net verir.
4. Ana sayfadan **Son 7 gün** ile bugün çözdüğün soruları, **Favoriler** ile işaretlediğin soruyu kontrol et.

### Çalışma araçları

| Araç | Nasıl çalışır? |
|---|---|
| Yanlış defterim | Yanlışları konulara ayırır. Tek konudan veya karma turdan en fazla altı soru çözülebilir. Tamamlanan turda doğru çözülenler defterden çıkar. |
| Favoriler | Her sınav için yıldızlı soruları ayrı tutar. Tek soru ya da rastgele bir tur açabilirsin. Doğru çözdüğün favori, yıldızı kaldırana kadar kalır. |
| Günlük hedef | Her sınav için 6, 12, 18 veya 30 soru seçebilirsin. Başlangıç hedefi 12’dir. Yalnızca tamamlanan turlar sayılır. Tekrarlar hedefe katkı sağlar. |
| Son 7 gün | Bugün ve önceki altı gün için tamamlanan turlardaki soru sayılarını ve aktif günleri gösterir. Yarım turlar ve öğretmene yazılan sorular sayılmaz. |
| QR paylaşımı | Aynı seti paylaşmak için QR görselini kaydet veya kodu gönder. Alıcı ana ekranda örneğin `YKS-3` kodunu girebilir. QR yalnızca set bağlantısını içerir. Uygulamada kamera tarayıcısı yoktur. |

## Öğretmene Sor

Ana ekranda **Öğretmene sor · Kendi sorunu yaz** düğmesine bas. En fazla 1.200 karakter yazabilir veya bir örnek seçebilirsin.

| Örnek | Beklenen işlem |
|---|---|
| `120’nin %25’i kaçtır?` | Cihaz önce 25 ÷ 100 = 0,25, ardından 120 × 0,25 = 30 adımlarını gösterir. |
| `3x + 6 = 21` | Cihaz her iki taraftan 6 çıkarır ve kalan 15’i 3’e bölerek x = 5 sonucunu verir. |
| `Bir sayının yarısını neden ikiye bölerek buluruz?` | Soru bilgisayardaki Qwen modeline iletilir. Bu örnekle model bağlantısını sınayabilirsin. |

**Cihazda çözüm** iki sayılı dört işlemi, belirli yüzde ifadelerini ve basit doğrusal denklemleri Kotlin ile hesaplar. İstersen **Yapay zekâya sor** ile aynı soruyu modele de gönderebilirsin. Model bağlantısı kesilirse belirli boy sıralama sorularında da cihazda çözüm devreye girer.

**Yapay zekâ öğretmeni** her soruyu bağımsız ele alır. Denemelerde açıklamadaki sayılar kayıtlı çözüm ve cevapla karşılaştırılır. Kontrolden geçmeyen açıklamanın yerine kayıtlı çözüm gösterilir. Bu kontrol her akıl yürütme hatasını yakalayamaz. Serbest sorularda sonucu kendin de doğrula. Puanı her zaman uygulamanın cevap anahtarı belirler.

### Windows’ta yerel model kurulumu

1. Bilgisayarda [Ollama](https://ollama.com/download/windows) uygulamasını aç. PowerShell’de aşağıdaki komutlarla modeli indirip listede bulunduğunu kontrol et.

   ```powershell
   ollama pull qwen3:1.7b
   ollama list
   ```

2. Android Studio’da emülatörü başlatıp **Run** ile uygulamayı yükle. Tek bir emülatör açıkken proje kökündeki [OgretmeniBaslat.cmd](OgretmeniBaslat.cmd) dosyasına çift tıkla. Bu yardımcı, varsayılan Windows kurulum yollarını kullanır ve ADB ile 11434 numaralı bağlantı noktasını yönlendirir.
3. Öğretmene açık uçlu bir soru gönder. İlk yanıtta modelin belleğe yüklenmesi biraz sürebilir. Sorun yaşarsan **Düzenle** ile metni koruyabilir veya **Tekrar dene** ile yeniden gönderebilirsin.

Uygulama önce `127.0.0.1:11434` üzerinden ADB yolunu dener. Android Studio emülatöründe gerekirse `10.0.2.2:11434` üzerinden bilgisayara bağlanır. Android 17’de bağlantı kurulamazsa **İzin iste** seçeneği görünebilir. ADB kullanıyorsan emülatör yeniden başladığında yönlendirmeyi tekrar kurman gerekebilir. Fiziksel Android cihazda USB hata ayıklama açıkken ADB yolunu kullan.

<details>
<summary>Öğretmen yanıt vermiyorsa bağlantıyı kontrol et</summary>

```powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
& $adb devices
Invoke-RestMethod http://127.0.0.1:11434/api/tags
& $adb -e reverse tcp:11434 tcp:11434
& $adb -e reverse --list
```

- SDK farklı bir dizindeyse ilk satırı değiştir. Cihaz listesinde emülatörün durumu `device` olmalı.
- Tek bir fiziksel USB cihazında `-e` yerine `-d` kullan. Birden fazla cihaz bağlıysa `-s` ve listede yazan cihaz kimliğini kullan.
- Model listesi açılmazsa Ollama’yı başlat. Listede `qwen3:1.7b` yoksa indirme komutunu tekrarla.
- Yönlendirme listesinde `tcp:11434 tcp:11434` görünmeli. İşin bitince kaldırmak için `& $adb -e reverse --remove tcp:11434` komutunu kullanabilirsin.

</details>

## Kaynak kod

| Dosya | Görevi |
|---|---|
| [MainActivity.kt](app/src/main/java/tr/sorupusulasi/MainActivity.kt) | Calisma Fragment, ekran geçişleri, seçimler, favoriler ve grafik |
| [Banka.kt](app/src/main/java/tr/sorupusulasi/Banka.kt) ve [Yorum.kt](app/src/main/java/tr/sorupusulasi/Yorum.kt) | Soru modeli, soru kalıpları ve akıl yürütme soruları |
| [Oturum.kt](app/src/main/java/tr/sorupusulasi/Oturum.kt) | Set kodu, net, konu grupları ve günlere göre toplamlar |
| [Kayit.kt](app/src/main/java/tr/sorupusulasi/Kayit.kt) | SQLite üzerinde tamamlanan turlar ve yanlış soru kimlikleri |
| [HizliCozum.kt](app/src/main/java/tr/sorupusulasi/HizliCozum.kt) | Regex ile ifadeyi tanıma, BigDecimal ile işlem ve sınırlı sıralama desteği |
| [Ogretmen.kt](app/src/main/java/tr/sorupusulasi/Ogretmen.kt) | İpuçları, Ollama bağlantısı, yanıt kontrolü ve tekrar deneme |
| [KodActivity.kt](app/src/main/java/tr/sorupusulasi/KodActivity.kt) | QR görselini kaydetme ve set kodunu paylaşma |

**Veriler.** Sonuçlar ve yanlışlar SQLite’ta, favoriler ve hedefler SharedPreferences içinde cihazda tutulur. Uygulama verilerini silmek bu kayıtları kaldırır. Model APK’ya dahil değildir. Modelden açıklama istediğinde soru bilgisayarındaki Ollama servisine gider. Kişisel bilgi paylaşma.

## Testler

[Kotlin kontrollerini](tests/Kontrol.kt) Kotlin/JVM kurulu bir bilgisayarda proje kökünden çalıştırabilirsin.

```powershell
$src = "app/src/main/java/tr/sorupusulasi"
kotlinc "$src/Banka.kt" "$src/Yorum.kt" "$src/Oturum.kt" "$src/HizliCozum.kt" tests/Kontrol.kt -include-runtime -d "$env:TEMP\pusula-test.jar"
java -jar "$env:TEMP\pusula-test.jar"
```

Kontroller 30 seti, 180 soruyu, seçenekleri, net hesabını, çevrimdışı çözümleri, karma tekrarı ve haftalık toplamları kapsar. [QR aracı](tests/kodlar.py) sabit QR görsellerini üretip bağlantıları denetler. Hazır QR görselleri depoda bulunduğu için uygulamayı açarken Python gerekmez.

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
