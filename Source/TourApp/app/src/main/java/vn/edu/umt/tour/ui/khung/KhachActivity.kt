package vn.edu.umt.tour.ui.khung

import androidx.lifecycle.lifecycleScope
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.TaiKhoanFragment
import vn.edu.umt.tour.ui.auth.EXTRA_UID_TAI_KHOAN
import vn.edu.umt.tour.ui.khach.dattour.KhoDatTour
import vn.edu.umt.tour.ui.khach.dattour.DonCuaToiFragment
import vn.edu.umt.tour.ui.khach.dattour.TheoDoiDonWorker
import vn.edu.umt.tour.ui.khach.dattour.TheoDoiDonXuLy
import vn.edu.umt.tour.ui.khach.khampha.TimTourFragment
import vn.edu.umt.tour.ui.khach.khampha.TrangChuFragment
import vn.edu.umt.tour.ui.khach.khampha.YeuThichFragment

// Phần dành cho khách: 5 tab A01 Trang chủ, A02 Tìm tour, A21 Yêu thích, A08 Đơn của tôi, A10 Tài khoản.
// Khung, thanh tab và nút Back nằm ở lớp cha KhungTabActivity.
class KhachActivity : KhungTabActivity() {

    private var listenerDon: com.google.firebase.firestore.ListenerRegistration? = null

    override fun onStart() {
        super.onStart()
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid.isNullOrBlank() || intent.getStringExtra(EXTRA_UID_TAI_KHOAN) != uid) return

        TheoDoiDonWorker.datLichTheoDoi(this)
        listenerDon = KhoDatTour.ngheDonCuaToi(this) { danhSach, _ ->
            if (danhSach != null) {
                lifecycleScope.launch {
                    danhSach.forEach { TheoDoiDonXuLy.xuLy(applicationContext, it) }
                }
            }
        }
    }

    override fun onStop() {
        listenerDon?.remove()
        listenerDon = null
        super.onStop()
    }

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
