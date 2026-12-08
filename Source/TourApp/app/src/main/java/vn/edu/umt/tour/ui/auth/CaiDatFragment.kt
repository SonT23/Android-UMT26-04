package vn.edu.umt.tour.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.firebase.auth.FirebaseAuth
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.khung.KhungTabActivity

// A19 Cài đặt: ngôn ngữ, giao diện sáng / tối, thông báo, mở khóa bằng vân tay.
class CaiDatFragment : Fragment() {

    private val vanTay: CaiDatVanTayViewModel by viewModels()
    private lateinit var yeuCauVanTay: BiometricPrompt

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        yeuCauVanTay = BiometricPrompt(this, ContextCompat.getMainExecutor(requireContext()),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val uid = vanTay.uidDangXacThuc
                    if (uid != null && uid == uidHienTai()) {
                        context?.let { CaiDatLuu.luuVanTay(it, uid, true) }
                    }
                    capNhatVanTaySauXacThuc()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    capNhatVanTaySauXacThuc()
                }
            }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a19_cai_dat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Ngôn ngữ: bấm vào dòng thì hiện hộp thoại chọn Tiếng Việt / English.
        // Chữ "Tiếng Việt" / "English" dưới dòng này lấy từ chuỗi a19_ngon_ngu_hien_tai,
        // nên tự đổi theo ngôn ngữ đang dùng.
        view.findViewById<LinearLayout>(R.id.ngonNguLL).setOnClickListener {
            chonNgonNgu()
        }

        // Giao diện Sáng / Tối / Theo máy: đổi ngay cho cả app và lưu lại,
        // mở lại app thì lớp TourApp áp dụng lại lựa chọn này.
        val giaoDienRG = view.findViewById<RadioGroup>(R.id.giaoDienRG)
        when (AppCompatDelegate.getDefaultNightMode()) {
            AppCompatDelegate.MODE_NIGHT_NO -> giaoDienRG.check(R.id.sangRB)
            AppCompatDelegate.MODE_NIGHT_YES -> giaoDienRG.check(R.id.toiRB)
            else -> giaoDienRG.check(R.id.theoMayRB)
        }
        giaoDienRG.setOnCheckedChangeListener { _, idDuocChon ->
            val cheDo = when (idDuocChon) {
                R.id.sangRB -> AppCompatDelegate.MODE_NIGHT_NO
                R.id.toiRB -> AppCompatDelegate.MODE_NIGHT_YES
                else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            }
            CaiDatLuu.luuGiaoDien(requireContext(), cheDo)
            AppCompatDelegate.setDefaultNightMode(cheDo)
        }

        val thongBaoDonSW = view.findViewById<MaterialSwitch>(R.id.thongBaoDonSW)
        thongBaoDonSW.isSaveEnabled = false
        thongBaoDonSW.isChecked = CaiDatLuu.capNhatDonBat(requireContext())
        thongBaoDonSW.setOnCheckedChangeListener { _, daBat ->
            CaiDatLuu.luuCapNhatDon(requireContext(), daBat)
        }

        val nhacLichSW = view.findViewById<MaterialSwitch>(R.id.nhacLichSW)
        nhacLichSW.isSaveEnabled = false
        nhacLichSW.isChecked = CaiDatLuu.nhacLichBat(requireContext())
        nhacLichSW.setOnCheckedChangeListener { _, daBat ->
            CaiDatLuu.luuNhacLich(requireContext(), daBat)
        }

        val vanTaySW = view.findViewById<MaterialSwitch>(R.id.vanTaySW)
        vanTaySW.isSaveEnabled = false
        hienTrangThaiVanTay(vanTaySW)
        vanTaySW.setOnClickListener {
            val uid = uidHienTai() ?: return@setOnClickListener
            val context = requireContext()
            when {
                !vanTaySW.isChecked -> CaiDatLuu.luuVanTay(context, uid, false)
                !XacThucVanTay.khaDung(context) -> {
                    hienTrangThaiVanTay(vanTaySW)
                    Toast.makeText(context, R.string.van_tay_khong_kha_dung, Toast.LENGTH_LONG).show()
                }
                else -> {
                    vanTay.uidDangXacThuc = uid
                    hienTrangThaiVanTay(vanTaySW)
                    yeuCauVanTay.authenticate(
                        XacThucVanTay.thongTin(context, R.string.a19_xac_nhan_van_tay, R.string.a19_huy)
                    )
                }
            }
        }
    }

    private fun uidHienTai(): String? =
        if (activity is KhungTabActivity) FirebaseAuth.getInstance().currentUser?.uid else null

    private fun capNhatVanTaySauXacThuc() {
        vanTay.uidDangXacThuc = null
        view?.findViewById<MaterialSwitch>(R.id.vanTaySW)?.let(::hienTrangThaiVanTay)
    }

    private fun hienTrangThaiVanTay(congTac: MaterialSwitch) {
        val uid = uidHienTai()
        congTac.isChecked = uid != null && CaiDatLuu.daBatVanTay(congTac.context, uid)
        congTac.isEnabled = uid != null && vanTay.uidDangXacThuc == null
    }

    private fun chonNgonNgu() {
        val maNgonNgu = arrayOf("vi", "en")
        val tenNgonNgu = arrayOf(getString(R.string.a19_tieng_viet), getString(R.string.a19_tieng_anh))

        // Ngôn ngữ đang hiện trên màn hình. Chưa chọn lần nào thì app theo ngôn ngữ của máy.
        val dangDung = if (resources.configuration.locales[0].language == "en") 1 else 0

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.a19_chon_ngon_ngu)
            .setSingleChoiceItems(tenNgonNgu, dangDung) { hopThoai, viTri ->
                hopThoai.dismiss()
                val ngonNgu = maNgonNgu[viTri]
                CaiDatLuu.luuNgonNgu(requireContext(), ngonNgu)
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(ngonNgu))
            }
            .setNegativeButton(R.string.a19_huy, null)
            .show()
    }
}

internal class CaiDatVanTayViewModel : ViewModel() {
    var uidDangXacThuc: String? = null
}
