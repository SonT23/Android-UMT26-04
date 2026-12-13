package vn.edu.umt.tour.ui.quantri.don

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.model.DotKhoiHanh
import java.util.Calendar
import java.util.TimeZone

class KhoQuanTriDonTest {

    private fun ngayMs(nam: Int, thang: Int, ngay: Int): Long {
        val c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        c.clear()
        c.set(nam, thang - 1, ngay, 10, 0, 0)
        return c.timeInMillis
    }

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

    @Test
    fun tinhThongKeTongQuan_tinhDungSoDonVaDoanhThuTheoThang() {
        val hienTai = ngayMs(2026, 11, 20)
        val ds = listOf(
            DonDat(id = "DH1", maTour = "T01", tenTour = "Đà Lạt", tongTien = 5_000_000L, trangThai = DonDat.DA_XAC_NHAN, datLuc = ngayMs(2026, 11, 5)),
            DonDat(id = "DH2", maTour = "T01", tenTour = "Đà Lạt", tongTien = 3_000_000L, trangThai = DonDat.HOAN_THANH, datLuc = ngayMs(2026, 10, 12)),
            DonDat(id = "DH3", maTour = "T02", tenTour = "Nha Trang", tongTien = 4_000_000L, trangThai = DonDat.CHO_XAC_NHAN, datLuc = ngayMs(2026, 11, 15)),
            DonDat(id = "DH4", maTour = "T02", tenTour = "Nha Trang", tongTien = 9_000_000L, trangThai = DonDat.DA_HUY, datLuc = ngayMs(2026, 11, 16))
        )

        val kq = KhoQuanTriDon.tinhThongKeTongQuan(ds, hienTaiMs = hienTai, soThang = 6)

        assertEquals(1, kq.soChoXacNhan)
        assertEquals(1, kq.soDaXacNhan)
        assertEquals(5_000_000L, kq.doanhThuThangNay)
        assertEquals(6, kq.doanhThuTheoThang.size)
        assertEquals(3_000_000L, kq.doanhThuTheoThang[4].doanhThu) // Tháng 10
        assertEquals(5_000_000L, kq.doanhThuTheoThang[5].doanhThu) // Tháng 11
        assertEquals("T01", kq.tourBanChay.first().maTour)
        assertEquals(2, kq.tourBanChay.first().soDon)
    }

    @Test
    fun demDotKhoiHanh7NgayToi_chiDemDotMoTrong7Ngay() {
        val hienTai = ngayMs(2026, 11, 20)
        val dsDot = listOf(
            DotKhoiHanh(id = "DT1", ngayDi = ngayMs(2026, 11, 22), trangThai = DotKhoiHanh.MO),
            DotKhoiHanh(id = "DT2", ngayDi = ngayMs(2026, 11, 27), trangThai = DotKhoiHanh.MO),
            DotKhoiHanh(id = "DT3", ngayDi = ngayMs(2026, 11, 23), trangThai = DotKhoiHanh.DONG),
            DotKhoiHanh(id = "DT4", ngayDi = ngayMs(2026, 12, 5), trangThai = DotKhoiHanh.MO)
        )
        assertEquals(2, KhoQuanTriDon.demDotKhoiHanh7NgayToi(dsDot, hienTaiMs = hienTai))
    }

    @Test
    fun oCsv_bocKhiCoDauPhayVaNgoacKep() {
        assertEquals("Lê Văn B", KhoQuanTriDon.oCsv("Lê Văn B"))
        assertEquals("\"Hà Nội, VN\"", KhoQuanTriDon.oCsv("Hà Nội, VN"))
        assertEquals("\"Nói \"\"chào\"\"\"", KhoQuanTriDon.oCsv("Nói \"chào\""))
    }

