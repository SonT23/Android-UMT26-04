package vn.edu.umt.tour.ui.khach.khampha

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import vn.edu.umt.tour.data.local.AppDatabase
import vn.edu.umt.tour.data.local.DaXem
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.Tour
import vn.edu.umt.tour.ui.khach.dattour.DatTourFragment
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// A03 Chi tiết tour (B3): ảnh, tên, giá, lịch trình từng ngày, các đợt khởi hành.
// Nhận mã tour qua newInstance rồi đọc tour và các đợt của tour đó từ Firestore (KhoTour.kt).
class ChiTietTourFragment : Fragment() {

    private var yeuThich = false
    // Thẻ tour (tên, mô tả, giá) để lưu yêu thích và chia sẻ; null khi chưa đọc xong
    private var the: TourMau? = null

    // Ảnh tour và vị trí ảnh đang xem (0 = ảnh đầu tiên)
    private val cacAnh = ArrayList<String>()
    private var anhDangXem = 0

    private val lichTrinh = ArrayList<LichTrinhMau>()
    private val cacDot = ArrayList<DotMau>()
    private lateinit var lichTrinhAdapter: LichTrinhAdapter
    private lateinit var dotAdapter: DotKhoiHanhAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a03_chi_tiet_tour, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Lấy mã tour màn hình trước gửi sang
        val maTour = requireArguments().getString(MA_TOUR)!!

        // Xoay máy thì giữ ảnh đang xem
        if (savedInstanceState != null) {
            anhDangXem = savedInstanceState.getInt(ANH_DANG_XEM)
        }

        // Trong lúc chờ Firestore: hiện "Đang tải…" ở chỗ tên tour, ẩn ô đếm ảnh
        view.findViewById<TextView>(R.id.tenTV).text = getString(R.string.khampha_dang_tai)
        view.findViewById<TextView>(R.id.soAnhTV).visibility = View.GONE

        // Lịch trình từng ngày
        lichTrinhAdapter = LichTrinhAdapter(lichTrinh)
        val lichTrinhRV = view.findViewById<RecyclerView>(R.id.lichTrinhRV)
        lichTrinhRV.layoutManager = LinearLayoutManager(requireContext())
        lichTrinhRV.adapter = lichTrinhAdapter

        // Đợt khởi hành
        dotAdapter = DotKhoiHanhAdapter(cacDot)
        val dotRV = view.findViewById<RecyclerView>(R.id.dotRV)
        dotRV.layoutManager = LinearLayoutManager(requireContext())
        dotRV.adapter = dotAdapter
        // Bấm "Đặt" ở một đợt: khách phải đăng nhập (Firebase Authentication, module A) mới được đặt.
        // Đã đăng nhập thì mở A04 Đặt tour (module C của Thịnh), truyền mã tour và mã đợt;
        // chưa đăng nhập (vào bằng "Xem tour không cần đăng nhập") thì hỏi rồi mở màn hình Đăng nhập.
        dotAdapter.onDatClick = { dot ->
            if (FirebaseAuth.getInstance().currentUser != null) {
                moManHinhCon(DatTourFragment.newInstance(maTour, dot.ma))
            } else {
                hoiDangNhap()
            }
        }

        // Đọc tour và các đợt từ Firestore rồi hiện lên
        KhoTour.layChiTiet(maTour) { tour, dotCuaTour, loi ->
            if (daDong()) return@layChiTiet
            if (loi != null) {
                Toast.makeText(requireContext(), R.string.khampha_loi_tai, Toast.LENGTH_LONG).show()
            } else if (tour == null || dotCuaTour == null) {
                // Tour đã bị xóa hoặc ẩn (vd. mở lại từ danh sách yêu thích, đã xem): báo rồi quay lại
                Toast.makeText(requireContext(), R.string.a03_khong_con_tour, Toast.LENGTH_LONG).show()
                quayLai()
            } else {
                hienTour(view, tour, dotCuaTour)
            }
        }

        // B5 nút tim: đọc trạng thái từ Room khi mở màn hình, bấm thì lưu hoặc xóa trong Room
        val yeuThichIV = view.findViewById<ImageView>(R.id.yeuThichIV)
        val dao = AppDatabase.layDatabase(requireContext()).yeuThichDao()
        viewLifecycleOwner.lifecycleScope.launch {
            yeuThich = dao.daThich(maTour)
            veTim(yeuThichIV)
        }
        yeuThichIV.setOnClickListener {
            val tour = the
            if (tour == null) return@setOnClickListener   // chưa đọc xong thì chưa lưu được
            yeuThich = !yeuThich
            veTim(yeuThichIV)
            tour.yeuThich = yeuThich
            viewLifecycleOwner.lifecycleScope.launch { luuYeuThich(dao, tour) }
        }

        // B7 Chia sẻ tour: gửi tên, nơi đi, giá cho app khác (Zalo, Messenger, Gmail…)
        view.findViewById<ImageView>(R.id.chiaSeIV).setOnClickListener {
            val tour = the
            if (tour == null) return@setOnClickListener
            val noiDung = getString(R.string.a03_noi_dung_chia_se, tour.ten, tour.moTa, tour.gia)
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "text/plain"
            intent.putExtra(Intent.EXTRA_SUBJECT, tour.ten)
            intent.putExtra(Intent.EXTRA_TEXT, noiDung)
            // createChooser luôn hiện bảng chọn app, kể cả khi người dùng đã đặt app mặc định
            startActivity(Intent.createChooser(intent, getString(R.string.a03_chia_se_qua)))
        }

        // Mở A22 Bản đồ lịch trình của tour này
        view.findViewById<Button>(R.id.banDoBtn).setOnClickListener {
            moManHinhCon(BanDoLichTrinhFragment.newInstance(maTour))
        }

