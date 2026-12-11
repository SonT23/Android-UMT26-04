package vn.edu.umt.tour.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TrangThaiDonDao {
    @Query("SELECT * FROM trang_thai_don WHERE ma_don = :maDon LIMIT 1")
    suspend fun layTheoMaDon(maDon: String): TrangThaiDon?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun luu(trangThaiDon: TrangThaiDon)
}
