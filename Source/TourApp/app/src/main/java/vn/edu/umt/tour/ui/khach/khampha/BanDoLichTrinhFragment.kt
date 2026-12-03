package vn.edu.umt.tour.ui.khach.khampha

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.color.MaterialColors
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.CopyrightOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.infowindow.InfoWindow
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.Tour
import java.io.File
import kotlin.math.roundToInt

// A22 Bản đồ lịch trình (B8, chức năng khó của module B).
// Đọc tour theo mã A03 gửi sang (KhoTour.kt), ghim các điểm dừng của ngày được chọn lên bản đồ
// OpenStreetMap (thư viện osmdroid, không cần khóa API) và nối chúng theo thứ tự đi.
// Tọa độ điểm dừng do quản trị chọn ở D8 (module D), lưu trong tour.lichTrinh[].diemDung[] trên Firestore.
// Các phép tính (lọc điểm theo ngày, khoảng cách, link chỉ đường) nằm trong BanDo.kt, có unit test.
class BanDoLichTrinhFragment : Fragment() {

    private lateinit var banDo: MapView
    private lateinit var banQuyen: CopyrightOverlay
    private lateinit var ngayCG: ChipGroup
    private lateinit var ngayTV: TextView
    private lateinit var tieuDeTV: TextView
    private lateinit var chuaCoDiemTV: TextView
    private lateinit var diemDungRV: RecyclerView
    private lateinit var chiDuongBtn: Button

