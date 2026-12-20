package tr.sorupusulasi
fun main(){
    val metinler=mutableSetOf<String>()
    for(s in Sinav.values()){
        val ids=mutableSetOf<String>()
        for(i in 1..10){
            check(Oturum.coz(Oturum.kod(s,i))==s to i)
            val sorular=Oturum.set(s,i)
            check(sorular.size==6)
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
    println("30 set, 180 soru, secenekler, benzersizlik, kod ve net testleri OK")
}
