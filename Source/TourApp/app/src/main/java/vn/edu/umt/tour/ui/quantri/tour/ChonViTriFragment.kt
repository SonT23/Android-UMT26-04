package vn.edu.umt.tour.ui.quantri.tour

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.core.os.CancellationSignal
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResult
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.DelayedMapListener
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import vn.edu.umt.tour.R
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.math.abs
import kotlin.math.roundToInt

// A24 Chọn vị trí trên bản đồ (D8, chức năng khó của module D).
// Bản đồ OpenStreetMap bằng osmdroid như B8 của Sơn (không cần khóa API). Ghim đứng yên,
// người dùng kéo bản đồ; điểm nằm dưới mũi ghim là vị trí được chọn. Dừng kéo thì Geocoder
// điền tên địa điểm. Bấm "Dùng vị trí này" thì gửi tọa độ về màn hình đã mở A24 qua
// setFragmentResult (khóa do màn hình đó đặt) rồi đóng.
// Dùng ở: A12 Sửa điểm đến (diem_den.viDo, kinhDo), A14 điểm tập trung (tour.diemTapTrung),
// A14 Điểm dừng (tour.lichTrinh[].diemDung[]).
class ChonViTriFragment : Fragment() {

    private lateinit var banDo: MapView
    private lateinit var ghimIV: ImageView
    private lateinit var tenTV: TextView
    private lateinit var toaDoTV: TextView

    private var ten = ""                 // tên địa điểm đang hiện ở khối dưới
    private var datLanDau = false        // đã đưa vị trí ban đầu vào dưới ghim chưa
    private var diemTuDong: GeoPoint? = null // điểm code vừa đưa vào dưới ghim (không phải người dùng kéo)
    private var muiGhimX = 0             // vị trí mũi ghim trong bản đồ, tính theo pixel
    private var muiGhimY = 0
    private var viecTimTen: Job? = null

    private val xinQuyenViTri = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { ketQua ->
        if (ketQua.values.any { it }) veViTriCuaToi() else bao(R.string.a24_can_quyen_vi_tri)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // Cấu hình osmdroid giống B8: tên app làm userAgent (máy chủ OSM yêu cầu), ảnh bản đồ lưu trong cache
        val cauHinh = Configuration.getInstance()
        cauHinh.userAgentValue = requireContext().packageName
        cauHinh.osmdroidBasePath = File(requireContext().cacheDir, "osmdroid")
        cauHinh.osmdroidTileCache = File(cauHinh.osmdroidBasePath, "tiles")
        return inflater.inflate(R.layout.fragment_a24_chon_vi_tri, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val doiSo = requireArguments()

        banDo = view.findViewById(R.id.banDoMV)
        ghimIV = view.findViewById(R.id.ghimIV)
        tenTV = view.findViewById(R.id.tenViTriTV)
        toaDoTV = view.findViewById(R.id.toaDoTV)
        val khoiDuoi = view.findViewById<LinearLayout>(R.id.khoiDuoiLL)
        view.findViewById<TextView>(R.id.nhanTV).setText(doiSo.getInt(NHAN, R.string.a24_vi_tri_diem_den))

        banDo.setTileSource(TileSourceFactory.MAPNIK)
        banDo.setMultiTouchControls(true)
        banDo.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        banDo.minZoomLevel = 4.0
        banDo.maxZoomLevel = 19.0
        // Dòng "© OpenStreetMap contributors" bắt buộc phải hiện; đặt ngay trên khối dưới
        val banQuyen = CopyrightOverlay(requireContext())
        banDo.overlays.add(banQuyen)

        // Vị trí ban đầu: xoay máy thì lấy vị trí đang xem; không thì vị trí màn hình gọi gửi sang
        val viDo: Double
        val kinhDo: Double
        val muc: Double
        if (savedInstanceState != null) {
            viDo = savedInstanceState.getDouble(VI_DO)
            kinhDo = savedInstanceState.getDouble(KINH_DO)
            muc = savedInstanceState.getDouble(MUC_PHONG)
            ten = savedInstanceState.getString(TEN).orEmpty()
        } else {
            viDo = doiSo.getDouble(VI_DO)
            kinhDo = doiSo.getDouble(KINH_DO)
            ten = doiSo.getString(TEN).orEmpty()
            // Chưa có tọa độ thì xem cả Việt Nam để người dùng tự tìm
            muc = if (daCoToaDo(viDo, kinhDo)) MUC_DUONG_PHO else MUC_CA_NUOC
        }
        val batDau = if (daCoToaDo(viDo, kinhDo)) GeoPoint(viDo, kinhDo) else TAM_VIET_NAM
        hienTen()

        // Ghim cố định trên màn hình nên "tâm" bản đồ phải dời về đúng mũi ghim (không phải giữa màn hình).
        // Chỉ tính được khi đã đo xong kích thước; khối dưới cao thấp khác nhau theo máy.
        view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            if (banDo.width == 0 || ghimIV.height == 0) return@addOnLayoutChangeListener
            muiGhimX = ghimIV.left + ghimIV.width / 2
            // Hình ic_place: mũi ghim nằm ở 22/24 chiều cao
            muiGhimY = ghimIV.top + ghimIV.height * 22 / 24
            banDo.setMapCenterOffset(muiGhimX - banDo.width / 2, muiGhimY - banDo.height / 2)
            banQuyen.setOffset(dp(8), banDo.height - khoiDuoi.top + dp(8))
            if (!datLanDau) {
                datLanDau = true
                diChuyenToi(batDau, muc)
                // Có tọa độ mà chưa có tên (điểm đến cũ, nhập tay) thì tìm tên luôn
                if (ten.isEmpty() && daCoToaDo(viDo, kinhDo)) banDo.post { timTenDuoiGhim() }
            }
        }

        // Dừng kéo hoặc phóng to 0,4 giây thì cập nhật tọa độ và tìm tên địa điểm dưới ghim
        banDo.addMapListener(DelayedMapListener(object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean = khiDungDiChuyen()
            override fun onZoom(event: ZoomEvent?): Boolean = khiDungDiChuyen()
        }, 400))

