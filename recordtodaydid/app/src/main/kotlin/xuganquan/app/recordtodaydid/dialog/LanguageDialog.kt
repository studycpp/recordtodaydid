package xuganquan.app.recordtodaydid.dialog
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import xuganquan.app.recordtodaydid.LocaleHelper
import xuganquan.app.recordtodaydid.MyConfig
import xuganquan.app.recordtodaydid.R
import kotlin.math.max

class LanguageDialog(): MyAlertDialog(){
    lateinit var langStr: Array<String>
    lateinit var langCode: Array<String>
    var index:Int=0
    var newIndex:Int=0



    private fun updateLanguage(newindex: Int){
        MyConfig.theData.language=langCode[newindex]
        MyConfig[MyConfig.C_language]=MyConfig.theData.language
        context?.let{
            LocaleHelper.updateLanguage(it,langCode[newindex])
            activity?.apply {
                    recreate()
                    /*
                    if("sys"==MyConfig.theData.language){
                       MyUtil.restartMainActivity(it)
                    }
                    */
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.idMyalertTitle.text=getString(R.string.option_language)

        binding.idMyalertMessage.visibility= View.GONE

        binding.idMyalertRadiogroup.visibility= View.VISIBLE

        langStr=resources.getStringArray(R.array.languages)
        langCode=resources.getStringArray(R.array.languagesValue)
        index=max(langCode.indexOf(MyConfig.theData.language),0)
        newIndex=index

        for(i  in 0 until langStr.size){
            val rb= RadioButton(view.context)
            rb.setText(langStr[i])
            rb.id=i
            if (index==i) rb.isChecked=true
            binding.idMyalertRadiogroup.addView(rb)
            rb.setOnClickListener{
                if(rb.isChecked) newIndex=rb.id
            }
        }

        binding.idMyalertProgressbar.visibility= View.GONE

        binding.idMyalertCancel.visibility= View.VISIBLE

        binding.idMyalertConfirm.visibility= View.VISIBLE
        binding.idMyalertConfirm.setOnClickListener{
            if(newIndex!=index) updateLanguage(newIndex)
            dismiss()
        }

    }

     override fun onStart() {
         super.onStart()
         val viewParam=binding.idMyalertInnerScrollview.layoutParams
         viewParam.height=(resources.displayMetrics.heightPixels*0.6).toInt()
         binding.idMyalertInnerScrollview.layoutParams=viewParam

         val win = dialog?.getWindow();
         //win?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

         val params = win?.getAttributes()
         params?.gravity = Gravity.CENTER
         // 使用ViewGroup.LayoutParams，以便Dialog 宽度充满整个屏幕
         params?.width =  (resources.displayMetrics.widthPixels*0.8).toInt()// ViewGroup.LayoutParams.MATCH_PARENT
         params?.height = ViewGroup.LayoutParams.WRAP_CONTENT//(resources.displayMetrics.heightPixels*0.7).toInt()

         win?.setAttributes(params);

    }


}