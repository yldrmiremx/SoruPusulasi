package tr.sorupusulasi

import android.app.AlertDialog
import android.content.Context
import android.os.Build
import android.widget.*
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

fun ipucu(konu:String) = when(konu){
    "Yüzde" -> "Önce hangi miktarın %100 olduğunu belirle. Yüzdeyi 100'e bölüp o miktarla çarp."
    "Oran" -> "Orandaki her bir payın kaç birime karşılık geldiğini bul."
    "Geometri" -> "Şekli çiz ve verilen uzunlukları işaretle. Çevrede yalnız dış kenarları say."
    "Sayma" -> "İlk seçimden sonra kaç seçenek kaldığını yaz. Sıranın önemli olup olmadığını kontrol et."
    "İş gücü" -> "Bir kişinin bir zaman biriminde yaptığı işi bul, sonra çalışan sayısını hesaba kat."
    "Kümeler" -> "Ortak elemanları kesişime yaz. Toplamda onları iki kez sayma."
    "Ortalama" -> "Toplamı bulmak için ortalama ile veri sayısını çarp."
    "Fonksiyon" -> "Girdi değerini değişkenin yerine parantez içinde yaz ve işlem sırasını izle."
    "Üslü sayılar" -> "Tabanları eşitlemeyi dene. Aynı tabanlı kuvvetleri çarparken üsleri topla."
    "Sıralama" -> "Kesin olan ikili sıralamaları yazıp ortak kişileri veya nesneleri birleştir."
    "Veri yorumlama" -> "Verileri aynı birime çevir. Soruda hangi değerlerin karşılaştırıldığını işaretle."
    "Olasılık" -> "Eş olasılıklı durumları listele. İstenen durum sayısını toplam durum sayısına böl."
    "Mantık" -> "Her koşulu sırayla uygula ve çelişen seçenekleri ele."
    "Problemler" -> "Aradığın miktara x de. Her cümleyi bir matematik işlemine dönüştür."
    else -> "Başlangıç ve son durum için iki sütun çiz. Her değişimi sırayla kaydet."
}

fun kendiSorun(context: Context, onceki: String = "") {
    val icerik = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22), dp(8), dp(22), dp(4))
    }
    val alan = EditText(context).apply {
        hint = "Matematik veya mantık sorunu yaz"
        minLines = 2
        maxLines = 5
        filters = arrayOf(android.text.InputFilter.LengthFilter(1200))
        setText(onceki)
        setSelection(length())
    }
    icerik.addView(alan)
    icerik.yazi("Bir örnekle başla", 15, MOR, true)
    val ornekler = icerik.grup(yatay = true)
    for ((ad, metin) in listOf("Yüzde" to "120’nin %25’i kaçtır?", "Denklem" to "3x + 6 = 21", "Mantık" to "Ali Ece’den uzun. Ece Can’dan uzun. En kısa kim? Neden?")) {
        ornekler.eylem(ad, "#EEEBFF", MOR) {
            alan.setText(metin)
            alan.setSelection(alan.length())
        }.apply { textSize = 14f; setPadding(dp(3), dp(8), dp(3), dp(8)) }
    }
    icerik.yazi("Basit işlemler cihazında çözülür. Diğer sorular bilgisayarındaki yapay zekâya gönderilir.", 14, GRI)
    val pencere = AlertDialog.Builder(context)
        .setTitle("Öğretmene sor")
        .setView(ScrollView(context).apply { addView(icerik) })
        .setNegativeButton("Vazgeç", null)
        .setPositiveButton("Gönder", null).show()
    pencere.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val soru = alan.text.toString().trim()
        if (soru.isEmpty()) alan.error = "Önce sorunu yaz."
        else {
            pencere.dismiss()
            ogretmen(context, soru = soru)
        }
    }
}

// Emülatörün 10.0.2.2 adresi bilgisayarın kendi localhost adresine karşılık gelir.
// Gerçek cihazda sadece ADB ile yönlendirilen yerel adresi kullan.
private fun emulatorMu() = Build.HARDWARE in listOf("goldfish", "ranchu") ||
    Build.PRODUCT.startsWith("sdk_gphone") || Build.MODEL.contains("Android SDK built for")

