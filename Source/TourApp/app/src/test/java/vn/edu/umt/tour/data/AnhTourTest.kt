package vn.edu.umt.tour.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// D6: phần tính toán của AnhTour (nén, giải mã cần Android nên thử trên máy ảo)
class AnhTourTest {

    @Test
    fun kichThuocThuNho_giuTiLeCanhDai720() {
        assertEquals(720 to 540, AnhTour.kichThuocThuNho(4000, 3000))
        assertEquals(405 to 720, AnhTour.kichThuocThuNho(1080, 1920))
        assertEquals(640 to 480, AnhTour.kichThuocThuNho(640, 480)) // nhỏ hơn thì giữ nguyên
        assertEquals(720 to 1, AnhTour.kichThuocThuNho(8000, 2))     // không về 0
    }

    @Test
    fun heSoLayMau_luyThuaCua2() {
        assertEquals(1, AnhTour.heSoLayMau(1000, 800))
        assertEquals(4, AnhTour.heSoLayMau(4000, 3000))
        assertEquals(2, AnhTour.heSoLayMau(1440, 1080))
    }

    @Test
    fun laAnhNen_vaPhanBase64() {
        val chuoi = AnhTour.TIEN_TO + "QUJD"
        assertTrue(AnhTour.laAnhNen(chuoi))
        assertEquals("QUJD", AnhTour.phanBase64(chuoi))
        assertFalse(AnhTour.laAnhNen("https://example.com/a.jpg"))
        assertFalse(AnhTour.laAnhNen(""))
        assertNull(AnhTour.phanBase64("/data/user/0/anh.jpg"))
    }
}
