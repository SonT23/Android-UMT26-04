package vn.edu.umt.tour

import android.app.Application
import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import vn.edu.umt.tour.ui.auth.CaiDatLuu

// Lớp Application: chạy một lần mỗi khi app khởi động, trước mọi Activity.
// Khai báo trong AndroidManifest.xml ở thẻ <application android:name=".TourApp">.
class TourApp : Application() {

    override fun onCreate() {
        super.onCreate()
        AppCompatDelegate.setDefaultNightMode(CaiDatLuu.docGiaoDien(this))

        val ngonNgu = CaiDatLuu.docNgonNgu(this) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val quanLyNgonNgu = getSystemService(LocaleManager::class.java)
            val luaChon = LocaleList.forLanguageTags(ngonNgu)
            if (quanLyNgonNgu.applicationLocales != luaChon) {
                quanLyNgonNgu.applicationLocales = luaChon
            }
        } else {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(ngonNgu))
        }
    }
}
