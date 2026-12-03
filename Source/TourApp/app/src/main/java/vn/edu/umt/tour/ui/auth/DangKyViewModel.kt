package vn.edu.umt.tour.ui.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.NguoiDung

internal class DangKyViewModel : ViewModel() {
    sealed interface TrangThai {
        data object ChoNhap : TrangThai
        data object DangGui : TrangThai
        data class DaDangKy(val uid: String, val hoSo: NguoiDung) : TrangThai
        data class Loi(val thongBao: Int) : TrangThai
    }

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val ketQua = MutableStateFlow<TrangThai>(TrangThai.ChoNhap)
    val trangThai = ketQua.asStateFlow()

    fun taoTaiKhoan(hoSo: NguoiDung, matKhau: String) {
        if (ketQua.value == TrangThai.DangGui) return
        ketQua.value = TrangThai.DangGui
        auth.createUserWithEmailAndPassword(hoSo.email, matKhau)
            .addOnSuccessListener { phien ->
                val nguoiDung = phien.user
                if (nguoiDung == null) {
                    ketQua.value = TrangThai.Loi(R.string.a07_loi_dang_ky)
                } else {
                    luuHoSo(nguoiDung, hoSo)
                }
            }
            .addOnFailureListener { loi ->
                when {
                    loi is FirebaseAuthUserCollisionException -> thuTiepTucDangKy(hoSo, matKhau)
                    loi is FirebaseAuthWeakPasswordException ->
                        ketQua.value = TrangThai.Loi(R.string.a07_mat_khau_firebase)
                    (loi as? FirebaseAuthException)?.errorCode == "ERROR_INVALID_EMAIL" ->
                        ketQua.value = TrangThai.Loi(R.string.a07_loi_email)
                    (loi as? FirebaseAuthException)?.errorCode == "ERROR_OPERATION_NOT_ALLOWED" ->
                        ketQua.value = TrangThai.Loi(R.string.xac_thuc_chua_bat_email)
                    else -> ketQua.value = TrangThai.Loi(R.string.a07_loi_dang_ky)
                }
            }
    }

    fun xoaThongBao() {
        ketQua.value = TrangThai.ChoNhap
    }

    private fun thuTiepTucDangKy(hoSo: NguoiDung, matKhau: String) {
        // Lần đăng ký trước có thể đã tạo tài khoản Auth nhưng chưa ghi được hồ sơ.
        auth.signInWithEmailAndPassword(hoSo.email, matKhau)
            .addOnSuccessListener { phien ->
                val nguoiDung = phien.user
                if (nguoiDung == null) {
                    ketQua.value = TrangThai.Loi(R.string.a07_email_da_dung)
                } else {
                    luuHoSo(nguoiDung, hoSo)
                }
            }
            .addOnFailureListener { ketQua.value = TrangThai.Loi(R.string.a07_email_da_dung) }
    }

    private fun luuHoSo(nguoiDung: FirebaseUser, hoSo: NguoiDung) {
        val uid = nguoiDung.uid
        val hoSoMoi = hoSo.copy(email = nguoiDung.email ?: hoSo.email)
        val document = hoSoTaiKhoan(uid)
        FirebaseFirestore.getInstance().runTransaction { giaoDich ->
            if (giaoDich.get(document).exists()) return@runTransaction false
            giaoDich.set(
                document,
                mapOf(
                    "hoTen" to hoSoMoi.hoTen,
                    "email" to hoSoMoi.email,
                    "soDienThoai" to hoSoMoi.soDienThoai,
                    "vaiTro" to hoSoMoi.vaiTro,
                    "biKhoa" to hoSoMoi.biKhoa,
                    "anhDaiDien" to hoSoMoi.anhDaiDien,
                    "taoLuc" to hoSoMoi.taoLuc
                )
            )
            true
        }.addOnSuccessListener { daTao ->
            if (daTao && auth.currentUser?.uid == uid) {
                ketQua.value = TrangThai.DaDangKy(uid, hoSoMoi)
            } else {
                baoLoi(uid, if (daTao) R.string.a07_loi_dang_ky else R.string.a07_email_da_dung)
            }
        }.addOnFailureListener {
            baoLoi(uid, R.string.a07_loi_ghi_ho_so)
        }
    }

    private fun baoLoi(uid: String, thongBao: Int) {
        if (auth.currentUser?.uid == uid) auth.signOut()
        ketQua.value = TrangThai.Loi(thongBao)
    }
}
