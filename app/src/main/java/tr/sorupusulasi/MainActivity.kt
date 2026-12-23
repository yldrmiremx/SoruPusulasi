@file:Suppress("DEPRECATION")
package tr.sorupusulasi

import android.app.*
import android.content.*
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.os.*
import android.view.*
import android.widget.*

open class Sayfa:Activity(){
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        setContentView(R.layout.activity_main)
        val root=findViewById<FrameLayout>(R.id.main)
        if(Build.VERSION.SDK_INT>=30){
            window.setDecorFitsSystemWindows(false)
            val stil=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(stil,stil)
            root.setOnApplyWindowInsetsListener{v,i->
                val a=i.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or WindowInsets.Type.ime())
                v.setPadding(a.left,a.top,a.right,a.bottom);i
            }
        }
    }
}
class MainActivity:Sayfa(){
    private var izinSonucu: ((Boolean) -> Unit)? = null

    @android.annotation.TargetApi(37)
    fun yerelIzin(sonuc: (Boolean) -> Unit) {
        izinSonucu = sonuc
        requestPermissions(arrayOf(android.Manifest.permission.ACCESS_LOCAL_NETWORK), 37)
    }

    override fun onRequestPermissionsResult(kod: Int, izinler: Array<out String>, durum: IntArray) {
        super.onRequestPermissionsResult(kod, izinler, durum)
        if (kod == 37) {
            izinSonucu?.invoke(durum.firstOrNull() == android.content.pm.PackageManager.PERMISSION_GRANTED)
            izinSonucu = null
        }
    }
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        if(state==null) fragmentManager.beginTransaction().replace(R.id.main,Calisma(),"ders").commit()
        if(Build.VERSION.SDK_INT>=33){
            onBackInvokedDispatcher.registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT
            ){ if(!geriDon()) finish() }
        }
    }
    private fun geriDon()=(fragmentManager.findFragmentByTag("ders") as? Calisma)?.geri()==true
    override fun onKeyUp(keyCode:Int,event:KeyEvent):Boolean{
        if(Build.VERSION.SDK_INT<33 && keyCode==KeyEvent.KEYCODE_BACK && !event.isCanceled && geriDon()) return true
        return super.onKeyUp(keyCode,event)
    }
}

