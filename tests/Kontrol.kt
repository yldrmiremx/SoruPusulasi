package tr.sorupusulasi
fun main(){
    // Çözümlerden bağımsız olarak kontrol edilen son soruların anahtarı.
    val anahtar=listOf(
        listOf(26,20,5,24,3,88,7,16,50,11),
        listOf(6,7,11,9,7,82,36,72,5,37),
        listOf(120,10,40,27,70,20,51,48,30,17)
    )
    val metinler=mutableSetOf<String>()
    for(s in Sinav.values()){
        val ids=mutableSetOf<String>()
        for(i in 1..10){
            check(Oturum.coz(Oturum.kod(s,i))==s to i)
            val sorular=Oturum.set(s,i)
            check(sorular.size==6)
            val u=4+i+11*s.ordinal
            val t=5+(i+11*s.ordinal)%6
            val ilk=when(s){
                Sinav.LGS->listOf(8*u,2*(u+u+3)-t,3*u-u,u*(1 shl t))
                Sinav.YKS->listOf(u,2*u+u+t-t+4,(u-t)*(u-1),t*u)
                Sinav.KPSS->listOf(108*u,6*u,5*u-4*(u-3),u+u+t-1)
            }
            val a=(i-1)%5+1
            val veri=if(i<=5) a+s.ordinal+1 else (9+a*2+s.ordinal*13)/3
            check(sorular.map{it.cevap.toInt()}==ilk+veri+anahtar[s.ordinal][i-1])
            for(q in sorular){
                check(ids.add(q.id)&&metinler.add(q.metin))
                check(q.secenek.toSet().size==if(s==Sinav.LGS)4 else 5)
                check(q.secenek.count{it==q.cevap}==1&&q.cozum.isNotBlank())
            }
        }
        check(ids.size==60)
    }
    check(Oturum.coz("LGS-11")==null && Oturum.coz("yks-0")==null)
    check(Oturum.net(Sinav.LGS,4,3)==3.0&&Oturum.net(Sinav.KPSS,3,4)==2.0)
    check(Oturum.sonuc(Sinav.LGS,5,1)=="4,67 net")
    check(Oturum.net(Sinav.YKS,0,6)==-1.5)
    for (s in Sinav.values()) {
        val banka = Banka.getir(s)
        check(Oturum.konular(s, emptySet()).isEmpty())
        check(Oturum.karma(emptyList()).isEmpty())
        val hepsi = Sinav.values().flatMap { Banka.getir(it) }.map { it.id }.toSet()
        val gruplar = Oturum.konular(s, hepsi)
        check(gruplar.flatten().toSet() == banka.toSet())
        check(gruplar.all { g -> g.all { it.konu == g.first().konu } })
        check(gruplar.zipWithNext().all { (a,b) -> a.size >= b.size })
        val karma = Oturum.karma(gruplar)
        check(karma.toSet().size == 6 && karma == gruplar.take(6).map { it.first() })
        val tek = gruplar.first().take(3)
        check(Oturum.karma(listOf(tek)) == tek)
        check(Oturum.karma(listOf(banka)).size == 6)
    }
    val tr = java.time.ZoneId.of("Europe/Istanbul")
    val gece = java.time.Instant.parse("2026-12-21T21:00:00Z").toEpochMilli()
    check(!Oturum.bugun(gece-1, gece, tr))
    check(Oturum.bugun(gece, gece+86399999, tr))
    check(!Oturum.bugun(gece, gece+86400000, tr))
    val gun = 86400000L
    val hafta = Oturum.hafta(listOf(gece - 7*gun to 99, gece - 6*gun to 2, gece - 1 to 3,
        gece to 6, gece + 1 to 4), gece + 1, tr)
    check(hafta.map { it.second } == listOf(2,0,0,0,0,3,10))
    check(Oturum.hafta(emptyList(), gece, tr).all { it.second == 0 })
    for ((soru, sonuc) in listOf("120’nin %25’i kaçtır?" to "30", "200'ün %12,5'i" to "25",
        "12 × 7 kaç eder?" to "84", "3x + 6 = 21" to "5", "x-3=-9" to "-6",
        "2,5 + 0,25" to "2,75", "4 - 9" to "-5", "6 ÷ 4" to "1,5", "0x+1=2" to "yok.",
        "1/3" to "≈ 0,333333", "10 / 0" to "tanımsızdır.", "3 x 8" to "24")) {
        check(HizliCozum.bul(soru)?.endsWith(sonuc) == true) { soru }
    }
    for (metin in listOf("", "Bir sınıfta 20 öğrenci var.", "Ali mi uzun?", "1 + 2 * 3",
        "4 2+1", "120’nin %25 fazlası kaç?", "2x + 1 = 3x")) check(HizliCozum.bul(metin) == null)
    check(HizliCozum.siralama("Ali, Ece’den uzun. Ece, Can’dan uzun. En kısa kim? Neden?") == null)
    check(HizliCozum.siralama("Ali Ece’den uzun. Ece Can’dan uzun. En kısa kim? Neden?")?.endsWith("Can.") == true)
    check(HizliCozum.siralama("Ayşe Efe’den kısa. Efe Oya’dan kısa. En uzun kim?")?.endsWith("Oya.") == true)
    check(HizliCozum.siralama("Ali Ece’den uzun. Can Ece’den uzun. En kısa kim?") == null)
    println("Cihazda cozum, kapsam disi sorular ve haftalik grafik OK")
    println("Konu gruplari, karma tekrar ve gun sinirlari OK")
    println("30 set, 180 soru, secenekler, benzersizlik, kod ve net testleri OK")
}
