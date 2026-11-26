package xuganquan.app.recordtodaydid


import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint


object MyConfig{
    const val C_language="language"
    const val C_run_version="run_version"
    const val C_update_auto_enable="update_auto_enable"
    const val C_update_auto_last_time="update_auto_last_time"

    val theData=OptionData()

    private lateinit var mysp:SharedPreferences

    fun initialContext(context: Context){
        mysp=context.getSharedPreferences(MyConst.C_preference_name,
            MODE_PRIVATE)
    }

    fun saveAllConfig() {
        with(mysp.edit()){
            putString(C_language, theData.language)
            putLong(C_run_version, theData.run_version)
            putBoolean(C_update_auto_enable, theData.update_auto_enable)
            putLong(C_update_auto_last_time, theData.update_auto_last_time)

            commit()
        }
    }


    fun loadAllConfig() {
        //加载配置
        theData.language = mysp.getString(C_language, "sys").toString()
        theData.run_version = mysp.getLong(C_run_version, 0)
        theData.update_auto_enable=mysp.getBoolean(C_update_auto_enable,false)
        theData.update_auto_last_time=mysp.getLong(C_update_auto_last_time,0L)

    }

    operator fun <T: Comparable<T>> set(str: String, value: T )=with(mysp.edit()){
        //利用with函数定义临时的命名空间
        when (value) {
            is Int -> putInt(str, value)
            is String-> putString(str, value)
            is Long-> putLong(str, value)
            is Boolean -> putBoolean(str, value)
            else-> putString(str, value.toString())
        }.commit()

    }

    fun checkAndJustConfig(){
        with(theData){
            //theData.language
            if(run_version<100) {
                run_version = 100
                MyConfig[C_run_version]=run_version
            }

            //theData.update_auto_enable
            val now= System.currentTimeMillis()
            if(update_auto_last_time>now){
                update_auto_last_time=now
                MyConfig[C_update_auto_last_time]=update_auto_last_time
            }

        }

    }

}