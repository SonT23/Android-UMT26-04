package vn.edu.umt.tour.ui.khach.dattour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import vn.edu.umt.tour.R
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien
import vn.edu.umt.tour.util.laSoDienThoaiHopLe

class DatTourFragment : Fragment() {

    private var maTour = "T01"
    private var maDot = "DT02"
    private var tenTourHienTai = "Đà Lạt 3 ngày 2 đêm"
    private var ngayDiMillis = 0L
    private var ngayKhoiHanhHienTai = ""

    private var soNguoiLon = 1
    private var soTreEm = 0
    private var soChoConLai = 5
    private var giaNguoiLon = 2_500_000L
    private var giaTreEm = 1_500_000L

    private lateinit var tvTenTour: TextView
    private lateinit var tvNgayKhoiHanh: TextView
    private lateinit var tvConCho: TextView
    private lateinit var tvGiaNL: TextView
    private lateinit var tvGiaTE: TextView
    private lateinit var tvSoNguoiLon: TextView
    private lateinit var tvSoTreEm: TextView
    private lateinit var tvTamTinh: TextView
    private lateinit var tvTongTien: TextView
    private lateinit var btnXacNhan: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a04_dat_tour, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (savedInstanceState != null) {
            soNguoiLon = savedInstanceState.getInt(KEY_SO_NGUOI_LON, 1)
            soTreEm = savedInstanceState.getInt(KEY_SO_TRE_EM, 0)
        }

        // Nhận maTour, maDot từ A03; nếu mở từ XemThuActivity thì dùng mặc định T01 / DT02
        maTour = arguments?.getString(ARG_MA_TOUR)?.takeIf { it.isNotBlank() } ?: "T01"
        maDot = arguments?.getString(ARG_MA_DOT)?.takeIf { it.isNotBlank() } ?: "DT02"

        tvTenTour = view.findViewById(R.id.tv_ten_tour)
        tvNgayKhoiHanh = view.findViewById(R.id.tv_ngay_khoi_hanh)
        tvConCho = view.findViewById(R.id.tv_con_cho)
        tvGiaNL = view.findViewById(R.id.tv_gia_nl)
        tvGiaTE = view.findViewById(R.id.tv_gia_te)
        tvSoNguoiLon = view.findViewById(R.id.tv_sl_nl)
        tvSoTreEm = view.findViewById(R.id.tv_sl_te)
        tvTamTinh = view.findViewById(R.id.tv_tam_tinh)
        tvTongTien = view.findViewById(R.id.tv_tong_tien)
        btnXacNhan = view.findViewById(R.id.btn_xac_nhan_dat_tour)

        view.findViewById<TextView>(R.id.tv_giam_gia).text = dinhDangTien(0L)
        view.findViewById<ImageView>(R.id.btn_back).setOnClickListener { quayLai() }

        // Tải thông tin tour và đợt khởi hành từ Firestore
        taiThongTinTuFirestore()

        val btnTruNL = view.findViewById<ImageView>(R.id.btn_tru_nl)
        val btnCongNL = view.findViewById<ImageView>(R.id.btn_cong_nl)
        val btnTruTE = view.findViewById<ImageView>(R.id.btn_tru_te)
        val btnCongTE = view.findViewById<ImageView>(R.id.btn_cong_te)

        btnTruNL.setOnClickListener {
            if (soNguoiLon > 1) {
                soNguoiLon--
                capNhatGiaoDien()
            }
        }