private class BaglantiYok : java.io.IOException()
private fun baglan(aktif: java.util.concurrent.atomic.AtomicReference<HttpURLConnection?>): HttpURLConnection {
    val adresler = if (emulatorMu()) listOf("127.0.0.1", "10.0.2.2") else listOf("127.0.0.1")
    for (adres in adresler) {
        if (Thread.currentThread().isInterrupted) throw InterruptedException()
        val kok = "http://$adres:11434/api/"
        val kontrol = URL(kok + "version").openConnection(java.net.Proxy.NO_PROXY) as HttpURLConnection
        aktif.set(kontrol)
        try {
            kontrol.instanceFollowRedirects = false
            kontrol.connectTimeout = 1800
            kontrol.readTimeout = 2400
            if (kontrol.responseCode != 200) continue
            val veri = kontrol.inputStream.bufferedReader().use { it.readLine() }
            if (veri == null || JSONObject(veri).optString("version").isBlank()) continue
            return URL(kok + "generate").openConnection(java.net.Proxy.NO_PROXY) as HttpURLConnection
        } catch (_: java.io.IOException) {
            // Diğer yerel bağlantı yolunu dene.
        } catch (_: org.json.JSONException) {
            // Beklenen sürüm bilgisi yoksa soruyu gönderme.
        } finally {
            kontrol.disconnect()
        }
    }
    throw BaglantiYok()
}

