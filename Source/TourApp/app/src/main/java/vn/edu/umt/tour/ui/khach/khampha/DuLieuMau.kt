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
    val noiBat: Boolean = false,
    // Ảnh đại diện (tour.anh[0], D6 ghi): chuỗi "data:image/jpeg;base64,...", rỗng = chưa có ảnh
    val anh: String = ""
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
    val thoiGian: String,
    val anh: String = ""   // ảnh đại diện của tour, rỗng = hiện hình giữ chỗ
)

// A22: một dòng trong danh sách điểm dừng. moTa ghép giờ và khoảng cách tới điểm trước,
// vd. "14:00 · cách điểm trước 12 km (đường thẳng)". Tạo từ lịch trình của tour, xem BanDoLichTrinhFragment.
class DiemDungMau(
    val ten: String,
    val moTa: String
)
