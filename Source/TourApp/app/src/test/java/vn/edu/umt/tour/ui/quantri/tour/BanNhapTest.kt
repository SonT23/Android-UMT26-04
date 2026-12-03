package vn.edu.umt.tour.ui.quantri.tour

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import vn.edu.umt.tour.model.DiemDung
import vn.edu.umt.tour.model.DiemTapTrung
import vn.edu.umt.tour.model.NgayLichTrinh

// D7: bản nháp A14 đổi qua lại JSON (lưu Room) và thành Tour (gửi Firestore)
class BanNhapTest {

    private val mau = BanNhap(
        ten = "Đà Lạt 3 ngày", maDiemDen = "DD01", tenDiemDen = "Đà Lạt", soNgay = "3", soDem = "2",
        noiBat = true, hienThi = false, anh = listOf("data:image/jpeg;base64,QUJD"),
        diemTapTrung = DiemTapTrung("Bến xe Miền Đông", 10.815, 106.711),
        lichTrinh = listOf(
            NgayLichTrinh(1, "Khởi hành", "Đón khách", listOf(DiemDung("Chợ đêm", "19:00", 11.9429, 108.4372))),
            NgayLichTrinh(2, "Đồi chè", "", emptyList())
        )
    )

    @Test
    fun json_doiQuaLaiGiuNguyen() {
        assertEquals(mau, banNhapTuJson(mau.thanhJson()))
        assertEquals(BanNhap(), banNhapTuJson(BanNhap().thanhJson()))
    }

    @Test
    fun json_hongThiTraNull() {
        assertNull(banNhapTuJson("không phải JSON"))
    }

    @Test
    fun thanhTour_doiSoVaGiuDuTruong() {
        val tour = mau.thanhTour("T01")!!
        assertEquals("T01", tour.id)
        assertEquals(3L, tour.soNgay)
        assertEquals(2L, tour.soDem)
        assertEquals(mau.lichTrinh, tour.lichTrinh)
        assertEquals(mau.diemTapTrung, tour.diemTapTrung)
        assertEquals(mau.anh, tour.anh)
    }

    @Test
    fun thanhTour_duLieuSaiThiKhongGui() {
        assertNull(mau.copy(soNgay = "").thanhTour("T01"))
        assertNull(mau.copy(soNgay = "2", soDem = "3").thanhTour("T01"))
        assertNull(mau.copy(ten = " ").thanhTour(""))
        assertNull(mau.copy(maDiemDen = "").thanhTour(""))
    }

    @Test
    fun khoaNhap_tourMoiDungMOI() {
        assertEquals("T05", khoaNhap("T05"))
        assertEquals("MOI", khoaNhap(null))
    }
}
