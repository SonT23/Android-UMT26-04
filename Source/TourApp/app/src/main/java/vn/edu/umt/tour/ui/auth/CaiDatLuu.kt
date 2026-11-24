package vn.edu.umt.tour.ui.auth

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

// A19 Cài đặt: lưu lựa chọn giao diện Sáng / Tối / Theo máy vào SharedPreferences,
// để tắt app mở lại vẫn giữ. Lớp TourApp đọc lại lúc app khởi động.
// Ngôn ngữ không lưu ở đây: AppCompat tự lưu (xem AppLocalesMetadataHolderService trong AndroidManifest.xml).
object CaiDatLuu {
    private const val TEN_FILE = "cai_dat"
    private const val GIAO_DIEN = "giao_dien"

    // Chưa chọn lần nào thì theo giao diện của máy
    fun docGiaoDien(context: Context): Int {
        return context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE)
            .getInt(GIAO_DIEN, AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    fun luuGiaoDien(context: Context, cheDo: Int) {
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).edit {
            putInt(GIAO_DIEN, cheDo)
        }
    }
}
