package vn.edu.umt.tour.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputLayout
import vn.edu.umt.tour.R
import vn.edu.umt.tour.util.laEmailHopLe
import vn.edu.umt.tour.util.laMatKhauHopLe
import vn.edu.umt.tour.util.laSoDienThoaiHopLe

// A07 Đăng ký: họ tên, email, số điện thoại, mật khẩu, nhập lại mật khẩu, đồng ý điều khoản.
// Bấm Đăng ký thì kiểm tra từng ô, sai ô nào báo lỗi ngay dưới ô đó.
// Chưa nối Firebase nên hợp lệ hết thì chỉ báo thành công rồi quay về A06 Đăng nhập.
class DangKyFragment : Fragment() {

    private lateinit var hoTenTIL: TextInputLayout
    private lateinit var emailTIL: TextInputLayout
    private lateinit var soDienThoaiTIL: TextInputLayout
    private lateinit var matKhauTIL: TextInputLayout
    private lateinit var nhapLaiTIL: TextInputLayout
    private lateinit var dongYCB: CheckBox
    private lateinit var dongYLoiTV: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a07_dang_ky, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        hoTenTIL = view.findViewById(R.id.hoTenTIL)
        emailTIL = view.findViewById(R.id.emailTIL)
        soDienThoaiTIL = view.findViewById(R.id.soDienThoaiTIL)
        matKhauTIL = view.findViewById(R.id.matKhauTIL)
        nhapLaiTIL = view.findViewById(R.id.nhapLaiTIL)
        dongYCB = view.findViewById(R.id.dongYCB)
        dongYLoiTV = view.findViewById(R.id.dongYLoiTV)

        // Gõ lại vào ô nào thì tắt lỗi của ô đó; tick đồng ý thì tắt lỗi điều khoản
        for (o in listOf(hoTenTIL, emailTIL, soDienThoaiTIL, matKhauTIL, nhapLaiTIL)) {
            o.editText?.doAfterTextChanged { o.error = null }
        }
        dongYCB.setOnCheckedChangeListener { _, _ ->
            dongYLoiTV.visibility = View.GONE
        }

        view.findViewById<Button>(R.id.dangKyBtn).setOnClickListener {
            if (hopLe()) {
                Toast.makeText(requireContext(), R.string.a07_thanh_cong, Toast.LENGTH_SHORT).show()
                quayVeDangNhap()
            }
        }

        // Nút ← và "Đã có tài khoản? Đăng nhập": quay về A06 Đăng nhập (màn hình đã mở A07)
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            quayVeDangNhap()
        }
        view.findViewById<TextView>(R.id.dangNhapTV).setOnClickListener {
            quayVeDangNhap()
        }
    }

    // Kiểm tra lần lượt từng ô bằng các hàm trong util/KiemTra.kt, sai ô nào thì hiện lỗi dưới ô đó.
    // Trả về true khi tất cả đều đúng.
    private fun hopLe(): Boolean {
        val hoTen = chuTrong(hoTenTIL).trim()
        val email = chuTrong(emailTIL).trim()
        // Cho phép gõ có dấu cách, vd. "0912 345 678"
        val soDienThoai = chuTrong(soDienThoaiTIL).replace(" ", "")
        val matKhau = chuTrong(matKhauTIL)
        val nhapLai = chuTrong(nhapLaiTIL)

        hoTenTIL.error = if (hoTen.isEmpty()) getString(R.string.a07_loi_ho_ten) else null
        emailTIL.error = if (!email.laEmailHopLe()) getString(R.string.a07_loi_email) else null
        soDienThoaiTIL.error =
            if (!soDienThoai.laSoDienThoaiHopLe()) getString(R.string.a07_loi_so_dien_thoai) else null
        matKhauTIL.error = if (!matKhau.laMatKhauHopLe()) getString(R.string.a07_loi_mat_khau) else null
        nhapLaiTIL.error = if (nhapLai != matKhau) getString(R.string.a07_loi_nhap_lai) else null
        dongYLoiTV.visibility = if (dongYCB.isChecked) View.GONE else View.VISIBLE

        // Đưa con trỏ tới ô sai đầu tiên để sửa
        val oSaiDauTien = listOf(hoTenTIL, emailTIL, soDienThoaiTIL, matKhauTIL, nhapLaiTIL)
            .firstOrNull { o -> o.error != null }
        oSaiDauTien?.editText?.requestFocus()

        return oSaiDauTien == null && dongYCB.isChecked
    }

    private fun chuTrong(o: TextInputLayout): String = o.editText?.text?.toString().orEmpty()

    private fun quayVeDangNhap() {
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }
}
