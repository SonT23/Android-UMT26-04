package vn.edu.umt.tour.ui.auth

import android.app.Activity
import android.content.Intent
import com.google.firebase.firestore.Source
import vn.edu.umt.tour.model.NguoiDung
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.ui.khung.KhachActivity
import vn.edu.umt.tour.ui.khung.QuanTriActivity

internal fun docHoSoDeDangNhap(uid: String) =
    hoSoTaiKhoan(uid).get(Source.SERVER).continueWith { tacVu ->
        tacVu.result.toObject(NguoiDung::class.java)
    }

internal fun vaoPhanTaiKhoan(activity: Activity, hoSo: NguoiDung) {
    val manHinh = if (hoSo.vaiTro == NguoiDung.QUAN_TRI) QuanTriActivity::class.java else KhachActivity::class.java
    activity.startActivity(Intent(activity, manHinh))
    activity.finish()
}

internal fun veManHinhDangNhap(activity: Activity) {
    activity.startActivity(Intent(activity, AuthActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    })
    activity.finish()
}
