package vn.edu.umt.tour.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import vn.edu.umt.tour.R

// A19 Cài đặt: ngôn ngữ, giao diện sáng / tối, thông báo, mở khóa bằng vân tay.
class CaiDatFragment : Fragment() {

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

        // Ba công tắc thông báo và vân tay hiện chỉ bật / tắt trên giao diện, chức năng thật làm sau.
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
                if (viTri != dangDung) {
                    // Đổi ngôn ngữ cho cả app, các Activity tự tạo lại để hiện chữ mới.
                    // AppCompat tự lưu lựa chọn: Android 13 trở lên do hệ thống lưu,
                    // Android 12 trở xuống nhờ AppLocalesMetadataHolderService khai báo trong Manifest.
                    AppCompatDelegate.setApplicationLocales(
                        LocaleListCompat.forLanguageTags(maNgonNgu[viTri])
                    )
                }
            }
            .setNegativeButton(R.string.a19_huy, null)
            .show()
    }
}
