package vn.edu.umt.tour.ui.khach.dattour

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class NhacLichTest {
    @Test
    fun ngayDiLuc0Gio_nhacLuc8GioSangHomTruoc() {
        val ngayDi = gioVN(2026, 12, 25, 0)
        val mongDoi = gioVN(2026, 12, 24, 8)
        assertEquals(mongDoi, NhacLichWorker.tinhGioNhac(ngayDi))
    }

    private fun gioVN(nam: Int, thang: Int, ngay: Int, gio: Int): Long =
        Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).apply {
            clear()
            set(nam, thang - 1, ngay, gio, 0, 0)
        }.timeInMillis
}