    private var tour: Tour? = null                       // null khi chưa đọc xong
    private var ngayChon = 0                             // 0 = cả hành trình, 1, 2, 3… = ngày thứ mấy
    private val diemDangHien = ArrayList<DiemTrenBanDo>() // các điểm của ngày đang chọn
    private val cacGhim = ArrayList<Marker>()            // ghim của từng điểm, cùng thứ tự với diemDangHien

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        // osmdroid cần cấu hình trước khi tạo bản đồ:
        // - userAgentValue: máy chủ bản đồ OpenStreetMap yêu cầu mỗi app tự ghi tên, ở đây dùng tên gói của app
        // - ảnh bản đồ tải về lưu trong thư mục cache của app nên không phải xin quyền bộ nhớ
        val cauHinh = Configuration.getInstance()
        cauHinh.userAgentValue = requireContext().packageName
        cauHinh.osmdroidBasePath = File(requireContext().cacheDir, "osmdroid")
        cauHinh.osmdroidTileCache = File(cauHinh.osmdroidBasePath, "tiles")
        return inflater.inflate(R.layout.fragment_a22_ban_do_lich_trinh, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        banDo = view.findViewById(R.id.banDoMV)
        ngayCG = view.findViewById(R.id.ngayCG)
        ngayTV = view.findViewById(R.id.ngayTV)
        tieuDeTV = view.findViewById(R.id.tieuDeTV)
        chuaCoDiemTV = view.findViewById(R.id.chuaCoDiemTV)
        diemDungRV = view.findViewById(R.id.diemDungRV)
        diemDungRV.layoutManager = LinearLayoutManager(requireContext())
        chiDuongBtn = view.findViewById(R.id.chiDuongBtn)

        // Xoay máy thì giữ ngày đang chọn
        if (savedInstanceState != null) {
            ngayChon = savedInstanceState.getInt(NGAY_CHON)
        }

        // Bản đồ: ảnh từ OpenStreetMap, phóng to thu nhỏ bằng hai ngón tay (ẩn nút +/- vì bị khối dưới che).
        // Dòng "© OpenStreetMap contributors" bắt buộc phải hiện khi dùng bản đồ OSM; đặt ngay trên khối dưới.
        banDo.setTileSource(TileSourceFactory.MAPNIK)
        banDo.setMultiTouchControls(true)
        banDo.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        banDo.minZoomLevel = 4.0
        banQuyen = CopyrightOverlay(requireContext())
        banQuyen.setOffset(dp(8), dp(34))
        banDo.overlays.add(banQuyen)
        xemCaLoTrinh() // chưa có dữ liệu: hiện cả Việt Nam

        // Bản đồ đổi kích thước (lần đầu đo xong, khối dưới dài ra hay ngắn lại khi đổi ngày) thì canh lại cho vừa các điểm
        banDo.addOnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop) {
                xemCaLoTrinh()
            }
        }

        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener { quayLai() }
        view.findViewById<Chip>(R.id.tatCaChip).setOnClickListener { hienNgay(0) }
        view.findViewById<ImageView>(R.id.xemCaIV).setOnClickListener { xemCaLoTrinh() }
        chiDuongBtn.setOnClickListener { moChiDuong() }
        chiDuongBtn.isEnabled = false

        // Đọc tour từ Firestore. Trong lúc chờ: tên ngày để trống, tiêu đề ghi "Đang tải…"
        tieuDeTV.text = getString(R.string.khampha_dang_tai)
        val maTour = requireArguments().getString(MA_TOUR)!!
        KhoTour.layChiTiet(maTour) { tourDoc, _, loi ->
            if (daDong()) return@layChiTiet
            if (loi != null) {
                tieuDeTV.text = ""
                Toast.makeText(requireContext(), R.string.khampha_loi_tai, Toast.LENGTH_LONG).show()
            } else if (tourDoc == null) {
                // Tour đã bị xóa hoặc ẩn: báo rồi quay lại A03
                Toast.makeText(requireContext(), R.string.a03_khong_con_tour, Toast.LENGTH_LONG).show()
                quayLai()
            } else {
                tour = tourDoc
                view.findViewById<TextView>(R.id.tenTourTV).text = tourDoc.ten
                taoChipNgay(tourDoc)
                if (ngayChon > tourDoc.lichTrinh.size) {
                    ngayChon = 0
                }
                ngayCG.check(ngayCG.getChildAt(ngayChon).id)
                hienNgay(ngayChon)
            }
        }
    }

    // Mỗi ngày trong lịch trình một chip "Ngày 1", "Ngày 2"… đặt sau chip "Tất cả".
    // Chip thứ i trong nhóm (đếm từ 0) ứng với ngayChon = i.
    private fun taoChipNgay(tour: Tour) {
        for (i in tour.lichTrinh.indices) {
            val chip = layoutInflater.inflate(R.layout.item_a22_chip_ngay, ngayCG, false) as Chip
            chip.id = View.generateViewId()
            chip.text = getString(R.string.a03_ngay_so, tour.lichTrinh[i].ngay)
            chip.setOnClickListener { hienNgay(i + 1) }
            ngayCG.addView(chip)
        }
    }

    // Hiện một ngày (0 = cả hành trình): khối thông tin phía dưới, ghim và đường đi trên bản đồ
    private fun hienNgay(viTri: Int) {
        val tour = tour ?: return
        ngayChon = viTri
        diemDangHien.clear()
        diemDangHien.addAll(diemDungTheoNgay(tour.lichTrinh, viTri))

        if (viTri == 0) {
            ngayTV.text = getString(R.string.a22_ca_hanh_trinh)
            tieuDeTV.text = getString(R.string.the_mo_ta, tour.tenDiemDen, tour.soNgay, tour.soDem)
        } else {
            val ngay = tour.lichTrinh[viTri - 1]
            ngayTV.text = getString(R.string.a03_ngay_so, ngay.ngay)
            tieuDeTV.text = ngay.tieuDe
        }

        // Danh sách điểm dừng: giờ (xem cả hành trình thì ghi thêm ngày) và khoảng cách tới điểm trước
        val dong = ArrayList<DiemDungMau>()
        for (i in diemDangHien.indices) {
            val diem = diemDangHien[i]
            val chiTiet = ArrayList<String>()
            if (viTri == 0 && diem.gio.isEmpty()) {
                chiTiet.add(getString(R.string.a03_ngay_so, diem.ngay))
            } else if (viTri == 0) {
                chiTiet.add(getString(R.string.a22_ngay_gio, diem.ngay, diem.gio))
            } else if (diem.gio.isNotEmpty()) {
                chiTiet.add(diem.gio)
            }
            if (i > 0) {
                val truoc = diemDangHien[i - 1]
                val km = khoangCachKm(truoc.viDo, truoc.kinhDo, diem.viDo, diem.kinhDo)
                if (km < 1) {
                    chiTiet.add(getString(R.string.a22_cach_duoi_1km))
                } else {
                    chiTiet.add(getString(R.string.a22_cach_km, km.roundToInt()))
                }
            }
            dong.add(DiemDungMau(diem.ten, chiTiet.joinToString(" · ")))
        }
        val adapter = DiemDungAdapter(dong)
        adapter.onDiemClick = { i -> xemMotDiem(i) }
        diemDungRV.adapter = adapter

        // Ngày chưa có điểm nào có tọa độ: báo, và ghi điểm tập trung nếu có
        if (diemDangHien.isEmpty()) {
            var thongBao = getString(R.string.a22_chua_co_diem)
            if (tour.diemTapTrung.ten.isNotEmpty()) {
                thongBao += "\n" + getString(R.string.a22_tap_trung_tai, tour.diemTapTrung.ten)
            }
            chuaCoDiemTV.text = thongBao
            chuaCoDiemTV.visibility = View.VISIBLE
        } else {
            chuaCoDiemTV.visibility = View.GONE
        }
        chiDuongBtn.isEnabled = diemDangHien.isNotEmpty()

        veBanDo(tour)
        xemCaLoTrinh()
    }

    // Vẽ lại bản đồ: đường nối các điểm theo thứ tự đi, rồi ghim từng điểm (ghim vẽ sau nên nằm trên đường).
    // Ngày không có điểm nào thì chỉ ghim điểm tập trung (nếu quản trị đã chọn tọa độ).
    private fun veBanDo(tour: Tour) {
        InfoWindow.closeAllInfoWindowsOn(banDo)
        banDo.overlays.clear()
        banDo.overlays.add(banQuyen)
        cacGhim.clear()

        val mauChinh = MaterialColors.getColor(banDo, androidx.appcompat.R.attr.colorPrimary)
        val mauPhu = MaterialColors.getColor(banDo, com.google.android.material.R.attr.colorTertiary)

        // Đường nối là đường thẳng giữa hai điểm, không phải đường xe chạy (đường thật xem bằng nút Chỉ đường)
        if (diemDangHien.size >= 2) {
            val duong = Polyline(banDo)
            for (diem in diemDangHien) {
                duong.addPoint(GeoPoint(diem.viDo, diem.kinhDo))
            }
            duong.outlinePaint.color = mauChinh
            duong.outlinePaint.strokeWidth = dp(4).toFloat()
            duong.infoWindow = null // bấm vào đường thì không hiện gì
            banDo.overlays.add(duong)
        }

        for (i in diemDangHien.indices) {
            val diem = diemDangHien[i]
            // Bấm ghim thì hiện ô nhỏ ghi "số thứ tự. tên" và giờ
            val ghim = taoGhim(GeoPoint(diem.viDo, diem.kinhDo), mauChinh, "${i + 1}. ${diem.ten}", diem.gio)
            banDo.overlays.add(ghim)
            cacGhim.add(ghim)
        }

        val tapTrung = tour.diemTapTrung
        if (diemDangHien.isEmpty() && coToaDo(tapTrung.viDo, tapTrung.kinhDo)) {
            val ghim = taoGhim(
                GeoPoint(tapTrung.viDo, tapTrung.kinhDo), mauPhu, getString(R.string.a22_diem_tap_trung), tapTrung.ten
            )
            banDo.overlays.add(ghim)
        }
        banDo.invalidate()
    }

    // Một ghim trên bản đồ: hình ic_ghim_ban_do tô màu, đáy nhọn của ghim nằm đúng tọa độ
    private fun taoGhim(viTri: GeoPoint, mau: Int, tieuDe: String, ghiChu: String): Marker {
        val hinh = ContextCompat.getDrawable(requireContext(), R.drawable.ic_ghim_ban_do)!!.mutate()
        hinh.setTint(mau)
        val ghim = Marker(banDo)
        ghim.position = viTri
        ghim.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        ghim.icon = hinh
        ghim.title = tieuDe
        ghim.snippet = ghiChu
        return ghim
    }

    // Đưa bản đồ về vừa khít các điểm đang hiện (nút bốn góc khung cũng gọi hàm này).
    // Chưa có điểm nào thì xem điểm tập trung, không có nữa thì xem cả Việt Nam.
    private fun xemCaLoTrinh() {
        // Bản đồ chưa đo xong kích thước (hoặc quá nhỏ) thì chưa tính được mức phóng to; khi bản đồ đổi
        // kích thước sẽ được gọi lại. Không chặn chỗ này thì zoomToBoundingBox của osmdroid chạy mãi, treo app.
        if (banDo.width < dp(96) || banDo.height < dp(96)) return

        val diem = ArrayList<GeoPoint>()
        for (d in diemDangHien) {
            diem.add(GeoPoint(d.viDo, d.kinhDo))
        }
        val tapTrung = tour?.diemTapTrung
        if (diem.isEmpty() && tapTrung != null && coToaDo(tapTrung.viDo, tapTrung.kinhDo)) {
            diem.add(GeoPoint(tapTrung.viDo, tapTrung.kinhDo))
        }

        if (diem.isEmpty()) {
            banDo.controller.setZoom(5.5)
            banDo.controller.setCenter(GeoPoint(16.0, 106.5))
        } else if (diem.size == 1) {
            banDo.controller.setZoom(14.0)
            banDo.controller.setCenter(diem[0])
        } else {
            // Nới khung lên phía bắc 30% để các điểm trên cùng không bị thanh tên tour và các chip che.
            // Lề quanh khung tối đa 56dp và không quá 1/4 bản đồ, để phần còn lại luôn lớn hơn 0.
            val khung = BoundingBox.fromGeoPoints(diem)
            val cao = khung.latNorth - khung.latSouth
            val khungRong = BoundingBox(khung.latNorth + cao * 0.3, khung.lonEast, khung.latSouth, khung.lonWest)
            val le = minOf(dp(56), banDo.width / 4, banDo.height / 4)
            banDo.zoomToBoundingBox(khungRong, false, le)
        }
    }

    // Bấm một điểm trong danh sách: bay tới điểm đó và mở ô tên của ghim
    private fun xemMotDiem(viTri: Int) {
        if (viTri < 0 || viTri >= cacGhim.size) return
        val ghim = cacGhim[viTri]
        banDo.controller.animateTo(ghim.position, 15.0, 600L)
        ghim.showInfoWindow()
    }

    // Mở Google Maps chỉ đường qua các điểm của ngày đang chọn (máy không có Google Maps thì mở trình duyệt)
    private fun moChiDuong() {
        if (diemDangHien.isEmpty()) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(linkChiDuong(diemDangHien)))
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(requireContext(), R.string.a22_khong_mo_ban_do, Toast.LENGTH_SHORT).show()
        }
    }

    private fun dp(soDp: Int): Int {
        return (soDp * resources.displayMetrics.density).roundToInt()
    }

    // osmdroid cần biết khi màn hình tạm dừng, chạy lại, bị hủy để dừng tải ảnh bản đồ và giải phóng bộ nhớ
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
        outState.putInt(NGAY_CHON, ngayChon)
    }

    companion object {
        private const val MA_TOUR = "ma_tour"
        private const val NGAY_CHON = "ngay_chon"

        // A03 mở màn hình này bằng: BanDoLichTrinhFragment.newInstance(maTour)
        fun newInstance(maTour: String) = BanDoLichTrinhFragment().apply {
            arguments = bundleOf(MA_TOUR to maTour)
        }
    }
}
