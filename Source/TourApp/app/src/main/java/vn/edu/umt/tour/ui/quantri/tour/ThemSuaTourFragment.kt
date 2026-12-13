package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.AnhTour
import vn.edu.umt.tour.data.local.NhapTour
import vn.edu.umt.tour.model.DiemDen
import vn.edu.umt.tour.model.DiemTapTrung
import vn.edu.umt.tour.model.NgayLichTrinh
import vn.edu.umt.tour.model.Tour
import java.util.Collections

/**
 * Dữ liệu của A14 cần giữ khi xoay máy (Fragment bị tạo lại, ViewModel thì không):
 * tour gốc đọc từ Firestore, danh sách điểm đến cho Spinner, lịch trình đang soạn, ảnh (D6), điểm tập trung (D8).
 * Các ô nhập và công tắc tự giữ giá trị khi xoay máy nên không cần để ở đây.
 */
class ThemSuaTourViewModel : ViewModel() {
    var daNap = false
    var tourGoc: Tour? = null
    var dsDiemDen: List<DiemDen> = emptyList()
    val ngay = ArrayList<NgayMau>()
    var diemTapTrung = DiemTapTrung()
    val anh = ArrayList<String>() // chuỗi ảnh đã nén (AnhTour), ảnh đầu là ảnh đại diện

    // D7: form ngay sau khi nạp (JSON), bản nháp đang dùng, đã lưu xong chưa
    var banGoc: String? = null
    var jsonNhap: String? = null
    var nhapLuc = 0L        // thời điểm lưu bản nháp đang hiện; 0 là không có bản nháp
    var choGui = false      // bản nháp đã bấm Lưu lúc mất mạng, chờ WorkManager gửi
    var daLuuXong = false
}

// A14 Thêm, sửa tour: ảnh, thông tin tour, hai công tắc, lịch trình nhiều ngày.
// D3: mở bằng newInstance(maTour); mã null là thêm mới. Đọc tour và điểm đến từ Firestore, Lưu ghi lên Firestore.
// D5 Lịch trình: thêm ngày, sửa tiêu đề ngày, xóa ngày (đánh số lại), kéo thả đổi thứ tự.
// D8: điểm tập trung chọn trên bản đồ (A24); điểm dừng từng ngày sửa ở A14 Điểm dừng (menu của ngày).
// D6: ảnh tour chụp bằng CameraX (ChupAnhFragment) hoặc chọn trong máy, nén nhỏ rồi lưu cùng tour.
// D7: rời màn hình khi còn sửa dở thì lưu nháp vào Room (bảng nhap_tour), mở lại thì khôi phục;
// bấm Lưu lúc mất mạng thì lưu nháp và hẹn WorkManager gửi khi có mạng lại (KhoNhapTour).
class ThemSuaTourFragment : Fragment() {

    private val vm: ThemSuaTourViewModel by viewModels()

    // Lịch trình đang soạn nằm trong ViewModel để xoay máy không mất
    private val ngay get() = vm.ngay
    private var adapter: NgayAdapter? = null
    private val tenDiemDen = ArrayList<String>()
    private var diemDenAdapter: ArrayAdapter<String>? = null

