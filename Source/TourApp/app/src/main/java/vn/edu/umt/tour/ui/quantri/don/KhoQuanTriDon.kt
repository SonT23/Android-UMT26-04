package vn.edu.umt.tour.ui.quantri.don

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Source
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.NguoiDung
import vn.edu.umt.tour.model.ThanhToan
import java.util.Calendar
import java.util.TimeZone

data class DoanhThuThang(
    val thang: Int,
    val nam: Int,
    val doanhThu: Long
)

data class TourBanChay(
    val maTour: String,
    val tenTour: String,
    val soDon: Int,
    val doanhThu: Long
)

data class ThongKeTongQuan(
    val soChoXacNhan: Int,
    val soDaXacNhan: Int,
    val doanhThuThangNay: Long,
    val doanhThuTheoThang: List<DoanhThuThang>,
    val tourBanChay: List<TourBanChay>
)

/**
 * Module E đọc, ghi Firestore cho đơn đặt tour (E2, E3, E4) theo Docs/Firestore.md.
 */
object KhoQuanTriDon {

    /** UID quản trị cố định để test khi chưa ghép đăng nhập (Firebase Auth). */
    const val UID_QUAN_TRI_MAC_DINH = "admin_test"

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    val uidQuanTriHienTai: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: UID_QUAN_TRI_MAC_DINH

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

