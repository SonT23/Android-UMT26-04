package vn.edu.umt.tour.ui.khach.khampha

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.AnhTour
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.Tour
import vn.edu.umt.tour.util.dinhDangTien
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Module B đọc Firestore (tuần 9): collection tour, dot_khoi_hanh, diem_den theo Docs/Firestore.md.
// Khách chỉ đọc, không ghi. Mỗi hàm đọc một lần bằng get(); mở lại màn hình là đọc lại.
// Đọc xong gọi xong(ketQua, null); lỗi (mất mạng, không có quyền…) thì gọi xong(null, loi).
// Màn hình nhận kết quả phải kiểm tra daDong() (DieuHuong.kt) trước khi vẽ, vì người dùng có thể đã rời màn hình.
object KhoTour {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    // Danh sách tour của lần đọc gần nhất. Bộ lọc (BoLocFragment) dùng lại để đếm "Xem N tour"
    // ngay khi mở, không phải chờ đọc lại.
    val daTai = ArrayList<TourMau>()

    // Mất mạng thì get() không báo lỗi mà trả dữ liệu Firestore đã lưu trên máy. Máy mới cài chưa lưu gì
    // nên kết quả rỗng: phải coi là lỗi mạng, nếu không màn hình sẽ báo nhầm là không có tour nào.
    private fun chuaTaiDuoc(ketQua: QuerySnapshot): Boolean {
        return ketQua.isEmpty && ketQua.metadata.isFromCache
    }

    // A01, A02: các tour đang bán (hienThi = true), mỗi tour kèm đợt khởi hành gần nhất để ghi số chỗ
    fun layTourDangBan(context: Context, xong: (ArrayList<TourMau>?, Exception?) -> Unit) {
        db.collection(Collections.TOUR).whereEqualTo("hienThi", true).get()
            .addOnSuccessListener { ketQuaTour ->
                if (chuaTaiDuoc(ketQuaTour)) {
                    xong(null, IOException("Mất mạng, máy chưa lưu tour nào"))
                    return@addOnSuccessListener
                }
                // Đọc tiếp các đợt đang mở của mọi tour
                db.collection(Collections.DOT_KHOI_HANH).whereEqualTo("trangThai", DotKhoiHanh.MO).get()
                    .addOnSuccessListener { ketQuaDot ->
                        val cacDot = ArrayList<DotKhoiHanh>()
                        for (doc in ketQuaDot) {
                            cacDot.add(doc.toObject(DotKhoiHanh::class.java))
                        }
                        val tours = ArrayList<TourMau>()
                        for (doc in ketQuaTour) {
                            tours.add(taoTheTour(context, doc.toObject(Tour::class.java), cacDot))
                        }
                        tours.sortBy { it.ma }
                        daTai.clear()
                        daTai.addAll(tours)
                        xong(tours, null)
                    }
                    .addOnFailureListener { loi -> xong(null, loi) }
            }
            .addOnFailureListener { loi -> xong(null, loi) }
    }

    // A03, A22: một tour theo mã và mọi đợt của tour đó.
    // Tour không có hoặc đang ẩn với khách thì gọi xong(null, null, null).
    fun layChiTiet(maTour: String, xong: (Tour?, List<DotKhoiHanh>?, Exception?) -> Unit) {
        db.collection(Collections.TOUR).document(maTour).get()
            .addOnSuccessListener { docTour ->
                val tour = docTour.toObject(Tour::class.java)
                if (tour == null || !tour.hienThi) {
                    xong(null, null, null)
                    return@addOnSuccessListener
                }
                db.collection(Collections.DOT_KHOI_HANH).whereEqualTo("maTour", maTour).get()
                    .addOnSuccessListener { ketQuaDot ->
                        val cacDot = ArrayList<DotKhoiHanh>()
                        for (doc in ketQuaDot) {
                            cacDot.add(doc.toObject(DotKhoiHanh::class.java))
                        }
                        xong(tour, cacDot, null)
                    }
                    .addOnFailureListener { loi -> xong(null, null, loi) }
            }
            .addOnFailureListener { loi -> xong(null, null, loi) }
    }

    // Ảnh đại diện của một tour trong lần đọc gần nhất (A21 dùng, vì bảng yeu_thich, da_xem trong Room
    // không lưu ảnh). Tour chưa đọc hoặc chưa có ảnh thì trả chuỗi rỗng.
    fun anhCuaTour(maTour: String): String {
        for (the in daTai) {
            if (the.ma == maTour) return the.anh
        }
        return ""
    }

