package vn.edu.umt.tour.ui.khung

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.docHoSoDeDangNhap
import vn.edu.umt.tour.ui.auth.vaoPhanTaiKhoan

// A00 kiểm tra lại vai trò và trạng thái khóa của phiên Firebase trước khi mở app.
class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Nền màn hình màu xanh đậm nên biểu tượng trên thanh trạng thái để màu trắng
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContentView(R.layout.fragment_a00_khoi_dong)

        // Nền xanh phủ kín màn hình, còn chữ "Phiên bản" ở đáy không bị thanh điều hướng che
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.khoiDongCL)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lifecycleScope.launch {
            delay(THOI_GIAN_CHO)
            lifecycle.withResumed { kiemTraPhien() }
        }
    }

    private fun kiemTraPhien() {
        val auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid
        if (uid == null) {
            moDangNhap()
            return
        }

        docHoSoDeDangNhap(uid).addOnCompleteListener { tacVu ->
            lifecycleScope.launch {
                lifecycle.withResumed {
                    when {
                        auth.currentUser?.uid != uid -> kiemTraPhien()
                        !tacVu.isSuccessful -> baoLoiDocHoSo()
                        else -> {
                            val hoSo = tacVu.result
                            when {
                                hoSo == null -> thoatPhien(R.string.a06_thieu_ho_so)
                                hoSo.biKhoa -> thoatPhien(R.string.a06_tai_khoan_bi_khoa)
                                else -> vaoPhanTaiKhoan(this@SplashActivity, uid, hoSo)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun baoLoiDocHoSo() {
        MaterialAlertDialogBuilder(this)
            .setMessage(R.string.a06_loi_doc_ho_so)
            .setPositiveButton(R.string.a00_thu_lai) { _, _ -> kiemTraPhien() }
            .setNegativeButton(R.string.a10_dang_xuat) { _, _ ->
                FirebaseAuth.getInstance().signOut()
                moDangNhap()
            }
            .setCancelable(false)
            .show()
    }

    private fun thoatPhien(thongBao: Int) {
        FirebaseAuth.getInstance().signOut()
        Toast.makeText(this, thongBao, Toast.LENGTH_LONG).show()
        moDangNhap()
    }

    private fun moDangNhap() {
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }

    companion object {
        // Thời gian hiện màn hình khởi động, tính bằng mili giây
        private const val THOI_GIAN_CHO = 1500L
    }
}
