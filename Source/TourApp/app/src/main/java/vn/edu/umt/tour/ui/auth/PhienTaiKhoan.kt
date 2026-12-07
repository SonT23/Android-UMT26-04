package vn.edu.umt.tour.ui.auth

import android.app.Activity
import android.content.Intent
import com.google.firebase.firestore.Source
import vn.edu.umt.tour.model.NguoiDung
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.ui.khung.KhachActivity
import vn.edu.umt.tour.ui.khung.QuanTriActivity

internal const val EXTRA_UID_TAI_KHOAN = "vn.edu.umt.tour.uid_tai_khoan"
internal const val EXTRA_UID_DA_NHAP_MAT_KHAU = "vn.edu.umt.tour.uid_da_nhap_mat_khau"

internal fun docHoSoDeDangNhap(uid: String) =
    hoSoTaiKhoan(uid).get(Source.SERVER).continueWith { tacVu ->
        tacVu.result.toObject(NguoiDung::class.java)
    }

internal fun vaoPhanTaiKhoan(
    activity: Activity,
    uid: String,
    hoSo: NguoiDung,
    daNhapMatKhau: Boolean = false
) {
    val manHinh = if (hoSo.vaiTro == NguoiDung.QUAN_TRI) QuanTriActivity::class.java else KhachActivity::class.java
    activity.startActivity(Intent(activity, manHinh).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        putExtra(EXTRA_UID_TAI_KHOAN, uid)
        if (daNhapMatKhau) putExtra(EXTRA_UID_DA_NHAP_MAT_KHAU, uid)
    })
    activity.finish()
}

internal fun veManHinhDangNhap(activity: Activity) {
    activity.startActivity(Intent(activity, AuthActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    })
    activity.finish()
}
