package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.util.Pair
import androidx.fragment.app.Fragment
import com.google.android.material.chip.ChipGroup
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointForward
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DotKhoiHanh

// A15 Thêm, sửa đợt khởi hành (D4). Mở bằng newInstance(maTour, maDot); maDot null là thêm mới.
// Chọn ngày đi và ngày về bằng MaterialDatePicker (chọn khoảng ngày). Lưu xong quay lại A15,
// A15 đang nghe Firestore nên tự thấy đợt mới.
class SuaDotFragment : Fragment() {

    // Ngày đã chọn (0:00 giờ Việt Nam, 0 là chưa chọn), giữ qua xoay máy bằng onSaveInstanceState
    private var ngayDi = 0L
    private var ngayVe = 0L
    // Đợt đang sửa đọc từ Firestore (null khi thêm mới hoặc chưa đọc xong)
    private var dotGoc: DotKhoiHanh? = null
    private var ngayET: TextInputEditText? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a15_sua_dot, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val maTour = requireArguments().getString(MA_TOUR).orEmpty()
        val maDot = requireArguments().getString(MA_DOT)
        if (savedInstanceState != null) {
            ngayDi = savedInstanceState.getLong(NGAY_DI)
            ngayVe = savedInstanceState.getLong(NGAY_VE)
        }

        val ngayTIL = view.findViewById<TextInputLayout>(R.id.ngayTIL)
        val ngayET = view.findViewById<TextInputEditText>(R.id.ngayET)
        this.ngayET = ngayET
        val giaNguoiLonTIL = view.findViewById<TextInputLayout>(R.id.giaNguoiLonTIL)
        val giaNguoiLonET = view.findViewById<TextInputEditText>(R.id.giaNguoiLonET)
        val giaTreEmTIL = view.findViewById<TextInputLayout>(R.id.giaTreEmTIL)
        val giaTreEmET = view.findViewById<TextInputEditText>(R.id.giaTreEmET)
        val tongChoTIL = view.findViewById<TextInputLayout>(R.id.tongChoTIL)
        val tongChoET = view.findViewById<TextInputEditText>(R.id.tongChoET)
        val daDatTV = view.findViewById<TextView>(R.id.daDatTV)
        val trangThaiCG = view.findViewById<ChipGroup>(R.id.trangThaiCG)
        val loiTrangThaiTV = view.findViewById<TextView>(R.id.loiTrangThaiTV)
        val luuBtn = view.findViewById<Button>(R.id.luuBtn)

        view.findViewById<TextView>(R.id.tieuDeTV)
            .setText(if (maDot == null) R.string.a15_them_tieu_de else R.string.a15_sua_tieu_de)
        val tenTourTV = view.findViewById<TextView>(R.id.tenTourTV)
        KhoQuanTriTour.layTour(maTour) { tour, _ ->
            if (tour != null && isAdded) tenTourTV.text = tour.ten
        }
        hienNgay()

        // Bấm ô ngày hoặc biểu tượng lịch: mở bộ chọn khoảng ngày
        ngayET.setOnClickListener { moChonNgay(themMoi = maDot == null) }
        ngayTIL.setEndIconOnClickListener { moChonNgay(themMoi = maDot == null) }
        // Xoay máy khi bộ chọn đang mở: hệ thống tự mở lại bộ chọn nhưng mất hàm nhận kết quả, gắn lại
        @Suppress("UNCHECKED_CAST")
        (childFragmentManager.findFragmentByTag(THE_CHON_NGAY) as? MaterialDatePicker<Pair<Long, Long>>)
            ?.let { ganNhanNgay(it) }

        if (maDot == null) {
            daDatTV.visibility = View.GONE
        } else {
            luuBtn.isEnabled = false
            KhoQuanTriTour.layDot(maDot) { dot, loi ->
                if (!isAdded) return@layDot
                if (dot == null) {
                    val thongBao = if (loi == null) getString(R.string.d_khong_con)
                    else getString(R.string.d_loi_doc, loi.localizedMessage ?: "")
                    Toast.makeText(requireContext(), thongBao, Toast.LENGTH_LONG).show()
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                    return@layDot
                }
                dotGoc = dot
                daDatTV.text = getString(R.string.a15_da_co_dat, dot.daDat)
                // Xoay máy thì các ô tự giữ chữ đang sửa, chỉ điền dữ liệu cũ ở lần mở đầu tiên
                if (savedInstanceState == null) {
                    ngayDi = dot.ngayDi
                    ngayVe = dot.ngayVe
                    hienNgay()
                    giaNguoiLonET.setText(dot.giaNguoiLon.toString())
                    giaTreEmET.setText(dot.giaTreEm.toString())
                    tongChoET.setText(dot.tongCho.toString())
                    trangThaiCG.check(
                        when (dot.trangThai) {
                            DotKhoiHanh.DONG -> R.id.dongChip
                            DotKhoiHanh.HUY -> R.id.huyChip
                            else -> R.id.moChip
                        }
                    )
                }
                luuBtn.isEnabled = true
            }
        }