    // D6: chọn ảnh trong máy bằng Photo Picker của Android (không phải xin quyền đọc bộ nhớ)
    private val chonAnh = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@registerForActivityResult
        lifecycleScope.launch {
            val ctx = requireContext().applicationContext
            val chuoi = withContext(Dispatchers.Default) { AnhTour.docTuUri(ctx, uri)?.let { AnhTour.nen(it) } }
            if (chuoi == null) {
                Toast.makeText(ctx, R.string.a14_khong_doc_anh, Toast.LENGTH_SHORT).show()
            } else {
                themAnh(chuoi)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // D6: ảnh vừa chụp ở ChupAnhFragment
        setFragmentResultListener(KQ_ANH) { _, b -> b.getString(ChupAnhFragment.ANH)?.let { themAnh(it) } }
        // D8: kết quả của A24 (điểm tập trung) và của A14 Điểm dừng. Nghe theo vòng đời Fragment
        // (không phải của view) vì khi mở hai màn hình đó, view của A14 bị hủy rồi tạo lại.
        setFragmentResultListener(KQ_TAP_TRUNG) { _, b ->
            val chon = b.thanhViTriChon()
            vm.diemTapTrung = DiemTapTrung(chon.ten, chon.viDo, chon.kinhDo)
            view?.let { hienTapTrung(it) }
        }
        setFragmentResultListener(DiemDungFragment.KQ_DIEM_DUNG) { _, b ->
            val viTri = b.getInt(DiemDungFragment.VI_TRI_NGAY)
            if (viTri in ngay.indices) {
                ngay[viTri].diemDung = bundleThanhDiemDung(b)
                adapter?.notifyItemChanged(viTri)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a14_them_sua_tour, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val maTour = arguments?.getString(MA_TOUR)
        val tenTIL = view.findViewById<TextInputLayout>(R.id.tenTIL)
        val tenET = view.findViewById<TextInputEditText>(R.id.tenET)
        val soNgayTIL = view.findViewById<TextInputLayout>(R.id.soNgayTIL)
        val soNgayET = view.findViewById<TextInputEditText>(R.id.soNgayET)
        val soDemTIL = view.findViewById<TextInputLayout>(R.id.soDemTIL)
        val soDemET = view.findViewById<TextInputEditText>(R.id.soDemET)
        val noiBatSW = view.findViewById<MaterialSwitch>(R.id.noiBatSW)
        val hienSW = view.findViewById<MaterialSwitch>(R.id.hienSW)
        val luuTV = view.findViewById<TextView>(R.id.luuTV)

        view.findViewById<TextView>(R.id.tieuDeTV)
            .setText(if (maTour == null) R.string.a14_them_tieu_de else R.string.a14_tieu_de)
        // D7: dải báo bản nháp (ẩn khi không có nháp)
        hienDaiNhap(view)

        // Spinner điểm đến: tên các điểm đến trên Firestore (A12)
        val diemDenAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, tenDiemDen)
        diemDenAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        this.diemDenAdapter = diemDenAdapter
        val diemDenSP = view.findViewById<Spinner>(R.id.diemDenSP)
        diemDenSP.adapter = diemDenAdapter

        // Lịch trình
        val adapter = NgayAdapter(ngay)
        val ngayRV = view.findViewById<RecyclerView>(R.id.ngayRV)
        ngayRV.layoutManager = LinearLayoutManager(requireContext())
        ngayRV.adapter = adapter
        this.adapter = adapter

        // Nút tùy chọn của ngày: menu Sửa / Xóa
        adapter.onTuyChonClick = { nut, viTri ->
            val menu = PopupMenu(requireContext(), nut)
            menu.menuInflater.inflate(R.menu.menu_a14_ngay, menu.menu)
            menu.setOnMenuItemClickListener { muc ->
                when (muc.itemId) {
                    R.id.suaNgayMenu -> suaNgay(viTri)
                    R.id.diemDungMenu -> {
                        val mot = ngay[viTri]
                        moManHinhD(DiemDungFragment.newInstance(viTri, mot.thuTu, mot.tieuDe, mot.diemDung))
                    }
                    R.id.xoaNgayMenu -> hoiXoaNgay(viTri)
                }
                true
            }
            menu.show()
        }

        // Kéo thả đổi thứ tự: chạm giữ biểu tượng kéo ở đầu dòng rồi kéo lên, xuống
        val keoTha = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val tu = viewHolder.bindingAdapterPosition
                val den = target.bindingAdapterPosition
                if (tu == RecyclerView.NO_POSITION || den == RecyclerView.NO_POSITION) return false
                Collections.swap(ngay, tu, den)
                adapter.notifyItemMoved(tu, den)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // Không dùng vuốt ngang
            }

            // Chỉ kéo khi chạm biểu tượng kéo, không kéo bằng cách giữ lâu cả dòng
            override fun isLongPressDragEnabled(): Boolean = false

            // Thả tay: đánh số lại cả lịch trình theo thứ tự mới
            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                danhSoLai(0)
                recyclerView.post { adapter.notifyItemRangeChanged(0, ngay.size) }
            }
        })
        keoTha.attachToRecyclerView(ngayRV)
        adapter.onBatDauKeo = { viewHolder -> keoTha.startDrag(viewHolder) }

        // Thêm ngày: thêm một phần tử vào cuối danh sách rồi báo adapter có dòng mới
        view.findViewById<Button>(R.id.themNgayBtn).setOnClickListener {
            ngay.add(NgayMau(ngay.size + 1, getString(R.string.a14_ngay_moi)))
            adapter.notifyItemInserted(ngay.size - 1)
        }

        // D8 Điểm tập trung: mở A24 ở điểm đã chọn; chưa chọn thì mở ở điểm đến đang chọn trong Spinner
        hienTapTrung(view)
        // Bấm vào tên điểm tập trung (đã chọn vị trí) để sửa tên, ví dụ tên Geocoder trả về quá dài
        view.findViewById<TextView>(R.id.tapTrungTenTV).setOnClickListener {
            if (daCoToaDo(vm.diemTapTrung.viDo, vm.diemTapTrung.kinhDo)) suaTenTapTrung()
        }
        view.findViewById<Button>(R.id.chonTapTrungBtn).setOnClickListener {
            val dt = vm.diemTapTrung
            val diemDen = vm.dsDiemDen.getOrNull(diemDenSP.selectedItemPosition)
            val moO = if (daCoToaDo(dt.viDo, dt.kinhDo) || diemDen == null) {
                ChonViTriFragment.newInstance(KQ_TAP_TRUNG, dt.viDo, dt.kinhDo, dt.ten, R.string.a24_vi_tri_tap_trung)
            } else {
                ChonViTriFragment.newInstance(KQ_TAP_TRUNG, diemDen.viDo, diemDen.kinhDo, "", R.string.a24_vi_tri_tap_trung)
            }
            moManHinhD(moO)
        }

        // D6 Thêm ảnh: chụp bằng camera hoặc chọn trong máy, tối đa AnhTour.SO_ANH_TOI_DA ảnh
        hienAnh(view)
        view.findViewById<LinearLayout>(R.id.themAnhLL).setOnClickListener { hoiThemAnh() }

        // Lưu: tên không trống, số ngày từ 1, số đêm không lớn hơn số ngày, đã có điểm đến để chọn
        luuTV.setOnClickListener {
            if (!vm.daNap) return@setOnClickListener
            val ten = tenET.text.toString().trim()
            // toIntOrNull trả về null khi ô trống, khi đó coi như 0
            val soNgay = soNgayET.text.toString().toIntOrNull() ?: 0
            val soDem = soDemET.text.toString().toIntOrNull() ?: 0
            var hopLe = true

            if (ten.isEmpty()) {
                tenTIL.error = getString(R.string.a14_loi_ten)
                hopLe = false
            } else {
                tenTIL.error = null
            }

            if (soNgay < 1) {
                soNgayTIL.error = getString(R.string.a14_loi_so_ngay)
                hopLe = false
            } else {
                soNgayTIL.error = null
            }

            if (soDem > soNgay) {
                soDemTIL.error = getString(R.string.a14_loi_so_dem)
                hopLe = false
            } else {
                soDemTIL.error = null
            }

            val diem = vm.dsDiemDen.getOrNull(diemDenSP.selectedItemPosition)
            if (diem == null) {
                Toast.makeText(requireContext(), R.string.a14_chua_co_diem_den, Toast.LENGTH_LONG).show()
                hopLe = false
            }

            // D7: mất mạng thì lưu nháp, hẹn gửi khi có mạng lại (dải báo hiện ngay trên màn hình)
            if (hopLe && diem != null && !KhoNhapTour.coMang(requireContext())) {
                luuNhap(view, choGui = true)
                KhoNhapTour.henGui(requireContext())
                Toast.makeText(requireContext(), R.string.a14_da_luu_nhap, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (hopLe && diem != null) {
                // Sửa: giữ các trường A14 không có (giá, mô tả) bằng copy từ tour gốc
                val goc = vm.tourGoc ?: Tour()
                val tour = goc.copy(
                    ten = ten,
                    maDiemDen = diem.id,
                    tenDiemDen = diem.ten,
                    soNgay = soNgay.toLong(),
                    soDem = soDem.toLong(),
                    noiBat = noiBatSW.isChecked,
                    hienThi = hienSW.isChecked,
                    anh = vm.anh.toList(),
                    diemTapTrung = vm.diemTapTrung,
                    lichTrinh = ngay.map { it.thanhNgayLichTrinh() }
                )
                luuTV.isEnabled = false
                KhoQuanTriTour.luuTour(tour) { maDaLuu, loi ->
                    if (!isAdded) return@luuTour
                    if (maDaLuu == null) {
                        luuTV.isEnabled = true
                        Toast.makeText(requireContext(), getString(R.string.d_loi_ghi, loi?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
                    } else {
                        // Đã lên Firestore: bỏ bản nháp (nếu có), không lưu nháp khi rời màn hình
                        vm.daLuuXong = true
                        KhoNhapTour.xoa(requireContext(), khoaNhap(maTour))
                        Toast.makeText(requireContext(), getString(R.string.a14_da_luu, ten), Toast.LENGTH_SHORT).show()
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        }

        // Đọc dữ liệu một lần. Xoay máy thì ViewModel đã có sẵn, chỉ đổ lại vào Spinner;
        // các ô nhập, công tắc và lựa chọn của Spinner tự giữ giá trị người dùng đang sửa.
        fun napTuFirestore() {
            luuTV.isEnabled = false
            KhoQuanTriTour.layDiemDen { dsDiem, loiDiem ->
                if (!isAdded) return@layDiemDen
                if (dsDiem == null) {
                    Toast.makeText(requireContext(), getString(R.string.d_loi_doc, loiDiem?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
                    return@layDiemDen
                }
                vm.dsDiemDen = dsDiem
                if (maTour == null) {
                    // Tour mới: lịch trình có sẵn Ngày 1, hiện cho khách, chưa nổi bật
                    // (layout để cả hai công tắc bật như ảnh thiết kế nên phải đặt lại ở đây)
                    // Đặt lại cả form (cần khi bỏ bản nháp của tour mới rồi nạp lại)
                    dienForm(view, BanNhap(lichTrinh = listOf(NgayLichTrinh(1, getString(R.string.a14_ngay_moi)))))
                    noiBatSW.isChecked = false
                    hienSW.isChecked = true
                    doDiemDenVaoSpinner()
                    vm.daNap = true
                    luuTV.isEnabled = true
                    sauKhiNap(view, maTour)
                    return@layDiemDen
                }
                KhoQuanTriTour.layTour(maTour) { tour, loiTour ->
                    if (!isAdded) return@layTour
                    if (tour == null) {
                        val thongBao = if (loiTour == null) getString(R.string.d_khong_con)
                        else getString(R.string.d_loi_doc, loiTour.localizedMessage ?: "")
                        Toast.makeText(requireContext(), thongBao, Toast.LENGTH_LONG).show()
                        requireActivity().onBackPressedDispatcher.onBackPressed()
                        return@layTour
                    }
                    vm.tourGoc = tour
                    vm.diemTapTrung = tour.diemTapTrung
                    hienTapTrung(view)
                    vm.anh.clear()
                    vm.anh.addAll(tour.anh.filter { AnhTour.laAnhNen(it) })
                    hienAnh(view)
                    ngay.clear()
                    ngay.addAll(tour.lichTrinh.sortedBy { it.ngay }.map { it.thanhNgayMau() })
                    adapter?.notifyDataSetChanged()
                    // Điểm đến của tour đã bị xóa thì vẫn thêm vào Spinner để không chọn nhầm
                    if (vm.dsDiemDen.none { it.id == tour.maDiemDen }) {
                        vm.dsDiemDen = vm.dsDiemDen + DiemDen(id = tour.maDiemDen, ten = tour.tenDiemDen)
                    }
                    doDiemDenVaoSpinner()
                    tenET.setText(tour.ten)
                    soNgayET.setText(tour.soNgay.toString())
                    soDemET.setText(tour.soDem.toString())
                    noiBatSW.isChecked = tour.noiBat
                    hienSW.isChecked = tour.hienThi
                    diemDenSP.setSelection(vm.dsDiemDen.indexOfFirst { it.id == tour.maDiemDen })
                    vm.daNap = true
                    luuTV.isEnabled = true
                    sauKhiNap(view, maTour)
                }
            }
        }
        if (vm.daNap) doDiemDenVaoSpinner() else napTuFirestore()

        // D7: chạm dải báo bản nháp (chưa gửi) để bỏ nháp và đọc lại dữ liệu trên Firestore
        view.findViewById<TextView>(R.id.luuNhapTV).setOnClickListener {
            if (vm.nhapLuc == 0L || vm.choGui) return@setOnClickListener
            MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.a14_bo_nhap_hoi)
                .setMessage(R.string.a14_bo_nhap_giai_thich)
                .setNegativeButton(R.string.a14_huy, null)
                .setPositiveButton(R.string.a14_bo_nhap) { _, _ ->
                    KhoNhapTour.xoa(requireContext(), khoaNhap(maTour))
                    vm.nhapLuc = 0L
                    vm.jsonNhap = null
                    vm.daNap = false
                    hienDaiNhap(view)
                    napTuFirestore()
                }
                .show()
        }

        // Quay lại: như bấm nút Back của máy (README, mục "Nút Quay lại")
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    companion object {
        // Khóa trong arguments: mã tour đang sửa, null là thêm mới
        const val MA_TOUR = "ma_tour"
        private const val KQ_TAP_TRUNG = "a14_tap_trung"
        private const val KQ_ANH = "a14_anh"

        fun newInstance(maTour: String?) = ThemSuaTourFragment().apply {
            arguments = Bundle().apply { putString(MA_TOUR, maTour) }
        }
    }

    // D7: rời màn hình (Back, mở màn hình khác, tắt app) khi form khác lúc mở thì lưu nháp
    override fun onStop() {
        super.onStop()
        val v = view ?: return
        if (!vm.daNap || vm.daLuuXong) return
        val json = docForm(v).thanhJson()
        if (json == vm.banGoc || json == vm.jsonNhap) return
        luuNhap(v, vm.choGui)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        adapter = null
        diemDenAdapter = null
    }

    // ---------- D7 Nháp ----------

    private fun doDiemDenVaoSpinner() {
        tenDiemDen.clear()
        tenDiemDen.addAll(vm.dsDiemDen.map { it.ten })
        diemDenAdapter?.notifyDataSetChanged()
    }

    /** Đọc cả form hiện tại thành bản nháp */
    private fun docForm(view: View): BanNhap {
        val diem = vm.dsDiemDen.getOrNull(view.findViewById<Spinner>(R.id.diemDenSP).selectedItemPosition)
        return BanNhap(
            ten = view.findViewById<TextInputEditText>(R.id.tenET).text.toString(),
            maDiemDen = diem?.id.orEmpty(),
            tenDiemDen = diem?.ten.orEmpty(),
            soNgay = view.findViewById<TextInputEditText>(R.id.soNgayET).text.toString(),
            soDem = view.findViewById<TextInputEditText>(R.id.soDemET).text.toString(),
            noiBat = view.findViewById<MaterialSwitch>(R.id.noiBatSW).isChecked,
            hienThi = view.findViewById<MaterialSwitch>(R.id.hienSW).isChecked,
            anh = vm.anh.toList(),
            diemTapTrung = vm.diemTapTrung,
            lichTrinh = ngay.map { it.thanhNgayLichTrinh() }
        )
    }

    /** Đổ bản nháp vào form */
    private fun dienForm(view: View, bn: BanNhap) {
        view.findViewById<TextInputEditText>(R.id.tenET).setText(bn.ten)
        view.findViewById<TextInputEditText>(R.id.soNgayET).setText(bn.soNgay)
        view.findViewById<TextInputEditText>(R.id.soDemET).setText(bn.soDem)
        view.findViewById<MaterialSwitch>(R.id.noiBatSW).isChecked = bn.noiBat
        view.findViewById<MaterialSwitch>(R.id.hienSW).isChecked = bn.hienThi
        if (bn.maDiemDen.isNotEmpty() && vm.dsDiemDen.none { it.id == bn.maDiemDen }) {
            vm.dsDiemDen = vm.dsDiemDen + DiemDen(id = bn.maDiemDen, ten = bn.tenDiemDen)
        }
        doDiemDenVaoSpinner()
        // Chưa có điểm đến trong bản nháp (tour mới) thì chọn sẵn mục đầu, để form gốc và form lúc rời
        // màn hình giống nhau (Spinner tự chọn mục đầu sau khi vẽ, nếu không chọn trước sẽ bị coi là đã sửa)
        val viTri = vm.dsDiemDen.indexOfFirst { it.id == bn.maDiemDen }
        if (viTri >= 0) {
            view.findViewById<Spinner>(R.id.diemDenSP).setSelection(viTri)
        } else if (vm.dsDiemDen.isNotEmpty()) {
            view.findViewById<Spinner>(R.id.diemDenSP).setSelection(0)
        }
        vm.anh.clear()
        vm.anh.addAll(bn.anh)
        hienAnh(view)
        vm.diemTapTrung = bn.diemTapTrung
        hienTapTrung(view)
        ngay.clear()
        ngay.addAll(bn.lichTrinh.map { it.thanhNgayMau() })
        adapter?.notifyDataSetChanged()
    }

    /** Nạp xong từ Firestore: nhớ form gốc, rồi xem trong Room có bản nháp của tour này không */
    private fun sauKhiNap(view: View, maTour: String?) {
        vm.banGoc = docForm(view).thanhJson()
        viewLifecycleOwner.lifecycleScope.launch {
            val nhap = KhoNhapTour.lay(requireContext(), khoaNhap(maTour)) ?: return@launch
            val bn = banNhapTuJson(nhap.duLieu) ?: return@launch
            dienForm(view, bn)
            vm.jsonNhap = nhap.duLieu
            vm.nhapLuc = nhap.luuLuc
            vm.choGui = nhap.choGui
            hienDaiNhap(view)
        }
    }

    private fun luuNhap(view: View, choGui: Boolean) {
        val bn = docForm(view)
        val json = bn.thanhJson()
        val luc = System.currentTimeMillis()
        val maTour = arguments?.getString(MA_TOUR)
        KhoNhapTour.luu(requireContext(), NhapTour(khoaNhap(maTour), bn.ten, json, choGui, luc))
        vm.jsonNhap = json
        vm.nhapLuc = luc
        vm.choGui = choGui
        hienDaiNhap(view)
    }

    // Dải báo: chờ gửi khi có mạng, hoặc đang mở bản nháp chưa lưu (chạm để bỏ)
    private fun hienDaiNhap(view: View) {
        val dai = view.findViewById<TextView>(R.id.luuNhapTV)
        if (vm.nhapLuc == 0L) {
            dai.visibility = View.GONE
            return
        }
        val gio = java.text.SimpleDateFormat("HH:mm dd/MM", java.util.Locale.forLanguageTag("vi-VN"))
            .format(java.util.Date(vm.nhapLuc))
        dai.text = getString(if (vm.choGui) R.string.a14_nhap_cho_gui else R.string.a14_nhap_chua_luu, gio)
        dai.visibility = View.VISIBLE
    }

    // ---------- D6 Ảnh tour ----------

    private fun hoiThemAnh() {
        if (vm.anh.size >= AnhTour.SO_ANH_TOI_DA) {
            Toast.makeText(requireContext(), getString(R.string.a14_toi_da_anh, AnhTour.SO_ANH_TOI_DA), Toast.LENGTH_LONG).show()
            return
        }
        val cachThem = arrayOf(getString(R.string.a14_chup_anh), getString(R.string.a14_chon_tu_may))
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.a14_them_anh_tu)
            .setItems(cachThem) { _, i ->
                if (i == 0) {
                    moManHinhD(ChupAnhFragment.newInstance(KQ_ANH))
                } else {
                    chonAnh.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
            .show()
    }

    private fun themAnh(chuoi: String) {
        if (vm.anh.size >= AnhTour.SO_ANH_TOI_DA) return
        vm.anh.add(chuoi)
        view?.let { hienAnh(it) }
    }

    // Vẽ lại hàng ảnh: mỗi ảnh một ô 72dp, ảnh đầu có chữ "Đại diện"; bấm ô thì mở menu
    private fun hienAnh(view: View) {
        val hang = view.findViewById<LinearLayout>(R.id.anhLL)
        hang.removeAllViews()
        for ((i, chuoi) in vm.anh.withIndex()) {
            val o = layoutInflater.inflate(R.layout.item_a14_anh, hang, false)
            val anhIV = o.findViewById<ImageView>(R.id.anhIV)
            anhIV.setImageBitmap(AnhTour.giaiMa(chuoi))
            anhIV.clipToOutline = true // bo góc theo nền bg_anh_trong
            o.findViewById<View>(R.id.daiDienTV).visibility = if (i == 0) View.VISIBLE else View.GONE
            o.setOnClickListener { nut -> menuAnh(nut, i) }
            hang.addView(o)
        }
        view.findViewById<LinearLayout>(R.id.themAnhLL).visibility =
            if (vm.anh.size >= AnhTour.SO_ANH_TOI_DA) View.GONE else View.VISIBLE
    }

    private fun menuAnh(nut: View, viTri: Int) {
        val menu = PopupMenu(requireContext(), nut)
        if (viTri > 0) menu.menu.add(0, 1, 0, R.string.a14_dat_dai_dien)
        menu.menu.add(0, 2, 1, R.string.a14_xoa_anh)
        menu.setOnMenuItemClickListener { muc ->
            if (viTri !in vm.anh.indices) return@setOnMenuItemClickListener true
            if (muc.itemId == 1) {
                vm.anh.add(0, vm.anh.removeAt(viTri))
            } else {
                vm.anh.removeAt(viTri)
                Toast.makeText(requireContext(), R.string.a14_da_xoa_anh, Toast.LENGTH_SHORT).show()
            }
            view?.let { hienAnh(it) }
            true
        }
        menu.show()
    }

    // D8: tên và tọa độ điểm tập trung; chưa chọn thì hiện "Chưa chọn điểm tập trung"
    private fun hienTapTrung(view: View) {
        val dt = vm.diemTapTrung
        val toaDo = chuoiToaDo(dt.viDo, dt.kinhDo)
        val tenTV = view.findViewById<TextView>(R.id.tapTrungTenTV)
        val toaDoTV = view.findViewById<TextView>(R.id.tapTrungToaDoTV)
        tenTV.text = when {
            toaDo == null -> getString(R.string.a14_chua_chon_tap_trung)
            dt.ten.isEmpty() -> getString(R.string.a24_chua_co_ten)
            else -> dt.ten
        }
        toaDoTV.text = toaDo
        toaDoTV.visibility = if (toaDo == null) View.GONE else View.VISIBLE
    }

    // D8: hộp thoại sửa tên điểm tập trung (dùng lại layout của điểm dừng, ẩn ô giờ)
    private fun suaTenTapTrung() {
        val noiDung = layoutInflater.inflate(R.layout.dialog_a14_diem_dung, null)
        noiDung.findViewById<View>(R.id.gioTIL).visibility = View.GONE
        val tenTIL = noiDung.findViewById<TextInputLayout>(R.id.tenTIL)
        val tenET = noiDung.findViewById<TextInputEditText>(R.id.tenET)
        tenTIL.hint = getString(R.string.a14_ten_tap_trung)
        tenET.setText(vm.diemTapTrung.ten)
        tenET.setSelection(vm.diemTapTrung.ten.length)
        val hopThoai = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.a14_ten_tap_trung)
            .setView(noiDung)
            .setNegativeButton(R.string.a14_huy, null)
            .setPositiveButton(R.string.a14_luu_ngay, null)
            .show()
        hopThoai.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val ten = tenET.text.toString().trim()
            if (ten.isEmpty()) {
                tenTIL.error = getString(R.string.a14dd_loi_ten)
                return@setOnClickListener
            }
            vm.diemTapTrung = vm.diemTapTrung.copy(ten = ten)
            view?.let { hienTapTrung(it) }
            hopThoai.dismiss()
        }
    }

    // Đánh số lại thuTu từ vị trí tuViTri tới cuối danh sách (ngày đầu là 1)
    private fun danhSoLai(tuViTri: Int) {
        for (i in tuViTri until ngay.size) {
            ngay[i].thuTu = i + 1
        }
    }

    // Sửa: hộp thoại có ô nhập tiêu đề, điền sẵn tiêu đề cũ
    private fun suaNgay(viTri: Int) {
        val mot = ngay[viTri]
        val noiDung = layoutInflater.inflate(R.layout.dialog_a14_sua_ngay, null)
        val tieuDeTIL = noiDung.findViewById<TextInputLayout>(R.id.tieuDeTIL)
        val tieuDeET = noiDung.findViewById<TextInputEditText>(R.id.tieuDeET)
        tieuDeET.setText(mot.tieuDe)
        tieuDeET.setSelection(mot.tieuDe.length)

        val hopThoai = MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.a14_sua_ngay, mot.thuTu))
            .setView(noiDung)
            .setNegativeButton(R.string.a14_huy, null)
            .setPositiveButton(R.string.a14_luu_ngay, null)
            .show()

        // Gắn xử lý nút Lưu sau khi show() để tiêu đề trống thì báo lỗi mà không đóng hộp thoại
        hopThoai.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val tieuDe = tieuDeET.text.toString().trim()
            if (tieuDe.isEmpty()) {
                tieuDeTIL.error = getString(R.string.a14_loi_tieu_de_ngay)
            } else {
                mot.tieuDe = tieuDe
                adapter?.notifyItemChanged(ngay.indexOf(mot))
                hopThoai.dismiss()
            }
        }
    }

    // Xóa: hỏi lại, xóa xong đánh số lại các ngày phía sau. Lịch trình phải còn ít nhất một ngày.
    private fun hoiXoaNgay(viTri: Int) {
        if (ngay.size <= 1) {
            Toast.makeText(requireContext(), R.string.a14_can_mot_ngay, Toast.LENGTH_SHORT).show()
            return
        }
        val mot = ngay[viTri]
        val soNgayBiXoa = mot.thuTu
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.a14_xoa_ngay_hoi, soNgayBiXoa))
            .setMessage(getString(R.string.a14_xoa_ngay_giai_thich, mot.tieuDe))
            .setNegativeButton(R.string.a14_huy, null)
            .setPositiveButton(R.string.a14_xoa) { _, _ -> xoaNgay(mot, soNgayBiXoa) }
            .show()
    }

    private fun xoaNgay(mot: NgayMau, soNgayBiXoa: Int) {
        val viTri = ngay.indexOf(mot)
        if (viTri == -1) return
        ngay.removeAt(viTri)
        danhSoLai(viTri)
        adapter?.notifyItemRemoved(viTri)
        adapter?.notifyItemRangeChanged(viTri, ngay.size - viTri)
        val thongBao = getString(R.string.a14_da_xoa_ngay, soNgayBiXoa)
        Toast.makeText(requireContext(), thongBao, Toast.LENGTH_SHORT).show()
    }
}
