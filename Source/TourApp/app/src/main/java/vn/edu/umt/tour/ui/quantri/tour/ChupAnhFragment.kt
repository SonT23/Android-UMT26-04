package vn.edu.umt.tour.ui.quantri.tour

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.lifecycleScope
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.AnhTour

// A14 Chụp ảnh tour (D6): xem trước bằng CameraX (PreviewView), bấm nút chụp, đổi camera trước/sau.
// Chụp xong nén nhỏ (AnhTour.nen) rồi gửi chuỗi ảnh về A14 bằng setFragmentResult và đóng.
// Chưa có quyền camera thì xin; từ chối thì báo và quay lại.
class ChupAnhFragment : Fragment() {

    private lateinit var xemTruoc: PreviewView
    private lateinit var chupFAB: FloatingActionButton
    private lateinit var dangXuLy: ProgressBar
    private var chup: ImageCapture? = null
    private var cameraSau = true

    private val xinQuyen = registerForActivityResult(ActivityResultContracts.RequestPermission()) { duoc ->
        if (duoc) {
            batCamera()
        } else {
            Toast.makeText(requireContext(), R.string.a14_can_quyen_camera, Toast.LENGTH_LONG).show()
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a14_chup_anh, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cameraSau = savedInstanceState?.getBoolean(CAMERA_SAU) ?: true
        xemTruoc = view.findViewById(R.id.xemTruocPV)
        chupFAB = view.findViewById(R.id.chupFAB)
        dangXuLy = view.findViewById(R.id.dangXuLyPB)

        chupFAB.setOnClickListener { chupAnh() }
        view.findViewById<ImageView>(R.id.doiCameraIV).setOnClickListener {
            cameraSau = !cameraSau
            batCamera()
        }
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        val coQuyen = ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (coQuyen) batCamera() else xinQuyen.launch(Manifest.permission.CAMERA)
    }

    // Gắn camera vào vòng đời của view: màn hình đóng thì CameraX tự tắt camera
    private fun batCamera() {
        val tuongLai = ProcessCameraProvider.getInstance(requireContext())
        tuongLai.addListener({
            if (view == null) return@addListener
            val nhaCungCap = tuongLai.get()
            val xem = Preview.Builder().build()
            xem.setSurfaceProvider(xemTruoc.surfaceProvider)
            val anh = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            var chon = if (cameraSau) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
            // Máy chỉ có một camera thì dùng camera đó
            if (!coCamera(nhaCungCap, chon)) {
                cameraSau = !cameraSau
                chon = if (cameraSau) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
            }
            try {
                nhaCungCap.unbindAll()
                nhaCungCap.bindToLifecycle(viewLifecycleOwner, chon, xem, anh)
                chup = anh
            } catch (e: Exception) {
                Toast.makeText(requireContext(), R.string.a14_khong_mo_camera, Toast.LENGTH_LONG).show()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    private fun coCamera(nhaCungCap: ProcessCameraProvider, chon: CameraSelector): Boolean = try {
        nhaCungCap.hasCamera(chon)
    } catch (e: Exception) {
        false
    }

    private fun chupAnh() {
        val anh = chup ?: return
        dangChup(true)
        anh.takePicture(ContextCompat.getMainExecutor(requireContext()), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                // Ảnh camera trả về nằm ngang theo cảm biến; rotationDegrees cho biết cần xoay bao nhiêu độ
                val goc = image.toBitmap()
                val xoay = image.imageInfo.rotationDegrees
                image.close()
                if (view == null) return
                viewLifecycleOwner.lifecycleScope.launch {
                    val chuoi = withContext(Dispatchers.Default) { AnhTour.nen(goc, xoay) }
                    setFragmentResult(requireArguments().getString(KHOA_KET_QUA, KHOA_MAC_DINH), bundleOf(ANH to chuoi))
                    requireActivity().onBackPressedDispatcher.onBackPressed()
                }
            }

            override fun onError(loi: ImageCaptureException) {
                if (view == null) return
                dangChup(false)
                Toast.makeText(requireContext(), getString(R.string.a14_loi_chup, loi.message ?: ""), Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun dangChup(dang: Boolean) {
        chupFAB.isEnabled = !dang
        dangXuLy.visibility = if (dang) View.VISIBLE else View.GONE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(CAMERA_SAU, cameraSau)
    }

    companion object {
        /** Khóa trong Bundle kết quả: chuỗi ảnh đã nén ("data:image/jpeg;base64,...") */
        const val ANH = "anh"
        private const val KHOA_KET_QUA = "khoa_ket_qua"
        private const val KHOA_MAC_DINH = "a14_chup_anh"
        private const val CAMERA_SAU = "camera_sau"

        fun newInstance(khoaKetQua: String) = ChupAnhFragment().apply {
            arguments = bundleOf(KHOA_KET_QUA to khoaKetQua)
        }
    }
}
