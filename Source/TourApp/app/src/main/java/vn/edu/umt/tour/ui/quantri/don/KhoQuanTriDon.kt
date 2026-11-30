package vn.edu.umt.tour.ui.quantri.don

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.model.DonDat

/**
 * Module E đọc, ghi Firestore cho đơn đặt tour theo Docs/Firestore.md.
 */
object KhoQuanTriDon {

    private val db: FirebaseFirestore get() = FirebaseFirestore.getInstance()

    /** E2: Nghe toàn bộ đơn trong collection don_dat, sắp mới nhất lên đầu. */
    fun ngheDanhSachDon(xong: (List<DonDat>?, Exception?) -> Unit): ListenerRegistration =
        db.collection(Collections.DON_DAT).addSnapshotListener { ketQua, loi ->
            if (ketQua == null) {
                xong(null, loi)
            } else {
                val danhSach = ketQua.documents
                    .mapNotNull { it.toObject(DonDat::class.java)?.copy(id = it.id) }
                    .sortedWith(compareByDescending<DonDat> { it.datLuc }.thenByDescending { it.id })
                xong(danhSach, null)
            }
        }

    fun tenTrangThaiDon(context: Context, trangThai: String): String = when (trangThai) {
        DonDat.CHO_XAC_NHAN -> context.getString(R.string.e_cho_xu_ly)
        DonDat.DA_XAC_NHAN -> context.getString(R.string.e_da_xac_nhan)
        DonDat.HOAN_THANH -> context.getString(R.string.e_hoan_thanh)
        DonDat.DA_HUY -> context.getString(R.string.e_da_huy)
        else -> trangThai
    }

    fun nenTrangThaiDon(trangThai: String): Int = when (trangThai) {
        DonDat.DA_XAC_NHAN, DonDat.HOAN_THANH -> R.drawable.bg_nhan_xanh_duong
        DonDat.DA_HUY -> R.drawable.bg_nhan_do
        else -> R.drawable.bg_nhan
    }
}
