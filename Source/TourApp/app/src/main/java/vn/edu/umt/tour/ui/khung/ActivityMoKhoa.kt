package vn.edu.umt.tour.ui.khung

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.view.isInvisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.CaiDatLuu
import vn.edu.umt.tour.ui.auth.EXTRA_UID_DA_NHAP_MAT_KHAU
import vn.edu.umt.tour.ui.auth.XacThucVanTay

abstract class ActivityMoKhoa : AppCompatActivity() {
    protected open val choPhepMoBangMatKhau = false
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val trangThai: TrangThaiMoKhoa by viewModels()
    private lateinit var yeuCauVanTay: BiometricPrompt
    private val noiDung: View get() = findViewById(android.R.id.content)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (choPhepMoBangMatKhau && savedInstanceState == null) {
            val uidVuaNhapMatKhau = intent.getStringExtra(EXTRA_UID_DA_NHAP_MAT_KHAU)
            if (uidVuaNhapMatKhau == auth.currentUser?.uid) trangThai.uidDaMoKhoa = uidVuaNhapMatKhau
        }
        intent.removeExtra(EXTRA_UID_DA_NHAP_MAT_KHAU)

        yeuCauVanTay = BiometricPrompt(this, ContextCompat.getMainExecutor(this),
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    val uid = trangThai.uidDangXacThuc
                    trangThai.uidDangXacThuc = null
                    if (uid != null && uid == auth.currentUser?.uid &&
                        lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                    ) {
                        trangThai.uidDaMoKhoa = uid
                        noiDung.isInvisible = false
                    }
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    val uid = trangThai.uidDangXacThuc
                    trangThai.uidDangXacThuc = null
                    if (uid != null && uid == auth.currentUser?.uid &&
                        lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)
                    ) {
                        veDangNhapNeuBiKhoa(uid)
                    }
                }
            }
        )
    }

    override fun onStart() {
        super.onStart()
        val uid = auth.currentUser?.uid
        noiDung.isInvisible = canMoKhoa(uid)
    }

    override fun onResume() {
        super.onResume()
        val uid = auth.currentUser?.uid
        if (isFinishing || uid == null || !noiDung.isInvisible ||
            !canMoKhoa(uid) || trangThai.uidDangXacThuc == uid
        ) return
        if (!XacThucVanTay.khaDung(this)) {
            Toast.makeText(this, R.string.van_tay_khong_kha_dung, Toast.LENGTH_LONG).show()
            veDangNhapNeuBiKhoa(uid)
            return
        }
        trangThai.uidDangXacThuc = uid
        yeuCauVanTay.authenticate(XacThucVanTay.thongTin(this, R.string.van_tay_mo_khoa, R.string.van_tay_dung_mat_khau))
    }

    override fun onStop() {
        if (!isChangingConfigurations) {
            trangThai.uidDaMoKhoa = null
            if (canMoKhoa(auth.currentUser?.uid)) noiDung.isInvisible = true
            if (trangThai.uidDangXacThuc != null) {
                trangThai.uidDangXacThuc = null
                yeuCauVanTay.cancelAuthentication()
            }
        }
        super.onStop()
    }

    private fun canMoKhoa(uid: String?): Boolean =
        uid != null && trangThai.uidDaMoKhoa != uid && CaiDatLuu.daBatVanTay(this, uid)

    private fun veDangNhapNeuBiKhoa(uid: String) {
        if (auth.currentUser?.uid != uid) return
        auth.signOut()
        startActivity(Intent(this, AuthActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}

internal class TrangThaiMoKhoa : ViewModel() {
    var uidDangXacThuc: String? = null
    var uidDaMoKhoa: String? = null
}
