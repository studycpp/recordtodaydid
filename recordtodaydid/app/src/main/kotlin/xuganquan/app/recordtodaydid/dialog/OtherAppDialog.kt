package xuganquan.app.recordtodaydid.dialog

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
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
import xuganquan.app.recordtodaydid.databinding.DialogOtherAppBinding
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

class OtherAppDialog : DialogFragment() {

    private var columnCount = 1
    private var _binding:DialogOtherAppBinding? = null
    val binding get() = _binding!!

    companion object{
        const val app_list_url="""https://gitee.com/studycpp/app/raw/master/app.json"""
        const val app_list_url2="""https://raw.githubusercontent.com/studycpp/app/main/app.json"""
        var showing=false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DialogOtherAppBinding.inflate(inflater, container, false)


        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isCancelable=true

        binding.idOtherAppProgress.visibility = View.VISIBLE

        binding.idOtherAppList.visibility = View.GONE
        // Set the adapter
        with(binding.idOtherAppList) {
            layoutManager = when {
                columnCount <= 1 -> LinearLayoutManager(context)
                else -> GridLayoutManager(context, columnCount)
            }
            adapter = OtherAppItemAdapter()
        }

        binding.idOtherAppOk.setOnClickListener{
            dismiss()
        }

    }

    override fun onStart() {
        super.onStart()
        var viewParams=binding.idOtherAppProgress.layoutParams
        viewParams.height=(resources.displayMetrics.heightPixels*0.6).toInt()
        binding.idOtherAppProgress.layoutParams=viewParams

        viewParams=binding.idOtherAppList.layoutParams
        viewParams.height=(resources.displayMetrics.heightPixels*0.6).toInt()
        binding.idOtherAppList.layoutParams=viewParams

        val win = dialog?.getWindow();
        //win?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val params = win?.getAttributes()
        params?.gravity = Gravity.CENTER
        // 使用ViewGroup.LayoutParams，以便Dialog 宽度充满整个屏幕
        params?.width =  ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = ViewGroup.LayoutParams.WRAP_CONTENT

        win?.setAttributes(params)

        Thread{
            checkAppList()
        }.start()

    }


    override fun onDestroyView() {
        showing=false
        super.onDestroyView()
    }

    private suspend fun downloadFile(url:String): String{
        var ret="null"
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



    @SuppressLint("NotifyDataSetChanged")
    private suspend fun downloadImage(){
        val number=OtherAppDataBuffer.app_images_a.size
        if(number<1) return
        try {
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

                val executor = Executors.newFixedThreadPool(number)

            val urls = mutableListOf<String>()
            for (item in OtherAppDataBuffer.app_items_a) {
                urls.add(item.version_icon)
                urls.add(item.version_picture)
            }

            val tasks = List(number) { index ->
                Callable {
                    val request = Request.Builder().url(urls[index]).build()
                    val response = client.newCall(request).execute()
                    if (response.isSuccessful) {
                        val inStream = response.body.byteStream()
                        val bitmap = BitmapFactory.decodeStream(inStream)
                        if (bitmap != null) {
                            OtherAppDataBuffer.app_images_a[index] = bitmap
                            activity?.runOnUiThread{
                                binding.idOtherAppList.adapter?.notifyDataSetChanged()
                            }
                        }
                    }
                }
            }

            executor.invokeAll(tasks)

            executor.shutdown()

        } catch (_: Exception) { }
    }

    private suspend fun perpareFormJson(content:String){
        try {
            val json = JSONObject(content)
            val itemArray=json.getJSONArray("apps")

            OtherAppDataBuffer.app_items_a.clear()
            OtherAppDataBuffer.app_images_a.clear()

            val paint_text= Paint()
            paint_text.textSize=20f
            paint_text.color= Color.BLUE
            paint_text.setStrokeWidth(2f)
            paint_text.setAntiAlias(true)

            for (i in  0 until itemArray.length()){
                val aAppInfo=OtherAppDataInfo()
                val jsonObject=itemArray.getJSONObject(i)
                aAppInfo.name=jsonObject.getString("name")
                aAppInfo.version_code=jsonObject.getLong("version_code")
                aAppInfo.version_filename=jsonObject.getString("version_filename")
                aAppInfo.version_info=jsonObject.getString("version_info")
                aAppInfo.download_url=jsonObject.getString("download_url")
                aAppInfo.version_icon=jsonObject.getString("version_icon")
                aAppInfo.version_picture=jsonObject.getString("version_picture")
                OtherAppDataBuffer.app_items_a.add(aAppInfo)

                val bitmap= Bitmap.createBitmap(100,100, Bitmap.Config.ARGB_8888)
                Canvas(bitmap).drawText("loading...",0f,50f,paint_text)
                OtherAppDataBuffer.app_images_a.add(bitmap)

                val bitmap2= Bitmap.createBitmap(100,100, Bitmap.Config.ARGB_8888)
                Canvas(bitmap2).drawText("loading2...",0f,50f,paint_text)
                OtherAppDataBuffer.app_images_a.add(bitmap2)
            }
        } catch (_: Exception) {}
    }


    @SuppressLint("NotifyDataSetChanged")
    fun processResultUI(){
        val number=OtherAppDataBuffer.app_images_a.size
        if(number>0) {
                binding.idOtherAppList.visibility = View.VISIBLE
                binding.idOtherAppProgress.visibility = View.GONE
                binding.idOtherAppList.adapter?.notifyDataSetChanged()

        }else{
           activity?.runOnUiThread{         ///activity?.runOnUiThread
                binding.idOtherAppProgress.visibility = View.GONE
            }
        }
    }


    @OptIn(DelicateCoroutinesApi::class)
    fun checkAppList() {
        var retStr = "null"
        val retChannel:MutableList<String> = mutableListOf()
        val superScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> })
        val job1 = superScope.launch{
            val ret = downloadFile(app_list_url)//app_list_url
            retChannel.add(ret)
        }
        val job2 = superScope.launch{
            val ret = downloadFile(app_list_url2)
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
            downloadImage()

        }
    }

}