    @Test
    fun taoCsv_boDonHuy_sapTheoTen() {
        val don = DonDat(
            id = "abc123",
            tenKhach = "Lê Văn B",
            soDienThoai = "0901234567",
            maDot = "DT01",
            soNguoiLon = 2,
            soTreEm = 1,
            tongTien = 5_000_000,
            daThanhToan = 2_000_000,
            trangThai = DonDat.DA_XAC_NHAN
        )
        val ds = listOf(
            don,
            don.copy(id = "x", tenKhach = "An", trangThai = DonDat.DA_HUY),
            don.copy(id = "y", tenKhach = "Anh, C", ghiChu = "ăn chay")
        )
        val dong = KhoQuanTriDon.taoCsvKhachCuaDot(
            ds,
            listOf("STT", "Mã đơn", "Họ tên", "SĐT", "NL", "TE", "Còn thu", "Đã đến", "Ghi chú")
        ).split("\r\n")
        assertEquals(4, dong.size) // tiêu đề + 2 khách + chuỗi rỗng sau dòng cuối
        assertEquals("1,y,\"Anh, C\",0901234567,2,1,3000000,,ăn chay", dong[1])
    }

    @Test
    fun kiemTraCheckIn_cacTruongHop() {
        val don = DonDat(id = "abc123", maDot = "DT01", soNguoiLon = 2, trangThai = DonDat.DA_XAC_NHAN)
        assertEquals(KhoQuanTriDon.CHECK_IN_KHONG_CO_DON, KhoQuanTriDon.kiemTraCheckIn(null, "DT01"))
        assertEquals(KhoQuanTriDon.CHECK_IN_SAI_DOT, KhoQuanTriDon.kiemTraCheckIn(don, "DT02"))
        assertEquals(
            KhoQuanTriDon.CHECK_IN_CHUA_XAC_NHAN,
            KhoQuanTriDon.kiemTraCheckIn(don.copy(trangThai = DonDat.CHO_XAC_NHAN), "DT01")
        )
        assertEquals(
            KhoQuanTriDon.CHECK_IN_DON_DA_HUY,
            KhoQuanTriDon.kiemTraCheckIn(don.copy(trangThai = DonDat.DA_HUY), "DT01")
        )
        assertEquals(
            KhoQuanTriDon.CHECK_IN_DA_CHECK_IN,
            KhoQuanTriDon.kiemTraCheckIn(don.copy(daCheckIn = true), "DT01")
        )
        assertEquals(KhoQuanTriDon.CHECK_IN_THANH_CONG, KhoQuanTriDon.kiemTraCheckIn(don, "DT01"))
    }

    @Test
    fun laMaDonHopLe_chanChuoiRongVaDauGach() {
        assertTrue(KhoQuanTriDon.laMaDonHopLe("Srzc7xsEST9SqYZZ1aQL"))
        assertFalse(KhoQuanTriDon.laMaDonHopLe(""))
        assertFalse(KhoQuanTriDon.laMaDonHopLe("https://vd.com/a"))
    }

    @Test
    fun demKhachDaDen_chiTinhDonDaXacNhan() {
        val don = DonDat(id = "a", maDot = "DT01", soNguoiLon = 2, soTreEm = 1, trangThai = DonDat.DA_XAC_NHAN)
        val ds = listOf(
            don.copy(daCheckIn = true),
            don.copy(id = "b", soNguoiLon = 1, soTreEm = 0),
            don.copy(id = "c", trangThai = DonDat.CHO_XAC_NHAN)
        )
        assertEquals(Pair(3L, 4L), KhoQuanTriDon.demKhachDaDen(ds))
    }

    @Test
    fun coTheHoanThanh_chiKhiDaXacNhanVaDaCheckIn() {
        val don = DonDat(id = "a", trangThai = DonDat.DA_XAC_NHAN, daCheckIn = true)
        assertTrue(KhoQuanTriDon.coTheHoanThanh(don))
        assertFalse(KhoQuanTriDon.coTheHoanThanh(don.copy(daCheckIn = false)))
        assertFalse(KhoQuanTriDon.coTheHoanThanh(don.copy(trangThai = DonDat.CHO_XAC_NHAN)))
        assertFalse(KhoQuanTriDon.coTheHoanThanh(don.copy(trangThai = DonDat.HOAN_THANH)))
        assertFalse(KhoQuanTriDon.coTheHoanThanh(don.copy(trangThai = DonDat.DA_HUY)))
    }
}
