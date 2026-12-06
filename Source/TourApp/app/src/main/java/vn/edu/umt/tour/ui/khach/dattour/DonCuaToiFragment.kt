package vn.edu.umt.tour.ui.khach.dattour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat

class DonCuaToiFragment : Fragment() {

    private lateinit var adapter: DonAdapter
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

        val rvDonHang = view.findViewById<RecyclerView>(R.id.rv_don_hang)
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

        listener = KhoDatTour.ngheDonCuaToi(requireContext()) { danhSach, loi ->
            if (!isAdded) return@ngheDonCuaToi
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.c_loi_tai_ds_don_fmt, loi.message ?: getString(R.string.c_loi_khong_xac_dinh)),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDonCuaToi
            }
            tatCaDon = danhSach.orEmpty()
            apDungLoc()
        }
    }

    private fun apDungLoc() {
        val ketQua = if (trangThaiLoc == null) {
            tatCaDon
        } else {
            tatCaDon.filter { it.trangThai == trangThaiLoc }
        }
        adapter.capNhat(ketQua)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
        listener = null
    }
}