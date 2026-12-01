package vn.edu.umt.tour.ui.quantri.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.umt.tour.model.DotKhoiHanh
import java.util.Calendar
import java.util.TimeZone

// Test hàm thuần của D4 Đợt khởi hành (không cần Firestore)
class DotKhoiHanhTest {

    private fun ngay(tz: String, nam: Int, thang: Int, ngay: Int): Long =
        Calendar.getInstance(TimeZone.getTimeZone(tz)).apply {
            clear()
            set(nam, thang - 1, ngay)
        }.timeInMillis

    private val dotHopLe = DotKhoiHanh(
        id = "DT02", maTour = "T01",
        ngayDi = ngay("Asia/Ho_Chi_Minh", 2026, 12, 4), ngayVe = ngay("Asia/Ho_Chi_Minh", 2026, 12, 6),
        giaNguoiLon = 2_700_000, giaTreEm = 1_620_000, tongCho = 20, daDat = 3, trangThai = DotKhoiHanh.MO
    )

    @Test
    fun giaTuMoi_laGiaNguoiLonThapNhatCuaDotDangMo() {
        val cacDot = listOf(
            dotHopLe.copy(giaNguoiLon = 2_700_000),
            dotHopLe.copy(giaNguoiLon = 2_500_000),
            dotHopLe.copy(giaNguoiLon = 1_000_000, trangThai = DotKhoiHanh.HUY),
            dotHopLe.copy(giaNguoiLon = 900_000, trangThai = DotKhoiHanh.DONG)
        )
        // Đợt đã hủy, đã đóng không tính
        assertEquals(2_500_000L, giaTuMoi(cacDot))
        // Không còn đợt mở thì null (giữ giá cũ của tour)
        assertNull(giaTuMoi(listOf(dotHopLe.copy(trangThai = DotKhoiHanh.DONG))))
    }

    @Test
    fun kiemTraDot_hopLeThiKhongCoLoi() {
        assertEquals(emptyList<LoiDot>(), kiemTraDot(dotHopLe))
        // Đi về trong ngày, trẻ em bằng giá người lớn, tổng chỗ bằng số đã đặt: vẫn hợp lệ
        assertEquals(
            emptyList<LoiDot>(),
            kiemTraDot(dotHopLe.copy(ngayVe = dotHopLe.ngayDi, giaTreEm = dotHopLe.giaNguoiLon, tongCho = 3))
        )
    }

    @Test
    fun kiemTraDot_baoDungLoiTungO() {
        assertEquals(listOf(LoiDot.THIEU_NGAY), kiemTraDot(dotHopLe.copy(ngayDi = 0, ngayVe = 0)))
        assertEquals(listOf(LoiDot.NGAY_VE_TRUOC_NGAY_DI), kiemTraDot(dotHopLe.copy(ngayVe = dotHopLe.ngayDi - 1)))
        assertTrue(LoiDot.GIA_NGUOI_LON in kiemTraDot(dotHopLe.copy(giaNguoiLon = 0)))
        assertEquals(listOf(LoiDot.GIA_TRE_EM), kiemTraDot(dotHopLe.copy(giaTreEm = 3_000_000)))
        assertEquals(listOf(LoiDot.GIA_TRE_EM), kiemTraDot(dotHopLe.copy(giaTreEm = -1)))
        assertEquals(listOf(LoiDot.TONG_CHO), kiemTraDot(dotHopLe.copy(tongCho = 0, daDat = 0)))
        // Đã có 3 người đặt: không giảm tổng chỗ xuống dưới 3, không chuyển sang Hủy
        assertEquals(listOf(LoiDot.IT_HON_DA_DAT), kiemTraDot(dotHopLe.copy(tongCho = 2)))
        assertEquals(listOf(LoiDot.HUY_KHI_CO_KHACH), kiemTraDot(dotHopLe.copy(trangThai = DotKhoiHanh.HUY)))
        assertEquals(emptyList<LoiDot>(), kiemTraDot(dotHopLe.copy(trangThai = DotKhoiHanh.HUY, daDat = 0)))
    }

    @Test
    fun ngayChon_doiQuaLaiGioVietNam_khongLechNgay() {
        // MaterialDatePicker trả 0:00 UTC ngày 4/12; Firestore lưu 0:00 giờ Việt Nam ngày 4/12
        val utc = ngay("UTC", 2026, 12, 4)
        val vn = ngay("Asia/Ho_Chi_Minh", 2026, 12, 4)
        assertEquals(vn, ngayChonSangGioVN(utc))
        assertEquals(utc, gioVNSangNgayChon(vn))
        assertEquals("04/12/2026", ngayVN(vn))
        // Dữ liệu mẫu DT01: 20/11/2026 0:00 giờ Việt Nam
        assertEquals("20/11/2026", ngayVN(1795107600000))
    }

    @Test
    fun suaDot_khongGhiDaDat_themMoiThiDaDatBang0() {
        val sua = truongSuaDot(dotHopLe)
        assertEquals(setOf("ngayDi", "ngayVe", "giaNguoiLon", "giaTreEm", "tongCho", "trangThai"), sua.keys)
        val moi = dotMoiThanhMap(dotHopLe)
        assertEquals(0L, moi["daDat"])
        assertEquals("T01", moi["maTour"])
    }
}
