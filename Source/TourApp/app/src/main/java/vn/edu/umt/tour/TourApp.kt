package vn.edu.umt.tour

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import vn.edu.umt.tour.ui.auth.CaiDatLuu

// Lớp Application: chạy một lần mỗi khi app khởi động, trước mọi Activity.
// Khai báo trong AndroidManifest.xml ở thẻ <application android:name=".TourApp">.
class TourApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // A19 Cài đặt: áp dụng lại giao diện Sáng / Tối đã chọn lần trước
        AppCompatDelegate.setDefaultNightMode(CaiDatLuu.docGiaoDien(this))
    }
}