fun ogretmen(context: Context, q: Soru? = null, yanit: String = "", soru: String = "", sadeceModel: Boolean = false) {
    val hizli = if (q == null && !sadeceModel) HizliCozum.bul(soru) else null
    if (hizli != null) {
        AlertDialog.Builder(context).setTitle("Cihazda çözüm")
            .setMessage("$soru\n\n$hizli")
            .setNeutralButton("Yeni soru") { _, _ -> kendiSorun(context) }
            .setNegativeButton("Yapay zekâya sor") { _, _ -> ogretmen(context, soru = soru, sadeceModel = true) }
            .setPositiveButton("Kapat", null).show()
        return
    }
    val metin = if (q == null) soru else "Konu: ${q.konu}. Soru: ${q.metin} Çözüm: ${q.cozum} Sonuç: ${q.cevap}"
    val komut = if (q == null) "Soruyu çöz. Sonucu ve kısa bir kontrol işlemini yaz."
        else "Verilen çözümü basit Türkçeyle açıkla. İşlemleri ve sayıları aynen koru. Yeni işlem ekleme. Sonucu en sonda tekrarla."
    val istek = JSONObject().put("model","qwen3:1.7b").put("stream",true).put("think",false)
        .put("options", JSONObject().put("temperature",0.1).put("num_predict",256).put("num_gpu",0))
        .put("system","Türkçe matematik öğretmenisin. En fazla üç kısa cümleyle, düz metinle yanıtla. $komut")
        .put("prompt",metin)
    val baslik = if (q == null) "$soru\n\n" else ""
    val dialog = AlertDialog.Builder(context).setTitle("Yapay zekâ öğretmeni")
        .setMessage(baslik + "Yerel modele bağlanılıyor…")
        .setPositiveButton("Kapat",null)
        .setNeutralButton(if (q == null) "Düzenle" else "Yeni soru") { _,_ -> kendiSorun(context, soru) }
        .setNegativeButton("Tekrar dene") { _,_ -> ogretmen(context, q, yanit, soru, true) }
        .show()
    val tekrar = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
    tekrar.visibility = android.view.View.GONE
    val main = Handler(Looper.getMainLooper())
    fun goster(m: String) {
        main.post { if (dialog.isShowing) dialog.setMessage(baslik + m) }
    }
    val aktif = java.util.concurrent.atomic.AtomicReference<HttpURLConnection?>()
    val worker = thread {
        val cevap = StringBuilder()
        try {
            val baglanti = baglan(aktif)
            goster("Öğretmen düşünüyor… İlk yanıt biraz sürebilir.")
            aktif.set(baglanti)
            if (Thread.currentThread().isInterrupted) return@thread
            baglanti.instanceFollowRedirects = false
            baglanti.connectTimeout = 4000
            baglanti.readTimeout = 90000
            baglanti.requestMethod = "POST"
            baglanti.doOutput = true
            baglanti.setRequestProperty("Content-Type","application/json")
            baglanti.outputStream.use { it.write(istek.toString().toByteArray()) }
            when (val kod = baglanti.responseCode) {
                200 -> Unit
                404 -> error("Qwen3 modeli bulunamadı. Bilgisayarda ollama pull qwen3:1.7b komutuyla modeli kur.")
                else -> error("Ollama hata verdi (HTTP $kod).")
            }
            baglanti.inputStream.bufferedReader().use { reader ->
                while (!Thread.currentThread().isInterrupted) {
                    val satir = reader.readLine() ?: error("Yanıt tamamlanmadan bağlantı kapandı.")
                    val json = JSONObject(satir)
                    if (json.has("error")) error("Model yanıtı oluşturamadı.")
                    cevap.append(json.optString("response"))
                    if (json.optBoolean("done")) {
                        if (cevap.isBlank()) error("Model boş yanıt verdi.")
                        val not = if (json.optString("done_reason") == "length") "Yanıt uzunluk sınırına ulaştı."
                            else "Model hata yapabilir. Sonucu kontrol et."
                        val yazi = cevap.toString().replace("**","").replace("\\times","×").replace("$","").trim()
                        if (q == null) goster("$yazi\n\n$not")
                        else {
                            val sayi = Regex("[0-9]+")
                            val izinli = sayi.findAll(q.cozum+" "+q.cevap).map { it.value }.toSet()
                            val sayilar = sayi.findAll(yazi).map { it.value }.toList()
                            val uygun = json.optString("done_reason") != "length" &&
                                sayilar.all { it in izinli } && sayilar.lastOrNull() == sayi.findAll(q.cevap).lastOrNull()?.value &&
                                yazi.contains(q.cevap)
                            val aciklama = if (uygun) "$yazi\n\n$not"
                                else "Model açıklaması doğrulanamadı. Kayıtlı çözüm\n${q.cozum}"
                            goster("Yanıtın $yanit   •   Doğru yanıt ${q.cevap}\n\n$aciklama")
                        }
                        break
                    }
                    if (q == null && cevap.isNotBlank()) goster("$cevap ▍")
                }
            }
        } catch (e: Exception) {
            if (Thread.currentThread().isInterrupted) return@thread
            val hata = when (e) {
                is BaglantiYok -> "Yerel öğretmene ulaşılamadı. Bilgisayarda Ollama’yı aç. Gerekirse proje klasöründeki OgretmeniBaslat.cmd dosyasını çalıştır."
                is java.net.SocketTimeoutException -> "Model zamanında yanıt vermedi."
                is IllegalStateException -> e.message
                else -> "Yanıt alınamadı. Bilgisayardaki Ollama bağlantısını kontrol edip tekrar dene."
            }
            val yedek = if (q == null) HizliCozum.bul(soru) ?: HizliCozum.siralama(soru) else null
            val ek = if (q == null) yedek?.let { "\n\nCihazda çözüm\n$it" }
                ?: "\n\nCihazda çözmek için Düzenle’ye dokunup 12 × 7, 120’nin %25’i veya 3x + 6 = 21 gibi bir ifade yazabilirsin."
                else "\n\nÇevrimdışı ipucu\n${ipucu(q.konu)}\n\nÇözüm\n${q.cozum}"
            goster("$hata$ek")
            main.post {
                if (!dialog.isShowing) return@post
                tekrar.visibility = android.view.View.VISIBLE
                if (e is BaglantiYok && emulatorMu() && Build.VERSION.SDK_INT >= 37 &&
                    context is MainActivity && context.checkSelfPermission(android.Manifest.permission.ACCESS_LOCAL_NETWORK)
                        != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    val aciklama = if (yedek == null && q == null) "" else ek + "\n\n"
                    dialog.setMessage(baslik + aciklama + "Yapay zekâya ulaşılamadı. Bilgisayarda Ollama’yı aç. Doğrudan bağlantı için Yakındaki cihazlar iznini kullanabilir veya bilgisayarda OgretmeniBaslat.cmd dosyasını çalıştırıp tekrar deneyebilirsin.")
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).apply {
                        text = "İzin iste"
                        setOnClickListener {
                            context.yerelIzin { izin ->
                                if (dialog.isShowing && izin) {
                                    dialog.dismiss()
                                    ogretmen(context, q, yanit, soru, true)
                                } else text = "Kapat"
                                setOnClickListener { dialog.dismiss() }
                            }
                        }
                    }
                }
            }

        } finally {
            aktif.getAndSet(null)?.disconnect()
        }
    }
    dialog.setOnDismissListener {
        worker.interrupt()
        thread { aktif.getAndSet(null)?.disconnect() }
    }
}