        btnCongNL.setOnClickListener {
            if (soNguoiLon + soTreEm < soChoConLai) {
                soNguoiLon++
                capNhatGiaoDien()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Chỉ còn $soChoConLai chỗ trống cho đợt này",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        btnTruTE.setOnClickListener {
            if (soTreEm > 0) {
                soTreEm--
                capNhatGiaoDien()
            }
        }

        btnCongTE.setOnClickListener {
            if (soNguoiLon + soTreEm < soChoConLai) {
                soTreEm++
                capNhatGiaoDien()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Chỉ còn $soChoConLai chỗ trống cho đợt này",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val tilHoTen = view.findViewById<TextInputLayout>(R.id.til_ho_ten)
        val edtHoTen = view.findViewById<TextInputEditText>(R.id.edt_ho_ten)
        val tilSoDienThoai = view.findViewById<TextInputLayout>(R.id.til_so_dien_thoai)
        val edtSoDienThoai = view.findViewById<TextInputEditText>(R.id.edt_so_dien_thoai)
        val edtGhiChu = view.findViewById<TextInputEditText>(R.id.edt_ghi_chu)

        btnXacNhan.setOnClickListener {
            val hoTen = edtHoTen.text?.toString()?.trim().orEmpty()
            val sdt = edtSoDienThoai.text?.toString()?.trim().orEmpty()
            val ghiChu = edtGhiChu.text?.toString()?.trim().orEmpty()

            tilHoTen.error = null
            tilSoDienThoai.error = null

            var hopLe = true
            if (hoTen.isEmpty()) {
                tilHoTen.error = "Vui lòng nhập họ và tên"
                hopLe = false
            }
            if (!sdt.laSoDienThoaiHopLe()) {
                tilSoDienThoai.error = "Số điện thoại phải gồm 10 chữ số, bắt đầu bằng 0"
                hopLe = false
            }
            if (!hopLe) return@setOnClickListener

            if (soChoConLai <= 0 || soNguoiLon + soTreEm > soChoConLai) {
                Toast.makeText(
                    requireContext(),
                    "Đợt này không đủ chỗ trống",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val tongTien = tinhTongTien()
            val chuoiSoNguoi = if (soTreEm > 0) {
                "$soNguoiLon người lớn, $soTreEm trẻ em"
            } else {
                "$soNguoiLon người lớn"
            }

            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận đặt tour")
                .setMessage(
                    "Tour: $tenTourHienTai\n" +
                            "Số người: $chuoiSoNguoi\n" +
                            "Tổng tiền: ${dinhDangTien(tongTien)}\n\n" +
                            "Bạn có chắc chắn muốn đặt tour này?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xác nhận") { _, _ ->
                    thucHienDatTour(hoTen, sdt, ghiChu, tongTien)
                }
                .show()
        }

        capNhatGiaoDien()
    }

    private fun taiThongTinTuFirestore() {
        tvTenTour.text = "Đang tải..."
        tvNgayKhoiHanh.text = ""
        btnXacNhan.isEnabled = false

        KhoDatTour.layThongTinDatTour(maTour, maDot) { tour, dot, loi ->
            if (!isAdded) return@layThongTinDatTour

            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    "Không tải được dữ liệu tour: ${loi.message}",
                    Toast.LENGTH_SHORT
                ).show()
                return@layThongTinDatTour
            }

            if (tour != null) {
                tenTourHienTai = tour.ten
            }
            if (dot != null) {
                ngayDiMillis = dot.ngayDi
                ngayKhoiHanhHienTai = if (dot.ngayDi > 0L) dinhDangNgay(dot.ngayDi) else ""
                giaNguoiLon = dot.giaNguoiLon
                giaTreEm = dot.giaTreEm
                soChoConLai = (dot.tongCho - dot.daDat).coerceAtLeast(0L).toInt()
            }

            tvTenTour.text = tenTourHienTai
            tvNgayKhoiHanh.text = "Khởi hành: $ngayKhoiHanhHienTai"
            tvConCho.text = if (soChoConLai > 0) "Còn $soChoConLai chỗ" else "Hết chỗ"
            btnXacNhan.isEnabled = soChoConLai > 0
            capNhatGiaoDien()
        }
    }

    private fun thucHienDatTour(
        hoTen: String,
        sdt: String,
        ghiChu: String,
        tongTien: Long
    ) {
        btnXacNhan.isEnabled = false

        KhoDatTour.datTour(
            maTour = maTour,
            tenTour = tenTourHienTai,
            maDot = maDot,
            ngayDi = ngayDiMillis,
            tenKhach = hoTen,
            soDienThoai = sdt,
            ghiChu = ghiChu,
            soNguoiLon = soNguoiLon,
            soTreEm = soTreEm,
            tongTien = tongTien
        ) { maDon, loi ->
            if (!isAdded) return@datTour

            if (loi != null || maDon == null) {
                btnXacNhan.isEnabled = true
                Toast.makeText(
                    requireContext(),
                    "Đặt tour thất bại: ${loi?.message ?: "Lỗi không xác định"}",
                    Toast.LENGTH_LONG
                ).show()
                return@datTour
            }

            moManHinhCon(
                DatThanhCongFragment.newInstance(
                    tenTour = tenTourHienTai,
                    ngayKhoiHanh = ngayKhoiHanhHienTai,
                    soNguoiLon = soNguoiLon,
                    soTreEm = soTreEm,
                    tongTien = tongTien,
                    maDon = maDon
                )
            )
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_SO_NGUOI_LON, soNguoiLon)
        outState.putInt(KEY_SO_TRE_EM, soTreEm)
    }

    private fun tinhTongTien(): Long =
        (soNguoiLon * giaNguoiLon) + (soTreEm * giaTreEm)

    private fun capNhatGiaoDien() {
        tvGiaNL.text = dinhDangTien(giaNguoiLon)
        tvGiaTE.text = dinhDangTien(giaTreEm)
        tvSoNguoiLon.text = soNguoiLon.toString()
        tvSoTreEm.text = soTreEm.toString()

        val tienChuoi = dinhDangTien(tinhTongTien())
        tvTamTinh.text = tienChuoi
        tvTongTien.text = tienChuoi
    }

    companion object {
        private const val ARG_MA_TOUR = "ma_tour"
        private const val ARG_MA_DOT = "ma_dot"
        private const val KEY_SO_NGUOI_LON = "so_nguoi_lon"
        private const val KEY_SO_TRE_EM = "so_tre_em"

        fun newInstance(maTour: String, maDot: String) = DatTourFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MA_TOUR, maTour)
                putString(ARG_MA_DOT, maDot)
            }
        }
    }
}