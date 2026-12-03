package vn.edu.umt.tour.ui.khach.dattour

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.Tour

object KhoDatTour {

    /** UID khách cố định để test khi chưa ghép đăng nhập (Firebase Auth). */
    const val UID_KHACH_MAC_DINH = "khach_test"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    val uidKhachHienTai: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: UID_KHACH_MAC_DINH

    /** Đọc thông tin Tour và DotKhoiHanh từ Firestore để hiển thị ở A04. */
    fun layThongTinDatTour(
        maTour: String,
        maDot: String,
        xong: (Tour?, DotKhoiHanh?, Exception?) -> Unit
    ) {
        val tourRef = db.collection(Collections.TOUR).document(maTour)
        val dotRef = db.collection(Collections.DOT_KHOI_HANH).document(maDot)

        tourRef.get()
            .addOnSuccessListener { tourSnap ->
                val tour = tourSnap.toObject(Tour::class.java)
                dotRef.get()
                    .addOnSuccessListener { dotSnap ->
                        val dot = dotSnap.toObject(DotKhoiHanh::class.java)
                        xong(tour, dot, null)
                    }
                    .addOnFailureListener { loi -> xong(tour, null, loi) }
            }
            .addOnFailureListener { loi -> xong(null, null, loi) }
    }

    /**
     * C1: Tạo đơn mới trong don_dat và cộng daDat của dot_khoi_hanh trong cùng 1 transaction
     * để 2 người đặt cùng lúc không vượt quá tongCho.
     */
    fun datTour(
        maTour: String,
        tenTour: String,
        maDot: String,
        ngayDi: Long,
        tenKhach: String,
        soDienThoai: String,
        ghiChu: String,
        soNguoiLon: Int,
        soTreEm: Int,
        tongTien: Long,
        xong: (maDon: String?, loi: Exception?) -> Unit
    ) {
        val tongNguoi = (soNguoiLon + soTreEm).toLong()
        val lucDat = System.currentTimeMillis()
        val maDonMoi = "DH${(lucDat % 1_000_000L).toString().padStart(6, '0')}"

        val dotRef = db.collection(Collections.DOT_KHOI_HANH).document(maDot)
        val donRef = db.collection(Collections.DON_DAT).document(maDonMoi)

        db.runTransaction { giaoDich ->
            val dotSnap = giaoDich.get(dotRef)
            if (!dotSnap.exists()) {
                throw IllegalStateException("Không tìm thấy đợt khởi hành $maDot")
            }
            val trangThaiDot = dotSnap.getString("trangThai") ?: DotKhoiHanh.MO
            if (trangThaiDot != DotKhoiHanh.MO) {
                throw IllegalStateException("Đợt khởi hành này hiện không còn mở đặt")
            }
            val tongCho = dotSnap.getLong("tongCho") ?: 0L
            val daDatHienTai = dotSnap.getLong("daDat") ?: 0L
            val conCho = tongCho - daDatHienTai
            if (tongNguoi > conCho) {
                throw IllegalStateException("Chỉ còn $conCho chỗ trống cho đợt này")
            }

            val donMoi = DonDat(
                maKhach = uidKhachHienTai,
                tenKhach = tenKhach,
                soDienThoai = soDienThoai,
                maTour = maTour,
                tenTour = tenTour,
                maDot = maDot,
                ngayDi = ngayDi,
                soNguoiLon = soNguoiLon.toLong(),
                soTreEm = soTreEm.toLong(),
                tongTien = tongTien,
                daThanhToan = 0L,
                ghiChu = ghiChu,
                trangThai = DonDat.CHO_XAC_NHAN,
                datLuc = lucDat,
                daCheckIn = false,
                checkInLuc = 0L
            )

            giaoDich.set(donRef, donMoi)
            giaoDich.update(dotRef, "daDat", daDatHienTai + tongNguoi)
            maDonMoi
        }
            .addOnSuccessListener { maDon -> xong(maDon, null) }
            .addOnFailureListener { loi -> xong(null, loi) }
    }

    /** C3: Đọc danh sách đơn của khách hiện tại (whereEqualTo maKhach), mới nhất lên đầu. */
    fun ngheDonCuaToi(
        maKhach: String = uidKhachHienTai,
        xong: (List<DonDat>?, Exception?) -> Unit
    ): ListenerRegistration =
        db.collection(Collections.DON_DAT)
            .whereEqualTo("maKhach", maKhach)
            .addSnapshotListener { ketQua, loi ->
                if (ketQua == null) {
                    xong(null, loi)
                } else {
                    val danhSach = ketQua.documents
                        .mapNotNull { it.toObject(DonDat::class.java) }
                        .sortedWith(compareByDescending<DonDat> { it.datLuc }.thenByDescending { it.id })
                    xong(danhSach, null)
                }
            }

    /** C4: Nghe chi tiết một đơn theo mã đơn. */
    fun ngheDon(maDon: String, xong: (DonDat?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DON_DAT).document(maDon)
            .addSnapshotListener { doc, loi ->
                if (loi != null) {
                    xong(null, loi)
                } else if (doc == null || !doc.exists()) {
                    xong(null, null)
                } else {
                    xong(doc.toObject(DonDat::class.java), null)
                }
            }

    /**
     * C4: Khách hủy đơn khi đang ở trạng thái CHO_XAC_NHAN -> đổi sang DA_HUY
     * và trả chỗ (dot_khoi_hanh.daDat trừ số người).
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

            if (don.trangThai != DonDat.CHO_XAC_NHAN) {
                throw IllegalStateException("Chỉ có thể hủy đơn đang chờ xác nhận")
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
                val soNguoi = (don.soNguoiLon + don.soTreEm).coerceAtLeast(0L)
                val daDatMoi = (daDatHienTai - soNguoi).coerceAtLeast(0L)
                giaoDich.update(dotRef, "daDat", daDatMoi)
            }
        }
            .addOnSuccessListener { xong(null) }
            .addOnFailureListener { loi -> xong(loi) }
    }
}