const val LAC="#14284C"
const val YESIL="#006959"
const val GRI="#50637E"
const val BEYAZ="#FFFFFF"
const val MINT="#BCF6E7"
const val MOR="#5444CA"
fun View.dp(x:Int)=(resources.displayMetrics.density*x).toInt()
fun View.kutu(renk:String,r:Int=18){
    background=GradientDrawable().apply{setColor(Color.parseColor(renk));cornerRadius=dp(r).toFloat()}
}
fun LinearLayout.yazi(m:String,boy:Int=16,renk:String=LAC,kalin:Boolean=false):TextView{
    val t=TextView(context)
    t.text=m;t.textSize=boy.toFloat();t.setTextColor(Color.parseColor(renk))
    if(kalin)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD)
    t.setLineSpacing(dp(3).toFloat(),1f)
    t.setPadding(0,dp(6),0,dp(6));addView(t)
    return t
}
fun LinearLayout.eylem(m:String,zemin:String=BEYAZ,renk:String=LAC,fn:()->Unit):Button{
    val b=Button(context)
    b.text=m;b.isAllCaps=false;b.textSize=16f;b.setTextColor(Color.parseColor(renk))
    b.kutu(zemin,15);b.setPadding(dp(13),dp(13),dp(13),dp(13))
    b.setOnClickListener{fn()}
    val yatay=orientation==LinearLayout.HORIZONTAL
    addView(b,LinearLayout.LayoutParams(if(yatay)0 else -1,-2,if(yatay)1f else 0f).apply{setMargins(0,dp(8),if(yatay)dp(4) else 0,dp(4))})
    return b
}
fun LinearLayout.grup(arkaplan:String?=null,yatay:Boolean=false):LinearLayout{
    val v=LinearLayout(context)
    v.orientation=if(yatay)LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
    if(arkaplan!=null){v.kutu(arkaplan,23);val p=dp(18);v.setPadding(p,p,p,p)}
    addView(v,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(8),0,dp(8))})
    return v
}
class Calisma:Fragment(){
    private lateinit var db:Kayit
    private lateinit var alan:LinearLayout
    private lateinit var kaydir:ScrollView
    private lateinit var sinav:Sinav
    private var sayfa="ana"
    private var kod=""
    private var sorular=listOf<Soru>()
    private var yanit=arrayListOf<String>()
    private var indeks=0
    private val tercih get()=activity!!.getSharedPreferences("tercih",0)
    override fun onCreateView(inflater:LayoutInflater,container:ViewGroup?,state:Bundle?):View{
        val c=activity!!
        db=Kayit(c)
        kaydir=ScrollView(c)
        alan=LinearLayout(c).apply{orientation=LinearLayout.VERTICAL;val p=dp(19);setPadding(p,p,p,p)}
        kaydir.addView(alan)
        sinav=Sinav.valueOf(state?.getString("sinav")?:tercih.getString("sinav","LGS")!!)
        if(state!=null){
            sayfa=state.getString("sayfa","ana")
            kod=state.getString("kod","")
            indeks=state.getInt("i")
            yanit=state.getStringArrayList("yanit")?:arrayListOf()
            val ids=state.getStringArrayList("ids").orEmpty()
            val banka=Banka.getir(sinav).associateBy{it.id}
            sorular=ids.mapNotNull{banka[it]}
        }else{
            val gelen=Oturum.coz(c.intent.data?.lastPathSegment.orEmpty())
            if(gelen!=null){sinav=gelen.first;basla(gelen.second);return kaydir}
        }
        ciz()
        return kaydir
    }
    override fun onSaveInstanceState(out:Bundle){
        super.onSaveInstanceState(out)
        out.putString("sinav",sinav.name);out.putString("sayfa",sayfa);out.putString("kod",kod)
        out.putInt("i",indeks);out.putStringArrayList("yanit",yanit)
        out.putStringArrayList("ids",ArrayList(sorular.map{it.id}))
    }
    override fun onDestroyView(){db.close();super.onDestroyView()}
    fun geri():Boolean{
        if(sayfa=="ana")return false
        if(sayfa=="soru")AlertDialog.Builder(activity!!).setTitle("Denemeden çıkılsın mı?")
            .setMessage("Yarım kalan deneme kaydedilmeyecek.").setNegativeButton("Devam et",null)
            .setPositiveButton("Çık"){_,_->git("ana")}.show()
        else git("ana")
        return true
    }
    private fun git(ad:String){sayfa=ad;ciz()}
    private fun basla(no:Int){
        kod=Oturum.kod(sinav,no)
        sorular=Oturum.set(sinav,no);yenile()
    }
    private fun yenile(){indeks=0;yanit=arrayListOf();git("soru")}
    private fun paylas(no:Int){
        startActivity(Intent(activity,KodActivity::class.java).putExtra("kod",Oturum.kod(sinav,no)))
    }
    private fun ciz(){
        alan.removeAllViews()
        alan.yazi("◈   Soru Pusulası",21,LAC,true)
        if(sayfa!="ana")alan.eylem("‹   Ana sayfa","#E3EAF4"){geri()}
        when(sayfa){
            "ana"->ana()
            "soru"->soru()
            "sonuc"->sonuc()
            "liste"->liste()
            "defter"->defter()
            "gecmis"->gecmis()
            "favori"->favoriler()
        }
        if(sayfa!="soru" || yanit.size<=indeks) kaydir.post{kaydir.scrollTo(0,0)}
    }
    private fun ana()=with(alan){
        val sec=grup(yatay=true)
        for(s in Sinav.values())sec.eylem(s.name,if(s==sinav)LAC else BEYAZ,if(s==sinav)BEYAZ else LAC){
            sinav=s;tercih.edit().putString("sinav",s.name).apply();ciz()
        }
        val kayit=db.gecmis(sinav)
        val tum=kayit.map{it.kod}.toSet()
        val kalan=(1..10).filter{Oturum.kod(sinav,it) !in tum}
        val no=kalan.firstOrNull()?:1
        val hataSayisi = Oturum.konular(sinav, db.hatalar()).sumOf { it.size }
        val kart=grup(LAC)
        kart.yazi(sinav.etiket+"   /   SAYISAL",13,MINT,true)
        kart.yazi(if(kalan.isEmpty())"Tüm setler bitti!" else "Mini deneme $no",27,BEYAZ,true)
        kart.yazi("6 soru  •  Her yanıttan sonra çözüm",15,BEYAZ)
        val bar=ProgressBar(alan.context,null,android.R.attr.progressBarStyleHorizontal)
        bar.max=10;bar.progress=10-kalan.size;bar.progressTintList=android.content.res.ColorStateList.valueOf(Color.parseColor(MINT))
        kart.addView(bar,LinearLayout.LayoutParams(-1,dp(18)))
        kart.yazi("${10-kalan.size} / 10 set tamamlandı",14,MINT)
        kart.eylem(if(kalan.isEmpty())"Baştan çöz   →" else "Denemeye başla   →",MINT){basla(no)}
        eylem("Öğretmene sor  ·  Kendi sorunu yaz",MOR,BEYAZ){ kendiSorun(context) }
        val kisayol = grup(yatay = true)
        kisayol.eylem("★  Favoriler  ·  " + favoriListe().size, "#FFF0CF") { git("favori") }
        kisayol.eylem("Son 7 gün", "#D9F2ED", YESIL) { git("gecmis") }
        val son=kayit.firstOrNull()
        yazi(if(son==null)"Bugün nereden başlamak istersin?" else "Son çalışma   •   ${son.d} doğru   •   ${son.y} yanlış",16,GRI,true)
        gunlukHedef(kayit)
        eylem("Yanlış defterim   ·   ${hataSayisi} soru","#FFE8CE"){ git("defter") }
        eylem("Tüm setler ve QR paylaşımı"){git("liste")}
        eylem("Çalışma geçmişim"){git("gecmis")}
        yazi("Arkadaşının denemesini aç",16,LAC,true)
        val giris=EditText(context).apply{hint="Örn. YKS-3";setSingleLine();setTextColor(Color.parseColor(LAC))}
        addView(giris)
        eylem("Kodla başla",MOR,BEYAZ){
            val x=Oturum.coz(giris.text.toString())
            if(x==null)giris.error="LGS, YKS veya KPSS ve 1–10 arasında set gir."
            else{sinav=x.first;basla(x.second)}
        }
        Unit
    }
    private fun gunlukHedef(kayit: List<Kayit.Sonuc>) {
        val anahtar = "hedef-" + sinav.name
        val hedef = tercih.getInt(anahtar, 12)
        val simdi = System.currentTimeMillis()
        val bolge = java.time.ZoneId.systemDefault()
        val sayi = kayit.filter { Oturum.bugun(it.zaman, simdi, bolge) }.sumOf { it.d + it.y }
        val kart = alan.grup(BEYAZ)
        kart.yazi("Bugün  ·  ${sinav.name}     $sayi / $hedef soru", 17, LAC, true)
        val bar = ProgressBar(alan.context, null, android.R.attr.progressBarStyleHorizontal)
        bar.max = hedef
        bar.progress = sayi.coerceAtMost(hedef)
        bar.progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor(YESIL))
        kart.addView(bar, LinearLayout.LayoutParams(-1, alan.dp(16)))
        kart.yazi(if (sayi >= hedef) "Günlük hedefini tamamladın!" else "Hedefine ${hedef-sayi} soru kaldı.", 15, YESIL, true)
        kart.eylem("Hedefi değiştir", "#E3EAF4") {
            val secenekler = listOf(6, 12, 18, 30)
            val adlar = secenekler.map { "$it soru" }.toTypedArray()
            AlertDialog.Builder(activity!!).setTitle("${sinav.name} günlük hedefi")
                .setSingleChoiceItems(adlar, secenekler.indexOf(hedef)) { pencere, i ->
                    tercih.edit().putInt(anahtar, secenekler[i]).apply()
                    pencere.dismiss()
                    ciz()
                }.setNegativeButton("Vazgeç", null).show()
        }
    }

    private fun defter() {
        val gruplar = Oturum.konular(sinav, db.hatalar())
        alan.yazi("Yanlış defterim  ·  ${sinav.name}", 23, LAC, true)
        if (gruplar.isEmpty()) {
            alan.yazi("Tekrar edilecek yanlışın yok. Tamamladığın denemelerdeki yanlışlar burada görünecek.")
            return
        }
        fun tekrar(ad: String, liste: List<Soru>) {
            kod = "${sinav.name}-Tekrar · $ad"
            sorular = liste.take(6)
            yenile()
        }
        val karma = Oturum.karma(gruplar)
        alan.yazi("Konular en çok yanlışın kalandan başlayarak sıralanır. Turu tamamladığında doğru çözdüklerin defterden çıkar.", 15, GRI)
        alan.eylem("Karma tekrar  ·  ${karma.size} soru", MOR, BEYAZ) { tekrar("Karma", karma) }
        for (grup in gruplar) {
            val konu = grup.first().konu
            val kart = alan.grup(BEYAZ)
            kart.yazi("$konu  ·  ${grup.size} yanlış", 17, LAC, true)
            kart.eylem("${minOf(6, grup.size)} soru çöz   →", MINT) { tekrar(konu, grup) }
        }
    }

    private fun favoriListe(): List<Soru> {
        val ids = tercih.getStringSet("favoriler-" + sinav.name, emptySet()).orEmpty()
        return Banka.getir(sinav).filter { it.id in ids }
    }

    private fun favoriDegistir(q: Soru): Boolean {
        val ad = "favoriler-" + sinav.name
        val ids = tercih.getStringSet(ad, emptySet()).orEmpty().toMutableSet()
        if (!ids.add(q.id)) ids.remove(q.id)
        tercih.edit().putStringSet(ad, ids).apply()
        return q.id in ids
    }

    private fun favoriler() {
        val liste = favoriListe()
        alan.yazi("Favorilerim  ·  " + sinav.name, 23, LAC, true)
        if (liste.isEmpty()) {
            alan.yazi("Bir denemede ☆ Favorilere ekle düğmesine dokun. İşaretlediğin soruları buradan tekrar çözebilirsin.", 16, GRI)
            alan.eylem("Deneme seç", MOR, BEYAZ) { git("liste") }
            return
        }
        fun tur(secim: List<Soru>) {
            kod = sinav.name + "-Favoriler"
            sorular = secim
            yenile()
        }
        alan.yazi("Tekrarların günlük hedefine eklenir. Doğru çözsen de yıldızlı soruların burada kalır.", 15, GRI)
        alan.eylem("Karma tur  ·  " + minOf(6, liste.size) + " soru", MOR, BEYAZ) {
            tur(liste.shuffled().take(6))
        }
        for (q in liste) {
            val kart = alan.grup(BEYAZ)
            kart.yazi(q.konu, 15, MOR, true)
            kart.yazi(q.metin)
            val alt = kart.grup(yatay = true)
            alt.eylem("Çöz", MINT) { tur(listOf(q)) }
            alt.eylem("★  Çıkar", "#FFF0CF") { favoriDegistir(q); ciz() }
        }
    }

    private fun liste(){
        alan.yazi("Deneme seç",24,LAC,true)
        val biten=db.gecmis(sinav).map{it.kod}.toSet()
        for(i in 1..10){
            val ad=Oturum.kod(sinav,i)
            val satir=alan.grup(yatay=true)
            satir.eylem(ad+if(ad in biten)"   ✓" else ""){basla(i)}
            satir.eylem("QR paylaş",MINT){paylas(i)}
        }
    }
    private fun soru(){
        val q=sorular[indeks]
        val cevap=yanit.getOrNull(indeks)
        alan.yazi("$kod    /    ${indeks+1} / ${sorular.size}    •    ${q.konu}",14,MOR,true)
        alan.grup(BEYAZ).yazi(q.metin,18,LAC,true)
        q.secenek.forEachIndexed{i,v->
            val renk=when{cevap==null->BEYAZ;v==q.cevap->MINT;v==cevap->"#FFD8D7";else->"#E5EBF3"}
            val isaret=when{cevap==null->"";v==q.cevap->"   ✓";v==cevap->"   ✕";else->""}
            alan.eylem("${'A'+i}     $v$isaret",renk){
                if(yanit.size==indeks){yanit.add(v);ciz()}
            }.apply{gravity=Gravity.START or Gravity.CENTER_VERTICAL;isClickable=cevap==null}
        }
        val yildiz = alan.eylem("", "#FFF0CF") {}
        fun isaretle(secili: Boolean) {
            yildiz.text = if (secili) "★  Favorilerden çıkar" else "☆  Favorilere ekle"
        }
        isaretle(favoriListe().any { it.id == q.id })
        yildiz.setOnClickListener { isaretle(favoriDegistir(q)) }
        if(cevap==null){
            alan.eylem("İpucu al",MINT){
                android.app.AlertDialog.Builder(alan.context)
                    .setTitle(q.konu).setMessage(ipucu(q.konu))
                    .setPositiveButton("Soruyu çöz",null).show()
            }
        }else{
            val kart=alan.grup(if(cevap==q.cevap)MINT else "#FFE9D3")
            kart.yazi(if(cevap==q.cevap)"Doğru!" else "Doğru yanıt • ${q.cevap}",17,LAC,true)
            kart.yazi(q.cozum)
            alan.eylem("Yapay zekâ öğretmenine sor",MOR,BEYAZ){
                ogretmen(alan.context,q,cevap)
            }
            alan.eylem(if(indeks==sorular.lastIndex)"Sonucumu gör" else "Sonraki soru   →",LAC,BEYAZ){
                if(indeks==sorular.lastIndex){db.bitir(kod,sorular,yanit);git("sonuc")}
                else{indeks++;ciz()}
            }
            kaydir.post{kaydir.fullScroll(View.FOCUS_DOWN)}
        }
    }
    private fun sonuc(){
        val d=sorular.indices.count{yanit[it]==sorular[it].cevap}
        val y=sorular.size-d
        val k=alan.grup(LAC)
        k.yazi("$kod   •   Sonucun",16,MINT,true)
        k.yazi(Oturum.sonuc(sinav,d,y),32,BEYAZ,true)
        k.yazi("$d doğru   /   $y yanlış",17,BEYAZ)
        alan.yazi("Her ${if(sinav==Sinav.LGS)3 else 4} yanlış 1 doğruyu götürür. Bu bir alıştırma netidir.",14,GRI)
        if (y > 0) alan.eylem("Yanlışlarımı çalış", "#FFE8CE") { git("defter") }
        alan.eylem("Yeni çalışma",MOR,BEYAZ){git("ana")}
        val hatalar=sorular.filterIndexed{i,q->yanit[i]!=q.cevap}
            .groupingBy{it.konu}.eachCount().entries.sortedByDescending{it.value}
        if(hatalar.isNotEmpty()){
            val analiz=alan.grup(MINT)
            analiz.yazi("Tekrar önerisi",17,LAC,true)
            analiz.yazi(hatalar.joinToString("  •  "){"${it.key} (${it.value} yanlış)"})
            analiz.yazi("Önce ${hatalar.first().key} konusunu çalış. "+ipucu(hatalar.first().key))
        }
        sorular.forEachIndexed{i,q->
            val kart=alan.grup(BEYAZ)
            kart.yazi("${i+1} • ${q.konu}   ${if(yanit[i]==q.cevap)"✓" else "✕"}",16,YESIL,true)
            kart.yazi("Yanıtın ${yanit[i]}  /  Doğru ${q.cevap}")
            kart.yazi(q.cozum,15,GRI)
        }
    }
    private fun gecmis(){
        val liste=db.gecmis(sinav)
        alan.yazi("Çalışma geçmişim",24,LAC,true)
        val hafta = Oturum.hafta(liste.map { it.zaman to (it.d + it.y) },
            System.currentTimeMillis(), java.time.ZoneId.systemDefault())
        val kart = alan.grup(LAC)
        kart.yazi("Son 7 gün  ·  " + sinav.name, 15, MINT, true)
        val toplam = hafta.sumOf { it.second }
        val aktif = hafta.count { it.second > 0 }
        kart.yazi("$toplam soru   ·   $aktif gün çalışma", 20, BEYAZ, true)
        val satir = kart.grup(yatay = true)
        val tavan = maxOf(1, hafta.maxOf { it.second })
        val gunler = listOf("Pzt","Sal","Çar","Per","Cum","Cmt","Paz")
        for ((tarih, adet) in hafta) {
            val sutun = LinearLayout(alan.context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL or Gravity.BOTTOM
            }
            satir.addView(sutun, LinearLayout.LayoutParams(0, alan.dp(138), 1f))
            sutun.yazi(adet.toString(), 13, BEYAZ, true).gravity = Gravity.CENTER
            val cubuk = View(alan.context)
            cubuk.kutu(if (adet == 0) "#526689" else MINT, 5)
            sutun.addView(cubuk, LinearLayout.LayoutParams(alan.dp(17), alan.dp(4 + 62 * adet / tavan)))
            sutun.yazi(gunler[tarih.dayOfWeek.value - 1], 12, MINT, true).gravity = Gravity.CENTER
        }
        kart.yazi("Bugün dahil tamamlanan turlardaki soru sayısı", 13, BEYAZ)
        if(liste.isEmpty()){alan.yazi("İlk denemeni tamamladığında sonuçların burada görünecek.");return}
        val oran=liste.map{100.0*it.d/(it.d+it.y)}.average()
        alan.yazi("Ortalama doğruluk  %%%.0f".format(oran),17,YESIL,true)
        val tarih=java.text.SimpleDateFormat("dd MMM • HH:mm",java.util.Locale.forLanguageTag("tr-TR"))
        for(r in liste){
            val k=alan.grup(BEYAZ)
            k.yazi(r.kod+"    "+tarih.format(java.util.Date(r.zaman)),15,GRI)
            k.yazi("${r.d} doğru  ·  ${r.y} yanlış  ·  "+Oturum.sonuc(sinav,r.d,r.y),17,LAC,true)
        }
    }
}
