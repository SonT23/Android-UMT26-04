package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DiemDen

// A12 Sửa điểm đến (D1): thêm mới (mã null) hoặc sửa một điểm đến trên Firestore.
// Lưu xong chỉ cần quay lại: A12 đang nghe collection diem_den nên tự thấy thay đổi.
class SuaDiemDenFragment : Fragment() {

    // Toàn bộ điểm đến, đọc một lần khi mở màn hình: để điền dữ liệu, kiểm tra trùng tên, tính mã mới
    private var dsDiemDen: List<DiemDen>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_a12_sua_diem_den, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Mã null là thêm mới
        val ma = arguments?.getString(MA)

        val tieuDeTV = view.findViewById<TextView>(R.id.tieuDeTV)
        val tenTIL = view.findViewById<TextInputLayout>(R.id.tenTIL)
        val tenET = view.findViewById<TextInputEditText>(R.id.tenET)
        val moTaET = view.findViewById<TextInputEditText>(R.id.moTaET)
        val toaDoTV = view.findViewById<TextView>(R.id.toaDoTV)
        val luuBtn = view.findViewById<Button>(R.id.luuBtn)

        // Spinner tỉnh thành. Tỉnh của điểm đến đang sửa chưa có trong danh sách thì thêm vào.
        val tinh = taoTinhMau()
        val tinhAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, tinh)
        tinhAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        val tinhSP = view.findViewById<Spinner>(R.id.tinhSP)
        tinhSP.adapter = tinhAdapter

        if (ma == null) tieuDeTV.setText(R.string.a12_them_tieu_de)
        toaDoTV.setText(R.string.a12_chua_chon_vi_tri)

        // Chưa đọc xong dữ liệu thì chưa cho lưu
        luuBtn.isEnabled = false
        KhoQuanTriTour.layDiemDen { ds, loi ->
            if (!isAdded) return@layDiemDen
            if (ds == null) {
                Toast.makeText(requireContext(), getString(R.string.d_loi_doc, loi?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
                return@layDiemDen
            }
            dsDiemDen = ds
            luuBtn.isEnabled = true
            if (ma == null) return@layDiemDen

            val dangSua = ds.find { it.id == ma }
            if (dangSua == null) {
                // Người khác vừa xóa điểm đến này
                Toast.makeText(requireContext(), R.string.d_khong_con, Toast.LENGTH_SHORT).show()
                requireActivity().onBackPressedDispatcher.onBackPressed()
                return@layDiemDen
            }
            if (dangSua.tinhThanh !in tinh) {
                tinh.add(dangSua.tinhThanh)
                tinhAdapter.notifyDataSetChanged()
            }
            // savedInstanceState khác null là màn hình được tạo lại (xoay máy):
            // ô nhập tự giữ chữ người dùng đang gõ, không điền đè dữ liệu cũ.
            if (savedInstanceState == null) {
                tenET.setText(dangSua.ten)
                moTaET.setText(dangSua.moTa)
                tinhSP.setSelection(tinh.indexOf(dangSua.tinhThanh))
            }
            toaDoTV.text = chuoiToaDo(dangSua.viDo, dangSua.kinhDo) ?: getString(R.string.a12_chua_chon_vi_tri)
        }

        // Chọn tọa độ trên bản đồ là D8 (A24), làm sau
        view.findViewById<Button>(R.id.chonBanDoBtn).setOnClickListener {
            Toast.makeText(requireContext(), R.string.a12_chon_tren_ban_do, Toast.LENGTH_SHORT).show()
        }

        // Lưu: tên không trống, không trùng tên trong cùng tỉnh; hợp lệ thì ghi lên Firestore
        luuBtn.setOnClickListener {
            val ds = dsDiemDen ?: return@setOnClickListener
            val ten = tenET.text.toString().trim()
            val tinhChon = tinhSP.selectedItem.toString()
            val trungTen = ds.any {
                it.id != ma && it.tinhThanh == tinhChon && it.ten.equals(ten, ignoreCase = true)
            }
            when {
                ten.isEmpty() -> tenTIL.error = getString(R.string.a12_loi_ten)
                trungTen -> tenTIL.error = getString(R.string.a12_loi_trung_ten)
                else -> {
                    tenTIL.error = null
                    luuBtn.isEnabled = false
                    val diem = DiemDen(id = ma ?: "", ten = ten, tinhThanh = tinhChon, moTa = moTaET.text.toString().trim())
                    KhoQuanTriTour.luuDiemDen(diem, ds) { maDaLuu, loi ->
                        if (!isAdded) return@luuDiemDen
                        if (maDaLuu == null) {
                            luuBtn.isEnabled = true
                            Toast.makeText(requireContext(), getString(R.string.d_loi_ghi, loi?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
                        } else {
                            val thongBao = if (ma == null) R.string.a12_da_them else R.string.a12_da_luu
                            Toast.makeText(requireContext(), getString(thongBao, ten), Toast.LENGTH_SHORT).show()
                            requireActivity().onBackPressedDispatcher.onBackPressed()
                        }
                    }
                }
            }
        }

        // Hủy: đóng màn hình, không lưu gì (README, mục "Nút Quay lại")
        view.findViewById<Button>(R.id.huyBtn).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    companion object {
        // Khóa trong arguments: mã điểm đến đang sửa, null là thêm mới
        const val MA = "ma_diem_den"

        fun newInstance(maDiemDen: String?) = SuaDiemDenFragment().apply {
            arguments = Bundle().apply { putString(MA, maDiemDen) }
        }
    }
}
