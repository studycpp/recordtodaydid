package xuganquan.app.recordtodaydid.dialog


import android.graphics.Bitmap



data class OtherAppDataInfo(
    var name:String="",
    var version_code:Long=0,
    var version_filename:String="",
    var version_info:String="",
    var download_url:String="",
    var version_icon:String="",
    var version_picture:String="",

    )

object OtherAppDataBuffer {
    val app_items_a:  MutableList<OtherAppDataInfo> = mutableListOf()
    val app_images_a: MutableList<Bitmap?> = mutableListOf()

}