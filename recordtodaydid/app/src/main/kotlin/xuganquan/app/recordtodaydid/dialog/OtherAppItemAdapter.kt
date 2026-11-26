package xuganquan.app.recordtodaydid.dialog

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import xuganquan.app.recordtodaydid.R

class OtherAppItemAdapter(
) : RecyclerView.Adapter<OtherAppItemAdapter.ViewHolder>() {
    private lateinit var binding: View
    //负责承载每个子项的布局。
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {

        binding = LayoutInflater.from(parent.context).inflate(R.layout.dialog_other_app_item, parent, false)
        val viewHolder = ViewHolder(binding)
        return viewHolder


    }

    //负责将每个子项holder绑定数据。
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = OtherAppDataBuffer.app_items_a[position]
        holder.view_app_name.text = item.name
        holder.view_app_info.text = item.version_info
        val image1=OtherAppDataBuffer.app_images_a[position*2]
        if(image1!=null){
            try {
                holder.view_app_icon.setImageBitmap(image1)
            }catch (_: Exception){}
        }


        val image2=OtherAppDataBuffer.app_images_a[position*2+1]
        if(image2!=null){
            try {
                holder.view_app_picture.setImageBitmap(image2)
            }catch (_: Exception){}
        }

        holder.itemView.setOnClickListener { _ ->
            try {
                val uri=Uri.parse(item.download_url)
                val intent = Intent(Intent.ACTION_VIEW,uri)
                binding.context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    //重复利用的某条目的View内存
    inner class ViewHolder(view: View) :RecyclerView.ViewHolder(view) {

        val view_app_icon:ImageView = view.findViewById(R.id.id_other_app_icon)
        val view_app_name: TextView = view.findViewById(R.id.id_other_app_name)
        val view_app_picture:ImageView= view.findViewById(R.id.id_other_app_picture)
        val view_app_info:TextView = view.findViewById(R.id.id_other_app_info)

    }

    override fun getItemCount(): Int = OtherAppDataBuffer.app_items_a.size



}