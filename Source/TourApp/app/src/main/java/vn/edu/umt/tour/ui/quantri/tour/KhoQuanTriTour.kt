package vn.edu.umt.tour.ui.quantri.tour

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DiemDen
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.NgayLichTrinh
import vn.edu.umt.tour.model.Tour

/**
 * Module D đọc, ghi Firestore (tuần 9): collection diem_den, tour, dot_khoi_hanh theo Docs/Firestore.md.
 *
 * - Hàm "nghe..." đăng ký nghe thay đổi: gọi lại ngay lần đầu và mỗi khi dữ liệu trên Firestore đổi,
 *   nên A12, A13 tự cập nhật sau khi thêm, sửa, xóa mà không phải tải lại. Màn hình phải gọi
 *   remove() trên ListenerRegistration trả về khi đóng (onDestroyView).
 * - Hàm ghi gọi xong(null) khi thành công, xong(loi) khi lỗi.
 * - Ghi bằng Map (không ghi cả lớp model) để không lưu thêm trường "id" vào document:
 *   id chính là id của document.
 */
object KhoQuanTriTour {

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    // ---------- Đọc ----------

    fun ngheDiemDen(xong: (List<DiemDen>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DIEM_DEN).addSnapshotListener { ketQua, loi ->
            if (ketQua == null) xong(null, loi) else xong(docDiemDen(ketQua), null)
        }

    fun ngheTour(xong: (List<Tour>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.TOUR).addSnapshotListener { ketQua, loi ->
            if (ketQua == null) xong(null, loi) else xong(docTour(ketQua), null)
        }

    /** Chỉ các đợt đang mở, để A13 đếm "n đợt đang mở" của từng tour */
    fun ngheDotDangMo(xong: (List<DotKhoiHanh>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DOT_KHOI_HANH)
            .whereEqualTo("trangThai", DotKhoiHanh.MO)
            .addSnapshotListener { ketQua, loi ->
                if (ketQua == null) {
                    xong(null, loi)
                } else {
                    xong(ketQua.documents.mapNotNull { it.toObject(DotKhoiHanh::class.java)?.copy(id = it.id) }, null)
                }
            }

    /** Đọc một lần toàn bộ điểm đến (A12 Sửa kiểm tra trùng tên, A14 đổ vào Spinner) */
    fun layDiemDen(xong: (List<DiemDen>?, Exception?) -> Unit) {
        db.collection(Collections.DIEM_DEN).get()
            .addOnSuccessListener { xong(docDiemDen(it), null) }
            .addOnFailureListener { xong(null, it) }
    }

    /** Đọc một tour theo mã. Không có tour đó thì trả (null, null). */
    fun layTour(maTour: String, xong: (Tour?, Exception?) -> Unit) {
        db.collection(Collections.TOUR).document(maTour).get()
            .addOnSuccessListener { doc -> xong(doc.toObject(Tour::class.java)?.copy(id = doc.id), null) }
            .addOnFailureListener { xong(null, it) }
    }

    private fun docDiemDen(ketQua: QuerySnapshot): List<DiemDen> =
        ketQua.documents
            .mapNotNull { it.toObject(DiemDen::class.java)?.copy(id = it.id) }
            .sortedBy { it.id }

    private fun docTour(ketQua: QuerySnapshot): List<Tour> =
        ketQua.documents
            .mapNotNull { it.toObject(Tour::class.java)?.copy(id = it.id) }
            .sortedBy { it.id }

    // ---------- D1 Điểm đến ----------

    /**
     * Thêm (diem.id rỗng) hoặc sửa điểm đến.
     * Thêm: cấp mã mới DDxx, ghi đủ trường (tọa độ chọn ở A24, chưa chọn thì 0, 0); ảnh để trống chờ D6.
     * Sửa: đổi tên, tỉnh, mô tả, tọa độ (giữ ảnh), và đổi luôn tenDiemDen trong các tour
     * của điểm đến này, cùng một lô ghi, để danh sách tour không hiện tên cũ.
     * dsHienCo: danh sách điểm đến đang có, để tính mã mới.
     */
    fun luuDiemDen(diem: DiemDen, dsHienCo: List<DiemDen>, xong: (maDaLuu: String?, Exception?) -> Unit) {
        if (diem.id.isEmpty()) {
            val ma = maTiepTheo("DD", dsHienCo.map { it.id })
            db.collection(Collections.DIEM_DEN).document(ma).set(diemDenMoiThanhMap(diem))
                .addOnSuccessListener { xong(ma, null) }
                .addOnFailureListener { xong(null, it) }
            return
        }
        db.collection(Collections.TOUR).whereEqualTo("maDiemDen", diem.id).get()
            .addOnSuccessListener { cacTour ->
                val lo = db.batch()
                lo.update(
                    db.collection(Collections.DIEM_DEN).document(diem.id),
                    mapOf(
                        "ten" to diem.ten, "tinhThanh" to diem.tinhThanh, "moTa" to diem.moTa,
                        "viDo" to diem.viDo, "kinhDo" to diem.kinhDo
                    )
                )
                for (tour in cacTour.documents) lo.update(tour.reference, "tenDiemDen", diem.ten)
                lo.commit()
                    .addOnSuccessListener { xong(diem.id, null) }
                    .addOnFailureListener { xong(null, it) }
            }
            .addOnFailureListener { xong(null, it) }
    }

    /**
     * Xóa điểm đến. Hỏi lại Firestore xem còn tour nào trỏ tới không (danh sách trên máy có thể cũ):
     * còn thì không xóa, trả soTour > 0 để màn hình báo.
     */
    fun xoaDiemDen(maDiemDen: String, xong: (soTour: Int, Exception?) -> Unit) {
        db.collection(Collections.TOUR).whereEqualTo("maDiemDen", maDiemDen).get()
            .addOnSuccessListener { cacTour ->
                if (!cacTour.isEmpty) {
                    xong(cacTour.size(), null)
                    return@addOnSuccessListener
                }
                db.collection(Collections.DIEM_DEN).document(maDiemDen).delete()
                    .addOnSuccessListener { xong(0, null) }
                    .addOnFailureListener { xong(0, it) }
            }
            .addOnFailureListener { xong(0, it) }
    }

    // ---------- D2 Danh sách tour ----------

    fun doiHienThi(maTour: String, hien: Boolean, xong: (Exception?) -> Unit) {
        db.collection(Collections.TOUR).document(maTour).update("hienThi", hien)
            .addOnSuccessListener { xong(null) }
            .addOnFailureListener { xong(it) }
    }

    // ---------- D3 Thêm, sửa tour ----------

    /**
     * Thêm (tour.id rỗng) hoặc sửa tour.
     * Sửa chỉ đổi các trường có trên A14 (tên, điểm đến, số ngày, số đêm, nổi bật, hiện, điểm tập trung,
     * lịch trình kèm điểm dừng); giaTu (D4 tính từ các đợt), moTa, anh (D6) giữ nguyên.
     * Thêm: đọc mã các tour đang có rồi cấp mã mới Txx.
     */
    fun luuTour(tour: Tour, xong: (maDaLuu: String?, Exception?) -> Unit) {
        if (tour.id.isNotEmpty()) {
            db.collection(Collections.TOUR).document(tour.id).update(truongSuaTour(tour))
                .addOnSuccessListener { xong(tour.id, null) }
                .addOnFailureListener { xong(null, it) }
            return
        }
        db.collection(Collections.TOUR).get()
            .addOnSuccessListener { cacTour ->
                val ma = maTiepTheo("T", cacTour.documents.map { it.id })
                db.collection(Collections.TOUR).document(ma).set(tourMoiThanhMap(tour))
                    .addOnSuccessListener { xong(ma, null) }
                    .addOnFailureListener { xong(null, it) }
            }
            .addOnFailureListener { xong(null, it) }
    }

    // ---------- D4 Đợt khởi hành ----------

    /** Các đợt của một tour, sắp theo ngày đi */
    fun ngheDotCuaTour(maTour: String, xong: (List<DotKhoiHanh>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DOT_KHOI_HANH)
            .whereEqualTo("maTour", maTour)
            .addSnapshotListener { ketQua, loi ->
                if (ketQua == null) {
                    xong(null, loi)
                } else {
                    val ds = ketQua.documents
                        .mapNotNull { it.toObject(DotKhoiHanh::class.java)?.copy(id = it.id) }
                        .sortedBy { it.ngayDi }
                    xong(ds, null)
                }
            }

    /** Đọc một đợt theo mã. Không có thì trả (null, null). */
    fun layDot(maDot: String, xong: (DotKhoiHanh?, Exception?) -> Unit) {
        db.collection(Collections.DOT_KHOI_HANH).document(maDot).get()
            .addOnSuccessListener { doc -> xong(doc.toObject(DotKhoiHanh::class.java)?.copy(id = doc.id), null) }
            .addOnFailureListener { xong(null, it) }
    }

    /**
     * Thêm (dot.id rỗng, mã mới DTxx, daDat = 0) hoặc sửa đợt. Sửa không đụng daDat (C đặt tour mới đổi).
     * Lưu xong tính lại giaTu của tour.
     */
    fun luuDot(dot: DotKhoiHanh, xong: (maDaLuu: String?, Exception?) -> Unit) {
        val sauKhiLuu = { ma: String -> capNhatGiaTu(dot.maTour) { xong(ma, null) } }
        if (dot.id.isNotEmpty()) {
            db.collection(Collections.DOT_KHOI_HANH).document(dot.id).update(truongSuaDot(dot))
                .addOnSuccessListener { sauKhiLuu(dot.id) }
                .addOnFailureListener { xong(null, it) }
            return
        }
        db.collection(Collections.DOT_KHOI_HANH).get()
            .addOnSuccessListener { cacDot ->
                val ma = maTiepTheo("DT", cacDot.documents.map { it.id })
                db.collection(Collections.DOT_KHOI_HANH).document(ma).set(dotMoiThanhMap(dot))
                    .addOnSuccessListener { sauKhiLuu(ma) }
                    .addOnFailureListener { xong(null, it) }
            }
            .addOnFailureListener { xong(null, it) }
    }

    /**
     * Đóng đợt (DONG) hoặc hủy đợt (HUY). Chạy trong transaction: đọc lại đợt ngay lúc ghi,
     * để không hủy đợt vừa có khách đặt (khách đặt ở module C làm tăng daDat).
     * xong(null) thành công; xong(LoiCoKhachDat) khi hủy mà đợt đã có người đặt.
     */
    fun doiTrangThaiDot(dot: DotKhoiHanh, trangThaiMoi: String, xong: (Exception?) -> Unit) {
        val ref = db.collection(Collections.DOT_KHOI_HANH).document(dot.id)
        db.runTransaction { gd ->
            val daDat = gd.get(ref).getLong("daDat") ?: 0L
            if (trangThaiMoi == DotKhoiHanh.HUY && daDat > 0) throw LoiCoKhachDat(daDat)
            gd.update(ref, "trangThai", trangThaiMoi)
        }
            .addOnSuccessListener { capNhatGiaTu(dot.maTour) { xong(null) } }
            .addOnFailureListener { loi -> xong((loi.cause as? LoiCoKhachDat) ?: (loi as? LoiCoKhachDat) ?: loi) }
    }

    /**
     * giaTu của tour = giá người lớn thấp nhất trong các đợt đang mở (Docs/Firestore.md).
     * Tour không còn đợt mở thì giữ giá cũ để trang khách không hiện "0 ₫".
     * Lỗi ở bước này không làm hỏng việc vừa lưu, chỉ ghi log.
     */
    private fun capNhatGiaTu(maTour: String, xong: () -> Unit) {
        db.collection(Collections.DOT_KHOI_HANH).whereEqualTo("maTour", maTour).get()
            .addOnSuccessListener { cacDot ->
                val gia = giaTuMoi(cacDot.documents.mapNotNull { it.toObject(DotKhoiHanh::class.java) })
                if (gia == null) {
                    xong()
                    return@addOnSuccessListener
                }
                db.collection(Collections.TOUR).document(maTour).update("giaTu", gia)
                    .addOnCompleteListener { xong() }
            }
            .addOnFailureListener {
                android.util.Log.w("KhoQuanTriTour", "Không tính lại được giaTu của $maTour", it)
                xong()
            }
    }
}

/** Lỗi khi hủy đợt đã có khách đặt */
class LoiCoKhachDat(val daDat: Long) : Exception("Đợt đã có $daDat chỗ được đặt")

// ---------- Hàm thuần (không gọi Firestore), có unit test trong KhoQuanTriTourTest ----------

/** Mã kế tiếp: tiền tố + (số lớn nhất đang có + 1), ít nhất 2 chữ số. ("DD", [DD01, DD06]) → "DD07" */
fun maTiepTheo(tienTo: String, dsMa: List<String>): String {
    val lonNhat = dsMa.mapNotNull { it.removePrefix(tienTo).toIntOrNull() }.maxOrNull() ?: 0
    return tienTo + (lonNhat + 1).toString().padStart(2, '0')
}

/** Điểm đến mới: tọa độ 0.0 nghĩa là chưa chọn trên bản đồ (A24) */
fun diemDenMoiThanhMap(diem: DiemDen): Map<String, Any> = mapOf(
    "ten" to diem.ten,
    "tinhThanh" to diem.tinhThanh,
    "moTa" to diem.moTa,
    "viDo" to diem.viDo,
    "kinhDo" to diem.kinhDo,
    "anh" to diem.anh
)

fun lichTrinhThanhMap(lichTrinh: List<NgayLichTrinh>): List<Map<String, Any>> =
    lichTrinh.map { ngay ->
        mapOf(
            "ngay" to ngay.ngay,
            "tieuDe" to ngay.tieuDe,
            "moTa" to ngay.moTa,
            "diemDung" to ngay.diemDung.map { dung ->
                mapOf("ten" to dung.ten, "gio" to dung.gio, "viDo" to dung.viDo, "kinhDo" to dung.kinhDo)
            }
        )
    }

/** Các trường A14 được sửa */
fun truongSuaTour(tour: Tour): Map<String, Any> = mapOf(
    "ten" to tour.ten,
    "maDiemDen" to tour.maDiemDen,
    "tenDiemDen" to tour.tenDiemDen,
    "soNgay" to tour.soNgay,
    "soDem" to tour.soDem,
    "noiBat" to tour.noiBat,
    "hienThi" to tour.hienThi,
    "diemTapTrung" to mapOf(
        "ten" to tour.diemTapTrung.ten,
        "viDo" to tour.diemTapTrung.viDo,
        "kinhDo" to tour.diemTapTrung.kinhDo
    ),
    "lichTrinh" to lichTrinhThanhMap(tour.lichTrinh)
)

/** Tour mới: thêm các trường A14 chưa có, đủ cấu trúc như Docs/Firestore.md để B, C đọc không lỗi */
fun tourMoiThanhMap(tour: Tour): Map<String, Any> = truongSuaTour(tour) + mapOf(
    "giaTu" to tour.giaTu,
    "moTa" to tour.moTa,
    "anh" to tour.anh
)

/** "11.9404, 108.4583", hoặc null khi chưa chọn trên bản đồ (cả hai bằng 0) */
fun chuoiToaDo(viDo: Double, kinhDo: Double): String? =
    if (viDo == 0.0 && kinhDo == 0.0) null else "$viDo, $kinhDo"

// ---------- D4: hàm thuần cho đợt khởi hành ----------

fun dotMoiThanhMap(dot: DotKhoiHanh): Map<String, Any> = truongSuaDot(dot) + mapOf("maTour" to dot.maTour, "daDat" to 0L)

/** Các trường A15 Sửa đợt được đổi (không có daDat, maTour) */
fun truongSuaDot(dot: DotKhoiHanh): Map<String, Any> = mapOf(
    "ngayDi" to dot.ngayDi,
    "ngayVe" to dot.ngayVe,
    "giaNguoiLon" to dot.giaNguoiLon,
    "giaTreEm" to dot.giaTreEm,
    "tongCho" to dot.tongCho,
    "trangThai" to dot.trangThai
)

/** Giá người lớn thấp nhất trong các đợt đang mở; null nếu không có đợt mở nào */
fun giaTuMoi(cacDot: List<DotKhoiHanh>): Long? =
    cacDot.filter { it.trangThai == DotKhoiHanh.MO }.minOfOrNull { it.giaNguoiLon }

/** Lỗi của form A15 Sửa đợt, mỗi lỗi gắn với một ô */
enum class LoiDot { THIEU_NGAY, NGAY_VE_TRUOC_NGAY_DI, GIA_NGUOI_LON, GIA_TRE_EM, TONG_CHO, IT_HON_DA_DAT, HUY_KHI_CO_KHACH }

/**
 * Kiểm tra đợt trước khi lưu. Trả danh sách lỗi, rỗng là hợp lệ.
 * Giá trẻ em không lớn hơn giá người lớn; tổng chỗ không nhỏ hơn số chỗ đã đặt;
 * đợt đã có người đặt thì không chuyển sang Hủy (chỉ Đóng).
 */
fun kiemTraDot(dot: DotKhoiHanh): List<LoiDot> {
    val loi = ArrayList<LoiDot>()
    if (dot.ngayDi == 0L || dot.ngayVe == 0L) loi += LoiDot.THIEU_NGAY
    else if (dot.ngayVe < dot.ngayDi) loi += LoiDot.NGAY_VE_TRUOC_NGAY_DI
    if (dot.giaNguoiLon <= 0) loi += LoiDot.GIA_NGUOI_LON
    if (dot.giaTreEm < 0 || dot.giaTreEm > dot.giaNguoiLon) loi += LoiDot.GIA_TRE_EM
    if (dot.tongCho <= 0) loi += LoiDot.TONG_CHO
    else if (dot.tongCho < dot.daDat) loi += LoiDot.IT_HON_DA_DAT
    if (dot.trangThai == DotKhoiHanh.HUY && dot.daDat > 0) loi += LoiDot.HUY_KHI_CO_KHACH
    return loi
}

private val muiGioVN: java.util.TimeZone = java.util.TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
private val muiGioUtc: java.util.TimeZone = java.util.TimeZone.getTimeZone("UTC")

/** Đổi ngày cùng ngày-tháng-năm giữa hai múi giờ, giờ đặt về 0:00 */
private fun doiMuiGio(miliGiay: Long, tu: java.util.TimeZone, sang: java.util.TimeZone): Long {
    val a = java.util.Calendar.getInstance(tu).apply { timeInMillis = miliGiay }
    return java.util.Calendar.getInstance(sang).apply {
        clear()
        set(a.get(java.util.Calendar.YEAR), a.get(java.util.Calendar.MONTH), a.get(java.util.Calendar.DAY_OF_MONTH))
    }.timeInMillis
}

/**
 * MaterialDatePicker trả 0:00 giờ UTC của ngày được chọn; Firestore lưu 0:00 giờ Việt Nam
 * (giống dữ liệu mẫu). Hai hàm này đổi qua lại để không lệch một ngày.
 */
fun ngayChonSangGioVN(miliGiayUtc: Long): Long = doiMuiGio(miliGiayUtc, muiGioUtc, muiGioVN)

fun gioVNSangNgayChon(miliGiayVN: Long): Long = doiMuiGio(miliGiayVN, muiGioVN, muiGioUtc)

/** "20/11/2026" theo giờ Việt Nam, đúng cả khi máy đặt múi giờ khác */
fun ngayVN(miliGiay: Long): String =
    java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.forLanguageTag("vi-VN")).apply { timeZone = muiGioVN }
        .format(java.util.Date(miliGiay))
