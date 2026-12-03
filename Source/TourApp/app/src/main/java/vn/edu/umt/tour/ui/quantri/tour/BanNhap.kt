package vn.edu.umt.tour.ui.quantri.tour

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.DiemTapTrung
import vn.edu.umt.tour.model.NgayLichTrinh
import vn.edu.umt.tour.model.Tour

/**
 * D7: toàn bộ form A14 tại một thời điểm, để lưu nháp vào Room (bảng nhap_tour, cột du_lieu dạng JSON).
 * Số ngày, số đêm giữ nguyên chữ người dùng gõ (có thể đang trống), chỉ đổi ra số khi gửi lên Firestore.
 */
data class BanNhap(
    val ten: String = "",
    val maDiemDen: String = "",
    val tenDiemDen: String = "",
    val soNgay: String = "",
    val soDem: String = "",
    val noiBat: Boolean = false,
    val hienThi: Boolean = true,
    val anh: List<String> = emptyList(),
    val diemTapTrung: DiemTapTrung = DiemTapTrung(),
    val lichTrinh: List<NgayLichTrinh> = emptyList()
)

fun BanNhap.thanhJson(): String {
    val o = JSONObject()
    o.put("ten", ten)
    o.put("maDiemDen", maDiemDen)
    o.put("tenDiemDen", tenDiemDen)
    o.put("soNgay", soNgay)
    o.put("soDem", soDem)
    o.put("noiBat", noiBat)
    o.put("hienThi", hienThi)
    o.put("anh", JSONArray(anh))
    o.put(
        "diemTapTrung",
        JSONObject().put("ten", diemTapTrung.ten).put("viDo", diemTapTrung.viDo).put("kinhDo", diemTapTrung.kinhDo)
    )
    val ngay = JSONArray()
    for (n in lichTrinh) {
        val diemDung = JSONArray()
        for (d in n.diemDung) {
            diemDung.put(JSONObject().put("ten", d.ten).put("gio", d.gio).put("viDo", d.viDo).put("kinhDo", d.kinhDo))
        }
        ngay.put(
            JSONObject().put("ngay", n.ngay).put("tieuDe", n.tieuDe).put("moTa", n.moTa).put("diemDung", diemDung)
        )
    }
    o.put("lichTrinh", ngay)
    return o.toString()
}

/** Đọc lại bản nháp; JSON hỏng (bản cũ, sửa tay) thì trả null để bỏ qua */
fun banNhapTuJson(chuoi: String): BanNhap? = try {
    val o = JSONObject(chuoi)
    val anh = o.optJSONArray("anh") ?: JSONArray()
    val dt = o.optJSONObject("diemTapTrung") ?: JSONObject()
    val ngay = o.optJSONArray("lichTrinh") ?: JSONArray()
    BanNhap(
        ten = o.optString("ten"),
        maDiemDen = o.optString("maDiemDen"),
        tenDiemDen = o.optString("tenDiemDen"),
        soNgay = o.optString("soNgay"),
        soDem = o.optString("soDem"),
        noiBat = o.optBoolean("noiBat"),
        hienThi = o.optBoolean("hienThi", true),
        anh = (0 until anh.length()).map { anh.getString(it) },
        diemTapTrung = DiemTapTrung(dt.optString("ten"), dt.optDouble("viDo", 0.0), dt.optDouble("kinhDo", 0.0)),
        lichTrinh = (0 until ngay.length()).map { i ->
            val n = ngay.getJSONObject(i)
            val dd = n.optJSONArray("diemDung") ?: JSONArray()
            NgayLichTrinh(
                ngay = n.optLong("ngay"),
                tieuDe = n.optString("tieuDe"),
                moTa = n.optString("moTa"),
                diemDung = (0 until dd.length()).map { j ->
                    val d = dd.getJSONObject(j)
                    DiemDung(d.optString("ten"), d.optString("gio"), d.optDouble("viDo", 0.0), d.optDouble("kinhDo", 0.0))
                }
            )
        }
    )
} catch (e: JSONException) {
    null
}

/**
 * Đổi bản nháp đã kiểm tra hợp lệ thành Tour để KhoQuanTriTour.luuTour gửi lên Firestore.
 * id rỗng là tour mới. Số ngày, số đêm sai thì trả null (không gửi).
 */
fun BanNhap.thanhTour(id: String): Tour? {
    val n = soNgay.trim().toLongOrNull() ?: return null
    val d = soDem.trim().toLongOrNull() ?: 0L
    if (ten.isBlank() || maDiemDen.isEmpty() || n < 1 || d > n || d < 0) return null
    return Tour(
        id = id, ten = ten.trim(), maDiemDen = maDiemDen, tenDiemDen = tenDiemDen, soNgay = n, soDem = d,
        noiBat = noiBat, hienThi = hienThi, anh = anh, diemTapTrung = diemTapTrung, lichTrinh = lichTrinh
    )
}

/** Khóa bản nháp trong bảng nhap_tour: mã tour, hoặc "MOI" cho tour đang thêm mới */
fun khoaNhap(maTour: String?): String = maTour ?: KHOA_TOUR_MOI

const val KHOA_TOUR_MOI = "MOI"
