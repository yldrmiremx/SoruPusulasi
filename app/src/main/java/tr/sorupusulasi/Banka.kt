package tr.sorupusulasi

enum class Sinav(val etiket:String) { LGS("LGS"), YKS("YKS • TYT"), KPSS("KPSS • Genel Yetenek") }
data class Soru(val id:String,val konu:String,val metin:String,val cevap:String,val secenek:List<String>,val cozum:String)

object Banka {
    fun getir(s:Sinav):List<Soru> = buildList {
        val boy = if(s==Sinav.LGS) 4 else 5
        fun ekle(k:String,m:String,c:String,yanlis:List<String>,a:String) {
            val kod = s.name+"-"+size
            val liste = (yanlis.distinct().filter { it!=c }.take(boy-1)+c).shuffled(kotlin.random.Random(kod.hashCode()))
            require(liste.size==boy) { kod }
            add(Soru(kod,k,m,c,liste,a))
        }
        fun sayi(k:String,m:String,c:Int,a:String,vararg y:Int){
            ekle(k,m,c.toString(),(y.toList()+listOf(c+1,c-1,c+2,c+3,c+5)).map{it.toString()},a)
        }
        for(i in 1..10){
            val n=i+s.ordinal*11
            val u=4+n
            val t=5+n%6
            when(s){
                Sinav.LGS -> {
                    sayi("Oran","Bir atölyede her 3 mavi boncuk için 5 beyaz boncuk kullanılıyor. Tüm boncuklar kullanıldığında beyazlar mavilerden ${2*u} fazla. Toplam kaç boncuk kullanıldı?",8*u,"Fark 2 paydır. Bir pay $u boncuk olduğuna göre toplam 8 × $u = ${8*u}.",3*u,5*u,10*u)
                    sayi("Geometri","Dikdörtgen bir okul bahçesinin alanı ${u*(u+3)} m², kısa kenarı $u m. Çevresinde $t m genişliğinde bir giriş açık bırakılacak. Kaç metre çit gerekir?",4*u+6-t,"Uzun kenar ${u+3} m. Çevre ${4*u+6} m. Giriş için $t m çıkarılır.",4*u+6,2*u+3,4*u+6+t)
                    sayi("Olasılık","Bir kutuda $u yeşil ve ${3*u} mor kart var. Rastgele çekilen bir kartın yeşil olma olasılığını 1/2 yapmak için kaç yeşil kart eklenmeli?",2*u,"İki rengin sayısı eşitlenmeli. ${3*u} − $u = ${2*u}.",u,3*u,4*u)
                    sayi("Üslü sayılar","Bir arşivde başlangıçta $u klasör bulunuyor. Her turda her klasörün bir kopyası daha oluşuyor. $t tur sonunda toplam kaç klasör olur?",u*(1 shl t),"Her turda sayı iki katına çıkar. $u × 2^$t = ${u*(1 shl t)}.",u*t,u*(1 shl (t-1)),u*(1 shl (t+1)))
                }
                Sinav.YKS -> {
                    sayi("Fonksiyon","Bir cihaz her girdiye f(x) = 2x + $t dönüşümünü uyguluyor. İki ardışık dönüşümün sonucu ${4*u+3*t} ise ilk girdi kaçtır?",u,"f(f(x)) = 4x + ${3*t}. Sonuçtan ${3*t} çıkarıp 4’e böleriz.",2*u+t,u+t,2*u,u-t)
                    sayi("Kümeler","Bir kulüpte ${2*u} kişi robotik, ${u+t} kişi tasarım etkinliğine katılıyor. $t kişi ikisine de, 4 kişi hiçbirine katılmıyor. Kulüpte kaç kişi var?",3*u+4,"Kesişim iki defa sayıldı. ${2*u} + ${u+t} − $t + 4 = ${3*u+4}.",3*u,3*u+t+4,3*u-4,3*u+t)
                    sayi("Sayma","Bir festivalde $u atölye var. Sabah ve öğleden sonra farklı iki atölyeye katılacak Ece, sabah açılmayan $t atölyeyi de dikkate alırsa kaç farklı program yapabilir? Öğleden sonra hepsi açık.",(u-t)*(u-1),"Sabah ${u-t}, öğleden sonra kalan ${u-1} seçenek var. Seçenek sayılarını çarparız.",u*(u-t),u*(u-1),(u-t)*(u-t),2*u-t)
                    sayi("Problemler","Bir tren $t saniyede bir direği, ${t+12} saniyede ${12*u} metrelik köprüyü tamamen geçiyor. Sabit hızla giden tren kaç metre uzunluğundadır?",u*t,"Ek 12 saniyede köprü uzunluğu kadar yol alır. Hız $u m/sn, tren uzunluğu $u × $t metredir.",12*u,u*(t+12),u,t*12)
                }
                Sinav.KPSS -> {
                    sayi("Yüzde","Bir kurumun ${100*u} TL olan bütçesi önce %20 artırılıp sonra yeni tutar %10 azaltılıyor. Son bütçe kaç TL olur?",108*u,"Başlangıç tutarı 1,20 × 0,90 = 1,08 ile çarpılır.",110*u,120*u,98*u,90*u)
                    sayi("İş gücü","Aynı hızda çalışan $t memur ${2*u} dosyayı 6 saatte inceliyor. Aynı koşullarda ${2*t} memur 9 saatte kaç dosya inceler?",6*u,"Personel 2 katına, süre 1,5 katına çıktı. İş miktarı 3 katına çıkar.",4*u,3*u,8*u,5*u)
                    sayi("Ortalama","Bir birimin 5 günlük ortalama başvuru sayısı $u. İlk dört günün ortalaması ${u-3} ise son gün kaç başvuru gelmiştir?",u+12,"Beş günlük toplam ${5*u}, ilk dört günün toplamı ${4*(u-3)}. Aradaki fark ${u+12}.",u+3,u-3,u+15,u)
                    sayi("Sıralama","Bir aday başarı listesinde baştan $u. sırada, sondan ${u+t}. sıradadır. Eşit puan yoksa listede kaç aday bulunur?",2*u+t-1,"Aday iki kez sayıldığı için iki sıra numarasının toplamından 1 çıkarılır.",2*u+t,2*u+t+1,2*u-1,u+t)
                }
            }
        }
        for(i in 1..5){
            val n=10+i*2+s.ordinal*13
            val fark=i+s.ordinal+1
            val ad=listOf("Kuzey","Çınar","Güneş","Ufuk","Deniz")[i-1]
            sayi("Veri yorumlama","$ad kütüphanesi • Ödünç alınan kitaplar\n\nPazartesi: $n roman, ${n+6} bilim\nSalı: ${n+3+fark} roman, ${n-3} bilim\n\nİki günün toplamında roman sayısı bilim kitabı sayısından kaç fazladır?",fark,"Roman toplamı ${2*n+3+fark}, bilim toplamı ${2*n+3}. Fark $fark.",2,3,8,11)
            sayi("Mantık","$ad sergisinde $n tablo tek sırada. Bir portrenin solundaki tablo sayısı sağındakinin iki katından ${(n-1)%3} fazla. Portrenin sağında kaç tablo vardır?",(n-1)/3,"Portreyi çıkarınca ${n-1} tablo kalır. Fazlalığı çıkarıp üç eşit paya böleriz.",n/2,n/2+1,n/2+2,n/2-1)
        }
        val bas=s.ordinal*10
        for ((metin,cevap,aciklama) in yorumlar.subList(bas,bas+10)){
            val adim=maxOf(1,cevap/6)
            sayi("Akıl yürütme",metin,cevap,aciklama,cevap-adim,cevap+adim,cevap-2*adim,cevap+2*adim)
        }
    }
}
