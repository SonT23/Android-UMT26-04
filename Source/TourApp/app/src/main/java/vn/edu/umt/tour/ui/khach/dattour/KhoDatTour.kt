package vn.edu.umt.tour.ui.khach.dattour

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.Tour

object KhoDatTour {

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    val uidKhachHienTai: String?
        get() = FirebaseAuth.getInstance().currentUser?.uid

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
     * C1: Dùng ID tự sinh của Firestore (document().id) và runTransaction
     * để tạo đơn + cộng daDat an toàn khi nhiều người đặt cùng lúc.
     */
    fun datTour(
        context: Context,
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
        val appContext = context.applicationContext
        val uid = uidKhachHienTai
        if (uid.isNullOrBlank()) {
            xong(null, IllegalStateException(appContext.getString(R.string.c_loi_chua_dang_nhap)))
            return
        }

        val tongNguoi = (soNguoiLon + soTreEm).toLong()
        val lucDat = System.currentTimeMillis()
        val dotRef = db.collection(Collections.DOT_KHOI_HANH).document(maDot)
        val donRef = db.collection(Collections.DON_DAT).document()
        val maDonMoi = donRef.id

        db.runTransaction { giaoDich ->
            val dotSnap = giaoDich.get(dotRef)
            if (!dotSnap.exists()) {
                throw IllegalStateException(appContext.getString(R.string.c_loi_khong_tim_thay_dot_fmt, maDot))
            }
            val trangThaiDot = dotSnap.getString("trangThai") ?: DotKhoiHanh.MO
            if (trangThaiDot != DotKhoiHanh.MO) {
                throw IllegalStateException(appContext.getString(R.string.c_loi_dot_khong_mo))
            }
            val tongCho = dotSnap.getLong("tongCho") ?: 0L
            val daDatHienTai = dotSnap.getLong("daDat") ?: 0L
            val conCho = tongCho - daDatHienTai
            if (tongNguoi > conCho) {
                throw IllegalStateException(appContext.getString(R.string.c_loi_vuot_cho_fmt, conCho.toInt()))
            }

            val donMoi = DonDat(
                maKhach = uid,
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

    /** C3: Nghe danh sách đơn của người dùng đang đăng nhập. */
    fun ngheDonCuaToi(
        context: Context,
        xong: (List<DonDat>?, Exception?) -> Unit
    ): ListenerRegistration? {
        val uid = uidKhachHienTai
        if (uid.isNullOrBlank()) {
            xong(null, IllegalStateException(context.applicationContext.getString(R.string.c_loi_chua_dang_nhap)))
            return null
        }
        return db.collection(Collections.DON_DAT)
            .whereEqualTo("maKhach", uid)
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

    /** C4: Khách hủy đơn khi đang CHO_XAC_NHAN và trả chỗ trong transaction. */
    fun huyDon(context: Context, maDon: String, xong: (Exception?) -> Unit) {
        val appContext = context.applicationContext
        val donRef = db.collection(Collections.DON_DAT).document(maDon)

        db.runTransaction { giaoDich ->
            val donSnap = giaoDich.get(donRef)
            if (!donSnap.exists()) {
                throw IllegalStateException(appContext.getString(R.string.c_loi_khong_tim_thay_don_fmt, maDon))
            }
            val don = donSnap.toObject(DonDat::class.java)
                ?: throw IllegalStateException(appContext.getString(R.string.c_loi_du_lieu_don_khong_hop_le))

            if (don.trangThai != DonDat.CHO_XAC_NHAN) {
                throw IllegalStateException(appContext.getString(R.string.c_loi_chi_huy_cho_xac_nhan))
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

    // ---------- Hàm định dạng dùng chung (đọc từ strings_dattour.xml) ----------

    fun dinhDangSoNguoi(context: Context, soNguoiLon: Int, soTreEm: Int): String =
        if (soTreEm > 0) context.getString(
            R.string.c_so_nguoi_day_du_fmt,
            context.resources.getQuantityString(R.plurals.c_so_nguoi_lon_plurals, soNguoiLon, soNguoiLon),
            context.resources.getQuantityString(R.plurals.c_so_tre_em_plurals, soTreEm, soTreEm)
        ) else context.resources.getQuantityString(R.plurals.c_so_nguoi_lon_plurals, soNguoiLon, soNguoiLon)

    /** Chuyển các lỗi Firestore thường gặp thành nội dung thân thiện để hiển thị. */
    fun thongBaoLoi(context: Context, loi: Exception?): String = when ((loi as? FirebaseFirestoreException)?.code) {
        FirebaseFirestoreException.Code.UNAVAILABLE -> context.getString(R.string.c_loi_mat_mang)
        FirebaseFirestoreException.Code.PERMISSION_DENIED -> context.getString(R.string.c_loi_khong_co_quyen)
        else -> loi?.localizedMessage ?: context.getString(R.string.c_loi_khong_xac_dinh)
    }

    fun tenTrangThaiDon(context: Context, trangThai: String): String = when (trangThai) {
        DonDat.CHO_XAC_NHAN -> context.getString(R.string.c_trang_thai_cho_xac_nhan)
        DonDat.DA_XAC_NHAN -> context.getString(R.string.c_trang_thai_da_xac_nhan)
        DonDat.HOAN_THANH -> context.getString(R.string.c_trang_thai_hoan_thanh)
        DonDat.DA_HUY -> context.getString(R.string.c_trang_thai_da_huy)
        else -> trangThai
    }

    fun nenTrangThaiDon(trangThai: String): Int = when (trangThai) {
        DonDat.CHO_XAC_NHAN -> R.drawable.bg_nhan_xam
        DonDat.DA_XAC_NHAN -> R.drawable.bg_nhan_xanh_duong
        DonDat.HOAN_THANH -> R.drawable.bg_nhan_xanh
        DonDat.DA_HUY -> R.drawable.bg_nhan_do
        else -> R.drawable.bg_nhan_xam
    }
}
