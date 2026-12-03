package vn.edu.umt.tour.ui.quantri.tour

import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.NgayLichTrinh

// Dữ liệu dùng trong giao diện module D.
// Tuần 9: A12 (D1), A13 (D2), A14 (D3), A15 (D4), A24 (D8) đã đọc, ghi Firestore qua KhoQuanTriTour,
// không còn dữ liệu mẫu ngoài danh sách tỉnh.

// A12 Sửa điểm đến: danh sách tỉnh thành cho Spinner
fun taoTinhMau(): ArrayList<String> {
    return arrayListOf(
        "Hà Nội", "Quảng Ninh", "Lào Cai", "Quảng Nam", "Khánh Hòa",
        "Lâm Đồng", "TP. Hồ Chí Minh", "Kiên Giang"
    )
}

// A14: một ngày trong lịch trình đang soạn. thuTu bắt đầu từ 1.
// D5 sửa tiêu đề và đánh số lại khi xóa, kéo thả nên thuTu, tieuDe là var.
// moTa chưa sửa trên A14 nhưng phải giữ lại, để lưu tour không làm mất dữ liệu cũ.
// diemDung sửa ở màn hình A14 Điểm dừng (D8) nên là var.
class NgayMau(
    var thuTu: Int,
    var tieuDe: String,
    val moTa: String = "",
    var diemDung: List<DiemDung> = emptyList()
)

// Đổi qua lại giữa ngày trên A14 và ngày trong tour.lichTrinh (Firestore)
fun NgayLichTrinh.thanhNgayMau() = NgayMau(ngay.toInt(), tieuDe, moTa, diemDung)

fun NgayMau.thanhNgayLichTrinh() = NgayLichTrinh(thuTu.toLong(), tieuDe, moTa, diemDung)
