package tr.sorupusulasi

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

// Sadece tamamını tanıdığımız ifadeleri çözeriz. Diğer sorular modele gider.
object HizliCozum {
    private const val sayi = """(\d{1,9}(?:\.\d{1,5})?)"""
    private val yuzde = Regex("""$sayi(?:'?(?:nın|nin|nun|nün|ın|in|un|ün))?%$sayi(?:'?(?:si|sı|su|sü|i|ı|u|ü))?""")
    private val islem = Regex("""(-?\d{1,9}(?:\.\d{1,5})?)([+*/x-])(-?\d{1,9}(?:\.\d{1,5})?)""")
    private val denklem = Regex("""(?:(\d{1,7})\*?)?x(?:([+-])(\d{1,7}))?=(-?\d{1,7})""")
    private fun yaz(n: BigDecimal) = n.stripTrailingZeros().toPlainString().replace('.', ',')

    private fun bol(a: BigDecimal, b: BigDecimal): String {
        if (b.signum() == 0) return "Sıfıra bölme tanımsızdır."
        val sonuc = a.divide(b, 6, RoundingMode.HALF_UP)
        val simge = if ((sonuc * b).compareTo(a) == 0) "=" else "≈"
        return "${yaz(a)} ÷ ${yaz(b)} $simge ${yaz(sonuc)}"
    }

    fun bul(metin: String): String? {
        val temiz = metin.trim().lowercase(Locale.forLanguageTag("tr-TR"))
            .replace('’','\'').replace(',','.').replace('×','*').replace('÷','/').replace('−','-')
            .trimEnd('?', '.', ' ').replace(Regex("""\s+"""), " ")
            .replace(Regex("""(?:kaç eder|kaçtır|kaç|nedir|hesapla)$"""), "")
            .trim().removeSuffix("=").trim()
        if (Regex("""\d \d""").containsMatchIn(temiz)) return null
        val ifade = temiz.replace(" ", "")
        yuzde.matchEntire(ifade)?.let {
            val (a, b) = it.destructured
            val oran = b.toBigDecimal().movePointLeft(2)
            val miktar = a.toBigDecimal()
            return "Yüzde, yüz parçadan kaçını aldığımızı gösterir.\n\n" +
                "1. Oranı bul.  ${yaz(b.toBigDecimal())} ÷ 100 = ${yaz(oran)}\n" +
                "2. Miktarla çarp.  ${yaz(miktar)} × ${yaz(oran)} = ${yaz(miktar * oran)}"
        }
        denklem.matchEntire(ifade)?.let {
            val (kat, isaret, sabit, sag) = it.destructured
            val a = kat.ifEmpty { "1" }.toBigDecimal()
            val b = (isaret + sabit).ifEmpty { "0" }.toBigDecimal()
            val kalan = sag.toBigDecimal() - b
            if (a.signum() == 0) return if (kalan.signum() == 0) "Her x değeri eşitliği sağlar." else "Bu denklemin çözümü yok."
            val adim = when (b.signum()) {
                1 -> "İki taraftan da ${yaz(b)} çıkar."
                -1 -> "İki tarafa da ${yaz(-b)} ekle."
                else -> "Sabit terim yok."
            }
            return "$adim\n${yaz(a)}x = ${yaz(kalan)}\n\nHer iki tarafı ${yaz(a)} sayısına böl.\nx = ${bol(kalan, a)}"
        }
        islem.matchEntire(ifade)?.let {
            val (sol, op, sag) = it.destructured
            val a = sol.toBigDecimal()
            val b = sag.toBigDecimal()
            return when (op) {
                "+" -> "İki sayıyı topla.\n${yaz(a)} + ${yaz(b)} = ${yaz(a+b)}"
                "-" -> "İkinci sayıyı ilkinden çıkar.\n${yaz(a)} − (${yaz(b)}) = ${yaz(a-b)}"
                "/" -> bol(a,b)
                else -> {
                    val onlar = a.divideToIntegralValue(BigDecimal.TEN) * BigDecimal.TEN
                    val birler = a - onlar
                    if (onlar.signum() > 0 && birler.signum() > 0 && b.signum() > 0)
                        "İlk çarpanı iki parçaya ayır.\n${yaz(a)} = ${yaz(onlar)} + ${yaz(birler)}\n\n" +
                        "${yaz(onlar)} × ${yaz(b)} + ${yaz(birler)} × ${yaz(b)}\n= ${yaz(onlar*b)} + ${yaz(birler*b)} = ${yaz(a*b)}"
                    else "İki sayıyı çarp.\n${yaz(a)} × ${yaz(b)} = ${yaz(a*b)}"
                }
            }
        }
        return null
    }

    // İki karşılaştırmayı ortak isim üzerinden birleştir. Belirsiz sıralamayı tamamlama.
    fun siralama(soru: String): String? {
        val tr = Locale.forLanguageTag("tr-TR")
        val parcalar = soru.trim().replace('’', '\'').split(Regex("""[.,]\s*"""))
        if (parcalar.size != 3) return null
        val kalip = Regex("""(\p{L}+)\s+(\p{L}+)'(?:den|dan|ten|tan)\s+(?:daha\s+)?(uzun|kısa)""")
        val ciftler = parcalar.take(2).map {
            val (a, b, sifat) = kalip.matchEntire(it.lowercase(tr))?.destructured ?: return null
            if (sifat == "uzun") a to b else b to a
        }
        val adlar = ciftler.flatMap { listOf(it.first, it.second) }.toSet()
        if (adlar.size != 3) return null
        val uzun = adlar.singleOrNull { ad -> ciftler.none { it.second == ad } } ?: return null
        val kisa = adlar.singleOrNull { ad -> ciftler.none { it.first == ad } } ?: return null
        val orta = adlar.single { it != uzun && it != kisa }
        val aranan = Regex("""en (uzun|kısa) kim\??(?:\s*neden\??)?""")
            .matchEntire(parcalar.last().lowercase(tr))?.groupValues?.get(1) ?: return null
        fun isim(ad: String) = ad.replaceFirstChar { it.titlecase(tr) }
        val sonuc = if (aranan == "uzun") uzun else kisa
        return "İki bilgide de ${isim(orta)} var. Bu kişiyi ortaya yerleştir.\n\n" +
            "Uzundan kısaya\n${isim(uzun)} > ${isim(orta)} > ${isim(kisa)}\n\nEn $aranan kişi ${isim(sonuc)}."
    }
}
