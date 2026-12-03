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
            // Mở trực tiếp từ XemThuActivity: lấy đơn mới nhất của khách hiện tại để xem thử
            listener = KhoDatTour.ngheDonCuaToi { danhSach, loi ->
                if (!isAdded) return@ngheDonCuaToi
                if (loi != null) {
                    Toast.makeText(requireContext(), "Lỗi tải đơn: ${loi.message}", Toast.LENGTH_SHORT).show()
                    return@ngheDonCuaToi
                }
                val donDau = danhSach?.firstOrNull()
                if (donDau != null) {
                    hienThiDon(donDau)
                } else {
                    Toast.makeText(requireContext(), "Chưa có đơn đặt nào", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // C6: Thêm ngày khởi hành vào Lịch máy
        btnThemLich.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            val (batDauMillis, ketThucMillis) = khoangThoiGianTrongNgay(don.ngayDi)
            val soNguoiText = if (don.soTreEm > 0L) {
                "${don.soNguoiLon} người lớn, ${don.soTreEm} trẻ em"
            } else {
                "${don.soNguoiLon} người lớn"
            }

            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, "Khởi hành: ${don.tenTour}")
                putExtra(CalendarContract.Events.DESCRIPTION, "Mã đơn: ${don.id} - $soNguoiText")
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, batDauMillis)
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, ketThucMillis)
            }

            try {
                startActivity(intent)
            } catch (e: ActivityNotFoundException) {
                Toast.makeText(
                    requireContext(),
                    "Thiết bị chưa cài ứng dụng Lịch",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // C4: Hủy đơn (chỉ hiện khi CHO_XAC_NHAN)
        btnHuyDon.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hủy đơn đặt tour")
                .setMessage("Bạn có chắc chắn muốn hủy đơn ${don.id} không?")
                .setNegativeButton("Không", null)
                .setPositiveButton("Hủy đơn") { _, _ ->
                    btnHuyDon.isEnabled = false
                    KhoDatTour.huyDon(don.id) { loi ->
                        if (!isAdded) return@huyDon
                        if (loi != null) {
                            btnHuyDon.isEnabled = true
                            Toast.makeText(
                                requireContext(),
                                "Hủy đơn thất bại: ${loi.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                "Đã hủy đơn ${don.id}",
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
                    "Lỗi tải chi tiết đơn: ${loi.message}",
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDon
            }
            if (don == null) {
                Toast.makeText(requireContext(), "Không tìm thấy đơn $maDon", Toast.LENGTH_SHORT).show()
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
        tvSoNguoi.text = if (don.soTreEm > 0L) {
            "${don.soNguoiLon} người lớn, ${don.soTreEm} trẻ em"
        } else {
            "${don.soNguoiLon} người lớn"
        }
        tvTongTien.text = dinhDangTien(don.tongTien)

        when (don.trangThai) {
            DonDat.CHO_XAC_NHAN -> {
                tvTrangThai.text = "Chờ xác nhận"
                tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xam)
            }
            DonDat.DA_XAC_NHAN -> {
                tvTrangThai.text = "Đã xác nhận"
                tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xanh_duong)
            }
            DonDat.HOAN_THANH -> {
                tvTrangThai.text = "Hoàn thành"
                tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xanh)
            }
            DonDat.DA_HUY -> {
                tvTrangThai.text = "Đã hủy"
                tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_do)
            }
            else -> {
                tvTrangThai.text = don.trangThai
                tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xam)
            }
        }

        // Chỉ hiện nút Hủy khi đơn đang ở trạng thái CHO_XAC_NHAN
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