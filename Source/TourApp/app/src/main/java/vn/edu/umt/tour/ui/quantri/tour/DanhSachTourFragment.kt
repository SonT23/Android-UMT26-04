package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.model.Tour

// A13 Danh sách tour (D2): đọc collection tour trên Firestore, kể cả tour đang ẩn (quản trị thấy hết).
// Menu của thẻ: Sửa (A14), Đợt khởi hành (A15), Ẩn hoặc Hiện (đổi trường hienThi).
class DanhSachTourFragment : Fragment() {

    // tatCaTour: toàn bộ tour từ Firestore; dotMo: các đợt đang mở (để đếm theo tour);
    // hienThi: các thẻ đang hiện trên màn hình sau khi lọc và tìm
    private var tatCaTour: List<Tour> = emptyList()
    private var dotMo: List<DotKhoiHanh> = emptyList()
    private val hienThi = ArrayList<DongTour>()
    private var adapter: TourAdapter? = null
    private var khongCoTV: TextView? = null
    private var timET: EditText? = null
    private var locCG: ChipGroup? = null
    private val dangNghe = ArrayList<ListenerRegistration>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a13_danh_sach_tour, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        khongCoTV = view.findViewById(R.id.khongCoTV)
        val adapter = TourAdapter(hienThi)
        this.adapter = adapter
        val tourRV = view.findViewById<RecyclerView>(R.id.tourRV)
        tourRV.layoutManager = LinearLayoutManager(requireContext())
        tourRV.adapter = adapter

        val timET = view.findViewById<EditText>(R.id.timET)
        val locCG = view.findViewById<ChipGroup>(R.id.locCG)
        this.timET = timET
        this.locCG = locCG

        // Đổi chip lọc thì lọc lại danh sách
        locCG.setOnCheckedStateChangeListener { _, _ -> locLai() }

        // Bấm nút tìm trên bàn phím thì lọc theo tên
        timET.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                locLai()
                true
            } else {
                false
            }
        }

        // Bấm thẻ: mở A14 sửa tour đó. Nút tùy chọn: menu Sửa, Đợt khởi hành, Ẩn hoặc Hiện.
        adapter.onTourClick = { dong -> moManHinh(ThemSuaTourFragment.newInstance(dong.tour.id)) }
        adapter.onTuyChonClick = { nut, dong -> moMenuTour(nut, dong.tour) }

        // Nút thêm trên thanh trên và nút nổi: mở A14 ở chế độ thêm mới
        view.findViewById<ImageView>(R.id.themIV).setOnClickListener {
            moManHinh(ThemSuaTourFragment.newInstance(null))
        }
        view.findViewById<ExtendedFloatingActionButton>(R.id.themTourFAB).setOnClickListener {
            moManHinh(ThemSuaTourFragment.newInstance(null))
        }

        // Nút tùy chọn trên thanh trên: mở A12 Điểm đến
        view.findViewById<ImageView>(R.id.tuyChonIV).setOnClickListener {
            moManHinh(DiemDenFragment())
        }

        dangNghe += KhoQuanTriTour.ngheTour { ds, loi ->
            if (ds != null) {
                tatCaTour = ds
                locLai()
            } else {
                baoLoi(R.string.d_loi_doc, loi)
            }
        }
        dangNghe += KhoQuanTriTour.ngheDotDangMo { ds, loi ->
            if (ds != null) {
                dotMo = ds
                locLai()
            } else {
                baoLoi(R.string.d_loi_doc, loi)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        dangNghe.forEach { it.remove() }
        dangNghe.clear()
        adapter = null
        khongCoTV = null
        timET = null
        locCG = null
    }

    private fun moMenuTour(nut: View, tour: Tour) {
        val menu = PopupMenu(requireContext(), nut)
        menu.menuInflater.inflate(R.menu.menu_a13_tour, menu.menu)
        // Mục cuối đổi chữ theo trạng thái hiện tại của tour
        menu.menu.findItem(R.id.anHienMenu).setTitle(if (tour.hienThi) R.string.a13_menu_an else R.string.a13_menu_hien)
        menu.setOnMenuItemClickListener { muc ->
            when (muc.itemId) {
                R.id.suaTourMenu -> moManHinh(ThemSuaTourFragment.newInstance(tour.id))
                R.id.dotMenu -> moManHinh(DotKhoiHanhFragment.newInstance(tour.id))
                R.id.anHienMenu -> doiHienThi(tour)
            }
            true
        }
        menu.show()
    }

    // Ẩn hoặc hiện tour với khách. Không sửa danh sách tại chỗ: listener tự vẽ lại khi Firestore đổi.
    private fun doiHienThi(tour: Tour) {
        val hienMoi = !tour.hienThi
        KhoQuanTriTour.doiHienThi(tour.id, hienMoi) { loi ->
            val ctx = context ?: return@doiHienThi
            if (loi != null) {
                baoLoi(R.string.d_loi_ghi, loi)
            } else {
                val thongBao = if (hienMoi) R.string.a13_da_hien else R.string.a13_da_an
                Toast.makeText(ctx, ctx.getString(thongBao, tour.ten), Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Chọn ra các tour hợp với chữ tìm và chip đang chọn, rồi báo adapter vẽ lại
    private fun locLai() {
        val tim = timET?.text.toString().trim().lowercase()
        val chipId = locCG?.checkedChipId ?: R.id.tatCaChip
        hienThi.clear()
        for (tour in tatCaTour) {
            val hopChip = when (chipId) {
                R.id.dangHienChip -> tour.hienThi
                R.id.dangAnChip -> !tour.hienThi
                R.id.noiBatChip -> tour.noiBat
                else -> true
            }
            val hopTen = tim.isEmpty() || tour.ten.lowercase().contains(tim)
            if (hopChip && hopTen) {
                hienThi.add(DongTour(tour, dotMo.count { it.maTour == tour.id }))
            }
        }
        adapter?.notifyDataSetChanged()
        khongCoTV?.visibility = if (hienThi.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun moManHinh(manHinh: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, manHinh)
            .addToBackStack(null)
            .commit()
    }

    private fun baoLoi(chuoi: Int, loi: Exception?) {
        val ctx = context ?: return
        Toast.makeText(ctx, ctx.getString(chuoi, loi?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
    }
}
