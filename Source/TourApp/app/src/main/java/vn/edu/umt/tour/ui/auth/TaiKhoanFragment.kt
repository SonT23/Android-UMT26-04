package vn.edu.umt.tour.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.NguoiDung
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.ui.khung.KhungTabActivity

// A10 hiển thị email từ phiên Firebase và thông tin cá nhân từ Firestore.
class TaiKhoanFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a10_tai_khoan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val trongTourApp = activity is KhungTabActivity
        val nguoiDung = auth.currentUser.takeIf { trongTourApp }
        val emailTV = view.findViewById<TextView>(R.id.emailTV)
        when {
            !trongTourApp -> {
                emailTV.text = DuLieuMau.EMAIL
                hienHoSo(view, DuLieuMau.HO_TEN, DuLieuMau.SO_DIEN_THOAI)
            }
            nguoiDung == null -> hienTaiKhoanKhach(view)
            else -> {
                emailTV.text = nguoiDung.email.orEmpty()
                hienHoSo(view, nguoiDung.displayName.orEmpty(), "")
                hoSoTaiKhoan(nguoiDung.uid).get().addOnSuccessListener { document ->
                    if (this.view !== view || auth.currentUser?.uid != nguoiDung.uid) {
                        return@addOnSuccessListener
                    }
                    val hoSo = document.toObject(NguoiDung::class.java) ?: return@addOnSuccessListener
                    hienHoSo(view, hoSo.hoTen, hoSo.soDienThoai)
                }
            }
        }

        // Chụp ảnh đại diện làm sau
        view.findViewById<ImageView>(R.id.doiAnhIV).setOnClickListener {
            thongBao(R.string.a10_doi_anh)
        }
        view.findViewById<Button>(R.id.luuBtn).setOnClickListener {
            thongBao(R.string.a10_luu_thay_doi)
        }
        view.findViewById<LinearLayout>(R.id.doiMatKhauLL).setOnClickListener {
            thongBao(R.string.a10_doi_mat_khau)
        }
        // Nút bánh răng và dòng "Cài đặt" cùng mở A19 Cài đặt. addToBackStack: bấm Back quay về A10.
        view.findViewById<ImageView>(R.id.caiDatIV).setOnClickListener {
            moCaiDat()
        }
        view.findViewById<LinearLayout>(R.id.caiDatLL).setOnClickListener {
            moCaiDat()
        }
        view.findViewById<LinearLayout>(R.id.dangXuatLL).setOnClickListener {
            if (trongTourApp) auth.signOut()
            startActivity(Intent(requireContext(), AuthActivity::class.java).apply {
                if (trongTourApp) {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
            })
            requireActivity().finish()
        }
    }

    private fun hienTaiKhoanKhach(view: View) {
        view.findViewById<TextView>(R.id.anhDaiDienTV).text = "?"
        view.findViewById<TextView>(R.id.hoTenTV).setText(R.string.a10_chua_dang_nhap)
        view.findViewById<TextView>(R.id.dangXuatTV).setText(R.string.a06_dang_nhap)
        for (id in listOf(
            R.id.doiAnhIV, R.id.thongTinTV, R.id.hoTenTIL, R.id.soDienThoaiTIL,
            R.id.luuBtn, R.id.doiMatKhauLL
        )) {
            view.findViewById<View>(id).visibility = View.GONE
        }
    }

    private fun hienHoSo(view: View, hoTen: String, soDienThoai: String) {
        val ten = hoTen.trim().substringAfterLast(' ')
        view.findViewById<TextView>(R.id.anhDaiDienTV).text = ten.take(1).uppercase()
        view.findViewById<TextView>(R.id.hoTenTV).text = hoTen
        view.findViewById<TextInputEditText>(R.id.hoTenET).setText(hoTen)
        view.findViewById<TextInputEditText>(R.id.soDienThoaiET).setText(soDienThoai)
    }

    private fun moCaiDat() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, CaiDatFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun thongBao(chuoi: Int) {
        Toast.makeText(requireContext(), chuoi, Toast.LENGTH_SHORT).show()
    }
}
