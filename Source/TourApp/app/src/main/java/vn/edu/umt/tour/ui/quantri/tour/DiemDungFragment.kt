package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DiemDung

/** Danh sách điểm dừng đang soạn, giữ khi xoay máy và khi mở A24 rồi quay lại */
class DiemDungViewModel : ViewModel() {
    var daNap = false
    val ds = ArrayList<DiemDung>()
    var dangDoiViTri = -1 // điểm đang mở A24 để đổi vị trí; -1 là đang thêm điểm mới
}

// A14 Điểm dừng (D8): thêm, sửa tên và giờ, đổi vị trí trên bản đồ, xóa điểm dừng của một ngày.
// Mở từ menu "Điểm dừng" của ngày ở A14. Mỗi lần đổi đều gửi cả danh sách về A14 bằng
// setFragmentResult (A14 nhận khi quay lại), nên bấm Quay lại không mất gì. Danh sách chỉ lên
// Firestore khi bấm Lưu ở A14 (tour.lichTrinh[].diemDung[] như Docs/Firestore.md).
class DiemDungFragment : Fragment() {

    private val vm: DiemDungViewModel by viewModels()
    private val ds get() = vm.ds
    private var adapter: DiemDungAdapter? = null
    private var trongTV: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Kết quả của A24: thêm điểm mới (hỏi tên, giờ) hoặc đổi vị trí điểm đang có
        setFragmentResultListener(KQ_VI_TRI) { _, b -> khiChonViTri(b.thanhViTriChon()) }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a14_diem_dung, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val doiSo = requireArguments()
        if (!vm.daNap) {
            ds.addAll(bundleThanhDiemDung(doiSo.getBundle(DS) ?: Bundle()))
            vm.daNap = true
        }

        view.findViewById<TextView>(R.id.tieuDeTV).text = getString(R.string.a14dd_tieu_de, doiSo.getInt(SO_NGAY))
        view.findViewById<TextView>(R.id.tieuDeNgayTV).text = doiSo.getString(TIEU_DE_NGAY)
        trongTV = view.findViewById(R.id.trongTV)

        val adapter = DiemDungAdapter(ds)
        this.adapter = adapter
        val rv = view.findViewById<RecyclerView>(R.id.diemDungRV)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter
        adapter.onTuyChonClick = { nut, viTri ->
            val menu = PopupMenu(requireContext(), nut)
            menu.menuInflater.inflate(R.menu.menu_a14_diem_dung, menu.menu)
            menu.setOnMenuItemClickListener { muc ->
                when (muc.itemId) {
                    R.id.suaDiemMenu -> hopThoaiTenGio(viTri, null)
                    R.id.doiViTriMenu -> moBanDo(viTri)
                    R.id.xoaDiemMenu -> xoa(viTri)
                }
                true
            }
            menu.show()
        }
        capNhatTrong()

