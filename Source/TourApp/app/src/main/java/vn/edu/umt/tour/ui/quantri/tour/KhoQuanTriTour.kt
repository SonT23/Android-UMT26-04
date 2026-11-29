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
     * Thêm: cấp mã mới DDxx, ghi đủ trường; tọa độ và ảnh để trống chờ D8, D6.
     * Sửa: chỉ đổi tên, tỉnh, mô tả (giữ tọa độ, ảnh), và đổi luôn tenDiemDen trong các tour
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
                    mapOf("ten" to diem.ten, "tinhThanh" to diem.tinhThanh, "moTa" to diem.moTa)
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
     * Sửa chỉ đổi các trường có trên A14 (tên, điểm đến, số ngày, số đêm, nổi bật, hiện, lịch trình);
     * giaTu (D4 tính từ các đợt), moTa, anh (D6), diemTapTrung (D8) giữ nguyên.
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
}

// ---------- Hàm thuần (không gọi Firestore), có unit test trong KhoQuanTriTourTest ----------

/** Mã kế tiếp: tiền tố + (số lớn nhất đang có + 1), ít nhất 2 chữ số. ("DD", [DD01, DD06]) → "DD07" */
fun maTiepTheo(tienTo: String, dsMa: List<String>): String {
    val lonNhat = dsMa.mapNotNull { it.removePrefix(tienTo).toIntOrNull() }.maxOrNull() ?: 0
    return tienTo + (lonNhat + 1).toString().padStart(2, '0')
}

/** Điểm đến mới: tọa độ 0.0 nghĩa là chưa chọn trên bản đồ (D8 ghi sau) */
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
    "lichTrinh" to lichTrinhThanhMap(tour.lichTrinh)
)

/** Tour mới: thêm các trường A14 chưa có, đủ cấu trúc như Docs/Firestore.md để B, C đọc không lỗi */
fun tourMoiThanhMap(tour: Tour): Map<String, Any> = truongSuaTour(tour) + mapOf(
    "giaTu" to tour.giaTu,
    "moTa" to tour.moTa,
    "anh" to tour.anh,
    "diemTapTrung" to mapOf(
        "ten" to tour.diemTapTrung.ten,
        "viDo" to tour.diemTapTrung.viDo,
        "kinhDo" to tour.diemTapTrung.kinhDo
    )
)

/** "11.9404, 108.4583", hoặc null khi chưa chọn trên bản đồ (cả hai bằng 0) */
fun chuoiToaDo(viDo: Double, kinhDo: Double): String? =
    if (viDo == 0.0 && kinhDo == 0.0) null else "$viDo, $kinhDo"
