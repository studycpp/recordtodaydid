package xuganquan.app.recordtodaydid

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object LocaleHelper {
    fun getAppLocale(langStr: String): Locale {
        val languageName =langStr
        return when {
            languageName == "sys" -> Resources.getSystem().configuration.locales[0]
            languageName.contains("-") -> {
                val languageParts = languageName.split("-")
                Locale(
                    languageParts[0],
                    languageParts[1].replace("r", "")
                )
            }

            else -> Locale(languageName)
        }
    }

    fun updateLanguage(context: Context?,langStr:String) {
        val locale = getAppLocale(langStr)
        context?.let {
            updateResources(it, locale)
            updateResourcesLegacy(it, locale)
        }

    }

    private fun updateResources(context: Context?, locale: Locale) {
        Locale.setDefault(locale)
        context?.let {
            val configuration: Configuration = it.resources.configuration
            configuration.setLocale(locale)
            it.createConfigurationContext(configuration)
        }

    }

    @Suppress("DEPRECATION")
    private fun updateResourcesLegacy(context: Context, locale: Locale) {
        Locale.setDefault(locale)
        val resources = context.resources
        val configuration = resources.configuration
        configuration.locale = locale
        resources.updateConfiguration(configuration, resources.displayMetrics)
    }


}

object TimeUtil
{
    @SuppressLint("SimpleDateFormat")
    fun getDateStr(date: Long): String{
        val sdf= SimpleDateFormat("yyyyMMdd")
        return sdf.format(date)
    }

    @SuppressLint("SimpleDateFormat")
    fun getNowDateStr(): String{
        val curDate= Date()
        val sdf= SimpleDateFormat("yyyyMMdd")
        return sdf.format(curDate)
    }

    @SuppressLint("SimpleDateFormat")
    fun getNowTimeStr(localStr: String): String{
        var ret=""
        try {
            val locale = LocaleHelper.getAppLocale(localStr)
            val timeFormat = DateFormat.getTimeInstance(DateFormat.MEDIUM, locale)
            val calendar: Calendar = Calendar.getInstance(locale)
            calendar.time = Date(System.currentTimeMillis())
            ret= timeFormat.format(calendar.time)
        } catch (e: Exception) {}
        return ret
    }
}

