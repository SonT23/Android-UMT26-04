package vn.edu.umt.tour.ui.quantri.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.DiemTapTrung
import vn.edu.umt.tour.model.Tour

// D8: các hàm thuần dùng khi chọn tọa độ (ViTri.kt) và trường ghi lên Firestore
class ViTriTest {

    @Test
    fun lamTronToaDo_giu6ChuSo() {
        assertEquals(11.940419, lamTronToaDo(11.9404186), 0.0)
        assertEquals(108.458301, lamTronToaDo(108.4583009), 0.0)
        assertEquals(-33.5, lamTronToaDo(-33.5000001), 0.0)
    }

    @Test
    fun daCoToaDo_haiSo0LaChuaChon() {
        assertFalse(daCoToaDo(0.0, 0.0))
        assertTrue(daCoToaDo(11.94, 108.45))
        assertTrue(daCoToaDo(0.0, 108.45))
    }

    @Test
    fun toaDoHopLe_trongGioiHanTraiDat() {
        assertTrue(toaDoHopLe(90.0, -180.0))
        assertFalse(toaDoHopLe(90.1, 0.0))
        assertFalse(toaDoHopLe(0.0, 181.0))
    }

    @Test
    fun gioHopLe_dungDangHHmm() {
        assertTrue(gioHopLe("08:00"))
        assertTrue(gioHopLe("23:59"))
        assertFalse(gioHopLe("8:00"))
        assertFalse(gioHopLe("24:00"))
        assertFalse(gioHopLe("12:60"))
    }

    @Test
    fun chuanHoaGio_nhieuCachGo() {
        assertEquals("08:05", chuanHoaGio("8:5"))
        assertEquals("08:30", chuanHoaGio(" 0830 "))
        assertEquals("07:00", chuanHoaGio("7"))
        assertEquals("14:15", chuanHoaGio("14:15"))
        assertNull(chuanHoaGio("25:00"))
        assertNull(chuanHoaGio("8h30"))
        assertNull(chuanHoaGio(""))
    }

    @Test
    fun sapTheoGio_cungGioGiuThuTu() {
        val ds = listOf(DiemDung("C", "14:00"), DiemDung("A", "08:00"), DiemDung("B1", "08:00"))
        assertEquals(listOf("A", "B1", "C"), sapTheoGio(ds).map { it.ten })
    }

    @Test
    fun ghepTenDiaChi_boRongTrungVaSoNha() {
        val ten = ghepTenDiaChi(listOf("12", "Hồ Xuân Hương", null, "Phường 1", "Đà Lạt", "Lâm Đồng"))
        assertEquals("Hồ Xuân Hương, Phường 1, Đà Lạt", ten)
        assertEquals("Đà Lạt, Lâm Đồng", ghepTenDiaChi(listOf("Đà Lạt", " ", "Đà Lạt", "Lâm Đồng")))
        assertEquals("", ghepTenDiaChi(listOf(null, "")))
        assertEquals("Xuân Hương - Đà Lạt, Lâm Đồng", ghepTenDiaChi(listOf("WFR5+588", "Xuân Hương - Đà Lạt", "Lâm Đồng")))
    }

    @Test
    fun suaTour_ghiCaDiemTapTrung() {
        val tour = Tour(ten = "Đà Lạt", diemTapTrung = DiemTapTrung("Bến xe Miền Đông", 10.8155, 106.7112))
        val diem = truongSuaTour(tour)["diemTapTrung"] as Map<*, *>
        assertEquals("Bến xe Miền Đông", diem["ten"])
        assertEquals(10.8155, diem["viDo"])
        assertEquals(106.7112, diem["kinhDo"])
    }
}
