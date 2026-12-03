package vn.edu.umt.tour.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// Đọc, ghi bảng nhap_tour (D7). Hàm suspend: gọi trong coroutine, không gọi trên luồng giao diện.
@Dao
interface NhapTourDao {

    // Lưu nháp; đã có bản nháp của tour đó thì ghi đè
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun luu(nhap: NhapTour)

    @Query("SELECT * FROM nhap_tour WHERE khoa = :khoa")
    suspend fun lay(khoa: String): NhapTour?

    // Các bản nháp đã bấm Lưu lúc mất mạng, cũ trước
    @Query("SELECT * FROM nhap_tour WHERE cho_gui = 1 ORDER BY luu_luc")
    suspend fun layChoGui(): List<NhapTour>

    @Query("DELETE FROM nhap_tour WHERE khoa = :khoa")
    suspend fun xoa(khoa: String)
}
