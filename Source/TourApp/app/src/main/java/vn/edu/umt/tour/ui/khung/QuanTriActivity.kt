package vn.edu.umt.tour.ui.khung

import androidx.fragment.app.Fragment
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.TaiKhoanFragment
import vn.edu.umt.tour.ui.quantri.don.DanhSachDonFragment
import vn.edu.umt.tour.ui.quantri.don.KhachHangFragment
import vn.edu.umt.tour.ui.quantri.don.TongQuanFragment
import vn.edu.umt.tour.ui.quantri.tour.DanhSachTourFragment

// Phần dành cho quản trị viên: 5 tab A11 Tổng quan, A13 Tour, A16 Đơn, A18 Khách hàng, A10 Tài khoản.
// Khung, thanh tab và nút Back nằm ở lớp cha KhungTabActivity.
class QuanTriActivity : KhungTabActivity() {

    override val menuTab = R.menu.menu_quan_tri_tab

    override fun manHinhGoc(idTab: Int): Fragment {
        return when (idTab) {
            R.id.tabA13 -> DanhSachTourFragment()
            R.id.tabA16 -> DanhSachDonFragment()
            R.id.tabA18 -> KhachHangFragment()
            R.id.tabA10 -> TaiKhoanFragment()
            else -> TongQuanFragment()
        }
    }
}