        // Nút quay lại: về màn hình trước (A01, A02 hoặc A21)
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener { quayLai() }
    }

    // Hiện tour vừa đọc: tên, giá, lịch trình, các đợt còn đặt được; ghi vào lịch sử đã xem
    private fun hienTour(view: View, tour: Tour, dotCuaTour: List<DotKhoiHanh>) {
        val theTour = taoTheTour(requireContext(), tour, dotCuaTour)
        theTour.yeuThich = yeuThich
        the = theTour

        view.findViewById<TextView>(R.id.tenTV).text = tour.ten
        view.findViewById<TextView>(R.id.diaDiemTV).text =
            getString(R.string.the_mo_ta, tour.tenDiemDen, tour.soNgay, tour.soDem)
        view.findViewById<TextView>(R.id.giaTV).text = theTour.gia
        // Ảnh tour (D6 của quản trị): hiện ảnh đang xem (xoay máy vẫn giữ), chạm ảnh để sang ảnh tiếp theo.
        // Chưa có ảnh thì giữ hình giữ chỗ và ẩn ô đếm ảnh.
        cacAnh.clear()
        cacAnh.addAll(cacAnhHopLe(tour.anh))
        if (anhDangXem >= cacAnh.size) {
            anhDangXem = 0
        }
        hienAnhDangXem(view)
        view.findViewById<ImageView>(R.id.anhTourIV).setOnClickListener {
            if (cacAnh.size > 1) {
                anhDangXem = (anhDangXem + 1) % cacAnh.size
                hienAnhDangXem(view)
            }
        }

        // B6: ghi tour này vào bảng da_xem (xem lại thì cập nhật thời điểm), chỉ giữ 20 tour mới nhất
        val daXemDao = AppDatabase.layDatabase(requireContext()).daXemDao()
        viewLifecycleOwner.lifecycleScope.launch {
            daXemDao.them(DaXem(tour.id, tour.ten, System.currentTimeMillis()))
            daXemDao.chiGiu20()
        }

        // Lịch trình: mỗi phần tử trong lichTrinh của tour là một ngày
        lichTrinh.clear()
        for (ngay in tour.lichTrinh) {
            lichTrinh.add(LichTrinhMau(getString(R.string.a03_ngay_so, ngay.ngay), ngay.tieuDe, ngay.moTa))
        }
        lichTrinhAdapter.notifyDataSetChanged()

        // Đợt khởi hành: chỉ các đợt đang mở, chưa khởi hành, ngày gần nhất trước
        cacDot.clear()
        val ngayThang = SimpleDateFormat("dd/MM", Locale.getDefault())
        for (dot in dotSapToi(tour.id, dotCuaTour)) {
            val ngay = getString(R.string.a03_ngay_dot, ngayThang.format(Date(dot.ngayDi)), dinhDangNgay(dot.ngayVe))
            val gia = getString(R.string.a03_gia_dot, dinhDangTien(dot.giaNguoiLon), dinhDangTien(dot.giaTreEm))
            cacDot.add(DotMau(dot.id, ngay, gia, choConLai(dot)))
        }
        dotAdapter.notifyDataSetChanged()
        view.findViewById<TextView>(R.id.chuaCoDotTV).visibility =
            if (cacDot.isEmpty()) View.VISIBLE else View.GONE
    }

    // Chưa đăng nhập mà bấm Đặt: báo cần đăng nhập. Chọn "Đăng nhập" thì mở AuthActivity (A06)
    // và đóng phần khách đang xem, giống nút Đăng nhập ở A10. Đăng nhập xong A06 tự mở lại
    // phần khách; nếu không đóng phần cũ thì sẽ có hai phần khách chồng lên nhau.
    private fun hoiDangNhap() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.a03_can_dang_nhap_tieu_de)
            .setMessage(R.string.a03_can_dang_nhap)
            .setNegativeButton(R.string.a03_huy, null)
            .setPositiveButton(R.string.a03_dang_nhap) { _, _ ->
                val intent = Intent(requireContext(), AuthActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .show()
    }

    // Hiện ảnh thứ anhDangXem và ô đếm "2/3". Không có ảnh thì ẩn cả hai, lộ hình giữ chỗ bên dưới.
    private fun hienAnhDangXem(view: View) {
        val anhTourIV = view.findViewById<ImageView>(R.id.anhTourIV)
        val soAnhTV = view.findViewById<TextView>(R.id.soAnhTV)
        if (cacAnh.isEmpty()) {
            hienAnhTour(anhTourIV, "", ANH_LON)
            soAnhTV.visibility = View.GONE
        } else {
            hienAnhTour(anhTourIV, cacAnh[anhDangXem], ANH_LON)
            soAnhTV.text = getString(R.string.a03_so_anh, anhDangXem + 1, cacAnh.size)
            soAnhTV.visibility = View.VISIBLE
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(ANH_DANG_XEM, anhDangXem)
    }

    // Tim đầy khi đã thích, tim rỗng khi chưa
    private fun veTim(yeuThichIV: ImageView) {
        if (yeuThich) {
            yeuThichIV.setImageResource(R.drawable.ic_favorite)
        } else {
            yeuThichIV.setImageResource(R.drawable.ic_favorite_border)
        }
    }

    companion object {
        private const val MA_TOUR = "ma_tour"
        private const val ANH_DANG_XEM = "anh_dang_xem"

        // Màn hình khác mở A03 bằng: ChiTietTourFragment.newInstance(maTour)
        fun newInstance(maTour: String) = ChiTietTourFragment().apply {
            arguments = bundleOf(MA_TOUR to maTour)
        }
    }
}
