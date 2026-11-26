package xuganquan.app.recordtodaydid.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import xuganquan.app.recordtodaydid.R
import xuganquan.app.recordtodaydid.databinding.DialogAlertBinding

open class MyAlertDialog: DialogFragment() {
    private var _binding:DialogAlertBinding? = null
    val binding get() = _binding!!


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DialogAlertBinding.inflate(inflater, container, false)

        isCancelable=true

        binding.idMyalertTitle.visibility= View.VISIBLE

        binding.idMyalertInnerScrollview.visibility= View.VISIBLE

        binding.idMyalertMessage.visibility= View.GONE

        binding.idMyalertRadiogroup.visibility= View.GONE

        binding.idMyalertProgressbar.visibility=View.GONE

        binding.idMyalertCancel.visibility= View.VISIBLE
        binding.idMyalertCancel.text=getString(R.string.str_cancel)
        binding.idMyalertCancel.setOnClickListener{
            dismiss()
        }

        binding.idMyalertConfirm.visibility= View.GONE
        binding.idMyalertConfirm.text=getString(R.string.str_confirm)
        binding.idMyalertConfirm.setOnClickListener{
            dismiss()
        }


        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

    override fun onStart() {
        super.onStart()
        val win = dialog?.getWindow();
        //win?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val params = win?.getAttributes()
        params?.gravity = Gravity.CENTER
        // 使用ViewGroup.LayoutParams，以便Dialog 宽度充满整个屏幕
        params?.width =  (resources.displayMetrics.widthPixels*0.9).toInt()// ViewGroup.LayoutParams.MATCH_PARENT
        params?.height = ViewGroup.LayoutParams.WRAP_CONTENT//(resources.displayMetrics.heightPixels*0.7).toInt()

        win?.setAttributes(params);
    }



}