package vn.edu.umt.tour.ui.khung

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withStarted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import vn.edu.umt.tour.R

// A00 Khởi động: màn hình đầu tiên khi bấm biểu tượng app. Hiện logo khoảng 1,5 giây rồi sang AuthActivity.
// Dùng lại nguyên layout fragment_a00_khoi_dong.xml đã dựng ở giai đoạn giao diện.
// Khi nối Firebase: đã đăng nhập từ trước thì vào thẳng KhachActivity hoặc QuanTriActivity.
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
            // Đợi app đang hiện trên màn hình (người dùng có thể đã bấm Home trong lúc chờ)
            lifecycle.withStarted {
                startActivity(Intent(this@SplashActivity, AuthActivity::class.java))
                // Đóng màn hình khởi động để bấm Back không quay lại đây
                finish()
            }
        }
    }

    companion object {
        // Thời gian hiện màn hình khởi động, tính bằng mili giây
        private const val THOI_GIAN_CHO = 1500L
    }
}
