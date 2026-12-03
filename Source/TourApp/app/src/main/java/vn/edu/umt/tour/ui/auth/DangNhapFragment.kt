package vn.edu.umt.tour.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.ui.khung.KhachActivity
import vn.edu.umt.tour.util.laEmailHopLe

// A06 Đăng nhập: email, mật khẩu, đăng nhập bằng vân tay, link sang Đăng ký và Quên mật khẩu.
class DangNhapFragment : Fragment() {

    private val dangNhap: DangNhapViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a06_dang_nhap, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val emailTIL = view.findViewById<TextInputLayout>(R.id.emailTIL)
        val matKhauTIL = view.findViewById<TextInputLayout>(R.id.matKhauTIL)
        val dangNhapBtn = view.findViewById<Button>(R.id.dangNhapBtn)
        val quenMatKhau = view.findViewById<TextView>(R.id.quenMatKhauTV)
        val dangKy = view.findViewById<TextView>(R.id.dangKyTV)
        val xemTour = view.findViewById<TextView>(R.id.xemTourTV)
        val giuFormKhiDangGui = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = Unit
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, giuFormKhiDangGui)

        emailTIL.editText?.doAfterTextChanged { emailTIL.error = null }
        matKhauTIL.editText?.doAfterTextChanged { matKhauTIL.error = null }
        dangNhapBtn.setOnClickListener {
            val email = emailTIL.editText?.text?.toString().orEmpty().trim()
            val matKhau = matKhauTIL.editText?.text?.toString().orEmpty()
            emailTIL.error = if (email.laEmailHopLe()) null else getString(R.string.a07_loi_email)
            matKhauTIL.error = if (matKhau.isEmpty()) getString(R.string.a06_nhap_mat_khau) else null
            if (emailTIL.error != null || matKhauTIL.error != null) return@setOnClickListener

            if (activity is AuthActivity) {
                dangNhap.dangNhap(email, matKhau)
            } else {
                Toast.makeText(requireContext(), R.string.a06_dung_launcher_chinh, Toast.LENGTH_SHORT).show()
            }
        }
        view.findViewById<Button>(R.id.vanTayBtn).setOnClickListener {
            Toast.makeText(requireContext(), R.string.a06_dang_nhap_van_tay, Toast.LENGTH_SHORT).show()
        }
        quenMatKhau.setOnClickListener {
            moManHinhCon(QuenMatKhauFragment())
        }
        dangKy.setOnClickListener {
            moManHinhCon(DangKyFragment())
        }
        xemTour.setOnClickListener {
            startActivity(Intent(requireContext(), KhachActivity::class.java))
            requireActivity().finish()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                dangNhap.trangThai.collect { trangThai ->
                    val dangGui = trangThai == DangNhapViewModel.TrangThai.DangGui
                    dangNhapBtn.isEnabled = !dangGui
                    dangNhapBtn.setText(if (dangGui) R.string.a06_dang_gui else R.string.a06_dang_nhap)
                    quenMatKhau.isEnabled = !dangGui
                    dangKy.isEnabled = !dangGui
                    xemTour.isEnabled = !dangGui
                    giuFormKhiDangGui.isEnabled = dangGui
                    when (trangThai) {
                        is DangNhapViewModel.TrangThai.DaDangNhap -> {
                            dangNhap.xoaKetQua()
                            if (FirebaseAuth.getInstance().currentUser?.uid == trangThai.uid) {
                                vaoPhanTaiKhoan(requireActivity(), trangThai.hoSo)
                            }
                        }
                        is DangNhapViewModel.TrangThai.Loi -> {
                            dangNhap.xoaKetQua()
                            when (trangThai.thongBao) {
                                R.string.a07_loi_email -> emailTIL.error = getString(trangThai.thongBao)
                                R.string.a06_sai_thong_tin -> matKhauTIL.error = getString(trangThai.thongBao)
                                else -> Toast.makeText(
                                    requireContext(), trangThai.thongBao, Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                        else -> Unit
                    }
                }
            }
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
