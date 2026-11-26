package xuganquan.app.recordtodaydid
import android.app.Application
import android.content.Context


class MyApplication: Application() {
    companion object{
        lateinit var appContext:Context
        lateinit var appDBPath:String
    }
    override fun onCreate() {
        super.onCreate()
        appContext=applicationContext
        appDBPath=String.format("%s/%s",applicationContext.filesDir,MyConst.C_db_name)

    }

}