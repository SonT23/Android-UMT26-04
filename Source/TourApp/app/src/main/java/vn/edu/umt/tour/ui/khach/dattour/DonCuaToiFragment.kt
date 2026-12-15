package vn.edu.umt.tour.ui.khach.dattour

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.ui.khung.AuthActivity

class DonCuaToiFragment : Fragment() {

    private lateinit var adapter: DonAdapter
    private lateinit var rvDonHang: RecyclerView
    private lateinit var llTrong: View
    private lateinit var tvTrong: TextView
    private lateinit var btnDangNhap: Button
    private var listener: ListenerRegistration? = null
    private var tatCaDon: List<DonDat> = emptyList()
    private var trangThaiLoc: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a08_don_cua_toi, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvDonHang = view.findViewById(R.id.rv_don_hang)
        llTrong = view.findViewById(R.id.ll_trong)
        tvTrong = view.findViewById(R.id.tv_trong)
        btnDangNhap = view.findViewById(R.id.btn_dang_nhap)
        rvDonHang.layoutManager = LinearLayoutManager(requireContext())
        adapter = DonAdapter { don ->
            moManHinhCon(ChiTietDonFragment.newInstance(don.id))
        }
        rvDonHang.adapter = adapter

        val cgTrangThai = view.findViewById<ChipGroup>(R.id.cg_trang_thai)
        cgTrangThai.setOnCheckedStateChangeListener { _, checkedIds ->
            trangThaiLoc = when (checkedIds.firstOrNull()) {
                R.id.chip_cho_xac_nhan -> DonDat.CHO_XAC_NHAN
                R.id.chip_da_xac_nhan -> DonDat.DA_XAC_NHAN
                R.id.chip_hoan_thanh -> DonDat.HOAN_THANH
                R.id.chip_da_huy -> DonDat.DA_HUY
                else -> null
            }
            apDungLoc()
        }

        // Mở A06 và đóng phần khách đang xem, giống nút Đăng nhập ở A03, A10
        btnDangNhap.setOnClickListener {
            val intent = Intent(requireContext(), AuthActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        // Chưa đăng nhập thì không có đơn để nghe: chỉ hiện lời nhắc và nút Đăng nhập
        if (chuaDangNhap()) {
            apDungLoc()
            return
        }

        listener = KhoDatTour.ngheDonCuaToi(requireContext()) { danhSach, loi ->
            if (!isAdded) return@ngheDonCuaToi
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.c_loi_tai_ds_don_fmt, KhoDatTour.thongBaoLoi(requireContext(), loi)),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDonCuaToi
            }
            tatCaDon = danhSach.orEmpty()
            apDungLoc()
        }
    }

    private fun chuaDangNhap() = KhoDatTour.uidKhachHienTai.isNullOrBlank()

    private fun apDungLoc() {
        val ketQua = if (trangThaiLoc == null) {
            tatCaDon
        } else {
            tatCaDon.filter { it.trangThai == trangThaiLoc }
        }
        adapter.capNhat(ketQua)
        val trong = ketQua.isEmpty()
        rvDonHang.visibility = if (trong) View.GONE else View.VISIBLE
        llTrong.visibility = if (trong) View.VISIBLE else View.GONE
        btnDangNhap.visibility = if (chuaDangNhap()) View.VISIBLE else View.GONE
        tvTrong.setText(
            when {
                chuaDangNhap() -> R.string.c_dang_nhap_xem_don
                tatCaDon.isEmpty() -> R.string.c_chua_co_don
                else -> R.string.c_khong_co_don_loc
            }
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
        listener = null
    }
}
