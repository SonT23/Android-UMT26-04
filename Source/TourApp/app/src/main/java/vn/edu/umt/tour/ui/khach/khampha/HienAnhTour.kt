package vn.edu.umt.tour.ui.khach.khampha

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.View
import android.widget.ImageView
import vn.edu.umt.tour.data.AnhTour

// Hiện ảnh tour lên các màn hình của khách (A01, A02, A03, A21).
// Ảnh do quản trị chụp hoặc chọn ở D6 (module D), lưu trong tour.anh trên Firestore dạng
// "data:image/jpeg;base64,..." (xem data/AnhTour.kt). Không có Firebase Storage nên không có link ảnh.
//
// Mỗi chỗ có ảnh gồm 2 ImageView chồng lên nhau: anhIV là hình giữ chỗ (nền xám, biểu tượng ảnh),
// anhTourIV là ảnh thật nằm trên. Có ảnh thì hiện anhTourIV, không có thì ẩn để lộ hình giữ chỗ bên dưới.

// Thẻ nhỏ (A02, A21) chỉ cần ảnh cạnh dài khoảng 360 px; thẻ lớn (A01, A03) dùng cả ảnh 720 px
const val ANH_NHO = 360
const val ANH_LON = 720

// Hiện chuỗi ảnh lên anhTourIV. Thẻ trong RecyclerView được dùng lại cho tour khác khi cuộn,
// nên lần nào cũng phải gán cả hai trường hợp (có ảnh và không có ảnh).
fun hienAnhTour(anhTourIV: ImageView, chuoi: String, canhToiDa: Int) {
    val anh = giaiMaAnh(chuoi, canhToiDa)
    if (anh == null) {
        anhTourIV.setImageDrawable(null)
        anhTourIV.visibility = View.GONE
    } else {
        anhTourIV.setImageBitmap(anh)
        anhTourIV.visibility = View.VISIBLE
    }
}

// Đổi chuỗi ảnh thành Bitmap, đọc thu nhỏ (inSampleSize) cho cạnh dài còn khoảng canhToiDa px
// để đỡ tốn bộ nhớ và đỡ giật khi cuộn. Chuỗi rỗng hoặc hỏng thì trả null.
fun giaiMaAnh(chuoi: String, canhToiDa: Int): Bitmap? {
    val base64 = AnhTour.phanBase64(chuoi) ?: return null
    val byte = try {
        Base64.decode(base64, Base64.DEFAULT)
    } catch (e: IllegalArgumentException) {
        return null
    }
    // Lần 1 chỉ đọc kích thước ảnh, lần 2 mới đọc ảnh với hệ số thu nhỏ
    val kichThuoc = BitmapFactory.Options()
    kichThuoc.inJustDecodeBounds = true
    BitmapFactory.decodeByteArray(byte, 0, byte.size, kichThuoc)
    val tuyChon = BitmapFactory.Options()
    tuyChon.inSampleSize = AnhTour.heSoLayMau(kichThuoc.outWidth, kichThuoc.outHeight, canhToiDa)
    return BitmapFactory.decodeByteArray(byte, 0, byte.size, tuyChon)
}
