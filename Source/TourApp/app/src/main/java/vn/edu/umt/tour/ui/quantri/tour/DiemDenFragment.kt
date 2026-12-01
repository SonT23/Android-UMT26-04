package vn.edu.umt.tour.ui.quantri.tour

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DiemDen
import vn.edu.umt.tour.model.Tour

// A12 Điểm đến (D1): đọc collection diem_den trên Firestore; thêm, sửa ở SuaDiemDenFragment; xóa ở đây.
// Danh sách tự cập nhật nhờ nghe thay đổi (snapshot listener), nên lưu ở màn hình sửa xong
// quay lại là thấy ngay, không cần gửi kết quả về.
class DiemDenFragment : Fragment() {

    private val dong = ArrayList<DongDiemDen>()
    private var diemDen: List<DiemDen> = emptyList()
    private var tour: List<Tour> = emptyList()
    private var adapter: DiemDenAdapter? = null
    private val dangNghe = ArrayList<ListenerRegistration>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a12_diem_den, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = DiemDenAdapter(dong)
        this.adapter = adapter
        val diemDenRV = view.findViewById<RecyclerView>(R.id.diemDenRV)
        diemDenRV.layoutManager = LinearLayoutManager(requireContext())
        diemDenRV.adapter = adapter

        // Bấm vào dòng: mở màn hình sửa điểm đến đó
        adapter.onDiemDenClick = { d -> moManHinhSua(d.diem.id) }

        // Nút tùy chọn của dòng: menu Sửa / Xóa
        adapter.onTuyChonClick = { nut, viTri ->
            val menu = PopupMenu(requireContext(), nut)
            menu.menuInflater.inflate(R.menu.menu_a12_diem_den, menu.menu)
            menu.setOnMenuItemClickListener { muc ->
                when (muc.itemId) {
                    R.id.suaMenu -> moManHinhSua(dong[viTri].diem.id)
                    R.id.xoaMenu -> hoiXoa(dong[viTri])
                }
                true
            }
            menu.show()
        }

        // Nút thêm: mở màn hình sửa với các ô trống
        view.findViewById<ImageView>(R.id.themIV).setOnClickListener {
            moManHinhSua(null)
        }

        // Quay lại: như bấm nút Back của máy (README, mục "Nút Quay lại")
        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

        // Nghe hai collection: điểm đến, và tour để đếm "n tour" của từng điểm đến
        dangNghe += KhoQuanTriTour.ngheDiemDen { ds, loi ->
            if (ds != null) {
                diemDen = ds
                veLai()
            } else {
                baoLoiDoc(loi)
            }
        }
        dangNghe += KhoQuanTriTour.ngheTour { ds, loi ->
            if (ds != null) {
                tour = ds
                veLai()
            } else {
                baoLoiDoc(loi)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Thôi nghe khi màn hình đóng, nếu không Firestore vẫn gọi lại vào màn hình đã đóng
        dangNghe.forEach { it.remove() }
        dangNghe.clear()
        adapter = null
    }

    // Ghép điểm đến với số tour rồi vẽ lại cả danh sách
    private fun veLai() {
        dong.clear()
        for (d in diemDen) {
            dong.add(DongDiemDen(d, tour.count { it.maDiemDen == d.id }))
        }
        adapter?.notifyDataSetChanged()
    }

    private fun baoLoiDoc(loi: Exception?) {
        val ctx = context ?: return
        Toast.makeText(ctx, ctx.getString(R.string.d_loi_doc, loi?.localizedMessage ?: ""), Toast.LENGTH_LONG).show()
    }

    // ma = null là thêm mới
    private fun moManHinhSua(ma: String?) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, SuaDiemDenFragment.newInstance(ma))
            .addToBackStack(null)
            .commit()
    }

    // Xóa: điểm đến đang có tour thì không cho xóa; còn lại hỏi lại trước khi xóa
    private fun hoiXoa(d: DongDiemDen) {
        val ten = d.diem.ten
        if (d.soTour > 0) {
            Toast.makeText(requireContext(), getString(R.string.a12_khong_xoa_duoc, ten, d.soTour), Toast.LENGTH_SHORT).show()
            return
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.a12_xoa_hoi, ten))
            .setMessage(R.string.a12_xoa_giai_thich)
            .setNegativeButton(R.string.a12_xoa_khong, null)
            .setPositiveButton(R.string.a12_xoa_dong_y) { _, _ ->
                // Firestore kiểm tra lại số tour trước khi xóa (danh sách trên máy có thể chưa kịp cập nhật).
                // Xóa xong không cần sửa danh sách: listener tự báo dòng đã mất.
                KhoQuanTriTour.xoaDiemDen(d.diem.id) { soTour, loi ->
                    val ctx = context ?: return@xoaDiemDen
                    val thongBao = when {
                        loi != null -> ctx.getString(R.string.d_loi_ghi, loi.localizedMessage ?: "")
                        soTour > 0 -> ctx.getString(R.string.a12_khong_xoa_duoc, ten, soTour)
                        else -> ctx.getString(R.string.a12_da_xoa, ten)
                    }
                    Toast.makeText(ctx, thongBao, Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }
}
