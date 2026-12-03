package vn.edu.umt.tour.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

// Một dòng trong bảng nhap_tour (D7, Phúc): bản nháp của form A14 Thêm, sửa tour, chỉ lưu trên máy.
// khoa: mã tour đang sửa ("T01"), hoặc "MOI" cho tour đang thêm mới.
// du_lieu: cả form dạng JSON (xem ui/quantri/tour/BanNhap.kt).
// cho_gui: true khi người dùng đã bấm Lưu lúc mất mạng; GuiNhapTourWorker sẽ gửi khi có mạng lại.
@Entity(tableName = "nhap_tour")
data class NhapTour(
    @PrimaryKey
    @ColumnInfo(name = "khoa") val khoa: String,
    @ColumnInfo(name = "ten") val ten: String,
    @ColumnInfo(name = "du_lieu") val duLieu: String,
    @ColumnInfo(name = "cho_gui") val choGui: Boolean,
    // Thời điểm lưu, tính bằng mili giây (System.currentTimeMillis())
    @ColumnInfo(name = "luu_luc") val luuLuc: Long
)
