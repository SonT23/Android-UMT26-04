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
import androidx.fragment.app.setFragmentResultListener
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DiemDen

// A12 Sửa điểm đến (D1): thêm mới (mã null) hoặc sửa một điểm đến trên Firestore.
// Lưu xong chỉ cần quay lại: A12 đang nghe collection diem_den nên tự thấy thay đổi.
class SuaDiemDenFragment : Fragment() {

    // Toàn bộ điểm đến, đọc một lần khi mở màn hình: để điền dữ liệu, kiểm tra trùng tên, tính mã mới
    private var dsDiemDen: List<DiemDen>? = null

    // Tọa độ đang sửa (D8) và cờ đã điền form. Để ở Fragment chứ không ở view, vì mở A24 rồi quay lại
    // thì view được tạo lại: không có cờ thì form bị điền đè bằng dữ liệu cũ, mất chữ đang gõ và tọa độ vừa chọn.
    private var viDo = 0.0
    private var kinhDo = 0.0
    private var daDienForm = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) {
            viDo = savedInstanceState.getDouble(VI_DO)
            kinhDo = savedInstanceState.getDouble(KINH_DO)
            daDienForm = savedInstanceState.getBoolean(DA_DIEN_FORM)
        }
        // Kết quả của A24: tọa độ được chọn
        setFragmentResultListener(KQ_VI_TRI) { _, b ->
            val chon = b.thanhViTriChon()
            viDo = chon.viDo
            kinhDo = chon.kinhDo
            view?.findViewById<TextView>(R.id.toaDoTV)?.text = chuoiToaDo(viDo, kinhDo)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putDouble(VI_DO, viDo)
        outState.putDouble(KINH_DO, kinhDo)
        outState.putBoolean(DA_DIEN_FORM, daDienForm)
    }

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
        toaDoTV.text = chuoiToaDo(viDo, kinhDo) ?: getString(R.string.a12_chua_chon_vi_tri)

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
            // Chỉ điền lần đầu. Xoay máy hoặc quay lại từ A24: ô nhập tự giữ chữ người dùng đang gõ.
            if (!daDienForm) {
                daDienForm = true
                tenET.setText(dangSua.ten)
                moTaET.setText(dangSua.moTa)
                tinhSP.setSelection(tinh.indexOf(dangSua.tinhThanh))
                viDo = dangSua.viDo
                kinhDo = dangSua.kinhDo
            }
            toaDoTV.text = chuoiToaDo(viDo, kinhDo) ?: getString(R.string.a12_chua_chon_vi_tri)
        }

        // D8: chọn tọa độ trên bản đồ (A24); chưa có tọa độ thì A24 mở ở cả Việt Nam
        view.findViewById<Button>(R.id.chonBanDoBtn).setOnClickListener {
            moManHinhD(ChonViTriFragment.newInstance(KQ_VI_TRI, viDo, kinhDo, tenET.text.toString().trim()))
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
                    val diem = DiemDen(
                        id = ma ?: "", ten = ten, tinhThanh = tinhChon, moTa = moTaET.text.toString().trim(),
                        viDo = viDo, kinhDo = kinhDo
                    )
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
        private const val KQ_VI_TRI = "a12_vi_tri"
        private const val VI_DO = "vi_do"
        private const val KINH_DO = "kinh_do"
        private const val DA_DIEN_FORM = "da_dien_form"

        fun newInstance(maDiemDen: String?) = SuaDiemDenFragment().apply {
            arguments = Bundle().apply { putString(MA, maDiemDen) }
        }
    }
}
