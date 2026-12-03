package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DiemDung
import kotlin.math.abs
import kotlin.math.roundToLong

// D8: các hàm dùng chung khi chọn tọa độ trên bản đồ (A24) cho điểm đến (A12),
// điểm tập trung (A14) và điểm dừng của từng ngày (A14 Điểm dừng).
// Phần không dính tới Android (làm tròn, kiểm tra giờ, ghép tên) có unit test trong ViTriTest.

/** Kết quả A24 trả về qua setFragmentResult: tọa độ và tên địa điểm (có thể rỗng) */
data class ViTriChon(val viDo: Double, val kinhDo: Double, val ten: String)

private const val VI_DO = "vi_do"
private const val KINH_DO = "kinh_do"
private const val TEN = "ten"

fun ViTriChon.thanhBundle(): Bundle = bundleOf(VI_DO to viDo, KINH_DO to kinhDo, TEN to ten)

fun Bundle.thanhViTriChon(): ViTriChon =
    ViTriChon(getDouble(VI_DO), getDouble(KINH_DO), getString(TEN).orEmpty())

/** Làm tròn 6 chữ số thập phân (sai số dưới 0,2 m), để Firestore và màn hình không hiện số dài */
fun lamTronToaDo(giaTri: Double): Double = (giaTri * 1_000_000).roundToLong() / 1_000_000.0

/** Đã chọn tọa độ chưa: Firestore để 0, 0 khi chưa chọn (biển ngoài khơi châu Phi, không thể là tour) */
fun daCoToaDo(viDo: Double, kinhDo: Double): Boolean = !(viDo == 0.0 && kinhDo == 0.0)

/** Tọa độ nằm trong giới hạn của Trái Đất */
fun toaDoHopLe(viDo: Double, kinhDo: Double): Boolean = abs(viDo) <= 90.0 && abs(kinhDo) <= 180.0

/** Giờ điểm dừng dạng "08:00" như Docs/Firestore.md: hai chữ số giờ 00–23, hai chữ số phút 00–59 */
fun gioHopLe(gio: String): Boolean = Regex("([01]\\d|2[0-3]):[0-5]\\d").matches(gio)

/** Chuẩn hóa giờ người dùng gõ: "8:5" thành "08:05", "0830" thành "08:30"; sai thì trả null */
fun chuanHoaGio(gio: String): String? {
    val s = gio.trim()
    val phan = when {
        ":" in s -> s.split(":")
        s.length in 3..4 && s.all { it.isDigit() } -> listOf(s.dropLast(2), s.takeLast(2))
        s.length in 1..2 && s.all { it.isDigit() } -> listOf(s, "0")
        else -> return null
    }
    if (phan.size != 2) return null
    val h = phan[0].toIntOrNull() ?: return null
    val m = phan[1].toIntOrNull() ?: return null
    val ketQua = "%02d:%02d".format(h, m)
    return if (gioHopLe(ketQua)) ketQua else null
}

/** Điểm dừng sắp theo giờ (giờ dạng "HH:mm" nên so chuỗi là đúng), cùng giờ thì giữ thứ tự cũ */
fun sapTheoGio(ds: List<DiemDung>): List<DiemDung> = ds.sortedBy { it.gio }

/**
 * Tên ngắn cho địa điểm từ các phần của địa chỉ Geocoder trả về (tên địa điểm, đường, phường, quận, tỉnh):
 * bỏ phần rỗng, phần trùng, phần chỉ là số nhà, mã Plus Code (ví dụ "WFR5+588"), lấy tối đa 3 phần đầu.
 */
fun ghepTenDiaChi(cacPhan: List<String?>): String =
    cacPhan.asSequence()
        .mapNotNull { it?.trim() }
        .filter { it.isNotEmpty() && !it.all { c -> c.isDigit() || c == '/' } && !MA_PLUS_CODE.matches(it) }
        .distinct()
        .take(3)
        .joinToString(", ")

// Plus Code của Google (Geocoder trả về khi chỗ đó không có tên): 4–8 ký tự, dấu +, 2–3 ký tự
private val MA_PLUS_CODE = Regex("[23456789CFGHJMPQRVWX]{4,8}\\+[23456789CFGHJMPQRVWX]{2,3}", RegexOption.IGNORE_CASE)

// Đổi danh sách điểm dừng qua lại với Bundle để truyền giữa A14 và màn hình Điểm dừng
private const val DS_TEN = "ds_ten"
private const val DS_GIO = "ds_gio"
private const val DS_VI_DO = "ds_vi_do"
private const val DS_KINH_DO = "ds_kinh_do"

fun diemDungThanhBundle(ds: List<DiemDung>): Bundle = bundleOf(
    DS_TEN to ArrayList(ds.map { it.ten }),
    DS_GIO to ArrayList(ds.map { it.gio }),
    DS_VI_DO to ds.map { it.viDo }.toDoubleArray(),
    DS_KINH_DO to ds.map { it.kinhDo }.toDoubleArray()
)

fun bundleThanhDiemDung(b: Bundle): List<DiemDung> {
    val ten = b.getStringArrayList(DS_TEN) ?: return emptyList()
    val gio = b.getStringArrayList(DS_GIO).orEmpty()
    val viDo = b.getDoubleArray(DS_VI_DO) ?: DoubleArray(0)
    val kinhDo = b.getDoubleArray(DS_KINH_DO) ?: DoubleArray(0)
    return ten.indices.map { i ->
        DiemDung(ten[i], gio.getOrElse(i) { "" }, viDo.getOrElse(i) { 0.0 }, kinhDo.getOrElse(i) { 0.0 })
    }
}

/** Mở một màn hình của module D chồng lên màn hình hiện tại; Back thì quay lại (README, mục "Nút Quay lại") */
fun Fragment.moManHinhD(manHinh: Fragment) {
    parentFragmentManager.beginTransaction()
        .replace(R.id.khung, manHinh)
        .addToBackStack(null)
        .commit()
}
