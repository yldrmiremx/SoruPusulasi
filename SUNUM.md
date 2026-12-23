# Soru Pusulası nasıl çalışıyor?

Soru Pusulası’nı Android Studio’da Kotlin ile geliştirdim. Amacım, öğrencinin deneme sonrasında hangi konuyu tekrar etmesi gerektiğini görebilmesiydi.

Her soruyu metni, seçenekleri, doğru cevabı ve çözümüyle bir arada tuttum. Öğrenci altı soruluk bir turu bitirince uygulama neti hesaplıyor ve yanlışları SQLite’a kaydediyor. Öğrenci bir soruyu doğru çözse bile tekrar bakmak için favorilerine ekleyebiliyor.

Öğretmene Sor bölümünde basit işlemleri Kotlin kodu çözüyor. Örneğin 120’nin yüzde 25’i için önce 25’i 100’e bölüyor, sonra 120 ile çarpıp 30 sonucunu gösteriyor. Açık uçlu soruları ise bilgisayarımdaki Qwen modeline gönderiyorum. Son olarak öğrenci, son yedi günlük grafikten çalışma düzenini takip edebiliyor.

## Canlı gösterim

1. **Öğretmene sor → Yüzde → Gönder**  
   İki işlem adımını göster. Ardından 3x + 6 = 21 denklemini seç. Sonuç x = 5.
2. **LGS-1 → Favorilere ekle → İpucu al**  
   İlk soruda iki pay 10 boncuk. Bir pay 5, sekiz pay 40 boncuk eder.
3. **Sonucumu gör → Son 7 gün**  
   Altı soruyu bitir. Ana sayfaya dönüp grafiği aç. Yarım turlar günlük sayaca eklenmez.

## Teknik sorular

### Bir soruyu kodda nasıl temsil ettin?

Soru adlı data class içinde kimlik, konu, metin, cevap, seçenekler ve çözüm var. Listeyi döngüyle gezip her seçenek için bir düğme oluşturuyorum.

### 180 soruyu tek tek mi yazdın?

Üç sınavın her birinde 10 set ve her sette 6 soru var. 150 alıştırmada kalıpların sayılarını ve bağlamını değiştiriyorum. Diğer 30 soru ayrı yazılmış akıl yürütme soruları.

### Kullanıcı bir şıkka dokununca ne oluyor?

Tıklamayı setOnClickListener ile yakalıyorum. Seçimi yanıt listesine ekliyor, aynı soruya ikinci kez cevap verilmesini engelliyor ve çözümü gösteriyorum.

### SQLite ile SharedPreferences neden ayrı?

Deneme sonuçlarını tarihe göre sorgulamak için SQLite kullandım. Günlük hedef, sınav seçimi ve favori soru kimlikleri gibi küçük ayarları SharedPreferences içinde sakladım.

### Yanlış defterinde bir soru iki kez görünebilir mi?

Hayır. Soru kimliği tablonun birincil anahtarı. INSERT OR IGNORE aynı kimliği tekrar eklemiyor. Yeni turu doğru cevapla bitirince o kayıt siliniyor. Favori ise ben kaldırana kadar kalıyor.

### Net hesabında neden toDouble() var?

Tam sayı bölmesi kesirli kısmı kaybettirir. YKS’de beş doğru ve bir yanlış için 5 − 1/4 = 4,75 net çıkar. LGS’de yanlış sayısını üçe bölüyorum.

### Her soruya yapay zekâ mı cevap veriyor?

Hayır. HizliCozum.kt içinde Regex ile ifadenin tamamını kontrol edip uygun hesapları BigDecimal ile yapıyorum. Diğer soruları Ollama üzerinden Qwen3 modeline iletiyorum. Modeli ben eğitmedim.

### Öğretmen yanlış cevap verirse puan değişir mi?

Puanı kayıtlı cevap anahtarı belirliyor. Deneme açıklamasındaki sayıları ve son değeri kontrol ediyorum. Kontrol başarısız olursa kayıtlı çözümü gösteriyorum. Bu yöntem her mantık hatasını yakalayamaz.

### Öğretmen bağlantısı kesilirse ne olur?

Uygulama önce ADB bağlantısını, emülatörde gerekirse bilgisayarın özel adresini dener. Bağlantı yoksa desteklenen örnekleri cihazda çözer. Diğerlerinde soruyu düzenleyebilir veya tekrar gönderebilirim.

### Yedi günlük grafiği nasıl çizdin?

Tamamlanan turları cihazın yerel tarihine göre grupluyorum. Her gün doğru ve yanlışları topluyorum. Kayıt olmayan günleri sıfırla gösteriyorum. En yüksek değer sütunların ölçeğini belirliyor.
