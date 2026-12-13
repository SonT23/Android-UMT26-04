package vn.edu.umt.tour.ui.khach.khampha

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.umt.tour.data.local.AppDatabase
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.khach.dattour.DonCuaToiFragment

// A01 Trang chủ (B1): ô tìm nhanh, điểm đến cuộn ngang, tour nổi bật.
// Điểm đến và tour đọc từ Firestore (KhoTour.kt); tim yêu thích đọc, ghi trong Room (B5).
// Ô tìm nhanh, "Xem tất cả" và từng điểm đến mở A02 Tìm tour; chuông mở tab Đơn của tôi (A08).
class TrangChuFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a01_trang_chu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ô tìm nhanh: mở A02 Tìm tour, bàn phím bật sẵn. "Xem tất cả": A02 với mọi tour.
        view.findViewById<View>(R.id.timNhanhTV).setOnClickListener {
            moManHinhCon(TimTourFragment.newInstance(moBanPhim = true))
        }
        view.findViewById<View>(R.id.xemTatCaTV).setOnClickListener {
            moManHinhCon(TimTourFragment.newInstance())
        }
        // Chuông: sang tab Đơn của tôi để xem đơn đã được xác nhận chưa.
        // Không có thanh tab thì mở A08 như một màn hình con.
        view.findViewById<View>(R.id.thongBaoIV).setOnClickListener {
            val thanhTab = requireActivity().findViewById<BottomNavigationView?>(R.id.thanhDuoiBNV)
            if (thanhTab != null && thanhTab.menu.findItem(R.id.tabA08) != null) {
                thanhTab.selectedItemId = R.id.tabA08
            } else {
                moManHinhCon(DonCuaToiFragment())
            }
        }

        // Điểm đến: danh sách ngang, đọc từ collection diem_den. Bấm một điểm đến: A02 lọc sẵn nơi đó.
        val diemDen = ArrayList<DiemDenMau>()
        val diemDenAdapter = DiemDenAdapter(diemDen)
        val diemDenRV = view.findViewById<RecyclerView>(R.id.diemDenRV)
        diemDenRV.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        diemDenRV.adapter = diemDenAdapter
        diemDenAdapter.onDiemDenClick = { ten ->
            moManHinhCon(TimTourFragment.newInstance(diemDen = ten))
        }
        // Ảnh cho ô điểm đến lấy từ danh sách tour; tour và điểm đến đọc song song nên
        // bên nào về sau thì gắn ảnh lúc đó
        val tatCaTour = ArrayList<TourMau>()
        fun ganAnhDiemDen() {
            if (diemDen.isEmpty() || tatCaTour.isEmpty()) return
            for (muc in diemDen) muc.anh = anhDiemDen(muc.ten, tatCaTour)
            diemDenAdapter.notifyItemRangeChanged(0, diemDen.size)
        }
        KhoTour.layTenDiemDen { ketQua, _ ->
            // Màn hình đã đóng trong lúc chờ, hoặc đọc lỗi (báo lỗi một lần ở phần tour bên dưới)
            if (daDong() || ketQua == null) return@layTenDiemDen
            for (ten in ketQua) diemDen.add(DiemDenMau(ten))
            diemDenAdapter.notifyItemRangeInserted(0, ketQua.size)
            ganAnhDiemDen()
        }

        // Tour nổi bật: danh sách dọc
        val tours = ArrayList<TourMau>()
        val adapter = TourNoiBatAdapter(tours)
        val tourRV = view.findViewById<RecyclerView>(R.id.tourRV)
        tourRV.layoutManager = LinearLayoutManager(requireContext())
        tourRV.adapter = adapter
        val loiTaiTV = view.findViewById<TextView>(R.id.loiTaiTV)

        val dao = AppDatabase.layDatabase(requireContext()).yeuThichDao()
        KhoTour.layTourDangBan(requireContext()) { ketQua, _ ->
            if (daDong()) return@layTourDangBan
            if (ketQua == null) {
                // Không có gì để hiện: ghi lỗi ngay chỗ danh sách tour, không để trang trống
                loiTaiTV.visibility = View.VISIBLE
                return@layTourDangBan
            }
            tatCaTour.addAll(ketQua)
            ganAnhDiemDen()
            // Chỉ lấy tour được đánh dấu nổi bật; chưa tour nào được đánh dấu thì hiện tất cả
            for (tour in ketQua) {
                if (tour.noiBat) tours.add(tour)
            }
            if (tours.isEmpty()) tours.addAll(ketQua)
            // B5: tô tim theo dữ liệu đã lưu trong Room rồi mới vẽ danh sách
            viewLifecycleOwner.lifecycleScope.launch {
                danhDauYeuThich(dao, tours)
                adapter.notifyItemRangeInserted(0, tours.size)
            }
        }

        // Bấm vào thẻ tour: mở A03 Chi tiết tour, truyền mã tour
        adapter.onTourClick = { tour ->
            moManHinhCon(ChiTietTourFragment.newInstance(tour.ma))
        }
        // B5: bấm tim thì lưu hoặc xóa trong Room
        adapter.onYeuThichClick = { viTri ->
            val tour = tours[viTri]
            tour.yeuThich = !tour.yeuThich
            adapter.notifyItemChanged(viTri)
            viewLifecycleOwner.lifecycleScope.launch { luuYeuThich(dao, tour) }
        }
    }
}
