package tr.sorupusulasi

object Oturum {
    fun kod(s:Sinav,no:Int) = s.name + "-" + no
    fun coz(kod:String):Pair<Sinav,Int>? {
        val bolum=kod.trim().uppercase().split("-")
        if(bolum.size!=2) return null
        val s=Sinav.values().find{it.name==bolum.first()} ?: return null
        val no=bolum.last().toIntOrNull() ?: return null
        return if(no in 1..10) s to no else null
    }
    fun set(s:Sinav,no:Int):List<Soru>{
        require(no in 1..10)
        val banka=Banka.getir(s)
        val ilk=(no-1)*4
        return banka.slice(ilk until ilk+4)+banka[40+2*(no-1)%10+(no-1)/5]+banka[49+no]
    }
    fun net(s:Sinav,d:Int,y:Int):Double = d-y.toDouble()/if(s==Sinav.LGS) 3 else 4
    fun sonuc(s:Sinav,d:Int,y:Int)="%.2f net".format(java.util.Locale.forLanguageTag("tr-TR"),net(s,d,y))

    fun konular(s: Sinav, hatalar: Set<String>): List<List<Soru>> =
        Banka.getir(s).filter { it.id in hatalar }
            .groupBy { it.konu }.values.sortedByDescending { it.size }

    // Her konudan sırayla bir soru alarak en fazla altı soruluk tur hazırla.
    fun karma(gruplar: List<List<Soru>>): List<Soru> = buildList {
        for (i in 0 until 6) {
            for (grup in gruplar) {
                if (i < grup.size) add(grup[i])
                if (size == 6) return@buildList
            }
        }
    }

    fun bugun(zaman: Long, simdi: Long, bolge: java.time.ZoneId): Boolean {
        fun gun(ms: Long) = java.time.Instant.ofEpochMilli(ms).atZone(bolge).toLocalDate()
        return gun(zaman) == gun(simdi)
    }

    fun hafta(kayitlar: List<Pair<Long, Int>>, simdi: Long, bolge: java.time.ZoneId): List<Pair<java.time.LocalDate, Int>> {
        fun gun(ms: Long) = java.time.Instant.ofEpochMilli(ms).atZone(bolge).toLocalDate()
        val tarih = gun(simdi)
        val toplam = kayitlar.groupBy { gun(it.first) }.mapValues { (_, liste) -> liste.sumOf { it.second } }
        return (6L downTo 0L).map {
            val g = tarih.minusDays(it)
            g to (toplam[g] ?: 0)
        }
    }
}
