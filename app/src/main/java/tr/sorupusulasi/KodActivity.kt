@file:Suppress("DEPRECATION")
package tr.sorupusulasi

import android.os.Bundle
import android.content.Intent
import android.graphics.*
import android.widget.*

class KodActivity:Sayfa(){
    private lateinit var kod:String
    private lateinit var resim:Bitmap
    override fun onCreate(state:Bundle?){
        super.onCreate(state)
        kod=state?.getString("kod")?:intent.getStringExtra("kod")?:"LGS-1"
        if(Oturum.coz(kod)==null){finish();return}
        val ana=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;val p=dp(20);setPadding(p,p,p,p)}
        val scroll=ScrollView(this);scroll.addView(ana)
        findViewById<FrameLayout>(R.id.main).addView(scroll)
        ana.eylem("‹   Setlere dön"){finish()}
        ana.yazi("Birlikte çözün",26,LAC,true)
        ana.yazi("Kamerayla okut veya ana sayfadaki kod alanına bu kodu yaz. İkiniz de aynı altı soruyu görürsünüz.",16,GRI)
        val kart=ana.grup("#FFFFFF")
        kart.yazi(kod,25,MOR,true).gravity=android.view.Gravity.CENTER
        resim=assets.open("qr/$kod.png").use{BitmapFactory.decodeStream(it)}!!
        val g=ImageView(this)
        g.setImageBitmap(resim);g.contentDescription="Deneme kodu $kod"
        kart.addView(g,LinearLayout.LayoutParams(-1,g.dp(240)))
        ana.eylem("QR görselini kaydet",LAC,BEYAZ){
            val sec=Intent(Intent.ACTION_CREATE_DOCUMENT).apply{
                addCategory(Intent.CATEGORY_OPENABLE);type="image/png";putExtra(Intent.EXTRA_TITLE,"$kod.png")
            }
            try{startActivityForResult(sec,10)}catch(e:android.content.ActivityNotFoundException){bildir("Dosya seçici bulunamadı.")}
        }
        ana.eylem("Kodu paylaş",MINT){
            val gonder=Intent(Intent.ACTION_SEND).apply{type="text/plain";putExtra(Intent.EXTRA_TEXT,"Soru Pusulası • $kod\nsorupusulasi://set/$kod")}
            startActivity(Intent.createChooser(gonder,"Denemeyi paylaş"))
        }
    }
    private fun bildir(m:String)=Toast.makeText(this,m,Toast.LENGTH_LONG).show()
    override fun onSaveInstanceState(out:Bundle){super.onSaveInstanceState(out);out.putString("kod",kod)}
    override fun onActivityResult(request:Int,result:Int,data:Intent?){
        super.onActivityResult(request,result,data)
        if(request!=10||result!=RESULT_OK)return
        val uri=data?.data?:return
        try{
            check(contentResolver.openOutputStream(uri)?.use{resim.compress(Bitmap.CompressFormat.PNG,100,it)}==true)
            bildir("QR kaydedildi.")
        }catch(e:Exception){bildir("Görsel kaydedilemedi.")}
    }
}
