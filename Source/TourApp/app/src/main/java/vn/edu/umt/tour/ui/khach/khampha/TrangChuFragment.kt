package vn.edu.umt.tour.ui.khach.khampha

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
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

        // Điểm đến: danh sách ngang, đọc từ collection diem_den, chỉ hiện nơi đang có tour bán.
        // Bấm một điểm đến: A02 lọc sẵn nơi đó.
        val diemDen = ArrayList<DiemDenMau>()
        val diemDenAdapter = DiemDenAdapter(diemDen)
        val diemDenRV = view.findViewById<RecyclerView>(R.id.diemDenRV)
        diemDenRV.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        diemDenRV.adapter = diemDenAdapter
        diemDenAdapter.onDiemDenClick = { ten ->
            moManHinhCon(TimTourFragment.newInstance(diemDen = ten))
        }
        // Điểm đến và tour đọc song song; phải có đủ cả hai mới biết nơi nào có tour và lấy ảnh của tour,
        // nên bên nào về sau thì vẽ lúc đó
        val tenDiemDen = ArrayList<String>()
        val tatCaTour = ArrayList<TourMau>()
        fun veDiemDen() {
            diemDen.clear()
            diemDen.addAll(diemDenCoTour(tenDiemDen, tatCaTour))
            diemDenAdapter.notifyDataSetChanged()
        }

        // Tour nổi bật: danh sách dọc
        val tours = ArrayList<TourMau>()
        val adapter = TourNoiBatAdapter(tours)
        val tourRV = view.findViewById<RecyclerView>(R.id.tourRV)
        tourRV.layoutManager = LinearLayoutManager(requireContext())
        tourRV.adapter = adapter
        val loiTaiTV = view.findViewById<TextView>(R.id.loiTaiTV)
        val thuLaiBtn = view.findViewById<Button>(R.id.thuLaiBtn)

        val dao = AppDatabase.layDatabase(requireContext()).yeuThichDao()
        // Đọc điểm đến và tour từ Firestore: chạy khi mở màn hình và khi bấm "Thử lại"
        fun taiDuLieu() {
            loiTaiTV.setText(R.string.khampha_dang_tai)
            loiTaiTV.visibility = View.VISIBLE
            thuLaiBtn.visibility = View.GONE

            KhoTour.layTenDiemDen { ketQua, _ ->
                // Màn hình đã đóng trong lúc chờ, hoặc đọc lỗi (báo lỗi một lần ở phần tour bên dưới)
                if (daDong() || ketQua == null) return@layTenDiemDen
                tenDiemDen.clear()
                tenDiemDen.addAll(ketQua)
                veDiemDen()
            }
            KhoTour.layTourDangBan(requireContext()) { ketQua, _ ->
                if (daDong()) return@layTourDangBan
                if (ketQua == null) {
                    // Không có gì để hiện: ghi lỗi và nút Thử lại ngay chỗ danh sách tour, không để trang trống
                    loiTaiTV.setText(R.string.khampha_loi_tai)
                    thuLaiBtn.visibility = View.VISIBLE
                    return@layTourDangBan
                }
                loiTaiTV.visibility = View.GONE
                tatCaTour.clear()
                tatCaTour.addAll(ketQua)
                veDiemDen()
                // Chỉ lấy tour được đánh dấu nổi bật; chưa tour nào được đánh dấu thì hiện tất cả
                tours.clear()
                for (tour in ketQua) {
                    if (tour.noiBat) tours.add(tour)
                }
                if (tours.isEmpty()) tours.addAll(ketQua)
                // B5: tô tim theo dữ liệu đã lưu trong Room rồi mới vẽ danh sách
                viewLifecycleOwner.lifecycleScope.launch {
                    danhDauYeuThich(dao, tours)
                    adapter.notifyDataSetChanged()
                }
            }
        }
        thuLaiBtn.setOnClickListener { taiDuLieu() }
        taiDuLieu()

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
