package vn.edu.umt.tour.ui.quantri.don

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat

class DanhSachDonFragment : Fragment() {

    private lateinit var adapter: DonAdapter
    private val danhSachGoc = mutableListOf<DonDat>()
    private val danhSachHienThi = mutableListOf<DonDat>()
    private var ngheDon: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a16_danh_sach_don, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.danhSachDonRV)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = DonAdapter(danhSachHienThi)
        rv.adapter = adapter

        adapter.onDonClick = { don ->
            moManHinhCon(XuLyDonFragment.newInstance(don.id))
        }

        // E7: chọn đợt rồi xuất CSV
        view.findViewById<View>(R.id.btnXuatCsv).setOnClickListener {
            chonDotCoDon(danhSachGoc) { maDot -> xuatCsvKhach(danhSachGoc, maDot) }
        }

        // E8: chọn đợt rồi mở A23 quét QR
        view.findViewById<View>(R.id.btnQuetQr).setOnClickListener {
            chonDotCoDon(danhSachGoc) { maDot -> moManHinhCon(QuetQrFragment.newInstance(maDot)) }
        }

        val timKiemET = view.findViewById<EditText>(R.id.timKiemET)
        timKiemET.addTextChangedListener { text ->
            locDanhSach(view, text.toString(), layTrangThaiHienTai(view))
        }

        // Đổi chip nào cũng lọc lại. Listener này còn được gọi khi xoay máy
        // (Android tự chọn lại chip cũ), nên danh sách lọc lại đúng.
        view.findViewById<ChipGroup>(R.id.chipGroup).setOnCheckedStateChangeListener { _, _ ->
            locDanhSach(view, timKiemET.text.toString(), layTrangThaiHienTai(view))
        }

        // E2: Đọc danh sách đơn thật từ collection don_dat trên Firestore
        ngheDon = KhoQuanTriDon.ngheDanhSachDon { danhSach, loi ->
            if (!isAdded) return@ngheDanhSachDon
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.a16_loi_tai_don, loi.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDanhSachDon
            }
            danhSachGoc.clear()
            if (danhSach != null) {
                danhSachGoc.addAll(danhSach)
            }
            locDanhSach(view, timKiemET.text.toString(), layTrangThaiHienTai(view))
        }
    }

    override fun onDestroyView() {
        ngheDon?.remove()
        ngheDon = null
        super.onDestroyView()
    }

    private fun layTrangThaiHienTai(view: View): String? {
        return when {
            view.findViewById<Chip>(R.id.chipChoXacNhan).isChecked -> DonDat.CHO_XAC_NHAN
            view.findViewById<Chip>(R.id.chipDaXacNhan).isChecked -> DonDat.DA_XAC_NHAN
            view.findViewById<Chip>(R.id.chipHoanThanh).isChecked -> DonDat.HOAN_THANH
            view.findViewById<Chip>(R.id.chipDaHuy).isChecked -> DonDat.DA_HUY
            else -> null
        }
    }

    private fun locDanhSach(view: View, keyword: String, trangThai: String?) {
        val tuKhoa = keyword.trim()
        danhSachHienThi.clear()
        danhSachHienThi.addAll(danhSachGoc.filter { don ->
            val matchKeyword = tuKhoa.isEmpty() ||
                    don.id.contains(tuKhoa, true) ||
                    don.tenKhach.contains(tuKhoa, true) ||
                    don.soDienThoai.contains(tuKhoa, true)
            matchKeyword && (trangThai == null || don.trangThai == trangThai)
        })
        adapter.notifyDataSetChanged()

        // Không còn đơn nào thì hiện chữ báo
        val khongCoDonTV = view.findViewById<TextView>(R.id.khongCoDonTV)
        khongCoDonTV.visibility = if (danhSachHienThi.isEmpty()) View.VISIBLE else View.GONE
    }
}
