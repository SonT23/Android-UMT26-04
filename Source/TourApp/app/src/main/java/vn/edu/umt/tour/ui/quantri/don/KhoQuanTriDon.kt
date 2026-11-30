package vn.edu.umt.tour.ui.quantri.don

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.model.NguoiDung

/**
 * Module E đọc, ghi Firestore cho đơn đặt tour theo Docs/Firestore.md.
 */
object KhoQuanTriDon {

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    // ---------- Đọc dữ liệu ----------

    /** E2: Nghe toàn bộ đơn trong collection don_dat, sắp mới nhất lên đầu. */
    fun ngheDanhSachDon(xong: (List<DonDat>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DON_DAT).addSnapshotListener { ketQua, loi ->
            if (ketQua == null) {
                xong(null, loi)
            } else {
                val danhSach = ketQua.documents
                    .mapNotNull { it.toObject(DonDat::class.java)?.copy(id = it.id) }
                    .sortedWith(compareByDescending<DonDat> { it.datLuc }.thenByDescending { it.id })
                xong(danhSach, null)
            }
        }

    /** E3: Nghe một đơn cụ thể theo mã đơn. Không tồn tại thì trả (null, null). */
    fun ngheDon(maDon: String, xong: (DonDat?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DON_DAT).document(maDon).addSnapshotListener { doc, loi ->
            if (loi != null) {
                xong(null, loi)
            } else if (doc == null || !doc.exists()) {
                xong(null, null)
            } else {
                xong(doc.toObject(DonDat::class.java)?.copy(id = doc.id), null)
            }
        }

    /** Đọc thông tin người dùng (email) theo maKhach để hiển thị ở A17. */
    fun layNguoiDung(maKhach: String, xong: (NguoiDung?) -> Unit) {
        if (maKhach.isBlank()) {
            xong(null)
            return
        }
        db.collection(Collections.NGUOI_DUNG).document(maKhach).get()
            .addOnSuccessListener { doc ->
                xong(if (doc.exists()) doc.toObject(NguoiDung::class.java)?.copy(id = doc.id) else null)
            }
            .addOnFailureListener { xong(null) }
    }

    // ---------- E3: Xử lý đơn ----------

    /** Đổi trangThai của đơn từ CHO_XAC_NHAN sang DA_XAC_NHAN. */
    fun xacNhanDon(maDon: String, xong: (Exception?) -> Unit) {
        val donRef = db.collection(Collections.DON_DAT).document(maDon)
        db.runTransaction { giaoDich ->
            val snap = giaoDich.get(donRef)
            if (!snap.exists()) {
                throw IllegalStateException("Không tìm thấy đơn $maDon")
            }
            val trangThai = snap.getString("trangThai") ?: DonDat.CHO_XAC_NHAN
            if (trangThai != DonDat.CHO_XAC_NHAN) {
                throw IllegalStateException("Đơn không ở trạng thái chờ xác nhận")
            }
            giaoDich.update(donRef, "trangThai", DonDat.DA_XAC_NHAN)
        }
            .addOnSuccessListener { xong(null) }
            .addOnFailureListener { loi -> xong(loi) }
    }

    /**
     * Đổi trangThai của đơn thành DA_HUY và trả chỗ cho đợt khởi hành
     * (dot_khoi_hanh.daDat trừ đi soNguoiLon + soTreEm, không nhỏ hơn 0).
     */
    fun huyDon(maDon: String, xong: (Exception?) -> Unit) {
        val donRef = db.collection(Collections.DON_DAT).document(maDon)
        db.runTransaction { giaoDich ->
            val donSnap = giaoDich.get(donRef)
            if (!donSnap.exists()) {
                throw IllegalStateException("Không tìm thấy đơn $maDon")
            }
            val don = donSnap.toObject(DonDat::class.java)
                ?: throw IllegalStateException("Dữ liệu đơn không hợp lệ")
            if (don.trangThai == DonDat.DA_HUY) {
                throw IllegalStateException("Đơn đã được hủy trước đó")
            }
            if (don.trangThai == DonDat.HOAN_THANH) {
                throw IllegalStateException("Không thể hủy đơn đã hoàn thành")
            }

            val dotRef = if (don.maDot.isNotBlank()) {
                db.collection(Collections.DOT_KHOI_HANH).document(don.maDot)
            } else {
                null
            }
            val dotSnap = dotRef?.let { giaoDich.get(it) }

            giaoDich.update(donRef, "trangThai", DonDat.DA_HUY)

            if (dotRef != null && dotSnap != null && dotSnap.exists()) {
                val daDatHienTai = dotSnap.getLong("daDat") ?: 0L
                val daDatMoi = tinhDaDatSauKhiHuy(daDatHienTai, don.soNguoiLon, don.soTreEm)
                giaoDich.update(dotRef, "daDat", daDatMoi)
            }
        }
            .addOnSuccessListener { xong(null) }
            .addOnFailureListener { loi -> xong(loi) }
    }

    /** Trả lại chỗ cho đợt khởi hành, không để daDat âm. */
    fun tinhDaDatSauKhiHuy(daDatHienTai: Long, soNguoiLon: Long, soTreEm: Long): Long {
        val soNguoi = (soNguoiLon + soTreEm).coerceAtLeast(0L)
        return (daDatHienTai - soNguoi).coerceAtLeast(0L)
    }

    fun tenTrangThaiDon(context: Context, trangThai: String): String = when (trangThai) {
        DonDat.CHO_XAC_NHAN -> context.getString(R.string.e_cho_xu_ly)
        DonDat.DA_XAC_NHAN -> context.getString(R.string.e_da_xac_nhan)
        DonDat.HOAN_THANH -> context.getString(R.string.e_hoan_thanh)
        DonDat.DA_HUY -> context.getString(R.string.e_da_huy)
        else -> trangThai
    }

    fun nenTrangThaiDon(trangThai: String): Int = when (trangThai) {
        DonDat.DA_XAC_NHAN, DonDat.HOAN_THANH -> R.drawable.bg_nhan_xanh_duong
        DonDat.DA_HUY -> R.drawable.bg_nhan_do
        else -> R.drawable.bg_nhan
    }
}
