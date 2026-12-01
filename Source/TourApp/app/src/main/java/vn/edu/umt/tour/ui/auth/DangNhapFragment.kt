package vn.edu.umt.tour.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.khung.KhachActivity

// A06 Đăng nhập: email, mật khẩu, đăng nhập bằng vân tay, link sang Đăng ký và Quên mật khẩu.
class DangNhapFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a06_dang_nhap, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.dangNhapBtn).setOnClickListener {
            Toast.makeText(requireContext(), R.string.a06_thu_khung_khach, Toast.LENGTH_SHORT).show()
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
            startActivity(Intent(requireContext(), KhachActivity::class.java))
            requireActivity().finish()
        }
    }

    // Mở A07 hoặc A20 thay cho A06 trong khung. addToBackStack: bấm Back quay về A06.
    private fun moManHinhCon(manHinh: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, manHinh)
            .addToBackStack(null)
            .commit()
    }
}
