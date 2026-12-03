package vn.edu.umt.tour.ui.quantri.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.NgayLichTrinh
import vn.edu.umt.tour.model.Tour

// Test các hàm thuần của module D (không cần Firestore, chạy bằng ./gradlew test)
class KhoQuanTriTourTest {

    @Test
    fun maTiepTheo_laySoLonNhatCongMot() {
        assertEquals("DD07", maTiepTheo("DD", listOf("DD01", "DD06", "DD03")))
        assertEquals("T06", maTiepTheo("T", listOf("T01", "T05")))
        // Chưa có mã nào thì bắt đầu từ 01; mã lạ không theo mẫu thì bỏ qua
        assertEquals("DD01", maTiepTheo("DD", emptyList()))
        assertEquals("T03", maTiepTheo("T", listOf("T02", "abc", "Tx9")))
        // Quá 99 vẫn tăng tiếp
        assertEquals("T100", maTiepTheo("T", listOf("T99")))
    }

    @Test
    fun truongSuaTour_chiCoTruongCuaA14_khongCoId() {
        val tour = Tour(id = "T01", ten = "Đà Lạt", maDiemDen = "DD01", tenDiemDen = "Đà Lạt", soNgay = 3, soDem = 2, giaTu = 2_500_000)
        val truong = truongSuaTour(tour)
        assertEquals(
            setOf("ten", "maDiemDen", "tenDiemDen", "soNgay", "soDem", "noiBat", "hienThi", "anh", "diemTapTrung", "lichTrinh"),
            truong.keys
        )
        // Sửa tour không được ghi đè giá (D4 tính) và mô tả. Ảnh (D6), điểm tập trung (D8) sửa ở A14.
        assertFalse(truong.containsKey("giaTu"))
        assertFalse(truong.containsKey("moTa"))
        assertFalse(truong.containsKey("id"))
        assertEquals(3L, truong["soNgay"])
    }

    @Test
    fun tourMoiThanhMap_duTruongTheoFirestoreMd() {
        val truong = tourMoiThanhMap(Tour(ten = "Mới"))
        assertEquals(
            setOf(
                "ten", "maDiemDen", "tenDiemDen", "soNgay", "soDem", "noiBat", "hienThi", "lichTrinh",
                "giaTu", "moTa", "anh", "diemTapTrung"
            ),
            truong.keys
        )
        assertEquals(mapOf("ten" to "", "viDo" to 0.0, "kinhDo" to 0.0), truong["diemTapTrung"])
    }

    @Test
    fun lichTrinhThanhMap_giuMoTaVaDiemDung() {
        val ngay = NgayLichTrinh(2, "Đồi chè", "Sáng tham quan", listOf(DiemDung("Thác Datanla", "14:00", 11.902, 108.449)))
        val ketQua = lichTrinhThanhMap(listOf(ngay)).single()
        assertEquals(2L, ketQua["ngay"])
        assertEquals("Sáng tham quan", ketQua["moTa"])
        assertEquals(
            listOf(mapOf("ten" to "Thác Datanla", "gio" to "14:00", "viDo" to 11.902, "kinhDo" to 108.449)),
            ketQua["diemDung"]
        )
    }

    @Test
    fun ngayMau_doiQuaLaiKhongMatDuLieu() {
        val goc = NgayLichTrinh(1, "Khởi hành", "06:00 đón khách", listOf(DiemDung("Bến xe", "06:00", 10.8, 106.7)))
        val ngayA14 = goc.thanhNgayMau()
        assertEquals(1, ngayA14.thuTu)
        // A14 kéo ngày này xuống vị trí 3 rồi lưu
        ngayA14.thuTu = 3
        val luu = ngayA14.thanhNgayLichTrinh()
        assertEquals(goc.copy(ngay = 3), luu)
    }

    @Test
    fun chuoiToaDo_nullKhiChuaChon() {
        assertNull(chuoiToaDo(0.0, 0.0))
        assertEquals("11.9404, 108.4583", chuoiToaDo(11.9404, 108.4583))
    }
}
