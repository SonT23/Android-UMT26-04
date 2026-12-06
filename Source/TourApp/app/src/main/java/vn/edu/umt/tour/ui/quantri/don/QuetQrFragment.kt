package vn.edu.umt.tour.ui.quantri.don

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeView
import com.journeyapps.barcodescanner.DefaultDecoderFactory
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangNgayGio

// A23 Quét QR check-in (E8): quét mã đơn của khách ở điểm tập trung, đánh dấu đã có mặt, đếm số khách đã đến
class QuetQrFragment : Fragment() {

    private var maDot = ""
    private lateinit var quetQrView: BarcodeView
    private var ngheDon: ListenerRegistration? = null
    private val donCuaDot = ArrayList<DonDat>()
    private var dangXuLy = false
    private var maVuaQuet = ""

    private val xinQuyen = registerForActivityResult(ActivityResultContracts.RequestPermission()) { duoc ->
        if (duoc) {
            quetQrView.resume()
        } else {
            Toast.makeText(requireContext(), R.string.a23_can_quyen_camera, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a23_quet_qr, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        maDot = arguments?.getString(ARG_MA_DOT) ?: ""

        view.findViewById<ImageView>(R.id.btnDong).setOnClickListener { quayLai() }

        // Chỉ đọc mã QR, mỗi lần camera thấy mã thì gọi checkIn
        quetQrView = view.findViewById(R.id.quetQrView)
        quetQrView.decoderFactory = DefaultDecoderFactory(listOf(BarcodeFormat.QR_CODE))
        quetQrView.decodeContinuous { ketQua -> checkIn(ketQua.text ?: "") }

        if (!coQuyenCamera()) {
            xinQuyen.launch(Manifest.permission.CAMERA)
        }

        // Số khách đã đến tự cập nhật khi có máy khác check-in
        ngheDon = KhoQuanTriDon.ngheDonCuaDot(maDot) { danhSach, _ ->
            if (!isAdded || danhSach == null) return@ngheDonCuaDot
            donCuaDot.clear()
            donCuaDot.addAll(danhSach)
            hienTienDo(view)
        }

        view.findViewById<MaterialButton>(R.id.btnNhapThuCong).setOnClickListener {
            val maDonET = EditText(requireContext())
            maDonET.inputType = InputType.TYPE_CLASS_TEXT
            maDonET.hint = getString(R.string.a23_hint_ma_don)
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.a23_nhap_ma_don)
                .setView(maDonET)
                .setNegativeButton(R.string.e_dong, null)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    maVuaQuet = "" // nhập tay thì cho kiểm tra lại cả mã vừa quét
                    checkIn(maDonET.text.toString().trim()) // không uppercase: id Firestore phân biệt hoa thường
                }
                .show()
        }

        view.findViewById<MaterialButton>(R.id.btnXemDanhSach).setOnClickListener { hienDanhSachDaDen() }
    }

    // Camera chỉ chạy khi màn hình đang hiện: onResume mở, onPause tắt
    override fun onResume() {
        super.onResume()
        if (coQuyenCamera()) {
            quetQrView.resume()
        }
    }

    override fun onPause() {
        quetQrView.pause()
        super.onPause()
    }

    override fun onDestroyView() {
        ngheDon?.remove()
        ngheDon = null
        super.onDestroyView()
    }

    private fun coQuyenCamera(): Boolean =
        ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

    private fun checkIn(maDon: String) {
        // Camera thấy cùng một mã nhiều lần mỗi giây: bỏ qua khi đang xử lý hoặc vẫn là mã vừa quét
        if (maDon.isEmpty() || dangXuLy || maDon == maVuaQuet) return
        dangXuLy = true
        maVuaQuet = maDon
        KhoQuanTriDon.checkIn(maDon, maDot) { ketQua, don, loi ->
            dangXuLy = false
            if (!isAdded) return@checkIn
            val view = view ?: return@checkIn
            val the = view.findViewById<View>(R.id.cardCheckInOK)
            the.visibility = View.GONE
            when (ketQua) {
                KhoQuanTriDon.CHECK_IN_THANH_CONG -> {
                    val soKhach = (don?.soNguoiLon ?: 0L) + (don?.soTreEm ?: 0L)
                    view.findViewById<TextView>(R.id.checkInTV).text =
                        getString(R.string.a23_check_in_ok, don?.tenKhach ?: maDon, soKhach.toInt())
                    the.visibility = View.VISIBLE
                }
                KhoQuanTriDon.CHECK_IN_KHONG_CO_DON ->
                    baoLoi(getString(R.string.a23_khong_tim_thay, maDon))
                KhoQuanTriDon.CHECK_IN_SAI_DOT -> baoLoi(getString(R.string.a23_sai_dot, maDon))
                KhoQuanTriDon.CHECK_IN_CHUA_XAC_NHAN ->
                    baoLoi(getString(R.string.a23_chua_xac_nhan, maDon))
                KhoQuanTriDon.CHECK_IN_DON_DA_HUY -> baoLoi(getString(R.string.a23_don_da_huy, maDon))
                KhoQuanTriDon.CHECK_IN_DA_CHECK_IN -> baoLoi(
                    getString(
                        R.string.a23_da_check_in,
                        don?.tenKhach ?: maDon,
                        dinhDangNgayGio(don?.checkInLuc ?: 0L)
                    )
                )
                else -> {
                    maVuaQuet = "" // lỗi mạng: cho quét lại đúng mã đó
                    baoLoi(getString(R.string.a23_loi, loi?.localizedMessage ?: ""))
                }
            }
        }
    }

    private fun baoLoi(chu: String) {
        Toast.makeText(requireContext(), chu, Toast.LENGTH_SHORT).show()
    }

    private fun hienTienDo(view: View) {
        val (daDen, tong) = KhoQuanTriDon.demKhachDaDen(donCuaDot)
        val phanTram = if (tong > 0) (daDen * 100 / tong).toInt() else 0
        val donDau = donCuaDot.firstOrNull()
        if (donDau != null) {
            view.findViewById<TextView>(R.id.dotTV).text =
                "${donDau.tenTour} · ${dinhDangNgay(donDau.ngayDi)}"
        }
        view.findViewById<TextView>(R.id.daDenTV).text =
            getString(R.string.a23_da_den, daDen.toInt(), tong.toInt())
        view.findViewById<TextView>(R.id.phanTramTV).text = "$phanTram%"
        view.findViewById<ProgressBar>(R.id.tienDoPB).progress = phanTram
    }

    private fun hienDanhSachDaDen() {
        val daDen = donCuaDot.filter { it.daCheckIn }.sortedBy { it.checkInLuc }
        val cacDong = daDen.map {
            "${it.tenKhach} · ${it.soNguoiLon + it.soTreEm} · ${dinhDangNgayGio(it.checkInLuc)}"
        }
        val hopThoai = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.e_xem_danh_sach_check_in)
            .setPositiveButton(R.string.e_dong, null)
        if (cacDong.isEmpty()) {
            hopThoai.setMessage(R.string.a23_chua_ai_den)
        } else {
            hopThoai.setItems(cacDong.toTypedArray(), null)
        }
        hopThoai.show()
    }

    companion object {
        private const val ARG_MA_DOT = "ma_dot"

        fun newInstance(maDot: String): QuetQrFragment {
            val manHinh = QuetQrFragment()
            manHinh.arguments = Bundle().apply { putString(ARG_MA_DOT, maDot) }
            return manHinh
        }
    }
}
