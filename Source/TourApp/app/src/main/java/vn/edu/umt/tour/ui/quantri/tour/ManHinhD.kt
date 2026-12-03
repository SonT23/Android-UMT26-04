package vn.edu.umt.tour.ui.quantri.tour

import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.xemthu.ManHinh

/**
 * Các màn hình của module D (Phúc). Làm xong màn hình nào thì thêm một dòng vào đây
 * để nó hiện trong danh sách xem thử.
 */
val manHinhD: List<ManHinh> = listOf(
    ManHinh("A12", "Điểm đến") { DiemDenFragment() },
    ManHinh("A12", "Sửa điểm đến") { SuaDiemDenFragment.newInstance("DD01") },
    ManHinh("A13", "Danh sách tour") { DanhSachTourFragment() },
    ManHinh("A15", "Đợt khởi hành") { DotKhoiHanhFragment.newInstance("T01") },
    ManHinh("A15", "Thêm đợt") { SuaDotFragment.newInstance("T01", null) },
    ManHinh("A14", "Thêm, sửa tour") { ThemSuaTourFragment.newInstance("T01") },
    ManHinh("A14", "Thêm tour mới") { ThemSuaTourFragment.newInstance(null) },
    ManHinh("A14", "Điểm dừng") {
        DiemDungFragment.newInstance(
            0, 1, "Khởi hành, nhận phòng",
            listOf(DiemDung("Hồ Xuân Hương", "14:00", 11.9418, 108.4413), DiemDung("Chợ Đà Lạt", "18:30", 11.9429, 108.4372))
        )
    },
    ManHinh("A24", "Chọn vị trí") { ChonViTriFragment.newInstance("xem_thu") },
    ManHinh("Firebase", "Nạp dữ liệu mẫu") { NapDuLieuMauFragment() },
)
