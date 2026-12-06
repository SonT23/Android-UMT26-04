package vn.edu.umt.tour.ui.khach.dattour

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.CalendarContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien
import java.util.Calendar
import java.util.TimeZone

class ChiTietDonFragment : Fragment() {

    private var listener: ListenerRegistration? = null
    private var donHienTai: DonDat? = null

    private lateinit var tvTrangThai: TextView
    private lateinit var tvMaDon: TextView
    private lateinit var tvTenTour: TextView
    private lateinit var tvNgayKhoiHanh: TextView
    private lateinit var tvSoNguoi: TextView
    private lateinit var tvTongTien: TextView
    private lateinit var btnThemLich: Button
    private lateinit var btnHuyDon: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a09_chi_tiet_don, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTrangThai = view.findViewById(R.id.tv_trang_thai)
        tvMaDon = view.findViewById(R.id.tv_ma_don)
        tvTenTour = view.findViewById(R.id.tv_ten_tour)
        tvNgayKhoiHanh = view.findViewById(R.id.tv_ngay_khoi_hanh)
        tvSoNguoi = view.findViewById(R.id.tv_so_nguoi)
        tvTongTien = view.findViewById(R.id.tv_tong_tien)
        btnThemLich = view.findViewById(R.id.btn_them_lich)
        btnHuyDon = view.findViewById(R.id.btn_huy_don)

        btnHuyDon.visibility = View.GONE
        view.findViewById<ImageView>(R.id.btn_back).setOnClickListener { quayLai() }

        val maDon = arguments?.getString(ARG_MA_DON)
        if (!maDon.isNullOrBlank()) {
            ngheChiTietDon(maDon)
        } else {
            listener = KhoDatTour.ngheDonCuaToi(requireContext()) { danhSach, loi ->
                if (!isAdded) return@ngheDonCuaToi
                if (loi != null) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.c_loi_tai_chi_tiet_don_fmt, loi.message ?: getString(R.string.c_loi_khong_xac_dinh)),
                        Toast.LENGTH_SHORT
                    ).show()
                    return@ngheDonCuaToi
                }
                val donDau = danhSach?.firstOrNull()
                if (donDau != null) {
                    hienThiDon(donDau)
                } else {
                    Toast.makeText(requireContext(), R.string.c_chua_co_don, Toast.LENGTH_SHORT).show()
                }
            }
        }

        btnThemLich.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            val (batDauMillis, ketThucMillis) = khoangThoiGianTrongNgay(don.ngayDi)
            val soNguoiText = KhoDatTour.dinhDangSoNguoi(
                requireContext(),
                don.soNguoiLon.toInt(),
                don.soTreEm.toInt()
            )

            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, getString(R.string.c_khoi_hanh_fmt, don.tenTour))
                putExtra(CalendarContract.Events.DESCRIPTION, getString(R.string.c_lich_mo_ta_fmt, don.id, soNguoiText))
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, batDauMillis)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, ketThucMillis)
            }

            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(requireContext(), R.string.c_loi_khong_co_lich, Toast.LENGTH_SHORT).show()
            }
        }

        btnHuyDon.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.c_dialog_huy_tieu_de)
                .setMessage(getString(R.string.c_dialog_huy_noi_dung, don.id))
                .setNegativeButton(R.string.c_khong, null)
                .setPositiveButton(R.string.c_huy_don) { _, _ ->
                    btnHuyDon.isEnabled = false
                    KhoDatTour.huyDon(requireContext(), don.id) { loi ->
                        if (!isAdded) return@huyDon
                        if (loi != null) {
                            btnHuyDon.isEnabled = true
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.c_loi_huy_don_fmt, loi.message ?: getString(R.string.c_loi_khong_xac_dinh)),
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.c_da_huy_don_fmt, don.id),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                .show()
        }
    }

    private fun ngheChiTietDon(maDon: String) {
        listener = KhoDatTour.ngheDon(maDon) { don, loi ->
            if (!isAdded) return@ngheDon
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.c_loi_tai_chi_tiet_don_fmt, loi.message ?: getString(R.string.c_loi_khong_xac_dinh)),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDon
            }
            if (don == null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.c_loi_khong_tim_thay_don_fmt, maDon),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDon
            }
            hienThiDon(don)
        }
    }

    private fun hienThiDon(don: DonDat) {
        donHienTai = don
        tvMaDon.text = don.id
        tvTenTour.text = don.tenTour
        tvNgayKhoiHanh.text = if (don.ngayDi > 0L) dinhDangNgay(don.ngayDi) else ""
        tvSoNguoi.text = KhoDatTour.dinhDangSoNguoi(
            requireContext(),
            don.soNguoiLon.toInt(),
            don.soTreEm.toInt()
        )
        tvTongTien.text = dinhDangTien(don.tongTien)

        tvTrangThai.text = KhoDatTour.tenTrangThaiDon(requireContext(), don.trangThai)
        tvTrangThai.setBackgroundResource(KhoDatTour.nenTrangThaiDon(don.trangThai))

        btnHuyDon.visibility = if (don.trangThai == DonDat.CHO_XAC_NHAN) View.VISIBLE else View.GONE
        btnHuyDon.isEnabled = true
    }

    private fun khoangThoiGianTrongNgay(ngayDiMs: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        if (ngayDiMs > 0L) {
            cal.timeInMillis = ngayDiMs
        }
        cal.set(Calendar.HOUR_OF_DAY, 7)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val batDau = cal.timeInMillis

        cal.set(Calendar.HOUR_OF_DAY, 18)
        val ketThuc = cal.timeInMillis
        return Pair(batDau, ketThuc)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
        listener = null
    }

    companion object {
        private const val ARG_MA_DON = "ma_don"

        fun newInstance(maDon: String) = ChiTietDonFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MA_DON, maDon)
            }
        }
    }
}