    /**
     * E7: đọc một lần các đơn của một tour để xuất CSV từ A15. Đọc từ server, vì mất mạng thì get()
     * trả danh sách rỗng chứ không báo lỗi, màn hình sẽ báo nhầm là chưa có đơn.
     */
    fun layDonCuaTour(maTour: String, xong: (List<DonDat>?, Exception?) -> Unit) {
        db.collection(Collections.DON_DAT)
            .whereEqualTo("maTour", maTour)
            .get(Source.SERVER)
            .addOnSuccessListener { ketQua ->
                xong(ketQua.documents.mapNotNull { it.toObject(DonDat::class.java) }, null)
            }
            .addOnFailureListener { loi -> xong(null, loi) }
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

    // ---------- E5: Khách hàng ----------

    /** E5: Nghe danh sách người dùng có vaiTro = KHACH trong collection nguoi_dung. */
    fun ngheDanhSachKhachHang(xong: (List<NguoiDung>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.NGUOI_DUNG)
            .whereEqualTo("vaiTro", NguoiDung.KHACH)
            .addSnapshotListener { ketQua, loi ->
                if (ketQua == null) {
                    xong(null, loi)
                } else {
                    val danhSach = ketQua.documents
                        .mapNotNull { it.toObject(NguoiDung::class.java)?.copy(id = it.id) }
                        .sortedBy { it.hoTen.lowercase() }
                    xong(danhSach, null)
                }
            }

    /** E5: Đổi trạng thái khóa/mở (biKhoa) của khách hàng trên Firestore. */
    fun capNhatKhoaKhachHang(uid: String, biKhoa: Boolean, xong: (Exception?) -> Unit) {
        db.collection(Collections.NGUOI_DUNG).document(uid)
            .update("biKhoa", biKhoa)
            .addOnSuccessListener { xong(null) }
            .addOnFailureListener { loi -> xong(loi) }
    }

    // ---------- E1: Tổng quan & biểu đồ ----------

    /** E1: Nghe toàn bộ đợt khởi hành để đếm đợt khởi hành 7 ngày tới. */
    fun ngheDotKhoiHanh(xong: (List<DotKhoiHanh>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DOT_KHOI_HANH).addSnapshotListener { ketQua, loi ->
            if (ketQua == null) {
                xong(null, loi)
            } else {
                val danhSach = ketQua.documents
                    .mapNotNull { it.toObject(DotKhoiHanh::class.java)?.copy(id = it.id) }
                xong(danhSach, null)
            }
        }

    /** Tính các chỉ số tổng quan, doanh thu 6 tháng gần nhất và top tour bán chạy từ don_dat. */
    fun tinhThongKeTongQuan(
        danhSachDon: List<DonDat>,
        hienTaiMs: Long = System.currentTimeMillis(),
        soThang: Int = 6
    ): ThongKeTongQuan {
        val muiGio = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")
        val lichHienTai = Calendar.getInstance(muiGio).apply { timeInMillis = hienTaiMs }

        // Tạo danh sách các tháng (cũ -> mới) kết thúc ở tháng hiện tại
        val cacThang = mutableListOf<Pair<Int, Int>>()
        for (i in (soThang - 1) downTo 0) {
            val c = (lichHienTai.clone() as Calendar).apply { add(Calendar.MONTH, -i) }
            cacThang.add((c.get(Calendar.MONTH) + 1) to c.get(Calendar.YEAR))
        }

        val tongTheoThang = mutableMapOf<Pair<Int, Int>, Long>()
        var soChoXacNhan = 0
        var soDaXacNhan = 0

        for (don in danhSachDon) {
            when (don.trangThai) {
                DonDat.CHO_XAC_NHAN -> soChoXacNhan++
                DonDat.DA_XAC_NHAN -> soDaXacNhan++
            }
            val tinhDoanhThu = don.trangThai == DonDat.DA_XAC_NHAN || don.trangThai == DonDat.HOAN_THANH
            if (tinhDoanhThu && don.datLuc > 0L) {
                val c = Calendar.getInstance(muiGio).apply { timeInMillis = don.datLuc }
                val khoa = (c.get(Calendar.MONTH) + 1) to c.get(Calendar.YEAR)
                tongTheoThang[khoa] = (tongTheoThang[khoa] ?: 0L) + don.tongTien
            }
        }

        val doanhThuTheoThang = cacThang.map { (thang, nam) ->
            DoanhThuThang(thang = thang, nam = nam, doanhThu = tongTheoThang[thang to nam] ?: 0L)
        }
        val doanhThuThangNay = doanhThuTheoThang.lastOrNull()?.doanhThu ?: 0L

        val tourBanChay = danhSachDon
            .filter { it.trangThai != DonDat.DA_HUY }
            .groupBy { it.maTour.ifBlank { it.tenTour } }
            .map { (ma, ds) ->
                TourBanChay(
                    maTour = ma,
                    tenTour = ds.first().tenTour.ifBlank { ma },
                    soDon = ds.size,
                    doanhThu = ds.sumOf { it.tongTien }
                )
            }
            .sortedWith(compareByDescending<TourBanChay> { it.soDon }.thenByDescending { it.doanhThu })
            .take(5)

        return ThongKeTongQuan(
            soChoXacNhan = soChoXacNhan,
            soDaXacNhan = soDaXacNhan,
            doanhThuThangNay = doanhThuThangNay,
            doanhThuTheoThang = doanhThuTheoThang,
            tourBanChay = tourBanChay
        )
    }

    /** Đếm số đợt khởi hành đang mở có ngayDi trong 7 ngày tới. */
    fun demDotKhoiHanh7NgayToi(
        danhSachDot: List<DotKhoiHanh>,
        hienTaiMs: Long = System.currentTimeMillis()
    ): Int {
        val bayNgayMs = 7L * 24L * 60L * 60L * 1000L
        val hanCuoi = hienTaiMs + bayNgayMs
        return danhSachDot.count { dot ->
            dot.trangThai == DotKhoiHanh.MO && dot.ngayDi in hienTaiMs..hanCuoi
        }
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

    /** Chỉ hoàn thành được đơn đã xác nhận và khách đã check-in (E8). Không gọi Firestore nên viết unit test được. */
    fun coTheHoanThanh(don: DonDat): Boolean =
        don.trangThai == DonDat.DA_XAC_NHAN && don.daCheckIn

    /** Đổi trangThai của đơn từ DA_XAC_NHAN sang HOAN_THANH. */
    fun hoanThanhDon(maDon: String, xong: (Exception?) -> Unit) {
        val donRef = db.collection(Collections.DON_DAT).document(maDon)
        db.runTransaction { giaoDich ->
            val snap = giaoDich.get(donRef)
            if (!snap.exists()) {
                throw IllegalStateException("Không tìm thấy đơn $maDon")
            }
            // Đọc lại trong giao dịch, vì đơn có thể vừa bị hủy ở máy khác
            val don = snap.toObject(DonDat::class.java)
                ?: throw IllegalStateException("Dữ liệu đơn không hợp lệ")
            if (!coTheHoanThanh(don)) {
                throw IllegalStateException("Đơn chưa xác nhận hoặc khách chưa check-in")
            }
            giaoDich.update(donRef, "trangThai", DonDat.HOAN_THANH)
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

    // ---------- E4: Ghi nhận thanh toán ----------

    /**
     * Thêm document vào collection thanh_toan (id tự sinh) và cộng soTien vào daThanhToan của đơn
     * trong cùng một transaction.
     */
    fun ghiNhanThanhToan(
        maDon: String,
        soTien: Long,
        hinhThuc: String = ThanhToan.CHUYEN_KHOAN,
        ghiChu: String = "",
        ghiNhanBoi: String = uidQuanTriHienTai,
        xong: (Exception?) -> Unit
    ) {
        if (soTien <= 0L) {
            xong(IllegalArgumentException("Số tiền phải lớn hơn 0"))
            return
        }
        val donRef = db.collection(Collections.DON_DAT).document(maDon)
        val thanhToanRef = db.collection(Collections.THANH_TOAN).document()
        val lucGhiNhan = System.currentTimeMillis()

        db.runTransaction { giaoDich ->
            val donSnap = giaoDich.get(donRef)
            if (!donSnap.exists()) {
                throw IllegalStateException("Không tìm thấy đơn $maDon")
            }
            val trangThai = donSnap.getString("trangThai") ?: DonDat.CHO_XAC_NHAN
            if (trangThai == DonDat.DA_HUY) {
                throw IllegalStateException("Không thể ghi nhận thanh toán cho đơn đã hủy")
            }
            val daThanhToanHienTai = donSnap.getLong("daThanhToan") ?: 0L
            val daThanhToanMoi = tinhDaThanhToanMoi(daThanhToanHienTai, soTien)

            val duLieuThanhToan = mapOf(
                "maDon" to maDon,
                "soTien" to soTien,
                "hinhThuc" to hinhThuc,
                "ghiChu" to ghiChu,
                "ghiNhanLuc" to lucGhiNhan,
                "ghiNhanBoi" to ghiNhanBoi
            )
            giaoDich.set(thanhToanRef, duLieuThanhToan)
            giaoDich.update(donRef, "daThanhToan", daThanhToanMoi)
        }
            .addOnSuccessListener { xong(null) }
            .addOnFailureListener { loi -> xong(loi) }
    }

    // ---------- Hàm tính toán & định dạng dùng chung ----------

    /** Trả lại chỗ cho đợt khởi hành, không để daDat âm. */
    fun tinhDaDatSauKhiHuy(daDatHienTai: Long, soNguoiLon: Long, soTreEm: Long): Long {
        val soNguoi = (soNguoiLon + soTreEm).coerceAtLeast(0L)
        return (daDatHienTai - soNguoi).coerceAtLeast(0L)
    }

    /** Cộng thêm tiền vào daThanhToan hiện tại. */
    fun tinhDaThanhToanMoi(daThanhToanHienTai: Long, soTienThem: Long): Long =
        daThanhToanHienTai + soTienThem

    /**
     * Đọc chuỗi số tiền người dùng nhập (cho phép có dấu chấm/phẩy/khoảng trắng).
     * Trả về Long > 0 nếu hợp lệ, ngược lại trả null.
     */
    fun kiemTraSoTienThanhToan(chuoi: String): Long? {
        val sach = chuoi.trim().replace(".", "").replace(",", "").replace(" ", "")
        val so = sach.toLongOrNull() ?: return null
        return if (so > 0L) so else null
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

    // ---------- E7: Xuất CSV ----------

    /** Một ô của file CSV: có dấu phẩy, dấu ngoặc kép hoặc xuống dòng thì bọc trong "..." và nhân đôi dấu ". */
    fun oCsv(giaTri: String): String =
        if (giaTri.contains(',') || giaTri.contains('"') || giaTri.contains('\n')) {
            "\"" + giaTri.replace("\"", "\"\"") + "\""
        } else {
            giaTri
        }

    /** Nội dung file CSV danh sách khách của một đợt: bỏ đơn đã hủy, sắp theo tên khách. */
    fun taoCsvKhachCuaDot(donCuaDot: List<DonDat>, tieuDe: List<String>): String {
        val ketQua = StringBuilder()
        ketQua.append(tieuDe.joinToString(",") { oCsv(it) }).append("\r\n")
        val conHieuLuc = donCuaDot
            .filter { it.trangThai != DonDat.DA_HUY }
            .sortedBy { it.tenKhach.lowercase() }
        conHieuLuc.forEachIndexed { viTri, don ->
            val dong = listOf(
                (viTri + 1).toString(),
                don.id,
                don.tenKhach,
                don.soDienThoai,
                don.soNguoiLon.toString(),
                don.soTreEm.toString(),
                (don.tongTien - don.daThanhToan).toString(),
                if (don.daCheckIn) "x" else "",
                don.ghiChu
            )
            ketQua.append(dong.joinToString(",") { oCsv(it) }).append("\r\n")
        }
        return ketQua.toString()
    }

    // ---------- E8: Check-in bằng mã QR ----------

    const val CHECK_IN_THANH_CONG = "THANH_CONG"
    const val CHECK_IN_KHONG_CO_DON = "KHONG_CO_DON"
    const val CHECK_IN_SAI_DOT = "SAI_DOT"
    const val CHECK_IN_CHUA_XAC_NHAN = "CHUA_XAC_NHAN"
    const val CHECK_IN_DON_DA_HUY = "DON_DA_HUY"
    const val CHECK_IN_DA_CHECK_IN = "DA_CHECK_IN"

    /** Kiểm tra một đơn có check-in được vào đợt maDot không. Không gọi Firestore nên viết unit test được. */
    fun kiemTraCheckIn(don: DonDat?, maDot: String): String = when {
        don == null -> CHECK_IN_KHONG_CO_DON
        don.maDot != maDot -> CHECK_IN_SAI_DOT
        don.trangThai == DonDat.DA_HUY -> CHECK_IN_DON_DA_HUY
        don.trangThai == DonDat.CHO_XAC_NHAN -> CHECK_IN_CHUA_XAC_NHAN
        don.daCheckIn -> CHECK_IN_DA_CHECK_IN
        else -> CHECK_IN_THANH_CONG
    }

    /** Mã quét được có dùng làm id document được không (QR lạ có thể chứa "/" hoặc rỗng, document() sẽ báo lỗi). */
    fun laMaDonHopLe(maDon: String): Boolean =
        maDon.isNotBlank() && !maDon.contains('/') && maDon.length <= 100

    /** E8: đọc đơn, kiểm tra, đúng thì đặt daCheckIn = true. Dùng giao dịch để 2 máy quét cùng lúc không ghi 2 lần. */
    fun checkIn(maDon: String, maDot: String, xong: (String?, DonDat?, Exception?) -> Unit) {
        if (!laMaDonHopLe(maDon)) {
            xong(CHECK_IN_KHONG_CO_DON, null, null)
            return
        }
        val donRef = db.collection(Collections.DON_DAT).document(maDon)
        db.runTransaction { giaoDich ->
            val snap = giaoDich.get(donRef)
            val don = if (snap.exists()) snap.toObject(DonDat::class.java) else null
            val ketQua = kiemTraCheckIn(don, maDot)
            if (ketQua == CHECK_IN_THANH_CONG) {
                giaoDich.update(donRef, "daCheckIn", true, "checkInLuc", System.currentTimeMillis())
            }
            Pair(ketQua, don)
        }
            .addOnSuccessListener { ketQua -> xong(ketQua.first, ketQua.second, null) }
            .addOnFailureListener { loi -> xong(null, null, loi) }
    }

    /** E8: nghe các đơn của một đợt để đếm số khách đã đến. */
    fun ngheDonCuaDot(maDot: String, xong: (List<DonDat>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DON_DAT)
            .whereEqualTo("maDot", maDot)
            .addSnapshotListener { ketQua, loi ->
                if (ketQua == null) {
                    xong(null, loi)
                } else {
                    xong(ketQua.documents.mapNotNull { it.toObject(DonDat::class.java) }, null)
                }
            }

    /** E8: (số khách đã đến, tổng số khách) của các đơn đã xác nhận hoặc hoàn thành. */
    fun demKhachDaDen(donCuaDot: List<DonDat>): Pair<Long, Long> {
        val canDen = donCuaDot.filter {
            it.trangThai == DonDat.DA_XAC_NHAN || it.trangThai == DonDat.HOAN_THANH
        }
        val tong = canDen.sumOf { it.soNguoiLon + it.soTreEm }
        val daDen = canDen.filter { it.daCheckIn }.sumOf { it.soNguoiLon + it.soTreEm }
        return Pair(daDen, tong)
    }
}
