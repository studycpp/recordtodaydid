package xuganquan.app.recordtodaydid.dialog
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import xuganquan.app.recordtodaydid.MyConst
import xuganquan.app.recordtodaydid.MyUpdater
import xuganquan.app.recordtodaydid.R
import java.util.concurrent.TimeUnit


data class UpdateInfo(
    var check_result:Int,
    var version_code:Long,
    var version_filename:String,
    var version_info:String,
    var download_url:String
)

class UpdateDialog():MyAlertDialog() {
    companion object{
        const val update_file_url="""https://gitee.com/studycpp/recordtodaydid/raw/master/recordtodaydid_update.json"""
        const val update_file_url2="""https://raw.githubusercontent.com/studycpp/recordtodaydid/main/recordtodaydid_update.json"""
        //const val update_file_test_url="""https://gitee.com/studycpp/recordtodaydid/raw/master/recordtodaydid_update_test.json"""

        var showing=false
        var manualShow=true
        val update_info= UpdateInfo(-1,0,"","","")
    }




    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable=false


        binding.idMyalertTitle.text=getString(R.string.option_update_check)
        binding.idMyalertProgressbar.visibility= View.VISIBLE

        if (manualShow)
            view.visibility= View.VISIBLE
        else
            view.visibility= View.GONE

    }


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onStart() {
        super.onStart()

        val viewParam=binding.idMyalertInnerScrollview.layoutParams
        viewParam.height=(resources.displayMetrics.heightPixels*0.5).toInt()
        binding.idMyalertInnerScrollview.layoutParams=viewParam

        Thread{
            checkUpdate()
        }.start()

    }

    override fun onDestroyView() {
        showing=false
        manualShow=true

        super.onDestroyView()
    }

    suspend fun downloadFile(url:String): String{
        var ret:String="null"
        try {
            val client=OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val request= Request.Builder()
                .url(url)
                .build()

            val response=client.newCall(request).execute()
            if(response.isSuccessful){
                ret=response.body.string()
            }
        }catch (_: Exception){}
        return  ret

    }

    suspend fun perpareFormJson(content:String){
        try {
            val json = JSONObject(content)
            update_info.version_code = json.getLong("version_code")
            update_info.version_filename = json.getString("version_filename")
            update_info.version_info = json.getString("version_info")
            update_info.download_url = json.getString("download_url")
            update_info.check_result = 1
        } catch (_: Exception) {}
    }


    @OptIn(DelicateCoroutinesApi::class)
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkUpdate(){
        var retStr: String="null"
        update_info.check_result=-1

        val retChannel:MutableList<String> = mutableListOf()
        val superScope=CoroutineScope(SupervisorJob()+ Dispatchers.IO+ CoroutineExceptionHandler { _, _ -> })

        val job1=superScope.launch{
            val ret=downloadFile(update_file_url)//update_file_test_url
            retChannel.add(ret)
        }
        val job2=superScope.launch{
            val ret=downloadFile(update_file_url2)
            retChannel.add(ret)
        }

        val job3=superScope.launch( Dispatchers.Default){
            var waitCount=0
            while(waitCount<2){
                delay(50L)
                waitCount=retChannel.size
                for (i in 0 until waitCount){
                    if (retChannel[i]!="null"){
                        retStr=retChannel[i]
                        break
                    }
                }
                if(retStr!="null"){
                    perpareFormJson(retStr)
                    break
                }
            }
        }

        val job4=superScope.launch{
            job3.join()
            activity?.runOnUiThread{
                processResultUI()
            }
        }

    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun processResultUI(){
        //activity?.runOnUiThread
        binding.idMyalertProgressbar.visibility= View.GONE
        if(update_info.check_result==-1){
            if (manualShow) {
                binding.idMyalertMessage.text = getString(R.string.option_update_info_check_error)
                binding.idMyalertMessage.visibility= View.VISIBLE
            }else {
                Toast.makeText(activity,getString(R.string.option_update_info_check_error),Toast.LENGTH_SHORT).show()
                dialog?.dismiss()
            }
        }else{
            val packageinfo =context?.packageManager?.getPackageInfo(MyConst.C_app_name, 0)
            if (update_info.version_code > packageinfo!!.getLongVersionCode()){

                view?.visibility= View.VISIBLE

                binding.idMyalertTitle.text=getString(R.string.option_update_info_find_new)
                binding.idMyalertMessage.visibility= View.VISIBLE
                binding.idMyalertMessage.text=update_info.version_info

                binding.idMyalertConfirm.visibility= View.VISIBLE
                binding.idMyalertConfirm.text=getString(R.string.option_update_ok)
                binding.idMyalertConfirm.setOnClickListener{
                    MyUpdater.goUpdate(context,update_info)
                    dialog?.dismiss()
                }
            }else{
                if (manualShow) {
                    binding.idMyalertTitle.text=getString(R.string.option_update_info_last_version)
                    binding.idMyalertMessage.visibility= View.VISIBLE
                    binding.idMyalertMessage.text = update_info.version_info
                }else {
                    Toast.makeText(activity,getString(R.string.option_update_info_last_version),Toast.LENGTH_SHORT).show()
                    dialog?.dismiss()
                }
            }
        }
    }

}