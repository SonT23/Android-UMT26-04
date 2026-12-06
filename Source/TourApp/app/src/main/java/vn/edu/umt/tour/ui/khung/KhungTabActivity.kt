package vn.edu.umt.tour.ui.khung

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isInvisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.EXTRA_UID_TAI_KHOAN

/**
 * Phần chung của KhachActivity và QuanTriActivity: khung id "khung" chứa màn hình đang mở,
 * bên dưới là thanh điều hướng 5 tab. Lớp con chỉ khai báo 2 thứ:
 *   - menuTab: file menu chứa 5 tab
 *   - manHinhGoc(idTab): màn hình gốc của từng tab
 */
abstract class KhungTabActivity : ActivityMoKhoa() {

    final override val choPhepMoBangMatKhau = true

    abstract val menuTab: Int

    abstract fun manHinhGoc(idTab: Int): Fragment

    private lateinit var thanhDuoiBNV: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_khung_tab)

        // Chừa chỗ cho thanh trạng thái ở trên. Phía dưới thì BottomNavigationView tự chừa chỗ
        // cho thanh điều hướng của máy.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<FrameLayout>(R.id.khung)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        thanhDuoiBNV = findViewById(R.id.thanhDuoiBNV)
        thanhDuoiBNV.inflateMenu(menuTab)

        // Bấm sang tab khác: mở màn hình gốc của tab đó
        thanhDuoiBNV.setOnItemSelectedListener { tab ->
            moTab(tab.itemId)
            true
        }
        // Bấm lại tab đang mở: đóng các màn hình con, quay về màn hình gốc của tab
        thanhDuoiBNV.setOnItemReselectedListener {
            supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        }

        // Lần đầu mở thì hiện tab đầu tiên. Khi xoay máy (savedInstanceState khác null),
        // Android tự khôi phục màn hình đang mở và tab đang chọn, không gắn thêm lần nữa.
        if (savedInstanceState == null) {
            moTab(idTabDau())
        }

        // Nút Back của máy (và nút ← trong màn hình, vì nút đó gọi onBackPressed):
        //   1. đang mở màn hình con thì quay về màn hình trước
        //   2. đang ở màn hình gốc của tab khác thì về tab đầu tiên
        //   3. đang ở tab đầu tiên thì thoát như bình thường
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                } else if (thanhDuoiBNV.selectedItemId != idTabDau()) {
                    thanhDuoiBNV.selectedItemId = idTabDau()
                } else {
                    // Tạm tắt xử lý của mình để Android làm như Back bình thường, rồi bật lại.
                    // Android 12 trở lên chỉ đưa app xuống nền chứ không đóng, mở lại vẫn cần xử lý này.
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                    isEnabled = true
                }
            }
        })
    }

    // Xóa các màn hình con đang mở của tab cũ (để Back không quay về tab cũ),
    // rồi thay màn hình gốc của tab mới vào khung
    private fun moTab(idTab: Int) {
        supportFragmentManager.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE)
        supportFragmentManager.beginTransaction()
            .replace(R.id.khung, manHinhGoc(idTab))
            .commit()
    }

    private fun idTabDau(): Int = thanhDuoiBNV.menu.getItem(0).itemId

    override fun onStart() {
        super.onStart()
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        val uidDaKiemTra = intent.getStringExtra(EXTRA_UID_TAI_KHOAN)
        if (uid != uidDaKiemTra || (uid == null && this is QuanTriActivity)) {
            findViewById<View>(android.R.id.content).isInvisible = true
            startActivity(Intent(this, SplashActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }
}
