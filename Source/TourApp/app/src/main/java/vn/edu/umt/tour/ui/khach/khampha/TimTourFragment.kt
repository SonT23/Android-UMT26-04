package vn.edu.umt.tour.ui.khach.khampha

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.setFragmentResultListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.launch
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.local.AppDatabase
import vn.edu.umt.tour.data.local.LichSuTim
import vn.edu.umt.tour.data.local.LichSuTimDao
import vn.edu.umt.tour.data.local.YeuThichDao

// A02 Tìm tour (B2): gõ để tìm theo tên tour, điểm đến; lọc và sắp xếp qua bảng Bộ lọc.
// B4: gợi ý khi gõ (AutoCompleteTextView) và lịch sử tìm lưu trong Room (bảng lich_su_tim).
// Tour đọc từ Firestore (KhoTour.kt), rồi lọc, sắp xếp ngay trên máy (BoLoc.kt).
class TimTourFragment : Fragment() {

    // Hai danh sách và bộ lọc nằm trong Fragment nên còn nguyên khi mở Bộ lọc hay A03 rồi quay lại
    private val tatCa = ArrayList<TourMau>()     // mọi tour đọc được từ Firestore
    private var daTai = false                    // đã đọc xong lần nào chưa (chưa thì hiện "Đang tải…")
    private var loiTai = false                   // lần đọc gần nhất bị lỗi (mất mạng…)
    private val tours = ArrayList<TourMau>()     // các tour đang hiện sau khi lọc
    private var boLoc = BoLoc()

    private lateinit var adapter: TourAdapter
    private lateinit var timET: AutoCompleteTextView
    private lateinit var goiYAdapter: ArrayAdapter<String>
    private lateinit var lichSuDao: LichSuTimDao
    private lateinit var lichSuHSV: HorizontalScrollView
    private lateinit var lichSuCG: ChipGroup
    private lateinit var soKetQuaTV: TextView
    private lateinit var khongCoTV: TextView
    private lateinit var thuLaiBtn: Button
    private lateinit var sapXepTV: TextView
    private lateinit var boLocChip: Chip
    private lateinit var diemDenChip: Chip
    private lateinit var thangChip: Chip
    private lateinit var soNgayChip: Chip

