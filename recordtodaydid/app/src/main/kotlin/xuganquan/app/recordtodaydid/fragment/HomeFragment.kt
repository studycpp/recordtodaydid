package xuganquan.app.recordtodaydid.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import xuganquan.app.recordtodaydid.MyData
import xuganquan.app.recordtodaydid.TimeUtil
import xuganquan.app.recordtodaydid.databinding.FragmentHomeBinding
import xuganquan.app.recordtodaydid.dialog.RecordItemShowAdapter
import java.util.Date

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    private lateinit var myadapter:RecordItemShowAdapter

    @SuppressLint("NotifyDataSetChanged")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.idCalendar.setOnDateChangeListener{
            view,year,month,dayOfMonth->
            MyData.calendarDate= String.format("%04d%02d%02d", year, month+1, dayOfMonth)
            MyData.loadList(MyData.calendarDate)
            binding.idRecordShow.adapter?.notifyDataSetChanged()
        }


        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding.idRecordShow) {
            layoutManager =  LinearLayoutManager(context)
            myadapter=RecordItemShowAdapter()
            binding.idRecordShow.adapter=myadapter
        }

    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {
        super.onResume()
        MyData.nowDateStr= TimeUtil.getNowDateStr()
        MyData.calendarDate=MyData.nowDateStr
        updateUI()

        MyData.loadList(MyData.nowDateStr)
        binding.idRecordShow.adapter?.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun updateUI() {
        binding.idCalendar.date= System.currentTimeMillis()
    }
}