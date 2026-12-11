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
import com.google.firebase.auth.FirebaseAuth
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.NguoiDung
import vn.edu.umt.tour.ui.auth.hoSoTaiKhoan
import vn.edu.umt.tour.ui.khach.khampha.ANH_NHO
import vn.edu.umt.tour.ui.khach.khampha.giaiMaAnh
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien
import vn.edu.umt.tour.util.laSoDienThoaiHopLe

class DatTourFragment : Fragment() {

    private var maTour = "T01"
    private var maDot = "DT02"
    private var tenTourHienTai = ""
    private var ngayDiMillis = 0L
    private var ngayKhoiHanhHienTai = ""

    private var soNguoiLon = 1
    private var soTreEm = 0
    private var soChoConLai = 0
    private var giaNguoiLon = 0L
    private var giaTreEm = 0L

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
                    getString(R.string.c_loi_vuot_cho_fmt, soChoConLai),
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
                    getString(R.string.c_loi_vuot_cho_fmt, soChoConLai),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        val tilHoTen = view.findViewById<TextInputLayout>(R.id.til_ho_ten)
        val edtHoTen = view.findViewById<TextInputEditText>(R.id.edt_ho_ten)
        val tilSoDienThoai = view.findViewById<TextInputLayout>(R.id.til_so_dien_thoai)
        val edtSoDienThoai = view.findViewById<TextInputEditText>(R.id.edt_so_dien_thoai)
        val edtGhiChu = view.findViewById<TextInputEditText>(R.id.edt_ghi_chu)
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (savedInstanceState == null && uid != null) {
            hoSoTaiKhoan(uid).get().addOnSuccessListener { doc ->
                if (!isAdded) return@addOnSuccessListener
                val hoSo = doc.toObject(NguoiDung::class.java) ?: return@addOnSuccessListener
                if (edtHoTen.text.isNullOrBlank()) edtHoTen.setText(hoSo.hoTen)
                if (edtSoDienThoai.text.isNullOrBlank()) edtSoDienThoai.setText(hoSo.soDienThoai)
            }
        }

        btnXacNhan.setOnClickListener {
            val hoTen = edtHoTen.text?.toString()?.trim().orEmpty()
            val sdt = edtSoDienThoai.text?.toString()?.trim().orEmpty()
            val ghiChu = edtGhiChu.text?.toString()?.trim().orEmpty()

            tilHoTen.error = null
            tilSoDienThoai.error = null

            var hopLe = true
            if (hoTen.isEmpty()) {
                tilHoTen.error = getString(R.string.c_loi_ho_ten_trong)
                hopLe = false
            }
            if (!sdt.laSoDienThoaiHopLe()) {
                tilSoDienThoai.error = getString(R.string.c_loi_sdt_khong_hop_le)
                hopLe = false
            }
            if (!hopLe) return@setOnClickListener

            if (soChoConLai <= 0 || soNguoiLon + soTreEm > soChoConLai) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.c_loi_khong_du_cho),
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val tongTien = tinhTongTien()
            val chuoiSoNguoi = KhoDatTour.dinhDangSoNguoi(requireContext(), soNguoiLon, soTreEm)

            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.c_dialog_xac_nhan_tieu_de)
                .setMessage(
                    getString(
                        R.string.c_dialog_xac_nhan_noi_dung,
                        tenTourHienTai,
                        chuoiSoNguoi,
                        dinhDangTien(tongTien)
                    )
                )
                .setNegativeButton(R.string.c_huy, null)
                .setPositiveButton(R.string.c_xac_nhan) { _, _ ->
                    thucHienDatTour(hoTen, sdt, ghiChu, tongTien)
                }
                .show()
        }

        capNhatGiaoDien()
    }

    private fun taiThongTinTuFirestore() {
        tvTenTour.text = getString(R.string.c_dang_tai)
        tvNgayKhoiHanh.text = ""
        btnXacNhan.isEnabled = false

        KhoDatTour.layThongTinDatTour(maTour, maDot) { tour, dot, loi ->
            if (!isAdded) return@layThongTinDatTour

            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.c_loi_tai_tour_fmt, KhoDatTour.thongBaoLoi(requireContext(), loi)),
                    Toast.LENGTH_SHORT
                ).show()
                return@layThongTinDatTour
            }

            if (tour != null) {
                tenTourHienTai = tour.ten
                tour.anh.firstOrNull()?.let { giaiMaAnh(it, ANH_NHO) }?.let { bitmap ->
                    view?.findViewById<ImageView>(R.id.img_anh_tour)?.setImageBitmap(bitmap)
                }
            }
            if (dot != null) {
                ngayDiMillis = dot.ngayDi
                ngayKhoiHanhHienTai = if (dot.ngayDi > 0L) dinhDangNgay(dot.ngayDi) else ""
                giaNguoiLon = dot.giaNguoiLon
                giaTreEm = dot.giaTreEm
                soChoConLai = (dot.tongCho - dot.daDat).coerceAtLeast(0L).toInt()
            }

            tvTenTour.text = tenTourHienTai
            tvNgayKhoiHanh.text = getString(R.string.c_khoi_hanh_fmt, ngayKhoiHanhHienTai)
            tvConCho.text = if (soChoConLai > 0) {
                getString(R.string.c_con_cho_fmt, soChoConLai)
            } else {
                getString(R.string.c_het_cho)
            }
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
            context = requireContext(),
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
                    getString(R.string.c_loi_dat_tour_fmt, KhoDatTour.thongBaoLoi(requireContext(), loi)),
                    Toast.LENGTH_LONG
                ).show()
                return@datTour
            }

            parentFragmentManager.popBackStackImmediate()
            moManHinhCon(
                DatThanhCongFragment.newInstance(
                    tenTour = tenTourHienTai,
                    ngayKhoiHanh = ngayKhoiHanhHienTai,
                    soNguoiLon = soNguoiLon,
                    soTreEm = soTreEm,
                    tongTien = tongTien,
                    maDon = maDon,
                    ngayDiMs = ngayDiMillis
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
