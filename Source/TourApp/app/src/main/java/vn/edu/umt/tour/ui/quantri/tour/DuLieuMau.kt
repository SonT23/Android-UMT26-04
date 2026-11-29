package vn.edu.umt.tour.ui.quantri.tour

import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.NgayLichTrinh

// Dữ liệu dùng trong giao diện module D.
// Tuần 9: A12 (D1), A13 (D2), A14 (D3) đã đọc, ghi Firestore qua KhoQuanTriTour, không còn dữ liệu mẫu.
// A15 (D4) và A24 (D8) vẫn dùng dữ liệu mẫu bên dưới cho tới khi làm xong.

// A12 Sửa điểm đến: danh sách tỉnh thành cho Spinner
fun taoTinhMau(): ArrayList<String> {
    return arrayListOf(
        "Hà Nội", "Quảng Ninh", "Lào Cai", "Quảng Nam", "Khánh Hòa",
        "Lâm Đồng", "TP. Hồ Chí Minh", "Kiên Giang"
    )
}

// A24: tọa độ đang ghim như trong thiết kế (Đà Lạt)
const val TOA_DO_DANG_SUA = "11.9404, 108.4583"

// A15: trạng thái của một đợt khởi hành
const val DOT_MO = "mo"
const val DOT_DONG = "dong"
const val DOT_HUY = "huy"

// A15: một đợt khởi hành của tour. daDat là số chỗ đã đặt trên tongCho chỗ.
class DotMau(
    val ngay: String,
    val gia: String,
    val daDat: Int,
    val tongCho: Int,
    var trangThai: String
)

// Tour đang xem ở A15
const val TEN_TOUR_DANG_XEM = "Đà Lạt 3 ngày 2 đêm"

fun taoDotMau(): ArrayList<DotMau> {
    return arrayListOf(
        DotMau("20/11 đến 22/11/2026", "Người lớn 2.500.000 ₫, trẻ em 1.500.000 ₫", 3, 4, DOT_MO),
        DotMau("04/12 đến 06/12/2026", "Người lớn 2.700.000 ₫, trẻ em 1.620.000 ₫", 0, 20, DOT_MO),
        DotMau("30/10 đến 01/11/2026", "Người lớn 2.400.000 ₫, trẻ em 1.440.000 ₫", 20, 20, DOT_DONG),
        DotMau("18/12 đến 20/12/2026", "Người lớn 2.800.000 ₫, trẻ em 1.680.000 ₫", 0, 16, DOT_HUY)
    )
}

// A14: một ngày trong lịch trình đang soạn. thuTu bắt đầu từ 1.
// D5 sửa tiêu đề và đánh số lại khi xóa, kéo thả nên thuTu, tieuDe là var.
// moTa và diemDung chưa sửa trên A14 nhưng phải giữ lại, để lưu tour không làm mất dữ liệu cũ.
class NgayMau(
    var thuTu: Int,
    var tieuDe: String,
    val moTa: String = "",
    val diemDung: List<DiemDung> = emptyList()
)

// Đổi qua lại giữa ngày trên A14 và ngày trong tour.lichTrinh (Firestore)
fun NgayLichTrinh.thanhNgayMau() = NgayMau(ngay.toInt(), tieuDe, moTa, diemDung)

fun NgayMau.thanhNgayLichTrinh() = NgayLichTrinh(thuTu.toLong(), tieuDe, moTa, diemDung)

// A24: vị trí đang ghim trên bản đồ như trong thiết kế
const val TEN_VI_TRI = "Đà Lạt, Lâm Đồng"
