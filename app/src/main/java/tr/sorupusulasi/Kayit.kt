package tr.sorupusulasi

import android.content.Context
import android.database.sqlite.*

class Kayit(c:Context):SQLiteOpenHelper(c,"calisma.db",null,1){
    override fun onCreate(db:SQLiteDatabase){
        db.execSQL("CREATE TABLE deneme(kod TEXT, dogru INTEGER, yanlis INTEGER, tarih INTEGER)")
        db.execSQL("CREATE TABLE hata(id TEXT PRIMARY KEY)")
    }
    override fun onUpgrade(db:SQLiteDatabase, eski:Int, yeni:Int) {}
    fun hatalar():Set<String> = readableDatabase.rawQuery("SELECT id FROM hata",null).use {
        val sonuc=mutableSetOf<String>()
        while(it.moveToNext()) sonuc.add(it.getString(0))
        sonuc
    }
    fun bitir(kod:String,sorular:List<Soru>,yanit:List<String>){
        val db=writableDatabase
        db.beginTransaction()
        try{
            var d=0
            sorular.forEachIndexed { i,q ->
                if(q.cevap==yanit[i]){
                    d++
                    db.delete("hata","id=?",arrayOf(q.id))
                }else db.execSQL("INSERT OR IGNORE INTO hata VALUES(?)",arrayOf(q.id))
            }
            db.execSQL("INSERT INTO deneme VALUES(?,?,?,?)",arrayOf<Any>(kod,d,sorular.size-d,System.currentTimeMillis()))
            db.setTransactionSuccessful()
        }finally{db.endTransaction()}
    }
    data class Sonuc(val kod:String,val d:Int,val y:Int,val zaman:Long)
    fun gecmis(s:Sinav):List<Sonuc> = readableDatabase.rawQuery("SELECT * FROM deneme WHERE kod LIKE ? ORDER BY tarih DESC",arrayOf(s.name+"-%")).use {
        val liste=mutableListOf<Sonuc>()
        while(it.moveToNext()) liste.add(Sonuc(it.getString(0),it.getInt(1),it.getInt(2),it.getLong(3)))
        liste
    }
}

