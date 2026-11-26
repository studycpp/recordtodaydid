package xuganquan.app.recordtodaydid.dialog
import android.os.Bundle
import android.view.View
import xuganquan.app.recordtodaydid.R

class PrivacyDialog:MyAlertDialog() {


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.idMyalertTitle.visibility=View.VISIBLE
        binding.idMyalertTitle.text=getString(R.string.str_privacy)

        binding.idMyalertMessage.visibility= View.VISIBLE
        binding.idMyalertMessage.text=getString(R.string.str_statement)

        binding.idMyalertRadiogroup.visibility= View.GONE

        binding.idMyalertProgressbar.visibility= View.GONE

        binding.idMyalertCancel.visibility= View.GONE

        binding.idMyalertConfirm.visibility= View.VISIBLE

    }

    override fun onStart() {
        super.onStart()

        val viewParam=binding.idMyalertInnerScrollview.layoutParams
        viewParam.height=(resources.displayMetrics.heightPixels*0.5).toInt()
        binding.idMyalertInnerScrollview.layoutParams=viewParam

    }
}