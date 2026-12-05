package vn.edu.umt.tour.ui.auth

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

// TourApp đọc lại ngôn ngữ và giao diện đã chọn khi tiến trình khởi động.
object CaiDatLuu {
    private const val TEN_FILE = "cai_dat"
    private const val GIAO_DIEN = "giao_dien"
    private const val NGON_NGU = "ngon_ngu"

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

    fun docNgonNgu(context: Context): String? =
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).getString(NGON_NGU, null)

    fun luuNgonNgu(context: Context, ngonNgu: String) {
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).edit {
            putString(NGON_NGU, ngonNgu)
        }
    }
}
