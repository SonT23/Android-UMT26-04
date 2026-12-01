package vn.edu.umt.tour.ui.auth

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.NguoiDung

internal class DangNhapViewModel : ViewModel() {
    sealed interface TrangThai {
        data object ChoNhap : TrangThai
        data object DangGui : TrangThai
        data class DaDangNhap(val uid: String, val hoSo: NguoiDung) : TrangThai
        data class Loi(val thongBao: Int) : TrangThai
    }

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val ketQua = MutableStateFlow<TrangThai>(TrangThai.ChoNhap)
    val trangThai = ketQua.asStateFlow()

    fun dangNhap(email: String, matKhau: String) {
        if (ketQua.value == TrangThai.DangGui) return
        ketQua.value = TrangThai.DangGui
        auth.signInWithEmailAndPassword(email, matKhau)
            .addOnSuccessListener { phien ->
                val uid = phien.user?.uid
                if (uid == null) {
                    ketQua.value = TrangThai.Loi(R.string.a06_loi_dang_nhap)
                } else {
                    kiemTraHoSo(uid)
                }
            }
            .addOnFailureListener { loi ->
                val thongBao = when (loi) {
                    is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException ->
                        R.string.a06_sai_thong_tin
                    else -> R.string.a06_loi_dang_nhap
                }
                ketQua.value = TrangThai.Loi(thongBao)
            }
    }

    fun xoaKetQua() {
        ketQua.value = TrangThai.ChoNhap
    }

    private fun kiemTraHoSo(uid: String) {
        docHoSoDeDangNhap(uid)
            .addOnSuccessListener { hoSo ->
                when {
                    hoSo == null -> tuChoi(uid, R.string.a06_thieu_ho_so)
                    hoSo.biKhoa -> tuChoi(uid, R.string.a06_tai_khoan_bi_khoa)
                    else -> ketQua.value = TrangThai.DaDangNhap(uid, hoSo)
                }
            }
            .addOnFailureListener { tuChoi(uid, R.string.a06_loi_doc_ho_so) }
    }

    private fun tuChoi(uid: String, thongBao: Int) {
        if (auth.currentUser?.uid == uid) auth.signOut()
        ketQua.value = TrangThai.Loi(thongBao)
    }
}
