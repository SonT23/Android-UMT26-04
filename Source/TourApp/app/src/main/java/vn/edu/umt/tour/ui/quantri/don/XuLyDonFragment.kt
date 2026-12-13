package vn.edu.umt.tour.ui.quantri.don

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangNgayGio
import vn.edu.umt.tour.util.dinhDangTien

class XuLyDonFragment : Fragment() {

    private var ngheDon: ListenerRegistration? = null
    private var donHienTai: DonDat? = null
    private var maKhachDaTaiEmail: String? = null
    private var dangXuLy = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a17_xu_ly_don, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val maDon = requireArguments().getString(MA_DON)!!

        val btnXacNhan = view.findViewById<MaterialButton>(R.id.btnXacNhan)
        val btnHuy = view.findViewById<MaterialButton>(R.id.btnHuy)
        val btnHoanThanh = view.findViewById<MaterialButton>(R.id.btnHoanThanh)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener { quayLai() }
        view.findViewById<TextView>(R.id.maDonTV).text = maDon

        // E3: Nghe dữ liệu đơn từ Firestore để luôn hiển thị trạng thái mới nhất
        ngheDon = KhoQuanTriDon.ngheDon(maDon) { don, loi ->
            if (!isAdded) return@ngheDon
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.a17_loi_tai_don, loi.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDon
            }
            if (don == null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.a17_khong_tim_thay_don, maDon),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDon
            }
            donHienTai = don
            hienThiDon(view, don)
        }

        // E3 Xác nhận đơn: đổi trangThai thành DA_XAC_NHAN
        btnXacNhan.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            if (dangXuLy) return@setOnClickListener
            datDangXuLy(view, true)
            KhoQuanTriDon.xacNhanDon(don.id) { loi ->
                if (!isAdded) return@xacNhanDon
                datDangXuLy(view, false)
                if (loi == null) {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.a17_xac_nhan_thanh_cong, don.id),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.a17_loi_xac_nhan, loi.localizedMessage ?: ""),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        // E3 Hủy đơn: hỏi xác nhận rồi đổi DA_HUY và trả chỗ cho đợt (daDat trừ số người)
        btnHuy.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            if (dangXuLy) return@setOnClickListener
            val soNguoi = don.soNguoiLon + don.soTreEm
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.a17_hoi_huy_tieu_de)
                .setMessage(getString(R.string.a17_hoi_huy_noi_dung, don.id, soNguoi))
                .setNegativeButton(R.string.a17_nut_khong, null)
                .setPositiveButton(R.string.e_btn_huy) { _, _ ->
                    datDangXuLy(view, true)
                    KhoQuanTriDon.huyDon(don.id) { loi ->
                        if (!isAdded) return@huyDon
                        datDangXuLy(view, false)
                        if (loi == null) {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.a17_huy_thanh_cong, don.id),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.a17_loi_huy, loi.localizedMessage ?: ""),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                .show()
        }

        // E3 Hoàn thành đơn: hỏi lại rồi đổi HOAN_THANH. Nút chỉ hiện khi khách đã check-in
        btnHoanThanh.setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            if (dangXuLy) return@setOnClickListener
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.a17_hoi_hoan_thanh_tieu_de)
                .setMessage(getString(R.string.a17_hoi_hoan_thanh_noi_dung, don.id))
                .setNegativeButton(R.string.a17_nut_khong, null)
                .setPositiveButton(R.string.e_btn_hoan_thanh) { _, _ ->
                    datDangXuLy(view, true)
                    KhoQuanTriDon.hoanThanhDon(don.id) { loi ->
                        if (!isAdded) return@hoanThanhDon
                        datDangXuLy(view, false)
                        val thongBao = if (loi == null) {
                            getString(R.string.a17_hoan_thanh_thanh_cong, don.id)
                        } else {
                            getString(R.string.a17_loi_hoan_thanh, loi.localizedMessage ?: "")
                        }
                        Toast.makeText(requireContext(), thongBao, Toast.LENGTH_SHORT).show()
                    }
                }
                .show()
        }

        // E6 Gọi điện: mở màn hình quay số có sẵn số khách, người dùng tự bấm gọi
        view.findViewById<MaterialButton>(R.id.btnGoiDien).setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            val sdt = don.soDienThoai.replace(" ", "")
            if (sdt.isBlank()) return@setOnClickListener
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sdt"))
            moApp(intent)
        }

        // E6 Nhắn tin: mở app tin nhắn, điền sẵn số và tin mẫu
        view.findViewById<MaterialButton>(R.id.btnNhanTin).setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            val sdt = don.soDienThoai.replace(" ", "")
            if (sdt.isBlank()) return@setOnClickListener
            val ngayDi = if (don.ngayDi > 0L) dinhDangNgay(don.ngayDi) else ""
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$sdt"))
            val tin = getString(R.string.a17_tin_mau, don.tenKhach, don.id, don.tenTour, ngayDi)
            intent.putExtra("sms_body", tin)
            moApp(intent)
        }

        // E4 Ghi nhận thanh toán: kiểm tra số tiền > 0, thêm vào thanh_toan, cộng daThanhToan của đơn
        val soTienET = view.findViewById<EditText>(R.id.soTienET)
        view.findViewById<MaterialButton>(R.id.btnGhiNhanThanhToan).setOnClickListener {
            val don = donHienTai ?: return@setOnClickListener
            if (dangXuLy) return@setOnClickListener
            val soTien = KhoQuanTriDon.kiemTraSoTienThanhToan(soTienET.text.toString())
            if (soTien == null) {
                soTienET.error = getString(R.string.a17_so_tien_khong_hop_le)
                soTienET.requestFocus()
                return@setOnClickListener
            }
            soTienET.error = null
            datDangXuLy(view, true)
            KhoQuanTriDon.ghiNhanThanhToan(
                maDon = don.id,
                soTien = soTien
            ) { loi ->
                if (!isAdded) return@ghiNhanThanhToan
                datDangXuLy(view, false)
                if (loi == null) {
                    soTienET.text.clear()
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.a17_thanh_toan_thanh_cong, dinhDangTien(soTien)),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.a17_loi_thanh_toan, loi.localizedMessage ?: ""),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onDestroyView() {
        ngheDon?.remove()
        ngheDon = null
        super.onDestroyView()
    }

    private fun hienThiDon(view: View, don: DonDat) {
        view.findViewById<TextView>(R.id.maDonTV).text = don.id
        view.findViewById<TextView>(R.id.ngayDatTV).text =
            if (don.datLuc > 0L) getString(R.string.a17_tao_luc, dinhDangNgayGio(don.datLuc)) else ""

        val trangThaiTV = view.findViewById<TextView>(R.id.trangThaiTV)
        trangThaiTV.text = KhoQuanTriDon.tenTrangThaiDon(requireContext(), don.trangThai)
        trangThaiTV.setBackgroundResource(KhoQuanTriDon.nenTrangThaiDon(don.trangThai))

        view.findViewById<TextView>(R.id.tenKhachTV).text = don.tenKhach
        view.findViewById<TextView>(R.id.avatarTV).text =
            don.tenKhach.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"
        view.findViewById<TextView>(R.id.sdtTV).text = don.soDienThoai

        val emailTV = view.findViewById<TextView>(R.id.emailTV)
        if (don.maKhach != maKhachDaTaiEmail) {
            maKhachDaTaiEmail = don.maKhach
            emailTV.visibility = View.GONE
            KhoQuanTriDon.layNguoiDung(don.maKhach) { nguoiDung ->
                if (!isAdded) return@layNguoiDung
                val email = nguoiDung?.email.orEmpty()
                if (email.isNotBlank()) {
                    emailTV.text = email
                    emailTV.visibility = View.VISIBLE
                } else {
                    emailTV.visibility = View.GONE
                }
            }
        }

        view.findViewById<TextView>(R.id.tenTourTV).text = don.tenTour
        view.findViewById<TextView>(R.id.ngayKhoiHanhTV).text =
            if (don.ngayDi > 0L) getString(R.string.a17_khoi_hanh, dinhDangNgay(don.ngayDi)) else ""
        view.findViewById<TextView>(R.id.soNguoiTV).text =
            getString(R.string.a17_so_nguoi, don.soNguoiLon, don.soTreEm)
        view.findViewById<TextView>(R.id.tongTienTV).text = dinhDangTien(don.tongTien)
        view.findViewById<TextView>(R.id.daThanhToanTV).text = dinhDangTien(don.daThanhToan)

        capNhatTrangThaiNut(view, don)
    }

    private fun datDangXuLy(view: View, xuLy: Boolean) {
        dangXuLy = xuLy
        val don = donHienTai
        if (don != null) {
            capNhatTrangThaiNut(view, don)
        }
    }

    private fun capNhatTrangThaiNut(view: View, don: DonDat) {
        val nutLayout = view.findViewById<View>(R.id.nutLayout)
        val btnXacNhan = view.findViewById<MaterialButton>(R.id.btnXacNhan)
        val btnHuy = view.findViewById<MaterialButton>(R.id.btnHuy)
        val btnHoanThanh = view.findViewById<MaterialButton>(R.id.btnHoanThanh)
        val soTienET = view.findViewById<EditText>(R.id.soTienET)
        val btnGhiNhanThanhToan = view.findViewById<MaterialButton>(R.id.btnGhiNhanThanhToan)

        val coTheXacNhan = don.trangThai == DonDat.CHO_XAC_NHAN
        val coTheHoanThanh = KhoQuanTriDon.coTheHoanThanh(don)
        val coTheHuy = don.trangThai == DonDat.CHO_XAC_NHAN || don.trangThai == DonDat.DA_XAC_NHAN
        val coTheThanhToan = don.trangThai != DonDat.DA_HUY

        nutLayout.visibility = if (coTheXacNhan || coTheHuy) View.VISIBLE else View.GONE
        btnXacNhan.visibility = if (coTheXacNhan) View.VISIBLE else View.GONE
        btnHoanThanh.visibility = if (coTheHoanThanh) View.VISIBLE else View.GONE
        btnHuy.visibility = if (coTheHuy) View.VISIBLE else View.GONE

        btnXacNhan.isEnabled = coTheXacNhan && !dangXuLy
        btnHoanThanh.isEnabled = coTheHoanThanh && !dangXuLy
        btnHuy.isEnabled = coTheHuy && !dangXuLy
        soTienET.isEnabled = coTheThanhToan && !dangXuLy
        btnGhiNhanThanhToan.isEnabled = coTheThanhToan && !dangXuLy
    }

    // Mở app khác; máy không có app phù hợp (máy tính bảng không gọi được) thì báo thay vì văng
    private fun moApp(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.a17_khong_mo_duoc, Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val MA_DON = "ma_don"

        fun newInstance(maDon: String) = XuLyDonFragment().apply {
            arguments = bundleOf(MA_DON to maDon)
        }
    }
}
