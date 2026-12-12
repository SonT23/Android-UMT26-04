package vn.edu.umt.tour.ui.khach.dattour

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.CalendarContract
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.auth.CaiDatLuu
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien
import java.util.Calendar
import java.util.TimeZone

class ChiTietDonFragment : Fragment() {

    private var listener: ListenerRegistration? = null
    private var donHienTai: DonDat? = null
    private var maQrDaVe: String? = null
    private var daDatLichNhac = false

    private lateinit var tvTrangThai: TextView
    private lateinit var imgQrCode: ImageView
    private lateinit var tvMaDon: TextView
    private lateinit var tvTenTour: TextView
    private lateinit var tvNgayKhoiHanh: TextView
    private lateinit var tvSoNguoi: TextView
    private lateinit var tvTongTien: TextView
    private lateinit var btnThemLich: Button
    private lateinit var btnHuyDon: Button

    private val xinQuyenThongBao = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { duocCap ->
        if (!isAdded) return@registerForActivityResult
        val don = donHienTai ?: return@registerForActivityResult
        if (duocCap) {
            lenLichNhacChoDon(don)
        } else {
            Toast.makeText(requireContext(), R.string.c_nhac_lich_khong_co_quyen, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a09_chi_tiet_don, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tvTrangThai = view.findViewById(R.id.tv_trang_thai)
        imgQrCode = view.findViewById(R.id.img_qr_code)
        tvMaDon = view.findViewById(R.id.tv_ma_don)
        tvTenTour = view.findViewById(R.id.tv_ten_tour)
        tvNgayKhoiHanh = view.findViewById(R.id.tv_ngay_khoi_hanh)
        tvSoNguoi = view.findViewById(R.id.tv_so_nguoi)
        tvTongTien = view.findViewById(R.id.tv_tong_tien)
        btnThemLich = view.findViewById(R.id.btn_them_lich)
        btnHuyDon = view.findViewById(R.id.btn_huy_don)

        imgQrCode.contentDescription = getString(R.string.c_qr_mo_ta)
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
                        getString(R.string.c_loi_tai_chi_tiet_don_fmt, KhoDatTour.thongBaoLoi(requireContext(), loi)),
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

        // C6: Thêm vào Lịch máy + đảm bảo C7 đã bật lịch nhắc
        btnThemLich.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            kiemTraQuyenVaDatLichNhac(don)

            btnThemLich.isEnabled = false
            KhoDatTour.layThongTinDatTour(don.maTour, don.maDot) { _, dot, loi ->
                if (this.view !== view) return@layThongTinDatTour
                btnThemLich.isEnabled = true
                if (donHienTai?.id != don.id || donHienTai?.trangThai == DonDat.DA_HUY) {
                    return@layThongTinDatTour
                }
                val ngayVe = dot?.ngayVe
                if (loi != null || ngayVe == null || don.ngayDi <= 0L || ngayVe < don.ngayDi) {
                    Toast.makeText(requireContext(), R.string.c_loi_ngay_lich, Toast.LENGTH_SHORT).show()
                    return@layThongTinDatTour
                }
                moLich(don, ngayVe)
            }
        }

        // C4: Hủy đơn (kèm hủy lịch nhắc WorkManager)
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
                                getString(R.string.c_loi_huy_don_fmt, KhoDatTour.thongBaoLoi(requireContext(), loi)),
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            NhacLichWorker.huyLichNhac(requireContext(), don.id)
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
                    getString(R.string.c_loi_tai_chi_tiet_don_fmt, KhoDatTour.thongBaoLoi(requireContext(), loi)),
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

        // Đơn đã hủy không thể check-in hoặc thêm lịch khởi hành.
        val conCheckIn = don.trangThai != DonDat.DA_HUY
        imgQrCode.visibility = if (conCheckIn) View.VISIBLE else View.GONE
        view?.findViewById<View>(R.id.tv_huong_dan_checkin)?.visibility = imgQrCode.visibility
        btnThemLich.visibility = if (conCheckIn) View.VISIBLE else View.GONE
        if (conCheckIn) veMaQr(don.id)

        // C7: Tự động đặt lịch nhắc nếu đơn đang chờ/đã xác nhận, hoặc hủy nếu đã hủy
        if (don.trangThai == DonDat.DA_HUY) {
            NhacLichWorker.huyLichNhac(requireContext(), don.id)
        } else if (!daDatLichNhac && (don.trangThai == DonDat.CHO_XAC_NHAN || don.trangThai == DonDat.DA_XAC_NHAN)) {
            daDatLichNhac = true
            kiemTraQuyenVaDatLichNhac(don)
        }

        btnHuyDon.visibility = if (don.trangThai == DonDat.CHO_XAC_NHAN) View.VISIBLE else View.GONE
        btnHuyDon.isEnabled = true
    }

    private fun veMaQr(maDon: String) {
        if (maDon.isBlank() || maQrDaVe == maDon) return
        try {
            val bitmap = BarcodeEncoder().encodeBitmap(maDon, BarcodeFormat.QR_CODE, 512, 512)
            imgQrCode.background = null
            imgQrCode.setImageBitmap(bitmap)
            maQrDaVe = maDon
        } catch (e: Exception) {
            Toast.makeText(requireContext(), R.string.c_qr_loi_tao, Toast.LENGTH_SHORT).show()
        }
    }

    private fun kiemTraQuyenVaDatLichNhac(don: DonDat) {
        if (!CaiDatLuu.nhacLichBat(requireContext())) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val coQuyen = ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!coQuyen) {
                xinQuyenThongBao.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        lenLichNhacChoDon(don)
    }

    private fun lenLichNhacChoDon(don: DonDat) {
        val thanhCong = NhacLichWorker.datLichNhac(
            context = requireContext(),
            maDon = don.id,
            tenTour = don.tenTour,
            ngayDiMs = don.ngayDi
        )
        if (thanhCong) {
            val prefs = requireContext().getSharedPreferences(PREF_NHAC_LICH, android.content.Context.MODE_PRIVATE)
            if (!prefs.getBoolean(don.id, false)) {
                prefs.edit { putBoolean(don.id, true) }
                Toast.makeText(requireContext(), R.string.c_nhac_lich_da_dat, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun moLich(don: DonDat, ngayVe: Long) {
        val (batDauMillis, ketThucMillis) = khoangThoiGian(don.ngayDi, ngayVe)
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

    private fun khoangThoiGian(ngayDiMs: Long, ngayVeMs: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh"))
        if (ngayDiMs > 0L) {
            cal.timeInMillis = ngayDiMs
        }
        cal.set(Calendar.HOUR_OF_DAY, 7)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val batDau = cal.timeInMillis

        cal.timeInMillis = ngayVeMs
        cal.set(Calendar.HOUR_OF_DAY, 18)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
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
        private const val PREF_NHAC_LICH = "nhac_lich_toast_da_hien"

        fun newInstance(maDon: String) = ChiTietDonFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_MA_DON, maDon)
            }
        }
    }
}
