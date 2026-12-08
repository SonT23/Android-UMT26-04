package vn.edu.umt.tour.ui.auth

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.edit

// TourApp đọc lại ngôn ngữ và giao diện đã chọn khi tiến trình khởi động.
object CaiDatLuu {
    private const val TEN_FILE = "cai_dat"
    private const val GIAO_DIEN = "giao_dien"
    private const val NGON_NGU = "ngon_ngu"
    private const val CAP_NHAT_DON = "cap_nhat_don"
    private const val NHAC_LICH = "nhac_lich"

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

    // Giữ mặc định bật như trên màn hình A19 cho người chưa chọn.
    fun capNhatDonBat(context: Context): Boolean =
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).getBoolean(CAP_NHAT_DON, true)

    fun luuCapNhatDon(context: Context, daBat: Boolean) {
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).edit {
            putBoolean(CAP_NHAT_DON, daBat)
        }
    }

    fun nhacLichBat(context: Context): Boolean =
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).getBoolean(NHAC_LICH, true)

    fun luuNhacLich(context: Context, daBat: Boolean) {
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).edit {
            putBoolean(NHAC_LICH, daBat)
        }
    }

    fun daBatVanTay(context: Context, uid: String): Boolean =
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE)
            .getBoolean("van_tay_$uid", false)

    fun luuVanTay(context: Context, uid: String, daBat: Boolean) {
        context.getSharedPreferences(TEN_FILE, Context.MODE_PRIVATE).edit {
            if (daBat) putBoolean("van_tay_$uid", true) else remove("van_tay_$uid")
        }
    }
}
