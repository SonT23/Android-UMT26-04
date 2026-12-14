package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.ui.quantri.don.KhoQuanTriDon
import vn.edu.umt.tour.ui.quantri.don.chonDotCoDon
import vn.edu.umt.tour.ui.quantri.don.xuatCsvKhach

// A15 Đợt khởi hành của một tour (D4): đọc collection dot_khoi_hanh theo maTour, lọc theo trạng thái.
// Thêm, sửa đợt ở SuaDotFragment; Đóng, Hủy đợt ngay trên thẻ (có hỏi lại).
// Danh sách tự cập nhật nhờ nghe thay đổi trên Firestore.
class DotKhoiHanhFragment : Fragment() {

    private var tatCaDot: List<DotKhoiHanh> = emptyList()
    private val hienThi = ArrayList<DotKhoiHanh>()
    private var adapter: DotAdapter? = null
    private var locCG: ChipGroup? = null
    private var khongCoTV: TextView? = null
    private var dangNghe: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a15_dot_khoi_hanh, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val maTour = requireArguments().getString(MA_TOUR).orEmpty()
        khongCoTV = view.findViewById(R.id.khongCoTV)

        // Tên tour ở dòng thứ hai của tiêu đề
        val tenTourTV = view.findViewById<TextView>(R.id.tenTourTV)
        tenTourTV.text = maTour
        KhoQuanTriTour.layTour(maTour) { tour, _ ->
            if (tour != null && isAdded) tenTourTV.text = tour.ten
        }

        val adapter = DotAdapter(hienThi)
        this.adapter = adapter
        val dotRV = view.findViewById<RecyclerView>(R.id.dotRV)
        dotRV.layoutManager = LinearLayoutManager(requireContext())
        dotRV.adapter = adapter

        val locCG = view.findViewById<ChipGroup>(R.id.locCG)
        this.locCG = locCG
        locCG.setOnCheckedStateChangeListener { _, _ -> locLai() }

        adapter.onSuaClick = { dot -> moManHinh(SuaDotFragment.newInstance(maTour, dot.id)) }
        // Đóng đợt: không nhận thêm khách. Hủy đợt: chỉ có ở đợt chưa có ai đặt.
        adapter.onDongClick = { dot -> hoiDoiTrangThai(dot, DotKhoiHanh.DONG) }
        adapter.onHuyClick = { dot -> hoiDoiTrangThai(dot, DotKhoiHanh.HUY) }

        view.findViewById<ExtendedFloatingActionButton>(R.id.themDotFAB).setOnClickListener {
            moManHinh(SuaDotFragment.newInstance(maTour, null))
        }
        // E7: đọc đơn của tour này, chọn đợt rồi xuất CSV. Khóa nút trong lúc tải để không mở hai hộp thoại
        val xuatIV = view.findViewById<ImageView>(R.id.xuatIV)
        xuatIV.setOnClickListener {
            xuatIV.isEnabled = false
            KhoQuanTriDon.layDonCuaTour(maTour) { dsDon, loi ->
                if (!isAdded) return@layDonCuaTour
                xuatIV.isEnabled = true
                if (dsDon != null) {
                    chonDotCoDon(dsDon) { maDot -> xuatCsvKhach(dsDon, maDot) }
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.a16_loi_tai_don, loi?.localizedMessage ?: ""),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        // Quay lại: như bấm nút Back của máy (README, mục "Nút Quay lại")
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        dangNghe = KhoQuanTriTour.ngheDotCuaTour(maTour) { ds, loi ->
            if (ds != null) {
                tatCaDot = ds
                locLai()
            } else {
                val ctx = context ?: return@ngheDotCuaTour
                Toast.makeText(ctx, ctx.getString(R.string.d_loi_doc, loi?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dangNghe?.remove()
        dangNghe = null
        adapter = null
        locCG = null
        khongCoTV = null
    }

    // Hỏi lại trước khi đóng hoặc hủy, vì không mở lại được từ màn hình này
    private fun hoiDoiTrangThai(dot: DotKhoiHanh, trangThaiMoi: String) {
        val khoang = getString(R.string.a15_ngay_di_ve, ngayVN(dot.ngayDi), ngayVN(dot.ngayVe))
        val laHuy = trangThaiMoi == DotKhoiHanh.HUY
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(if (laHuy) R.string.a15_hoi_huy else R.string.a15_hoi_dong, khoang))
            .setMessage(if (laHuy) R.string.a15_hoi_huy_giai_thich else R.string.a15_hoi_dong_giai_thich)
            .setNegativeButton(R.string.a15_khong, null)
            .setPositiveButton(if (laHuy) R.string.a15_huy_dot else R.string.a15_dong_dot) { _, _ ->
                KhoQuanTriTour.doiTrangThaiDot(dot, trangThaiMoi) { loi ->
                    val ctx = context ?: return@doiTrangThaiDot
                    val thongBao = when (loi) {
                        null -> ctx.getString(if (laHuy) R.string.a15_da_huy_dot else R.string.a15_da_dong_dot, khoang)
                        is LoiCoKhachDat -> ctx.getString(R.string.a15_loi_huy_co_khach, loi.daDat)
                        else -> ctx.getString(R.string.d_loi_ghi, loi.localizedMessage ?: "")
                    }
                    Toast.makeText(ctx, thongBao, Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    // Chọn các đợt hợp với chip đang chọn rồi vẽ lại danh sách
    private fun locLai() {
        val chipId = locCG?.checkedChipId ?: R.id.tatCaChip
        hienThi.clear()
        for (dot in tatCaDot) {
            val hop = when (chipId) {
                R.id.dangMoChip -> dot.trangThai == DotKhoiHanh.MO
                R.id.daDongChip -> dot.trangThai == DotKhoiHanh.DONG
                R.id.daHuyChip -> dot.trangThai == DotKhoiHanh.HUY
                else -> true
            }
            if (hop) hienThi.add(dot)
        }
        adapter?.notifyDataSetChanged()
        khongCoTV?.visibility = if (hienThi.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun moManHinh(manHinh: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, manHinh)
            .addToBackStack(null)
            .commit()
    }

    companion object {
        const val MA_TOUR = "ma_tour"

        fun newInstance(maTour: String) = DotKhoiHanhFragment().apply {
            arguments = Bundle().apply { putString(MA_TOUR, maTour) }
        }
    }
}
