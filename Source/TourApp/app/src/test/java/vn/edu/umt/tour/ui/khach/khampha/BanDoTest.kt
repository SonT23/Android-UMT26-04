package vn.edu.umt.tour.ui.khach.khampha

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.NgayLichTrinh

// Test các hàm của B8 Bản đồ lịch trình (BanDo.kt), không cần bản đồ, không cần máy ảo
class BanDoTest {

    // Lịch trình 2 ngày giống tour T01 trên Firestore, thêm một điểm chưa có tọa độ ở ngày 2
    private val lichTrinh = listOf(
        NgayLichTrinh(
            ngay = 1, tieuDe = "Khởi hành",
            diemDung = listOf(
                DiemDung("Bến xe Miền Đông", "06:00", 10.815, 106.711),
                DiemDung("Chợ đêm Đà Lạt", "19:00", 11.9429, 108.4372)
            )
        ),
        NgayLichTrinh(
            ngay = 2, tieuDe = "Đồi chè",
            diemDung = listOf(
                DiemDung("Đồi chè Cầu Đất", "08:00", 11.866, 108.556),
                DiemDung("Chưa chọn tọa độ", "12:00"),
                DiemDung("Thác Datanla", "14:00", 11.902, 108.449)
            )
        )
    )

    @Test
    fun diemDungTheoNgay_tatCa_noiCacNgay_boDiemChuaCoToaDo() {
        val ketQua = diemDungTheoNgay(lichTrinh, 0)
        assertEquals(
            listOf("Bến xe Miền Đông", "Chợ đêm Đà Lạt", "Đồi chè Cầu Đất", "Thác Datanla"),
            ketQua.map { it.ten }
        )
        assertEquals(listOf(1L, 1L, 2L, 2L), ketQua.map { it.ngay })
    }

    @Test
    fun diemDungTheoNgay_motNgay_vaNgayKhongCo() {
        assertEquals(listOf("Đồi chè Cầu Đất", "Thác Datanla"), diemDungTheoNgay(lichTrinh, 2).map { it.ten })
        assertEquals(0, diemDungTheoNgay(lichTrinh, 3).size)
        assertEquals(0, diemDungTheoNgay(emptyList(), 0).size)
    }

    @Test
    fun coToaDo_chiSai_khiCaHaiBang0() {
        assertFalse(coToaDo(0.0, 0.0))
        assertTrue(coToaDo(11.9, 0.0))
        assertTrue(coToaDo(0.0, 108.4))
    }

    @Test
    fun khoangCachKm_cungDiemBang0_motDoViDoKhoang111Km() {
        assertEquals(0.0, khoangCachKm(11.9, 108.4, 11.9, 108.4), 0.0001)
        assertEquals(111.19, khoangCachKm(0.0, 0.0, 1.0, 0.0), 0.01)
        // Đồi chè Cầu Đất → Thác Datanla: khoảng 12 km đường thẳng
        assertEquals(12.3, khoangCachKm(11.866, 108.556, 11.902, 108.449), 0.2)
    }

    @Test
    fun linkChiDuong_motDiem_chiCoDich() {
        val diem = diemDungTheoNgay(lichTrinh, 0).take(1)
        assertEquals("https://www.google.com/maps/dir/?api=1&destination=10.815,106.711", linkChiDuong(diem))
    }

    @Test
    fun linkChiDuong_nhieuDiem_diQuaCacDiemTruoc_dichLaDiemCuoi() {
        val diem = diemDungTheoNgay(lichTrinh, 2)
        assertEquals(
            "https://www.google.com/maps/dir/?api=1&destination=11.902,108.449&waypoints=11.866,108.556",
            linkChiDuong(diem)
        )
        val baDiem = diemDungTheoNgay(lichTrinh, 0).take(3)
        assertTrue(linkChiDuong(baDiem).endsWith("&waypoints=10.815,106.711%7C11.9429,108.4372"))
    }

    @Test
    fun linkChiDuong_toiDa9DiemDiQua() {
        val diem = ArrayList<DiemTrenBanDo>()
        for (i in 1..12) {
            diem.add(DiemTrenBanDo(1, "Điểm $i", "", 10.0 + i, 106.0))
        }
        val diQua = linkChiDuong(diem).substringAfter("&waypoints=").split("%7C")
        assertEquals(9, diQua.size)
        assertTrue(linkChiDuong(diem).contains("destination=22.0,106.0"))
    }
}
