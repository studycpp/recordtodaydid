package xuganquan.app.recordtodaydid.dialog

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import xuganquan.app.recordtodaydid.DC_select_item
import xuganquan.app.recordtodaydid.R

class RecordItemEditAdapter(
) : RecyclerView.Adapter<RecordItemEditAdapter.ViewHolder>() {
    private lateinit var binding: View

    var selectList: MutableMap<String,DC_select_item> =mutableMapOf<String,DC_select_item>()
    //负责承载每个子项的布局。
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        binding = LayoutInflater.from(parent.context).inflate(R.layout.record_item_edit, parent, false)
        val viewHolder = ViewHolder(binding)
        return viewHolder
    }

    //负责将每个子项holder绑定数据。
    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = RecordItemDataBuffer.RECORDS[position]
        holder.view_title.text =String.format("%s (%s)", item.title, item.lasttimeStr)
        holder.view_number.text =String.format("%d", item.countArray.size)
        holder.view_check.isChecked=false
        holder.view_check.setOnCheckedChangeListener {
            buttonView,ischecked->
              selectList.put(item.title,DC_select_item(item.tableName,ischecked))
        }


    }

    //重复利用的某条目的View内存
    inner class ViewHolder(view: View) :RecyclerView.ViewHolder(view) {
        val view_check:CheckBox= view.findViewById(R.id.id_record_item_edit_checkbox)
        val view_title: TextView = view.findViewById(R.id.id_record_item_edit_title)
        val view_number: TextView = view.findViewById(R.id.id_record_item_edit_number)

    }

    override fun getItemCount(): Int = RecordItemDataBuffer.RECORDS.size

}