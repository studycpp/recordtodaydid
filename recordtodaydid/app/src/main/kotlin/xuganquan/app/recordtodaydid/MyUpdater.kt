package xuganquan.app.recordtodaydid

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.annotation.RequiresApi
import xuganquan.app.recordtodaydid.dialog.UpdateInfo


/*
class ApkDownloadReceiver: BroadcastReceiver(){
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action== DownloadManager.ACTION_DOWNLOAD_COMPLETE)
        {
            val downloadID= intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID,-1)
            if (downloadID!=-1L){
                val manager=context?.getSystemService(Context.DOWNLOAD_SERVICE)as DownloadManager
                val query=DownloadManager.Query().setFilterById(downloadID)
                val cursor=manager.query(query)
                if(cursor.count>0 && cursor.moveToFirst()) {
                    val downStatus = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)
                    if (downStatus == DownloadManager.STATUS_SUCCESSFUL) {
                        val index=cursor.getColumnIndex(DownloadManager.COLUMN_LOCAL_URI)
                        var uri: String="mybatteryok.apk"
                        if(index!=-1){
                             uri= cursor.getString(index).toString()
                             cursor.close()
                        }
                        val apkFile=File(uri)
                        val apkUri= FileProvider.getUriForFile(context,context.packageName+".provider",apkFile)
                        val installIntent= Intent(Intent.ACTION_VIEW).apply {
                            setDataAndType(apkUri,"application/vnd.android.package-archive")
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.unregisterReceiver(this)
                        context.startActivity(installIntent)
                   }
                }
            }

        }
    }
}
*/



object MyUpdater{

    private var downId=0L

    val myReceiver=MyDownloadCompleteReceiver()

    class MyDownloadCompleteReceiver : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent) {
            val id=intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID,-1)
            if(id==downId){
                context?.apply {
                    val downManager=getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                    val uri=downManager.getUriForDownloadedFile(id)
                    if(null!=uri) {//uri==null  download  will failed
                        val installIntent = Intent(Intent.ACTION_VIEW)
                            .setDataAndType(uri, "application/vnd.android.package-archive")
                            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(installIntent)
                    }
                    unregisterReceiver(myReceiver)
                }
            }
        }
    }


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun goUpdate(context: Context?, ui: UpdateInfo){
        try {
            val request= DownloadManager.Request(Uri.parse(ui.download_url))
                .setTitle(ui.version_filename)
                .setDescription(ui.version_info)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,ui.version_filename)
            context?.apply {
                val manager=getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                downId=manager.enqueue(request)
                registerReceiver(myReceiver,IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
                    Context.RECEIVER_EXPORTED)  //must RECEIVER_EXPORTED
            }

        }catch (_: Exception){}

    }


}