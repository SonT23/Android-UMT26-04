package vn.edu.umt.tour.ui.khung

import android.os.Bundle
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.DangNhapFragment

// Phần đăng nhập: mở đầu bằng A06 Đăng nhập. Từ A06 mở A07 Đăng ký, A20 Quên mật khẩu vào cùng khung.
class AuthActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_auth)

        // Chừa chỗ cho thanh trạng thái, thanh điều hướng và cả bàn phím,
        // để form dài như A07 Đăng ký cuộn được tới ô đang nhập.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<FrameLayout>(R.id.khung)) { v, insets ->
            val vung = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(vung.left, vung.top, vung.right, vung.bottom)
            insets
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.khung, DangNhapFragment())
                .commit()
        }
    }
}
