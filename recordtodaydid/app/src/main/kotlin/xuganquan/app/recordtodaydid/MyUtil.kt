package xuganquan.app.recordtodaydid

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.RingtoneManager
import android.net.Uri
import android.os.PowerManager
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.URL
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object MyUtil{
    fun fahrenheitToCelsius(f:Int):Int{
        return ((f-32)*5/9)
    }

    fun celsiusToFahrenheit(c: Int): Int{
        return (c*9/5+32)
    }
    fun restartMainActivity(context: Context) {
        // kill player notification
        // start a new Intent of the app
        //val pm = context.packageManager
        //val intent = pm.getLaunchIntentForPackage(context.packageName)
        val intent = Intent(context, context.javaClass)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)

        //intent?.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        //context.startActivity(intent)
        // kill the old application
        //Process.killProcess(Process.myPid())
    }

    fun silentAlert(context: Context){
        val sounduri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val ringtone= RingtoneManager.getRingtone(context,sounduri)
        try {
            ringtone.volume=0f
            ringtone.play()
        }catch (_: Exception){}

    }


    fun isInteractive(context: Context): Boolean{
        val powerManager=context.getSystemService(Context.POWER_SERVICE)as PowerManager
        return powerManager.isInteractive
    }

    fun hideMe(context:Context?,enable:Boolean){
        context?.apply {
            var systemService =getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val appTasks = systemService.getAppTasks()
            if (appTasks.isNotEmpty()) {
                appTasks[0].setExcludeFromRecents(enable)
            }
        }
    }



    fun fileIsExists(strFile: String): Int {
        try {
            val f = File(strFile)
            return if (!f.exists()) {
                -1
            }else{
                f.length().toInt()
            }

        } catch (_: Exception) {
            return -1
        }
    }

    fun saveStreamToFile(srcStream: InputStream, destStr: String) {
        var fos: FileOutputStream?=null
        try {
            fos=FileOutputStream(destStr)
            val buffer = ByteArray(1024)
            var length: Int
            while (srcStream.read(buffer).also { length = it } !=-1) {
                fos.write(buffer, 0, length)
            }

        } finally {
            fos?.close()
        }
    }



}

object LocalHelper{
    fun setLocal(context: Context,language: String): Context{
        val locate=Locale(language)
        Locale.setDefault(locate)

        val config= Configuration()
        config.setLocale(locate)
        context.createConfigurationContext(config)
        return context
    }

}



object MyFileUtil {

    fun fileIsExists(strFile: String): Long {
        return try {
            val f = File(strFile)
            if (!f.exists()) {
                -1L
            }else{
                f.length()
            }

        } catch (_: Exception) {
            -1L
        }
    }

    fun saveStreamToFile(srcStream: InputStream, destStr: String) {
        var fos: OutputStream?=null
        try {
            fos=FileOutputStream(destStr)
            val buffer = ByteArray(1024)
            var length: Int
            while (srcStream.read(buffer).also { length = it } !=-1) {
                fos.write(buffer, 0, length)
            }

        } finally {
            fos?.close()
        }
    }


}


/*
object VibrateUtils {

    //震动milliseconds毫秒
    fun vibrate(context: Context, milliseconds: Long) {
         if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
             val vib =vibratorManager.defaultVibrator
             val effect=VibrationEffect.createOneShot(milliseconds,VibrationEffect.DEFAULT_AMPLITUDE)
              vib.vibrate(effect)
        } else {
            val vib=context.getSystemService(VIBRATOR_SERVICE) as Vibrator
             vib.vibrate(milliseconds)
        }

    }


    /**
     * 以pattern[]方式震动
     * @param repeat -1 不重复  0一直震动
     */
    fun vibrate(context: Context, pattern: LongArray, repeat: Int) {

        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            context.getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        vib.vibrate(pattern, repeat)
    }

//取消震动

    //取消震动
    fun virateCancle(context: Context) {
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            context.getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        try {
            vib.cancel()
        } catch (e: Exception) {
            //e.printStackTrace()
        }
    }
}
*/
