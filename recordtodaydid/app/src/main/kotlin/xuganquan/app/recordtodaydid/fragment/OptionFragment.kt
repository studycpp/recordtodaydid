package xuganquan.app.recordtodaydid.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import xuganquan.app.recordtodaydid.DC_select_item
import xuganquan.app.recordtodaydid.MyConfig
import xuganquan.app.recordtodaydid.MyConst
import xuganquan.app.recordtodaydid.MyData
import xuganquan.app.recordtodaydid.MySQLite
import xuganquan.app.recordtodaydid.MyUtil
import xuganquan.app.recordtodaydid.TimeUtil
import xuganquan.app.recordtodaydid.databinding.FragmentOptionBinding
import xuganquan.app.recordtodaydid.dialog.MyAlertDialog
import xuganquan.app.recordtodaydid.dialog.RecordItemEditAdapter
import kotlin.jvm.java
import kotlin.math.max
import kotlin.math.min
import xuganquan.app.recordtodaydid.R
import xuganquan.app.recordtodaydid.dialog.LanguageDialog
import xuganquan.app.recordtodaydid.dialog.UpdateDialog

class OptionFragment : Fragment() {

    private var _binding: FragmentOptionBinding? = null
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    private var optionChanged: Boolean = false
    private lateinit var myadapter: RecordItemEditAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOptionBinding.inflate(inflater, container, false)
        updateUI()

        setUIEvent()

        return binding.root
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding.idRecordEdit) {
            layoutManager =  LinearLayoutManager(context)
            myadapter=RecordItemEditAdapter()
            adapter= myadapter
        }

        if (MyConfig.theData.update_auto_enable) {
            val nowTime = System.currentTimeMillis()
            if ((nowTime - MyConfig.theData.update_auto_last_time) > MyConst.C_update_check_interval) {
                UpdateDialog.manualShow=false
                binding.idOptionUpdateButton.performClick()
            }
        }



    }
    fun updateUI() {


        binding.idOptionUpdateCheckbox.setOnCheckedChangeListener(null)
        binding.idOptionUpdateCheckbox.isChecked = MyConfig.theData.update_auto_enable

        binding.idRecordAddNumber.setSelection(2)

        val packageInfo= context?.packageManager?.getPackageInfo(MyConst.C_app_name,0)
        binding.idVersionText.text= String.format("recordtodaydid_v%s",packageInfo?.versionName)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setUIEvent(){
        binding.idOptionLanguage.setOnClickListener{
            activity?.apply {
                LanguageDialog().show(supportFragmentManager,null)
            }

        }

        binding.idOptionUpdateCheckbox.setOnCheckedChangeListener { _, isChecked ->
            MyConfig.theData.update_auto_enable = isChecked
            optionChanged=true
        }

        ////////////////////////////////////////
        binding.idOptionUpdateButton.setOnClickListener {
            if (UpdateDialog.showing) return@setOnClickListener
            UpdateDialog.showing=true
            MyConfig.theData.update_auto_last_time = System.currentTimeMillis()
            optionChanged=true
            activity?.let { UpdateDialog().show(it.supportFragmentManager,null) }
        }

        binding.idRecordAddButton.setOnClickListener{
            var title=binding.idRecordAddTitle.text.toString()
            if (title.length !in 1..255) return@setOnClickListener

            var number=3
            if (-1!=binding.idRecordAddNumber.selectedItemPosition){
                number=binding.idRecordAddNumber.selectedItemPosition+1
            }

            val item= DC_select_item("t_1",false)
            if(MySQLite.checkMainList(title,item)>0){
                context?.let{
                    val dlg= AlertDialog.Builder(it)
                    dlg.setCancelable(false)
                    dlg.setTitle(R.string.option_delete_items)
                    dlg.setMessage(R.string.option_exists_item_and_must_delete)
                    dlg.setNegativeButton(R.string.str_cancel){ dialog,_->
                        dialog.dismiss()
                    }
                    dlg.setPositiveButton(R.string.str_confirm){ _,_->
                        MySQLite.deleteTable(item.tableName)
                        MySQLite.deleteMainList(title)
                        MySQLite.insertMainList(title,number,item)
                        MySQLite.createRecordTable(item.tableName,number)
                        MyData.loadList(MyData.nowDateStr)
                        binding.idRecordEdit.adapter?.notifyDataSetChanged()
                    }
                    dlg.create().show()
                }
            }else{
                MySQLite.insertMainList(title,number,item)
                MySQLite.createRecordTable(item.tableName,number)
                MyData.loadList(MyData.nowDateStr)
                binding.idRecordEdit.adapter?.notifyDataSetChanged()
            }

        }

        binding.idRecordDeleteButton.setOnClickListener{
            var delcount=0
            for((key, value) in myadapter.selectList){
                if(value.isSeleted==true){
                    MySQLite.deleteTable(value.tableName)
                    MySQLite.deleteMainList(key)
                    delcount++
                }
            }
            if(delcount>0){
                MyData.loadList(MyData.nowDateStr)
                binding.idRecordEdit.adapter?.notifyDataSetChanged()
                myadapter.selectList.clear()
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {
        super.onResume()
        MyData.loadList(MyData.nowDateStr)
        binding.idRecordEdit.adapter?.notifyDataSetChanged()
    }

    override fun onPause() {
        if(optionChanged){
            MyConfig.saveAllConfig()
            optionChanged=false
        }
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}