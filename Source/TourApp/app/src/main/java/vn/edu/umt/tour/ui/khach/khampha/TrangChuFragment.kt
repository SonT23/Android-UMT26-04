package vn.edu.umt.tour.ui.khach.khampha

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import vn.edu.umt.tour.data.local.AppDatabase
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R

// A01 Trang chủ (B1): ô tìm nhanh, điểm đến cuộn ngang, tour nổi bật.
// Điểm đến và tour đọc từ Firestore (KhoTour.kt); tim yêu thích đọc, ghi trong Room (B5).
class TrangChuFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a01_trang_chu, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Điểm đến: danh sách ngang, đọc từ collection diem_den
        val diemDen = ArrayList<String>()
        val diemDenAdapter = DiemDenAdapter(diemDen)
        val diemDenRV = view.findViewById<RecyclerView>(R.id.diemDenRV)
        diemDenRV.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        diemDenRV.adapter = diemDenAdapter
        KhoTour.layTenDiemDen { ketQua, _ ->
            // Màn hình đã đóng trong lúc chờ, hoặc đọc lỗi (báo lỗi một lần ở phần tour bên dưới)
            if (daDong() || ketQua == null) return@layTenDiemDen
            diemDen.addAll(ketQua)
            diemDenAdapter.notifyItemRangeInserted(0, ketQua.size)
        }

        // Tour nổi bật: danh sách dọc
        val tours = ArrayList<TourMau>()
        val adapter = TourNoiBatAdapter(tours)
        val tourRV = view.findViewById<RecyclerView>(R.id.tourRV)
        tourRV.layoutManager = LinearLayoutManager(requireContext())
        tourRV.adapter = adapter

        val dao = AppDatabase.layDatabase(requireContext()).yeuThichDao()
        KhoTour.layTourDangBan(requireContext()) { ketQua, _ ->
            if (daDong()) return@layTourDangBan
            if (ketQua == null) {
                Toast.makeText(requireContext(), R.string.khampha_loi_tai, Toast.LENGTH_LONG).show()
                return@layTourDangBan
            }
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
