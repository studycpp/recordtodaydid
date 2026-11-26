package xuganquan.app.recordtodaydid.dialog

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import xuganquan.app.recordtodaydid.MyConfig
import xuganquan.app.recordtodaydid.MyData
import xuganquan.app.recordtodaydid.MySQLite
import xuganquan.app.recordtodaydid.R
import xuganquan.app.recordtodaydid.TimeUtil
import java.util.ArrayList

class RecordItemShowAdapter(
) : RecyclerView.Adapter<RecordItemShowAdapter.ViewHolder>() {
    private lateinit var binding: View

    //负责承载每个子项的布局。
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        binding = LayoutInflater.from(parent.context).inflate(R.layout.record_item_show, parent, false)
        val viewHolder = ViewHolder(binding)


        return viewHolder
    }

    //负责将每个子项holder绑定数据。
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = RecordItemDataBuffer.RECORDS[position]
        holder.view_title.text =String.format("%s (%s)", item.title, item.lasttimeStr)


        holder.view_temp.visibility= ViewGroup.GONE
        holder.view_buttons_layout.removeAllViews()
        holder.view_buttons.clear()

        for (i in 0 until item.countArray.size){
            val btn=Button(holder.view_temp.context)
            btn.id=i
            btn.text=item.countArray[i].toString()

            btn.layoutParams=holder.view_temp.layoutParams
            btn.setTextColor(holder.view_temp.textColors)
            btn.background=holder.view_temp.background

            btn.textSize=holder.view_temp.textSize

            if(i!=item.indexInt){
                btn.setTypeface(holder.typeface_normal)
            }else{
                btn.setTypeface(holder.typeface_focused)
            }

            if(MyData.nowDateStr==MyData.calendarDate) {
                btn.isEnabled=true
                btn.setOnClickListener {
                    MyData.nowDateStr=TimeUtil.getNowDateStr()
                    item.indexInt=i
                    item.lasttimeStr = TimeUtil.getNowTimeStr(MyConfig.theData.language)
                    holder.view_title.text = String.format("%s (%s)", item.title, item.lasttimeStr)
                    item.countArray[i]++
                    btn.text = item.countArray[i].toString()

                    if (0==MySQLite.checkRecordList(item.tableName,MyData.nowDateStr)){
                        MySQLite.insertRecord(item.tableName,MyData.nowDateStr,item.countArray,item.lasttimeStr,item.indexInt)
                    }else{
                        MySQLite.updateRecord(item.tableName,MyData.nowDateStr,item.countArray,item.lasttimeStr,item.indexInt)
                    }
                    for (i in 0 until item.countArray.size){
                        holder.view_buttons[i].setTypeface(holder.typeface_normal)
                    }
                    btn.setTypeface(holder.typeface_focused)
                }
            }else{
                btn.isEnabled=false
            }
            holder.view_buttons.add(btn)
            holder.view_buttons_layout.addView(btn)
        }


    }

    override fun onViewRecycled(holder: ViewHolder) {
        super.onViewRecycled(holder)
    }

    //重复利用的某条目的View内存
    inner class ViewHolder(view: View) :RecyclerView.ViewHolder(view) {
        val view_title: TextView = view.findViewById(R.id.id_record_item_show_title)
        val view_buttons_layout: LinearLayout = view.findViewById(R.id.id_record_item_show_bottons_layout)
        val view_temp: Button=view.findViewById(R.id.id_record_item_show_temp_button)
        val view_buttons: MutableList<Button> = ArrayList<Button>()

        val typeface_normal = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        val typeface_focused = Typeface.create(Typeface.DEFAULT, Typeface.BOLD_ITALIC)
    }

    override fun getItemCount(): Int = RecordItemDataBuffer.RECORDS.size

}