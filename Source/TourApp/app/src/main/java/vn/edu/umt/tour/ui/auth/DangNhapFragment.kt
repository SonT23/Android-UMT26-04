package vn.edu.umt.tour.ui.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.khung.KhachActivity
import vn.edu.umt.tour.ui.khung.QuanTriActivity

// A06 Đăng nhập: email, mật khẩu, đăng nhập bằng vân tay, link sang Đăng ký và Quên mật khẩu.
class DangNhapFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a06_dang_nhap, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Đăng nhập tạm khi chưa nối Firebase: email có chữ "admin" thì vào phần quản trị,
        // còn lại vào phần khách. Chưa kiểm tra mật khẩu.
        view.findViewById<Button>(R.id.dangNhapBtn).setOnClickListener {
            val email = view.findViewById<TextInputEditText>(R.id.emailET).text.toString().trim()
            if (email.contains("admin", ignoreCase = true)) {
                vaoPhan(QuanTriActivity::class.java)
            } else {
                vaoPhan(KhachActivity::class.java)
            }
        }
        view.findViewById<Button>(R.id.vanTayBtn).setOnClickListener {
            Toast.makeText(requireContext(), R.string.a06_dang_nhap_van_tay, Toast.LENGTH_SHORT).show()
        }
        view.findViewById<TextView>(R.id.quenMatKhauTV).setOnClickListener {
            moManHinhCon(QuenMatKhauFragment())
        }
        view.findViewById<TextView>(R.id.dangKyTV).setOnClickListener {
            moManHinhCon(DangKyFragment())
        }
        // Xem tour không cần đăng nhập: vào thẳng phần khách
        view.findViewById<TextView>(R.id.xemTourTV).setOnClickListener {
            vaoPhan(KhachActivity::class.java)
        }
    }

    // Mở A07 hoặc A20 thay cho A06 trong khung. addToBackStack: bấm Back quay về A06.
    private fun moManHinhCon(manHinh: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, manHinh)
            .addToBackStack(null)
            .commit()
    }

    // Mở phần khách hoặc quản trị, rồi đóng màn hình đăng nhập để bấm Back không quay lại đây
    private fun vaoPhan(activity: Class<out Activity>) {
        startActivity(Intent(requireContext(), activity))
        requireActivity().finish()
    }
}
