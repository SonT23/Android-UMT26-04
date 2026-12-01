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
import vn.edu.umt.tour.model.NguoiDung

class KhachHangFragment : Fragment() {

    private lateinit var adapter: KhachHangAdapter
    private val danhSachGoc = mutableListOf<NguoiDung>()
    private val danhSachHienThi = mutableListOf<NguoiDung>()
    private var ngheKhach: ListenerRegistration? = null
    private var ngheDon: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a18_khach_hang, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.khachHangRV)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = KhachHangAdapter(danhSachHienThi)
        rv.adapter = adapter

        adapter.onKhachClick = { khach ->
            Toast.makeText(requireContext(), "Khách hàng: ${khach.hoTen}", Toast.LENGTH_SHORT).show()
        }

        // E5: Bật/tắt công tắc đổi biKhoa trên Firestore
        adapter.onDoiKhoa = { khach, biKhoaMoi ->
            KhoQuanTriDon.capNhatKhoaKhachHang(khach.id, biKhoaMoi) { loi ->
                if (!isAdded) return@capNhatKhoaKhachHang
                if (loi == null) {
                    val thongBao = if (biKhoaMoi) {
                        getString(R.string.a18_da_khoa_khach, khach.hoTen)
                    } else {
                        getString(R.string.a18_da_mo_khoa_khach, khach.hoTen)
                    }
                    Toast.makeText(requireContext(), thongBao, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.a18_loi_cap_nhat_khoa, loi.localizedMessage ?: ""),
                        Toast.LENGTH_SHORT
                    ).show()
                    adapter.notifyDataSetChanged()
                }
            }
        }

        val timKiemET = view.findViewById<EditText>(R.id.timKiemET)
        timKiemET.addTextChangedListener { text ->
            locDanhSach(view, text.toString(), layTrangThaiHienTai(view))
        }

        // Đổi chip nào cũng lọc lại. Listener này còn được gọi khi xoay máy
        // (Android tự chọn lại chip cũ), nên giữ đúng kết quả lọc.
        view.findViewById<ChipGroup>(R.id.chipGroup).setOnCheckedStateChangeListener { _, _ ->
            locDanhSach(view, timKiemET.text.toString(), layTrangThaiHienTai(view))
        }

        // E5: Đọc nguoi_dung có vaiTro = KHACH từ Firestore
        ngheKhach = KhoQuanTriDon.ngheDanhSachKhachHang { danhSach, loi ->
            if (!isAdded) return@ngheDanhSachKhachHang
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.a18_loi_tai_khach, loi.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDanhSachKhachHang
            }
            danhSachGoc.clear()
            if (danhSach != null) {
                danhSachGoc.addAll(danhSach)
            }
            locDanhSach(view, timKiemET.text.toString(), layTrangThaiHienTai(view))
        }

        // Đếm số đơn thật của từng khách từ don_dat
        ngheDon = KhoQuanTriDon.ngheDanhSachDon { danhSachDon, _ ->
            if (!isAdded || danhSachDon == null) return@ngheDanhSachDon
            adapter.soDonTheoKhach = danhSachDon
                .filter { it.maKhach.isNotBlank() }
                .groupingBy { it.maKhach }
                .eachCount()
            adapter.notifyDataSetChanged()
        }
    }

    override fun onDestroyView() {
        ngheKhach?.remove()
        ngheKhach = null
        ngheDon?.remove()
        ngheDon = null
        super.onDestroyView()
    }

    private fun layTrangThaiHienTai(view: View): Boolean? {
        return when {
            view.findViewById<Chip>(R.id.chipHoatDong).isChecked -> false
            view.findViewById<Chip>(R.id.chipBiKhoa).isChecked -> true
            else -> null
        }
    }

    private fun locDanhSach(view: View, keyword: String, biKhoa: Boolean?) {
        val tuKhoa = keyword.trim()
        danhSachHienThi.clear()
        danhSachHienThi.addAll(danhSachGoc.filter { khach ->
            val matchKeyword = tuKhoa.isEmpty() ||
                    khach.hoTen.contains(tuKhoa, true) ||
                    khach.soDienThoai.contains(tuKhoa, true) ||
                    khach.email.contains(tuKhoa, true)
            val matchTrangThai = when (biKhoa) {
                true -> khach.biKhoa
                false -> !khach.biKhoa
                null -> true
            }
            matchKeyword && matchTrangThai
        })
        adapter.notifyDataSetChanged()

        // Cập nhật số khách theo danh sách sau khi lọc
        view.findViewById<TextView>(R.id.soKhachTV).text =
            getString(R.string.a18_so_khach, danhSachHienThi.size)
        view.findViewById<TextView>(R.id.khongCoKhachTV).visibility =
            if (danhSachHienThi.isEmpty()) View.VISIBLE else View.GONE
    }
}
