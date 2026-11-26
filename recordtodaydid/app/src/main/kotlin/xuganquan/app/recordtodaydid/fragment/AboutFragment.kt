package xuganquan.app.recordtodaydid.fragment

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import xuganquan.app.recordtodaydid.databinding.FragmentAboutBinding
import xuganquan.app.recordtodaydid.dialog.OtherAppDialog
import xuganquan.app.recordtodaydid.dialog.PrivacyDialog

class AboutFragment : Fragment() {

    private var _binding: FragmentAboutBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        // val mVM= ViewModelProvider(requireActivity()).get(MainViewModel::class.java)

        _binding = FragmentAboutBinding.inflate(inflater, container, false)

        updateUI()

        setUIEvent()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    @SuppressLint("SetTextI18n")
    fun updateUI() {
        binding.idAlipayAddr.text="""支付宝 Alipay"""
        binding.idPaypalAddr.text="""https://www.paypal.me/wwwnet123"""

    }

    fun setUIEvent() {
        binding.idPrivacy.setOnClickListener{
            activity?.let { PrivacyDialog().show(it.supportFragmentManager,null) }
        }

        binding.idAlipayAddr.setOnClickListener{
            try {
                val uri=Uri.parse("""https://qr.alipay.com/fkx12795isbukwjyide2n7f""")
                val intent = Intent(Intent.ACTION_VIEW,uri)
                startActivity(intent)
            } catch (_: Exception) {

            }

        }

        binding.idPaypalAddr.setOnClickListener{
            try {
                val uri=Uri.parse("""https://www.paypal.me/wwwnet123/10""")
                val intent = Intent(Intent.ACTION_VIEW,uri)
                startActivity(intent)
            } catch (_: Exception) {

            }

        }

        binding.idOtherApp.setOnClickListener{
            if(OtherAppDialog.showing) return@setOnClickListener
            OtherAppDialog.showing=true
            activity?.let { OtherAppDialog().show(it.supportFragmentManager,null) }
        }
    }

}