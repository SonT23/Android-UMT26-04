package vn.edu.umt.tour.ui.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.NguoiDung

internal class DangKyViewModel : ViewModel() {
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val ketQua = MutableStateFlow<Int?>(null)
    val trangThai = ketQua.asStateFlow()

    fun taoTaiKhoan(hoSo: NguoiDung, matKhau: String) {
        if (ketQua.value == R.string.a07_dang_gui) return
        ketQua.value = R.string.a07_dang_gui
        auth.createUserWithEmailAndPassword(hoSo.email, matKhau)
            .addOnSuccessListener { phien ->
                val nguoiDung = phien.user
                if (nguoiDung == null) {
                    ketQua.value = R.string.a07_loi_dang_ky
                } else {
                    luuHoSo(nguoiDung, hoSo)
                }
            }
            .addOnFailureListener { loi ->
                if (loi is FirebaseAuthUserCollisionException) {
                    // Cho phép hoàn tất lần đăng ký bị gián đoạn sau khi đã tạo tài khoản Auth.
                    auth.signInWithEmailAndPassword(hoSo.email, matKhau)
                        .addOnSuccessListener { phien ->
                            val nguoiDung = phien.user
                            if (nguoiDung == null) {
                                ketQua.value = R.string.a07_email_da_dung
                            } else {
                                luuHoSo(nguoiDung, hoSo)
                            }
                        }
                        .addOnFailureListener { ketQua.value = R.string.a07_email_da_dung }
                } else {
                    ketQua.value = R.string.a07_loi_dang_ky
                }
            }
    }

    fun xoaThongBao() {
        ketQua.value = null
    }

    private fun luuHoSo(nguoiDung: FirebaseUser, hoSo: NguoiDung) {
        val document = hoSoTaiKhoan(nguoiDung.uid)
        FirebaseFirestore.getInstance().runTransaction { giaoDich ->
            if (giaoDich.get(document).exists()) return@runTransaction false
            giaoDich.set(
                document,
                mapOf(
                    "hoTen" to hoSo.hoTen,
                    "email" to hoSo.email,
                    "soDienThoai" to hoSo.soDienThoai,
                    "vaiTro" to hoSo.vaiTro,
                    "biKhoa" to hoSo.biKhoa,
                    "anhDaiDien" to hoSo.anhDaiDien,
                    "taoLuc" to hoSo.taoLuc
                )
            )
            true
        }.addOnSuccessListener { daTao ->
            ketThuc(nguoiDung, if (daTao) R.string.a07_thanh_cong else R.string.a07_email_da_dung)
        }.addOnFailureListener {
            ketThuc(nguoiDung, R.string.a07_loi_dang_ky)
        }
    }

    private fun ketThuc(nguoiDung: FirebaseUser, thongBao: Int) {
        if (auth.currentUser?.uid == nguoiDung.uid) auth.signOut()
        ketQua.value = thongBao
    }
}
