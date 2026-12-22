package tr.sorupusulasi

import android.app.AlertDialog
import android.content.Context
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

fun kendiSorun(context: Context) {
    val alan = android.widget.EditText(context).apply {
        hint = "Örnek: 120’nin %25’i kaçtır?"
        minLines = 2
        maxLines = 6
        filters = arrayOf(android.text.InputFilter.LengthFilter(1200))
    }
    val pencere = AlertDialog.Builder(context)
        .setTitle("Öğretmene sor")
        .setMessage("Matematik veya mantık sorunu yaz. Sorun bu bilgisayardaki modele gönderilir.")
        .setView(alan)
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

fun ogretmen(context: Context, q: Soru? = null, yanit: String = "", soru: String = "") {
    val metin = if (q == null) soru else "Konu: ${q.konu}. Çözüm: ${q.cozum} Sonuç: ${q.cevap}"
    val komut = if (q == null) "Soruyu çöz. Sonucu ve kısa bir kontrol işlemini yaz."
        else "Verilen çözümü basit Türkçeyle açıkla. İşlemleri ve sayıları aynen koru. Yeni işlem ekleme. Sonucu en sonda tekrarla."
    val istek = JSONObject().put("model","qwen3:1.7b").put("stream",true).put("think",false)
        .put("options", JSONObject().put("temperature",0.1).put("num_predict",256).put("num_gpu",0))
        .put("system","Türkçe matematik öğretmenisin. En fazla üç kısa cümleyle, düz metinle yanıtla. $komut")
        .put("prompt",metin)
    val baslik = if (q == null) "$soru\n\n" else ""
    val dialog = AlertDialog.Builder(context).setTitle("Yapay zekâ öğretmeni")
        .setMessage(baslik + "Öğretmen düşünüyor…")
        .setPositiveButton("Kapat",null)
        .setNeutralButton(if (q == null) "Yeni soru" else "Kendi sorunu yaz") { _,_ -> kendiSorun(context) }
        .show()
    val main = Handler(Looper.getMainLooper())
    fun goster(m: String) {
        main.post { if (dialog.isShowing) dialog.setMessage(baslik + m) }
    }
    val aktif = java.util.concurrent.atomic.AtomicReference<HttpURLConnection?>()
    val worker = thread {
        val cevap = StringBuilder()
        try {
            val baglanti = URL("http://127.0.0.1:11434/api/generate").openConnection() as HttpURLConnection
            aktif.set(baglanti)
            if (Thread.currentThread().isInterrupted) return@thread
            baglanti.instanceFollowRedirects = false
            baglanti.connectTimeout = 4000
            baglanti.readTimeout = 180000
            baglanti.requestMethod = "POST"
            baglanti.doOutput = true
            baglanti.setRequestProperty("Content-Type","application/json")
            baglanti.outputStream.use { it.write(istek.toString().toByteArray()) }
            when (val kod = baglanti.responseCode) {
                200 -> Unit
                404 -> error("Qwen3 1.7B modeli bulunamadı.")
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
            val hata = when (e) {
                is java.net.SocketTimeoutException -> "Model zamanında yanıt vermedi."
                is IllegalStateException -> e.message
                else -> "Ollama’ya bağlanılamadı. Bilgisayarda OgretmeniBaslat.cmd dosyasını çalıştır."
            }
            val ek = if (q == null) "" else "\n\nÇevrimdışı ipucu\n${ipucu(q.konu)}\n\nÇözüm\n${q.cozum}"
            goster("$hata$ek")
        } finally {
            aktif.getAndSet(null)?.disconnect()
        }
    }
    dialog.setOnDismissListener {
        worker.interrupt()
        thread { aktif.getAndSet(null)?.disconnect() }
    }
}
