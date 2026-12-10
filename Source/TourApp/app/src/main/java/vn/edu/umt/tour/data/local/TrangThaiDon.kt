package vn.edu.umt.tour.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Trạng thái gần nhất đã xử lý cho một đơn để nhận biết thay đổi từ Firestore. */
@Entity(tableName = "trang_thai_don")
data class TrangThaiDon(
    @PrimaryKey
    @ColumnInfo(name = "ma_don") val maDon: String,
    @ColumnInfo(name = "trang_thai") val trangThai: String
)
