package vn.edu.umt.tour.ui.quantri.don

import org.junit.Assert.assertEquals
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
}