        // Thêm: chọn vị trí trên bản đồ trước, rồi mới nhập tên và giờ
        view.findViewById<ExtendedFloatingActionButton>(R.id.themFAB).setOnClickListener { moBanDo(-1) }

        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        adapter = null
        trongTV = null
    }

    // Mở A24. Đổi vị trí thì bắt đầu ở vị trí cũ; thêm mới thì bắt đầu ở điểm cuối cùng (thường gần điểm mới)
    private fun moBanDo(viTri: Int) {
        vm.dangDoiViTri = viTri
        val goc = ds.getOrNull(viTri) ?: ds.lastOrNull { daCoToaDo(it.viDo, it.kinhDo) }
        val ten = if (viTri >= 0) goc?.ten.orEmpty() else ""
        moManHinhD(
            ChonViTriFragment.newInstance(
                KQ_VI_TRI, goc?.viDo ?: 0.0, goc?.kinhDo ?: 0.0, ten, R.string.a24_vi_tri_diem_dung
            )
        )
    }

    private fun khiChonViTri(viTri: ViTriChon) {
        val i = vm.dangDoiViTri
        vm.dangDoiViTri = -1
        if (i in ds.indices) {
            ds[i] = ds[i].copy(viDo = viTri.viDo, kinhDo = viTri.kinhDo)
            adapter?.notifyItemChanged(i)
            guiVeA14()
        } else {
            hopThoaiTenGio(-1, viTri)
        }
    }

    // Hộp thoại tên và giờ. viTri >= 0: sửa điểm đang có; -1: điểm mới ở vị trí moi (tên gợi ý từ bản đồ)
    private fun hopThoaiTenGio(viTri: Int, moi: ViTriChon?) {
        val cu = ds.getOrNull(viTri)
        val noiDung = layoutInflater.inflate(R.layout.dialog_a14_diem_dung, null)
        val tenTIL = noiDung.findViewById<TextInputLayout>(R.id.tenTIL)
        val tenET = noiDung.findViewById<TextInputEditText>(R.id.tenET)
        val gioTIL = noiDung.findViewById<TextInputLayout>(R.id.gioTIL)
        val gioET = noiDung.findViewById<TextInputEditText>(R.id.gioET)
        tenET.setText(cu?.ten ?: moi?.ten.orEmpty())
        gioET.setText(cu?.gio.orEmpty())

        val hopThoai = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (cu == null) R.string.a14dd_diem_moi else R.string.a14dd_sua_diem)
            .setView(noiDung)
            .setNegativeButton(R.string.a14_huy, null)
            .setPositiveButton(R.string.a14_luu_ngay, null)
            .show()

        // Gắn nút Lưu sau show() để báo lỗi mà không đóng hộp thoại
        hopThoai.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val ten = tenET.text.toString().trim()
            val gio = chuanHoaGio(gioET.text.toString())
            tenTIL.error = if (ten.isEmpty()) getString(R.string.a14dd_loi_ten) else null
            gioTIL.error = if (gio == null) getString(R.string.a14dd_loi_gio) else null
            if (ten.isEmpty() || gio == null) return@setOnClickListener

            if (cu != null) {
                ds[viTri] = cu.copy(ten = ten, gio = gio)
            } else if (moi != null) {
                ds.add(DiemDung(ten, gio, moi.viDo, moi.kinhDo))
            }
            // Giữ danh sách theo giờ để B8 nối các điểm đúng thứ tự đi
            val daSap = sapTheoGio(ds)
            ds.clear()
            ds.addAll(daSap)
            adapter?.notifyDataSetChanged()
            capNhatTrong()
            guiVeA14()
            hopThoai.dismiss()
        }
    }

    private fun xoa(viTri: Int) {
        val diem = ds.getOrNull(viTri) ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.a14dd_xoa_hoi, diem.ten))
            .setNegativeButton(R.string.a14_huy, null)
            .setPositiveButton(R.string.a14_xoa) { _, _ ->
                val i = ds.indexOf(diem)
                if (i == -1) return@setPositiveButton
                ds.removeAt(i)
                adapter?.notifyItemRemoved(i)
                capNhatTrong()
                guiVeA14()
                Toast.makeText(requireContext(), getString(R.string.a14dd_da_xoa, diem.ten), Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun capNhatTrong() {
        trongTV?.visibility = if (ds.isEmpty()) View.VISIBLE else View.GONE
    }

    // Gửi cả danh sách về A14 (gửi lại thì thay kết quả cũ, A14 chỉ nhận bản cuối cùng)
    private fun guiVeA14() {
        val ketQua = diemDungThanhBundle(ds)
        ketQua.putInt(VI_TRI_NGAY, requireArguments().getInt(VI_TRI_NGAY))
        setFragmentResult(KQ_DIEM_DUNG, ketQua)
    }

    companion object {
        /** Khóa kết quả A14 nghe: Bundle có VI_TRI_NGAY và danh sách (đọc bằng bundleThanhDiemDung) */
        const val KQ_DIEM_DUNG = "a14_diem_dung"
        const val VI_TRI_NGAY = "vi_tri_ngay"
        private const val KQ_VI_TRI = "a14_diem_dung_vi_tri"
        private const val SO_NGAY = "so_ngay"
        private const val TIEU_DE_NGAY = "tieu_de_ngay"
        private const val DS = "ds"

        /** viTriNgay: vị trí của ngày trong danh sách A14; soNgay: số hiện trên tiêu đề (Ngày 1, 2…) */
        fun newInstance(viTriNgay: Int, soNgay: Int, tieuDeNgay: String, ds: List<DiemDung>) =
            DiemDungFragment().apply {
                arguments = bundleOf(
                    VI_TRI_NGAY to viTriNgay,
                    SO_NGAY to soNgay,
                    TIEU_DE_NGAY to tieuDeNgay,
                    DS to diemDungThanhBundle(ds)
                )
            }
    }
}