        // Tìm địa chỉ: bấm nút tìm trên bàn phím (hoặc Enter của bàn phím rời)
        val timET = view.findViewById<EditText>(R.id.timET)
        timET.setOnEditorActionListener { _, actionId, suKien ->
            val enter = suKien?.keyCode == KeyEvent.KEYCODE_ENTER && suKien.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_SEARCH || enter) {
                timDiaChi(timET.text.toString().trim())
                val ban = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                ban.hideSoftInputFromWindow(timET.windowToken, 0)
                true
            } else {
                false
            }
        }

        // Về vị trí hiện tại của máy: xin quyền vị trí nếu chưa có
        view.findViewById<ImageView>(R.id.viTriCuaToiIV).setOnClickListener {
            if (coQuyenViTri()) {
                veViTriCuaToi()
            } else {
                xinQuyenViTri.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
        }

        // Dùng vị trí này: gửi về màn hình đã mở A24 rồi đóng
        view.findViewById<Button>(R.id.dungViTriBtn).setOnClickListener {
            // Chưa kéo bản đồ thì giữ đúng tọa độ đã đưa tới (không lệch vì làm tròn pixel)
            val tam = diemTuDong ?: diemDuoiGhim()
            val ketQua = ViTriChon(lamTronToaDo(tam.latitude), lamTronToaDo(tam.longitude), ten)
            setFragmentResult(doiSo.getString(KHOA_KET_QUA, KHOA_MAC_DINH), ketQua.thanhBundle())
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Quay lại: không chọn gì (README, mục "Nút Quay lại")
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    // ---------- Di chuyển bản đồ ----------

    /** Đưa điểm vào đúng dưới mũi ghim (tâm đã dời về mũi ghim). Không tìm lại tên vì người gọi đã biết. */
    private fun diChuyenToi(diem: GeoPoint, muc: Double) {
        diemTuDong = diem
        banDo.controller.setZoom(muc)
        banDo.controller.setCenter(diem)
        banDo.post { if (isAdded) hienToaDo() }
    }

    /**
     * Điểm nằm dưới mũi ghim. Không dùng banDo.mapCenter vì hàm đó lấy giữa khung bản đồ,
     * không tính phần dời tâm (setMapCenterOffset) về mũi ghim.
     */
    private fun diemDuoiGhim(): GeoPoint = banDo.projection.fromPixels(muiGhimX, muiGhimY) as GeoPoint

    private fun khiDungDiChuyen(): Boolean {
        if (!isAdded) return false
        // Bản đồ dừng ở đúng điểm code vừa đưa tới (tìm địa chỉ, vị trí của tôi, mở màn hình) thì đã có tên
        // (so bằng pixel trên màn hình: ở mức phóng xa 1 pixel đã là vài km)
        val tuDong = diemTuDong
        if (tuDong != null) {
            val p = banDo.projection.toPixels(tuDong, null)
            if (abs(p.x - muiGhimX) <= 3 && abs(p.y - muiGhimY) <= 3) return true
        }
        diemTuDong = null
        hienToaDo()
        timTenDuoiGhim()
        return true
    }

    private fun hienToaDo() {
        val tam = diemTuDong ?: diemDuoiGhim()
        toaDoTV.text = "${lamTronToaDo(tam.latitude)}, ${lamTronToaDo(tam.longitude)}"
    }

    private fun hienTen() {
        tenTV.text = ten.ifEmpty { getString(R.string.a24_chua_co_ten) }
    }

    // ---------- Geocoder: tọa độ ra tên, tên ra tọa độ ----------

    private fun timTenDuoiGhim() {
        val tam = diemDuoiGhim()
        viecTimTen?.cancel()
        tenTV.setText(R.string.a24_dang_tim_ten)
        viecTimTen = viewLifecycleOwner.lifecycleScope.launch {
            val diaChi = timDiaChiTheoToaDo(tam.latitude, tam.longitude)
            ten = diaChi?.let { tenNgan(it) }.orEmpty()
            hienTen()
        }
    }

    private fun timDiaChi(chuoi: String) {
        if (chuoi.isEmpty()) return
        viewLifecycleOwner.lifecycleScope.launch {
            val diaChi = timDiaChiTheoTen(chuoi)
            if (diaChi == null) {
                Toast.makeText(requireContext(), getString(R.string.a24_khong_tim_thay, chuoi), Toast.LENGTH_SHORT).show()
                return@launch
            }
            viecTimTen?.cancel()
            // Tên lấy đúng chữ người dùng gõ (ví dụ "Bến xe Miền Đông mới"), dễ đọc hơn địa chỉ Geocoder trả về
            ten = chuoi
            hienTen()
            diChuyenToi(GeoPoint(diaChi.latitude, diaChi.longitude), MUC_DUONG_PHO)
        }
    }

    // Tên ngắn: tên địa điểm (nếu có), đường, phường hoặc quận, thành phố, tỉnh; lấy 3 phần đầu
    private fun tenNgan(a: Address): String =
        ghepTenDiaChi(listOf(a.featureName, a.thoroughfare, a.subLocality, a.locality, a.subAdminArea, a.adminArea))

    // Máy không có dịch vụ Geocoder (máy ảo không có Google Play) hoặc mất mạng thì trả null
    private suspend fun timDiaChiTheoToaDo(viDo: Double, kinhDo: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(requireContext(), LOCALE_VN)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { tiep ->
                    geocoder.getFromLocation(viDo, kinhDo, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(ds: MutableList<Address>) = tiep.resume(ds.firstOrNull())
                        override fun onError(loi: String?) = tiep.resume(null)
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(viDo, kinhDo, 1)?.firstOrNull()
                }
            }
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private suspend fun timDiaChiTheoTen(chuoi: String): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(requireContext(), LOCALE_VN)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { tiep ->
                    geocoder.getFromLocationName(chuoi, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(ds: MutableList<Address>) = tiep.resume(ds.firstOrNull())
                        override fun onError(loi: String?) = tiep.resume(null)
                    })
                }
            } else {
                withContext(Dispatchers.IO) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocationName(chuoi, 1)?.firstOrNull()
                }
            }
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    // ---------- Vị trí của tôi ----------

    private fun coQuyenViTri(): Boolean =
        listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION).any {
            ContextCompat.checkSelfPermission(requireContext(), it) == PackageManager.PERMISSION_GRANTED
        }

    @SuppressLint("MissingPermission") // chỉ gọi sau khi coQuyenViTri() đúng
    private fun veViTriCuaToi() {
        val lm = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val nguon = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { lm.isProviderEnabled(it) }
        if (nguon.isEmpty()) {
            bao(R.string.a24_bat_dinh_vi)
            return
        }
        LocationManagerCompat.getCurrentLocation(
            lm, nguon.first(), CancellationSignal(), ContextCompat.getMainExecutor(requireContext())
        ) { viTri ->
            if (!isAdded) return@getCurrentLocation
            // Không lấy được vị trí mới thì dùng vị trí gần nhất máy còn nhớ
            val diem = viTri ?: nguon.firstNotNullOfOrNull { lm.getLastKnownLocation(it) }
            if (diem == null) {
                bao(R.string.a24_bat_dinh_vi)
            } else {
                diChuyenToi(GeoPoint(diem.latitude, diem.longitude), MUC_DUONG_PHO)
                timTenDuoiGhim()
            }
        }
    }

    // ---------- Vòng đời ----------

    // osmdroid cần biết khi màn hình tạm dừng, chạy lại, bị hủy để dừng tải ảnh bản đồ
    override fun onResume() {
        super.onResume()
        banDo.onResume()
    }

    override fun onPause() {
        super.onPause()
        banDo.onPause()
    }

    override fun onDestroyView() {
        banDo.onDetach()
        super.onDestroyView()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (!::banDo.isInitialized || !datLanDau) return
        val tam = diemTuDong ?: diemDuoiGhim()
        outState.putDouble(VI_DO, tam.latitude)
        outState.putDouble(KINH_DO, tam.longitude)
        outState.putDouble(MUC_PHONG, banDo.zoomLevelDouble)
        outState.putString(TEN, ten)
    }

    private fun bao(@StringRes chuoi: Int) {
        Toast.makeText(requireContext(), chuoi, Toast.LENGTH_SHORT).show()
    }

    private fun dp(soDp: Int): Int = (soDp * resources.displayMetrics.density).roundToInt()

    companion object {
        private const val KHOA_KET_QUA = "khoa_ket_qua"
        private const val NHAN = "nhan"
        private const val VI_DO = "vi_do"
        private const val KINH_DO = "kinh_do"
        private const val TEN = "ten"
        private const val MUC_PHONG = "muc_phong"
        private const val KHOA_MAC_DINH = "a24_vi_tri"

        private const val MUC_CA_NUOC = 5.5
        private const val MUC_DUONG_PHO = 15.0
        private val TAM_VIET_NAM = GeoPoint(16.0, 106.5)
        private val LOCALE_VN = java.util.Locale.forLanguageTag("vi-VN")

        /**
         * Mở A24. Kết quả gửi về bằng setFragmentResult(khoaKetQua, ...), đọc bằng Bundle.thanhViTriChon().
         * viDo, kinhDo bằng 0 là chưa có vị trí (mở ở cả Việt Nam). nhan: chữ trên khối dưới.
         */
        fun newInstance(
            khoaKetQua: String,
            viDo: Double = 0.0,
            kinhDo: Double = 0.0,
            ten: String = "",
            @StringRes nhan: Int = R.string.a24_vi_tri_diem_den
        ) = ChonViTriFragment().apply {
            arguments = bundleOf(
                KHOA_KET_QUA to khoaKetQua, VI_DO to viDo, KINH_DO to kinhDo, TEN to ten, NHAN to nhan
            )
        }
    }
}