        luuBtn.setOnClickListener {
            val goc = dotGoc ?: DotKhoiHanh(maTour = maTour)
            val dot = goc.copy(
                ngayDi = ngayDi,
                ngayVe = ngayVe,
                giaNguoiLon = giaNguoiLonET.text.toString().toLongOrNull() ?: 0L,
                giaTreEm = giaTreEmET.text.toString().toLongOrNull() ?: -1L,
                tongCho = tongChoET.text.toString().toLongOrNull() ?: 0L,
                trangThai = when (trangThaiCG.checkedChipId) {
                    R.id.dongChip -> DotKhoiHanh.DONG
                    R.id.huyChip -> DotKhoiHanh.HUY
                    else -> DotKhoiHanh.MO
                }
            )

            // Hiện lỗi dưới từng ô; ô không lỗi thì xóa lỗi cũ
            val loi = kiemTraDot(dot)
            ngayTIL.error = when {
                LoiDot.THIEU_NGAY in loi -> getString(R.string.a15_loi_thieu_ngay)
                LoiDot.NGAY_VE_TRUOC_NGAY_DI in loi -> getString(R.string.a15_loi_ngay_ve)
                else -> null
            }
            giaNguoiLonTIL.error = if (LoiDot.GIA_NGUOI_LON in loi) getString(R.string.a15_loi_gia_nguoi_lon) else null
            giaTreEmTIL.error = if (LoiDot.GIA_TRE_EM in loi) getString(R.string.a15_loi_gia_tre_em) else null
            tongChoTIL.error = when {
                LoiDot.TONG_CHO in loi -> getString(R.string.a15_loi_tong_cho)
                LoiDot.IT_HON_DA_DAT in loi -> getString(R.string.a15_loi_it_hon_da_dat, dot.daDat)
                else -> null
            }
            loiTrangThaiTV.visibility = if (LoiDot.HUY_KHI_CO_KHACH in loi) View.VISIBLE else View.GONE
            loiTrangThaiTV.text = getString(R.string.a15_loi_huy_co_khach, dot.daDat)
            if (loi.isNotEmpty()) return@setOnClickListener

            luuBtn.isEnabled = false
            KhoQuanTriTour.luuDot(dot) { maDaLuu, loiLuu ->
                if (!isAdded) return@luuDot
                if (maDaLuu == null) {
                    luuBtn.isEnabled = true
                    Toast.makeText(requireContext(), getString(R.string.d_loi_ghi, loiLuu?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(requireContext(), R.string.a15_da_luu, Toast.LENGTH_SHORT).show()
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }
        }

        // Hủy: đóng màn hình, không lưu gì (README, mục "Nút Quay lại")
        view.findViewById<Button>(R.id.huyBtn).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(NGAY_DI, ngayDi)
        outState.putLong(NGAY_VE, ngayVe)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        ngayET = null
    }

    private fun hienNgay() {
        ngayET?.setText(
            if (ngayDi == 0L) "" else getString(R.string.a15_ngay_di_ve, ngayVN(ngayDi), ngayVN(ngayVe))
        )
    }

    // Thêm mới thì không cho chọn ngày đã qua; sửa thì cho, vì đợt cũ có thể đã qua ngày
    private fun moChonNgay(themMoi: Boolean) {
        if (childFragmentManager.findFragmentByTag(THE_CHON_NGAY) != null) return
        val boChon = MaterialDatePicker.Builder.dateRangePicker()
            .setTitleText(R.string.a15_chon_ngay)
            .apply {
                if (ngayDi != 0L) setSelection(Pair(gioVNSangNgayChon(ngayDi), gioVNSangNgayChon(ngayVe)))
                if (themMoi) {
                    setCalendarConstraints(
                        CalendarConstraints.Builder().setValidator(DateValidatorPointForward.now()).build()
                    )
                }
            }
            .build()
        ganNhanNgay(boChon)
        boChon.show(childFragmentManager, THE_CHON_NGAY)
    }

    private fun ganNhanNgay(boChon: MaterialDatePicker<Pair<Long, Long>>) {
        boChon.addOnPositiveButtonClickListener { chon ->
            val di = chon.first ?: return@addOnPositiveButtonClickListener
            val ve = chon.second ?: di
            ngayDi = ngayChonSangGioVN(di)
            ngayVe = ngayChonSangGioVN(ve)
            hienNgay()
        }
    }

    companion object {
        const val MA_TOUR = "ma_tour"
        const val MA_DOT = "ma_dot"
        private const val NGAY_DI = "ngay_di"
        private const val NGAY_VE = "ngay_ve"
        private const val THE_CHON_NGAY = "chon_ngay"

        fun newInstance(maTour: String, maDot: String?) = SuaDotFragment().apply {
            arguments = Bundle().apply {
                putString(MA_TOUR, maTour)
                putString(MA_DOT, maDot)
            }
        }
    }
}
