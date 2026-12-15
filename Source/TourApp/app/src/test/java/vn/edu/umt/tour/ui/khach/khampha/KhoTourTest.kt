package vn.edu.umt.tour.ui.khach.khampha

import org.junit.Assert.assertEquals
import org.junit.Test
import vn.edu.umt.tour.model.DotKhoiHanh

// Test các hàm thuần của module B khi đọc Firestore (không cần Firestore, không cần máy ảo)
class KhoTourTest {

    private val motNgay = 24 * 60 * 60 * 1000L
    private val bayGio = 1_000 * motNgay   // một mốc cố định để test không phụ thuộc ngày chạy

    private val dot = DotKhoiHanh(
        id = "DT01", maTour = "T01", ngayDi = bayGio + 3 * motNgay,
        tongCho = 20, daDat = 5, trangThai = DotKhoiHanh.MO
    )

    @Test
    fun dotSapToi_chiLayDotDangMoChuaKhoiHanhCuaTourDo_ganNhatTruoc() {
        val cacDot = listOf(
            dot.copy(id = "DT01", ngayDi = bayGio + 9 * motNgay),
            dot.copy(id = "DT02", ngayDi = bayGio + 2 * motNgay),
            dot.copy(id = "DT03", ngayDi = bayGio - motNgay),                     // đã khởi hành
            dot.copy(id = "DT04", trangThai = DotKhoiHanh.DONG),                  // đã đóng
            dot.copy(id = "DT05", trangThai = DotKhoiHanh.HUY),                   // đã hủy
            dot.copy(id = "DT06", maTour = "T02")                                 // tour khác
        )
        val ketQua = dotSapToi("T01", cacDot, bayGio)
        assertEquals(listOf("DT02", "DT01"), ketQua.map { it.id })
    }

    @Test
    fun choConLai_khongAm() {
        assertEquals(15, choConLai(dot))
        assertEquals(0, choConLai(dot.copy(daDat = 20)))
        assertEquals(0, choConLai(dot.copy(daDat = 25)))
    }

    @Test
    fun cacAnhHopLe_chiGiuChuoiAnhNen_giuThuTu() {
        val anh1 = "data:image/jpeg;base64,AAAA"
        val anh2 = "data:image/jpeg;base64,BBBB"
        val anh = listOf(anh1, "", "https://vidu.com/anh.jpg", "anh_cu.png", anh2)
        assertEquals(listOf(anh1, anh2), cacAnhHopLe(anh))
        assertEquals(0, cacAnhHopLe(emptyList()).size)
    }

    @Test
    fun locTour_tourChuaCoLich_khongThuocThangNao_vaXepCuoiKhiSapTheoNgay() {
        val coLich = TourMau("T01", "Đà Lạt", "", "", "", false, diemDen = "Đà Lạt", ngayDi = dot.ngayDi)
        val chuaCoLich = TourMau("T05", "Đà Lạt săn mây", "", "", "", false, diemDen = "Đà Lạt", ngayDi = 0)

        // ngayDi = 0 là 01/01/1970, không được tính là tháng 1
        assertEquals(0, locTour(listOf(chuaCoLich), "", BoLoc(thang = 1)).size)

        val sapTheoNgay = locTour(listOf(chuaCoLich, coLich), "", BoLoc(sapXep = BoLoc.NGAY_GAN_NHAT))
        assertEquals(listOf("T01", "T05"), sapTheoNgay.map { it.ma })
    }

    @Test
    fun anhDiemDen_layAnhCuaTourDauTienCoAnh_khongCoThiRong() {
        val tours = listOf(
            TourMau("T01", "Đà Lạt 3 ngày", "", "", "", false, diemDen = "Đà Lạt"),                 // chưa có ảnh
            TourMau("T05", "Đà Lạt săn mây", "", "", "", false, diemDen = "Đà Lạt", anh = "anh-T05"),
            TourMau("T02", "Nha Trang", "", "", "", false, diemDen = "Nha Trang", anh = "anh-T02")
        )
        assertEquals("anh-T05", anhDiemDen("Đà Lạt", tours))
        assertEquals("anh-T02", anhDiemDen("Nha Trang", tours))
        assertEquals("", anhDiemDen("Sa Pa", tours))
    }

    @Test
    fun diemDenCoTour_boNoiChuaCoTour_giuThuTu_kemAnh() {
        val tours = listOf(
            TourMau("T01", "Đà Lạt 3 ngày", "", "", "", false, diemDen = "Đà Lạt", anh = "anh-T01"),
            TourMau("T02", "Nha Trang", "", "", "", false, diemDen = "Nha Trang")                   // chưa có ảnh
        )
        val ketQua = diemDenCoTour(listOf("Nha Trang", "Hội An", "Đà Lạt", "Sa Pa"), tours)
        assertEquals(listOf("Nha Trang", "Đà Lạt"), ketQua.map { it.ten })
        assertEquals(listOf("", "anh-T01"), ketQua.map { it.anh })

        // Một trong hai danh sách chưa tải xong thì chưa hiện ô nào
        assertEquals(0, diemDenCoTour(listOf("Đà Lạt"), emptyList()).size)
        assertEquals(0, diemDenCoTour(emptyList(), tours).size)
    }
}
