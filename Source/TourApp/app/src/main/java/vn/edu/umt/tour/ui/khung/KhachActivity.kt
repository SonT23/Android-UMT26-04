package vn.edu.umt.tour.ui.khung

import androidx.fragment.app.Fragment
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.TaiKhoanFragment
import vn.edu.umt.tour.ui.khach.dattour.DonCuaToiFragment
import vn.edu.umt.tour.ui.khach.khampha.TimTourFragment
import vn.edu.umt.tour.ui.khach.khampha.TrangChuFragment
import vn.edu.umt.tour.ui.khach.khampha.YeuThichFragment

// Phần dành cho khách: 5 tab A01 Trang chủ, A02 Tìm tour, A21 Yêu thích, A08 Đơn của tôi, A10 Tài khoản.
// Khung, thanh tab và nút Back nằm ở lớp cha KhungTabActivity.
class KhachActivity : KhungTabActivity() {

    override val menuTab = R.menu.menu_khach_tab

    override fun manHinhGoc(idTab: Int): Fragment {
        return when (idTab) {
            R.id.tabA02 -> TimTourFragment()
            R.id.tabA21 -> YeuThichFragment()
            R.id.tabA08 -> DonCuaToiFragment()
            R.id.tabA10 -> TaiKhoanFragment()
            else -> TrangChuFragment()
        }
    }
}
