package vn.edu.umt.tour.ui.khach.khampha

// Các lớp hiển thị của module B. Từ tuần 9, A01, A02, A03 đọc Firestore (xem KhoTour.kt) rồi đổi
// sang các lớp này để dùng lại adapter, bộ lọc và Room đã có. Riêng A22 vẫn dùng dữ liệu mẫu ở cuối file
// cho tới khi làm B8 Bản đồ lịch trình.

// Một thẻ tour ở A01, A02, A21. Tạo từ tour trên Firestore bằng taoTheTour() trong KhoTour.kt.
// ma: mã tour ("T01"…), cũng là id document trong collection "tour"; màn hình sau nhận mã này qua newInstance.
class TourMau(
    val ma: String,
    val ten: String,
    val moTa: String,
    val gia: String,
    val conCho: String,
    // Tim đầy hay rỗng; khi mở màn hình được tô lại theo bảng yeu_thich trong Room (B5)
    var yeuThich: Boolean,
    // true thì nhãn hiện màu xám (vd. "Hết chỗ"), false thì màu cam (vd. "Còn 1 chỗ")
    val nhanXam: Boolean = false,
    // Bốn trường dưới dùng để lọc, sắp xếp ở A02 (B2). Thẻ ở A21 không cần nên để mặc định.
    val diemDen: String = "",
    val giaTu: Long = 0,       // giá thấp nhất, đơn vị đồng
    val soNgay: Int = 0,
    val ngayDi: Long = 0,      // ngày khởi hành gần nhất, mili giây; 0 = chưa có lịch
    // A01 chỉ hiện các tour quản trị viên đánh dấu nổi bật
    val noiBat: Boolean = false
)

// A03: lịch trình từng ngày. moRong = true khi người dùng bấm mở xem chi tiết ngày đó.
class LichTrinhMau(
    val ngay: String,
    val tieuDe: String,
    val moTa: String,
    var moRong: Boolean = false
)

// A03: một đợt khởi hành. ma là id document trong "dot_khoi_hanh", gửi sang A04 khi bấm Đặt.
// soCho = 0 nghĩa là hết chỗ.
class DotMau(
    val ma: String,
    val ngay: String,
    val gia: String,
    val soCho: Int
)

// A21: một ô tour đã xem. Tạo từ bảng da_xem trong Room (B6), xem YeuThichFragment.
// thoiGian là chữ hiện dưới tên: "Hôm nay", "Hôm qua" hoặc ngày dạng dd/MM.
class DaXemMau(
    val ma: String,
    val ten: String,
    val thoiGian: String
)

// A22: các điểm dừng trên bản đồ, chia theo ngày
class DiemDungMau(
    val ten: String,
    val moTa: String
)

class NgayBanDoMau(
    val ten: String,
    val tieuDe: String,
    val diemDung: List<DiemDungMau>
)

// Phần tử 0 là "Tất cả" (gộp mọi điểm dừng), phần tử 1, 2, 3 là ngày 1, 2, 3
fun taoBanDoMau(): ArrayList<NgayBanDoMau> {
    val ngay1 = arrayListOf(
        DiemDungMau("Nhà văn hóa Thanh Niên (điểm tập trung)", "06:00, TP.HCM"),
        DiemDungMau("Khách sạn Ladalat", "14:00, cách điểm tập trung 300 km"),
        DiemDungMau("Chợ đêm Đà Lạt", "19:00, cách khách sạn 2 km")
    )
    val ngay2 = arrayListOf(
        DiemDungMau("Đồi chè Cầu Đất", "08:00, cách khách sạn 22 km"),
        DiemDungMau("Thác Datanla", "13:30, cách điểm trước 27 km"),
        DiemDungMau("Quảng trường Lâm Viên", "17:00, cách điểm trước 6 km")
    )
    val ngay3 = arrayListOf(
        DiemDungMau("Chợ Đà Lạt", "08:00, cách khách sạn 1 km"),
        DiemDungMau("Trả phòng khách sạn", "11:00"),
        DiemDungMau("Về đến TP.HCM", "khoảng 19:00")
    )
    val tatCa = ArrayList<DiemDungMau>()
    tatCa.addAll(ngay1)
    tatCa.addAll(ngay2)
    tatCa.addAll(ngay3)
    return arrayListOf(
        NgayBanDoMau("Cả hành trình", "Đà Lạt 3 ngày 2 đêm", tatCa),
        NgayBanDoMau("Ngày 1", "Khởi hành, nhận phòng", ngay1),
        NgayBanDoMau("Ngày 2", "Đồi chè và thác Datanla", ngay2),
        NgayBanDoMau("Ngày 3", "Chợ Đà Lạt, trở về", ngay3)
    )
}
