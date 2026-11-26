package xuganquan.app.recordtodaydid

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase


object MySQLite {

    private lateinit var mydb:SQLiteDatabase
    private var dbIsValid=false
    const val C_main_table_name="recordtodaydidmain"

    private fun makeTableName(): String {
        return String.format("t_%d", System.currentTimeMillis())
    }

    fun OpenDB():Boolean{
        if(!dbIsValid) {
            mydb = MyApplication.appContext.openOrCreateDatabase( MyApplication.appDBPath, Context.MODE_PRIVATE, null)
            dbIsValid=mydb.isOpen
        }
        return dbIsValid
    }


    fun createMainList(){
        var sql= "CREATE TABLE IF NOT EXISTS [$C_main_table_name](" +
                "[title] TEXT(255) PRIMARY KEY ON CONFLICT REPLACE NOT NULL DEFAULT 'title'," +
                "[number] INTEGER NOT NULL DEFAULT 1,"+
                "[tablename] TEXT(255) NOT NULL DEFAULT 't_1');"
        try {
             mydb.execSQL(sql)
        } catch (_: Exception) {}
    }

    fun selectMainList(mainlist:MutableList<DC_mainlist>): Int {
        val sql= "SELECT * FROM [$C_main_table_name];"
        var ret=0
        try {
            val cursor= mydb.rawQuery(sql,null)
            ret=cursor.count
            for(i in 0 until cursor.count){
                cursor.moveToNext() //!!!!!!!!!!!NEXT
                val record=DC_mainlist("title",1,makeTableName())
                record.title = cursor.getString(0)
                record.number=cursor.getInt(1)
                record.tableName=cursor.getString(2)
                mainlist.add(record)
            }
            cursor.close()
        } catch (_: Exception) {
            ret=0
        }
        return ret
    }

    fun insertMainList(title:String,number:Int,item:DC_select_item){
        item.tableName=makeTableName()
        val tablename= item.tableName
        val sql= "INSERT INTO [$C_main_table_name] VALUES ('$title', $number,'$tablename');"
        try {
            mydb.execSQL(sql)
        } catch (_: Exception) {}
    }

    fun checkMainList(title:String,item:DC_select_item):Int{
        val sql= "SELECT * FROM [$C_main_table_name] WHERE [title]='$title';"
        var ret=0
        try {
            val cursor= mydb.rawQuery(sql,null)
            ret=cursor.count
            if(cursor.count>0){
                cursor.moveToNext()
                item.tableName=cursor.getString(2)
            }
            cursor.close()
        } catch (_: Exception) {}
        return ret
    }

    fun deleteMainList(title:String){
        val sql= "DELETE FROM [$C_main_table_name] WHERE title='$title';"
        try {
            mydb.execSQL(sql)
        } catch (_: Exception) {}
    }

    fun updateMainList(oldtitle:String,newtitle:String,number:Int){
        val sql= "UPDATE [$C_main_table_name] SET title = '$newtitle', number =$number WHERE title = '$oldtitle';"
        try {
            mydb.execSQL(sql)
        } catch (_: Exception) {}
    }

    ///////////////////////////////////////////////////////////////////
    fun createRecordTable(tablename:String,countColumns:Int){
        var sql= StringBuilder()
        sql.append("CREATE TABLE IF NOT EXISTS [$tablename]([thedate] TEXT(20) PRIMARY KEY ON CONFLICT REPLACE NOT NULL DEFAULT '20240815',")
        for (i in 0 until countColumns){
            sql.append("[c$i] INTEGER NOT NULL DEFAULT 0,")
        }
        sql.append("[thelasttime] TEXT(20),")
        sql.append("[thelastindex] INTEGER NOT NULL DEFAULT -1 );")
        try{
            mydb.execSQL(sql.toString())
        } catch (_: Exception) {}
    }

    fun deleteTable(tablename:String){
        var sql= "DROP TABLE IF EXISTS [$tablename]"
        try {
            mydb.execSQL(sql)
        } catch (_: Exception) {}
    }


    fun selectRecord(tablename:String,datestr: String,record:DC_record): Int{
        val sql= "SELECT * FROM [$tablename] WHERE [thedate]='$datestr';"
        var ret=0
        try {
            val cursor= mydb.rawQuery(sql,null)
            ret=cursor.count
            if(cursor.count>0){
                cursor.moveToNext() //!!!!!!!!!!!NEXT
                //record.dateStr=cursor.getString(0)
                for (i in 1 until cursor.columnCount-2){
                    val value=cursor.getInt(i)
                    record.countArray.add(value)
                }
                record.lasttimeStr=cursor.getString(cursor.columnCount-2)
                record.indexInt=cursor.getInt(cursor.columnCount-1)
            }
            cursor.close()
        } catch (_: Exception) {

        }
        return ret
    }

    fun checkRecordList(tablename:String,datestr: String):Int{
        val sql= "SELECT * FROM [$tablename] WHERE [thedate]='$datestr';"
        var ret=0
        try {
            val cursor= mydb.rawQuery(sql,null)
            ret=cursor.count
            cursor.close()
        } catch (_: Exception) {}
        return ret
    }
    fun insertRecord(tablename:String,datestr:String,counts:MutableList<Int>,timeString: String,indexInt:Int):Long{
        var ret=-1L
        val values=ContentValues()
        values.put("thedate",datestr)
        for (i in 0 until counts.size ){
            values.put("c$i",counts[i])
        }
        values.put("thelasttime",timeString)
        values.put("thelastindex",indexInt)
        try {
            ret=mydb.insert(tablename,null,values)
        } catch (_: Exception) {}
        return ret
    }

    fun updateRecord(tablename:String,datestr: String,counts:MutableList<Int>,timeString: String,indexInt:Int){
        val values=ContentValues()
        values.put("thedate",datestr)
        for (i in 0 until counts.size ){
            values.put("c$i",counts[i])
        }
        values.put("thelasttime",timeString)
        values.put("thelastindex",indexInt)
        try {
            mydb.update(tablename,values,"thedate=?",arrayOf(datestr))
        } catch (_: Exception) {}
    }


    fun closeDB() {
        dbIsValid=false
        mydb.close()
    }
}
















