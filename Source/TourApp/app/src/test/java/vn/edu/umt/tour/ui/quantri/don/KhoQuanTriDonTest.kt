package vn.edu.umt.tour.ui.quantri.don

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KhoQuanTriDonTest {

    @Test
    fun tinhDaDatSauKhiHuy_truDungSoNguoi() {
        assertEquals(6L, KhoQuanTriDon.tinhDaDatSauKhiHuy(daDatHienTai = 10L, soNguoiLon = 3L, soTreEm = 1L))
    }

    @Test
    fun tinhDaDatSauKhiHuy_khongBiAm() {
        assertEquals(0L, KhoQuanTriDon.tinhDaDatSauKhiHuy(daDatHienTai = 2L, soNguoiLon = 3L, soTreEm = 1L))
    }

    @Test
    fun kiemTraSoTienThanhToan_hopLe() {
        assertEquals(2_500_000L, KhoQuanTriDon.kiemTraSoTienThanhToan("2500000"))
        assertEquals(2_500_000L, KhoQuanTriDon.kiemTraSoTienThanhToan("2.500.000"))
        assertEquals(2_500_000L, KhoQuanTriDon.kiemTraSoTienThanhToan(" 2,500,000 "))
    }

    @Test
    fun kiemTraSoTienThanhToan_khongHopLe() {
        assertNull(KhoQuanTriDon.kiemTraSoTienThanhToan(""))
        assertNull(KhoQuanTriDon.kiemTraSoTienThanhToan("0"))
        assertNull(KhoQuanTriDon.kiemTraSoTienThanhToan("-500000"))
        assertNull(KhoQuanTriDon.kiemTraSoTienThanhToan("abc"))
    }

    @Test
    fun tinhDaThanhToanMoi_congDonDung() {
        assertEquals(3_500_000L, KhoQuanTriDon.tinhDaThanhToanMoi(1_000_000L, 2_500_000L))
    }
}
