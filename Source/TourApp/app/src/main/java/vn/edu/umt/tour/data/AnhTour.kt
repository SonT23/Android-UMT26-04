package vn.edu.umt.tour.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.util.Base64
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

/**
 * Ảnh tour (D6, Phúc). Không dùng Firebase Storage vì cần gói trả phí, nên ảnh được nén nhỏ
 * rồi lưu thẳng trong tour.anh trên Firestore, dạng chuỗi "data:image/jpeg;base64,...".
 * Nhờ vậy khách ở máy khác cũng thấy ảnh. Mỗi ảnh: cạnh dài tối đa 720 px, khoảng 70 KB;
 * mỗi tour tối đa 5 ảnh để document không vượt giới hạn 1 MB của Firestore.
 *
 * Module khác hiện ảnh tour: AnhTour.giaiMa(tour.anh[0]) trả Bitmap (null nếu chuỗi hỏng hoặc không phải ảnh nén).
 */
object AnhTour {
    const val TIEN_TO = "data:image/jpeg;base64,"
    const val CANH_DAI_TOI_DA = 720
    const val DUNG_LUONG_TOI_DA = 70 * 1024
    const val SO_ANH_TOI_DA = 5

    /** Kích thước sau khi thu nhỏ để cạnh dài không quá canhToiDa (ảnh nhỏ hơn thì giữ nguyên) */
    fun kichThuocThuNho(rong: Int, cao: Int, canhToiDa: Int = CANH_DAI_TOI_DA): Pair<Int, Int> {
        val dai = maxOf(rong, cao)
        if (dai <= canhToiDa || rong <= 0 || cao <= 0) return rong to cao
        val tiLe = canhToiDa.toDouble() / dai
        return maxOf(1, (rong * tiLe).roundToInt()) to maxOf(1, (cao * tiLe).roundToInt())
    }

    /** Hệ số lấy mẫu (lũy thừa của 2) khi đọc ảnh lớn từ máy, để không tốn bộ nhớ */
    fun heSoLayMau(rong: Int, cao: Int, canhToiDa: Int = CANH_DAI_TOI_DA): Int {
        var heSo = 1
        while (maxOf(rong, cao) / (heSo * 2) >= canhToiDa) heSo *= 2
        return heSo
    }

    /** Chuỗi có phải ảnh nén kiểu này không */
    fun laAnhNen(chuoi: String): Boolean = chuoi.startsWith("data:image/") && ";base64," in chuoi

    /** Phần base64 của chuỗi ảnh, null nếu không phải ảnh nén */
    fun phanBase64(chuoi: String): String? = if (laAnhNen(chuoi)) chuoi.substringAfter(";base64,") else null

    /**
     * Nén ảnh: xoay đúng chiều (camera trả kèm số độ cần xoay), thu nhỏ, rồi JPEG giảm dần
     * chất lượng từ 80 tới khi không quá DUNG_LUONG_TOI_DA. Chạy ở luồng nền (Dispatchers.Default).
     */
    fun nen(goc: Bitmap, xoayDo: Int = 0): String {
        val (rong, cao) = kichThuocThuNho(goc.width, goc.height)
        var anh = if (rong != goc.width || cao != goc.height) Bitmap.createScaledBitmap(goc, rong, cao, true) else goc
        if (xoayDo % 360 != 0) {
            val m = Matrix().apply { postRotate(xoayDo.toFloat()) }
            anh = Bitmap.createBitmap(anh, 0, 0, anh.width, anh.height, m, true)
        }
        var chatLuong = 80
        var byte: ByteArray
        do {
            val luong = ByteArrayOutputStream()
            anh.compress(Bitmap.CompressFormat.JPEG, chatLuong, luong)
            byte = luong.toByteArray()
            chatLuong -= 10
        } while (byte.size > DUNG_LUONG_TOI_DA && chatLuong >= 30)
        return TIEN_TO + Base64.encodeToString(byte, Base64.NO_WRAP)
    }

    /** Giải mã chuỗi ảnh trong tour.anh ra Bitmap để hiện lên ImageView */
    fun giaiMa(chuoi: String): Bitmap? {
        val b64 = phanBase64(chuoi) ?: return null
        val byte = try {
            Base64.decode(b64, Base64.DEFAULT)
        } catch (e: IllegalArgumentException) {
            return null
        }
        return BitmapFactory.decodeByteArray(byte, 0, byte.size)
    }

    /** Đọc ảnh người dùng chọn trong máy (Photo Picker). Máy Android 9 trở lên tự xoay đúng chiều theo EXIF. */
    fun docTuUri(context: Context, uri: Uri): Bitmap? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val nguon = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(nguon) { boGiaiMa, thongTin, _ ->
                val (r, c) = kichThuocThuNho(thongTin.size.width, thongTin.size.height)
                boGiaiMa.setTargetSize(r, c)
                boGiaiMa.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        } else {
            val bien = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bien) }
            val tuyChon = BitmapFactory.Options().apply { inSampleSize = heSoLayMau(bien.outWidth, bien.outHeight) }
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, tuyChon) }
        }
    } catch (e: Exception) {
        null
    }
}