    // Mở từ ô tìm nhanh của A01 thì bật bàn phím một lần, quay lại từ A03 không bật nữa
    private var daBatBanPhim = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Xoay máy thì Fragment bị tạo lại: lấy lại bộ lọc đã cất trong onSaveInstanceState
        val daCat = savedInstanceState?.getBundle(BO_LOC)
        if (daCat != null) {
            boLoc = BoLoc.tuBundle(daCat)
            daBatBanPhim = true
        } else {
            // Lần đầu mở: A01 có thể gửi sẵn một điểm đến để lọc (bấm ô điểm đến)
            boLoc.diemDen = arguments?.getString(ARG_DIEM_DEN) ?: ""
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBundle(BO_LOC, boLoc.thanhBundle())
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a02_tim_tour, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        timET = view.findViewById(R.id.timET)
        soKetQuaTV = view.findViewById(R.id.soKetQuaTV)
        khongCoTV = view.findViewById(R.id.khongCoTV)
        thuLaiBtn = view.findViewById(R.id.thuLaiBtn)
        sapXepTV = view.findViewById(R.id.sapXepTV)
        boLocChip = view.findViewById(R.id.boLocChip)
        diemDenChip = view.findViewById(R.id.diemDenChip)
        thangChip = view.findViewById(R.id.thangChip)
        soNgayChip = view.findViewById(R.id.soNgayChip)
        lichSuHSV = view.findViewById(R.id.lichSuHSV)
        lichSuCG = view.findViewById(R.id.lichSuCG)

        // Danh sách kết quả
        adapter = TourAdapter(tours)
        val tourRV = view.findViewById<RecyclerView>(R.id.tourRV)
        tourRV.layoutManager = LinearLayoutManager(requireContext())
        tourRV.adapter = adapter
        locLai()

        // Bấm vào một tour: mở A03 Chi tiết tour, truyền mã tour
        adapter.onTourClick = { tour ->
            moManHinhCon(ChiTietTourFragment.newInstance(tour.ma))
        }
        // Đọc tour từ Firestore. Mỗi lần mở màn hình (kể cả quay về từ Bộ lọc, A03 hay xoay máy)
        // đều đọc lại để số chỗ còn là mới nhất.
        val dao = AppDatabase.layDatabase(requireContext()).yeuThichDao()
        taiTour(dao)
        // Nút "Thử lại" chỉ hiện khi đọc lỗi mà chưa có tour nào: ghi "Đang tải…" rồi đọc lại
        thuLaiBtn.setOnClickListener {
            daTai = false
            locLai()
            taiTour(dao)
        }
        // B5: bấm tim thì lưu hoặc xóa trong Room
        adapter.onYeuThichClick = { viTri ->
            val tour = tours[viTri]
            tour.yeuThich = !tour.yeuThich
            adapter.notifyItemChanged(viTri)
            viewLifecycleOwner.lifecycleScope.launch { luuYeuThich(dao, tour) }
        }

        // Gõ chữ đến đâu lọc đến đó (TextWatcher, bài A08); ô trống thì hiện lại lịch sử tìm
        timET.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                locLai()
                anHienLichSu()
            }
        })

        // ----- B4: gợi ý khi gõ và lịch sử tìm -----
        // Danh sách gợi ý của AutoCompleteTextView: lịch sử tìm + tên điểm đến + tên tour
        goiYAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, ArrayList<String>())
        timET.setAdapter(goiYAdapter)
        lichSuDao = AppDatabase.layDatabase(requireContext()).lichSuTimDao()
        napLichSu()

        // Bấm nút tìm trên bàn phím ảo (hoặc phím Enter của bàn phím máy tính khi chạy máy ảo):
        // lưu từ khóa vào lịch sử
        timET.setOnEditorActionListener { _, actionId, event ->
            val bamEnter = event != null && event.keyCode == KeyEvent.KEYCODE_ENTER &&
                event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_SEARCH || bamEnter) {
                luuTuKhoa(timET.text.toString())
                anBanPhim()
                true
            } else {
                false
            }
        }
        // Chọn một dòng gợi ý: ô tìm đã tự điền dòng đó, chỉ cần lưu vào lịch sử
        timET.setOnItemClickListener { _, _, _, _ ->
            luuTuKhoa(timET.text.toString())
            anBanPhim()
        }

        // Nút X xóa chữ trong ô tìm (TextWatcher tự lọc lại)
        view.findViewById<ImageView>(R.id.xoaIV).setOnClickListener {
            timET.setText("")
        }

        // Mở từ ô tìm nhanh của A01: đặt con trỏ vào ô tìm và bật bàn phím
        if (!daBatBanPhim && arguments?.getBoolean(ARG_MO_BAN_PHIM) == true) {
            daBatBanPhim = true
            timET.requestFocus()
            timET.post {
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(timET, InputMethodManager.SHOW_IMPLICIT)
            }
        }

        // Bấm chip nào hay chữ sắp xếp cũng mở bảng Bộ lọc, gửi kèm bộ lọc và từ khóa đang dùng
        val moBoLoc = View.OnClickListener {
            moManHinhCon(BoLocFragment.newInstance(boLoc, timET.text.toString()))
        }
        boLocChip.setOnClickListener(moBoLoc)
        diemDenChip.setOnClickListener(moBoLoc)
        thangChip.setOnClickListener(moBoLoc)
        soNgayChip.setOnClickListener(moBoLoc)
        sapXepTV.setOnClickListener(moBoLoc)

        // Nhận bộ lọc mới khi bảng Bộ lọc bấm "Xem N tour"
        setFragmentResultListener(BoLocFragment.KET_QUA) { _, ketQua ->
            boLoc = BoLoc.tuBundle(ketQua)
            locLai()
        }
    }

    // Đọc các tour đang bán từ Firestore vào tatCa rồi lọc lại
    private fun taiTour(dao: YeuThichDao) {
        KhoTour.layTourDangBan(requireContext()) { ketQua, _ ->
            if (daDong()) return@layTourDangBan
            if (ketQua == null) {
                // Lỗi mạng: còn danh sách cũ thì vẫn hiện và báo bằng Toast, chưa có gì thì locLai ghi lỗi giữa màn hình
                if (tatCa.isNotEmpty()) {
                    Toast.makeText(requireContext(), R.string.khampha_loi_tai, Toast.LENGTH_LONG).show()
                }
                daTai = true
                loiTai = true
                locLai()
                return@layTourDangBan
            }
            tatCa.clear()
            tatCa.addAll(ketQua)
            daTai = true
            loiTai = false
            viewLifecycleOwner.lifecycleScope.launch {
                // B5: tô tim theo dữ liệu đã lưu trong Room
                danhDauYeuThich(dao, tatCa)
                locLai()
                // Thêm tên tour, tên điểm đến vừa đọc vào danh sách gợi ý
                napLichSu()
            }
        }
    }

    // B4: đọc lịch sử tìm từ Room, vẽ hàng chip lịch sử và làm mới danh sách gợi ý
    private fun napLichSu() {
        viewLifecycleOwner.lifecycleScope.launch {
            val lichSu = lichSuDao.layGanDay()

            // Mỗi từ khóa là một chip tạo từ item_a02_lich_su.xml
            lichSuCG.removeAllViews()
            for (tuKhoa in lichSu) {
                val chip = layoutInflater.inflate(R.layout.item_a02_lich_su, lichSuCG, false) as Chip
                chip.text = tuKhoa
                // Bấm chip: tìm lại từ này. setText(…, false) để không bật danh sách gợi ý.
                chip.setOnClickListener {
                    timET.setText(tuKhoa, false)
                    timET.setSelection(tuKhoa.length)
                    luuTuKhoa(tuKhoa)
                    anBanPhim()
                }
                // Bấm dấu x: xóa từ này khỏi lịch sử
                chip.setOnCloseIconClickListener {
                    viewLifecycleOwner.lifecycleScope.launch {
                        lichSuDao.xoa(tuKhoa)
                        napLichSu()
                    }
                }
                lichSuCG.addView(chip)
            }
            anHienLichSu()

            // Gợi ý: lịch sử trước, rồi tên điểm đến, tên tour; bỏ dòng trùng
            val goiY = ArrayList<String>()
            goiY.addAll(lichSu)
            for (tour in tatCa) {
                goiY.add(tour.diemDen)
            }
            for (tour in tatCa) {
                goiY.add(tour.ten)
            }
            goiYAdapter.clear()
            goiYAdapter.addAll(goiY.distinct())
        }
    }

    // Lưu từ khóa vào bảng lich_su_tim (bỏ qua ô trống), giữ 10 từ mới nhất, rồi vẽ lại
    private fun luuTuKhoa(chu: String) {
        val tuKhoa = chu.trim()
        if (tuKhoa == "") return
        viewLifecycleOwner.lifecycleScope.launch {
            lichSuDao.them(LichSuTim(tuKhoa, System.currentTimeMillis()))
            lichSuDao.chiGiu10()
            napLichSu()
        }
    }

    // Hàng lịch sử chỉ hiện khi ô tìm trống và đã có từ khóa nào đó
    private fun anHienLichSu() {
        if (timET.text.isEmpty() && lichSuCG.childCount > 0) {
            lichSuHSV.visibility = View.VISIBLE
        } else {
            lichSuHSV.visibility = View.GONE
        }
    }

    // Ẩn bàn phím sau khi tìm để thấy hết danh sách kết quả
    private fun anBanPhim() {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(timET.windowToken, 0)
        timET.clearFocus()
    }

    // Lọc lại theo từ khóa và bộ lọc, vẽ lại danh sách, đổi chữ trên các chip
    private fun locLai() {
        tours.clear()
        tours.addAll(locTour(tatCa, timET.text.toString(), boLoc))
        adapter.notifyDataSetChanged()

        // Đọc lỗi mà chưa có tour nào: ghi lỗi mạng, không ghi "0 tour" và "Không có tour phù hợp"
        val chuaCoGi = loiTai && tatCa.isEmpty()
        if (!daTai) {
            soKetQuaTV.text = getString(R.string.khampha_dang_tai)
        } else if (chuaCoGi) {
            soKetQuaTV.text = ""
        } else {
            soKetQuaTV.text = getString(R.string.a02_so_tour, tours.size)
        }
        khongCoTV.setText(if (chuaCoGi) R.string.khampha_loi_tai else R.string.a02_khong_co_ket_qua)
        khongCoTV.visibility = if (daTai && tours.isEmpty()) View.VISIBLE else View.GONE
        thuLaiBtn.visibility = if (daTai && chuaCoGi) View.VISIBLE else View.GONE

        val soMuc = boLoc.soMucDangLoc()
        boLocChip.text = if (soMuc > 0) getString(R.string.a02_bo_loc_so, soMuc) else getString(R.string.a02_bo_loc)
        diemDenChip.text = if (boLoc.diemDen != "") boLoc.diemDen else getString(R.string.a02_chip_diem_den)
        thangChip.text = getString(
            when (boLoc.thang) {
                11 -> R.string.a02_thang_11
                12 -> R.string.a02_thang_12
                1 -> R.string.a02_thang_1
                2 -> R.string.a02_thang_2
                else -> R.string.a02_chip_thang
            }
        )
        soNgayChip.text = getString(
            when (boLoc.soNgay) {
                1 -> R.string.a02_1_2_ngay
                3 -> R.string.a02_3_4_ngay
                5 -> R.string.a02_tu_5_ngay
                else -> R.string.a02_chip_so_ngay
            }
        )
        sapXepTV.text = getString(
            when (boLoc.sapXep) {
                BoLoc.GIA_GIAM -> R.string.a02_gia_giam_dan
                BoLoc.NGAY_GAN_NHAT -> R.string.a02_ngay_gan_nhat
                else -> R.string.a02_gia_tang_dan
            }
        )
    }

    companion object {
        private const val BO_LOC = "bo_loc"
        private const val ARG_DIEM_DEN = "diem_den"
        private const val ARG_MO_BAN_PHIM = "mo_ban_phim"

        // A01 mở A02 làm màn hình con: lọc sẵn một điểm đến, hoặc bật bàn phím để gõ ngay.
        // Tab Tìm tour vẫn tạo bằng TimTourFragment() như cũ (không lọc, không bật bàn phím).
        fun newInstance(diemDen: String = "", moBanPhim: Boolean = false): TimTourFragment {
            val manHinh = TimTourFragment()
            manHinh.arguments = Bundle().apply {
                putString(ARG_DIEM_DEN, diemDen)
                putBoolean(ARG_MO_BAN_PHIM, moBanPhim)
            }
            return manHinh
        }
    }
}