    // A01: tên các điểm đến (Firestore trả về theo thứ tự mã DD01, DD02…)
    fun layTenDiemDen(xong: (ArrayList<String>?, Exception?) -> Unit) {
        db.collection(Collections.DIEM_DEN).get()
            .addOnSuccessListener { ketQua ->
                if (chuaTaiDuoc(ketQua)) {
                    xong(null, IOException("Mất mạng, máy chưa lưu điểm đến nào"))
                    return@addOnSuccessListener
                }
                val ten = ArrayList<String>()
                for (doc in ketQua) {
                    ten.add(doc.getString("ten") ?: "")
                }
                xong(ten, null)
            }
            .addOnFailureListener { loi -> xong(null, loi) }
    }
}

// Các đợt khách còn đặt được của một tour: đang mở, chưa khởi hành, sắp theo ngày đi (gần nhất đứng đầu).
// bayGio để mặc định là lúc gọi hàm; unit test truyền một mốc cố định.
fun dotSapToi(
    maTour: String, cacDot: List<DotKhoiHanh>, bayGio: Long = System.currentTimeMillis()
): ArrayList<DotKhoiHanh> {
    val ketQua = ArrayList<DotKhoiHanh>()
    for (dot in cacDot) {
        if (dot.maTour == maTour && dot.trangThai == DotKhoiHanh.MO && dot.ngayDi > bayGio) {
            ketQua.add(dot)
        }
    }
    ketQua.sortBy { it.ngayDi }
    return ketQua
}

// Các ảnh hiện được của tour (D6 ghi vào tour.anh): chỉ giữ chuỗi đúng dạng ảnh nén, bỏ chuỗi lạ
fun cacAnhHopLe(anh: List<String>): List<String> {
    val ketQua = ArrayList<String>()
    for (chuoi in anh) {
        if (AnhTour.laAnhNen(chuoi)) ketQua.add(chuoi)
    }
    return ketQua
}

// Số chỗ còn của một đợt (không âm)
fun choConLai(dot: DotKhoiHanh): Int {
    val conLai = dot.tongCho - dot.daDat
    return if (conLai > 0) conLai.toInt() else 0
}

// "Đà Lạt · 3 ngày 2 đêm". getQuantityString chọn số ít, số nhiều theo ngôn ngữ: "2 days 1 night".
fun moTaTour(context: Context, tour: Tour): String {
    val soNgay = tour.soNgay.toInt()
    val soDem = tour.soDem.toInt()
    return context.getString(
        R.string.the_mo_ta, tour.tenDiemDen,
        context.resources.getQuantityString(R.plurals.the_so_ngay, soNgay, soNgay),
        context.resources.getQuantityString(R.plurals.the_so_dem, soDem, soDem)
    )
}

// Đổi một tour trên Firestore thành thẻ tour (TourMau) để dùng lại các adapter, bộ lọc và Room đã có.
// Thẻ ghi theo đợt gần nhất còn chỗ; không đợt nào còn chỗ thì ghi theo đợt gần nhất (nhãn "Hết chỗ");
// chưa có đợt nào sắp tới thì nhãn "Chưa có lịch" và ngayDi = 0.
fun taoTheTour(context: Context, tour: Tour, cacDot: List<DotKhoiHanh>): TourMau {
    val sapToi = dotSapToi(tour.id, cacDot)
    var dot = sapToi.firstOrNull { choConLai(it) > 0 }
    if (dot == null) {
        dot = sapToi.firstOrNull()
    }

    var moTa = moTaTour(context, tour)
    val nhan: String
    val nhanXam: Boolean
    var ngayDi = 0L
    if (dot == null) {
        nhan = context.getString(R.string.the_chua_co_lich)
        nhanXam = true
    } else {
        ngayDi = dot.ngayDi
        moTa += " · " + SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(dot.ngayDi))
        if (choConLai(dot) == 0) {
            nhan = context.getString(R.string.a03_het_cho)
            nhanXam = true
        } else {
            nhan = context.getString(R.string.a03_con_cho, choConLai(dot))
            nhanXam = false
        }
    }

    return TourMau(
        tour.id, tour.ten, moTa, context.getString(R.string.the_gia_tu, dinhDangTien(tour.giaTu)),
        nhan, false, nhanXam,
        diemDen = tour.tenDiemDen, giaTu = tour.giaTu, soNgay = tour.soNgay.toInt(), ngayDi = ngayDi,
        noiBat = tour.noiBat, anh = cacAnhHopLe(tour.anh).firstOrNull() ?: ""
    )
}
