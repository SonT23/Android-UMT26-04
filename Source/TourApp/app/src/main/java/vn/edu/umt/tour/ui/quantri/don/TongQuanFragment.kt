package vn.edu.umt.tour.ui.quantri.don

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.color.MaterialColors
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.util.dinhDangTien
import java.util.Calendar
import java.util.TimeZone

class TongQuanFragment : Fragment() {

    private val danhSachTourBanChay = mutableListOf<TourBanChay>()
    private lateinit var tourBanChayAdapter: TourBanChayAdapter
    private var ngheDon: ListenerRegistration? = null
    private var ngheDot: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a11_tong_quan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.tourBanChayRV)
        rv.layoutManager = LinearLayoutManager(requireContext())
        tourBanChayAdapter = TourBanChayAdapter(danhSachTourBanChay)
        rv.adapter = tourBanChayAdapter

        val namHienTai = Calendar.getInstance(TimeZone.getTimeZone("Asia/Ho_Chi_Minh")).get(Calendar.YEAR)
        view.findViewById<TextView>(R.id.namBieuDoTV).text = namHienTai.toString()

        // Khởi tạo giá trị mặc định 0 trong lúc chờ Firestore tải
        view.findViewById<TextView>(R.id.soChoXacNhanTV).text = "0"
        view.findViewById<TextView>(R.id.soDaXacNhanTV).text = "0"
        view.findViewById<TextView>(R.id.soDoanhThuTV).text = dinhDangTien(0L)
        view.findViewById<TextView>(R.id.soDotKhoiHanhTV).text = "0"

        // E1: Đọc don_dat từ Firestore để tự tính số đơn, doanh thu theo tháng và tour bán chạy
        ngheDon = KhoQuanTriDon.ngheDanhSachDon { danhSachDon, loi ->
            if (!isAdded) return@ngheDanhSachDon
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.a11_loi_tai_du_lieu, loi.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDanhSachDon
            }
            val thongKe = KhoQuanTriDon.tinhThongKeTongQuan(danhSachDon.orEmpty())
            view.findViewById<TextView>(R.id.soChoXacNhanTV).text = thongKe.soChoXacNhan.toString()
            view.findViewById<TextView>(R.id.soDaXacNhanTV).text = thongKe.soDaXacNhan.toString()
            view.findViewById<TextView>(R.id.soDoanhThuTV).text = dinhDangTien(thongKe.doanhThuThangNay)

            veBieuDoNgang(view.findViewById(R.id.bieuDoContainer), thongKe.doanhThuTheoThang)

            danhSachTourBanChay.clear()
            danhSachTourBanChay.addAll(thongKe.tourBanChay)
            tourBanChayAdapter.notifyDataSetChanged()
            view.findViewById<TextView>(R.id.khongCoTourBanChayTV).visibility =
                if (danhSachTourBanChay.isEmpty()) View.VISIBLE else View.GONE
        }

        // E1: Đếm số đợt khởi hành đang mở trong 7 ngày tới từ dot_khoi_hanh
        ngheDot = KhoQuanTriDon.ngheDotKhoiHanh { danhSachDot, _ ->
            if (!isAdded || danhSachDot == null) return@ngheDotKhoiHanh
            val soDot = KhoQuanTriDon.demDotKhoiHanh7NgayToi(danhSachDot)
            view.findViewById<TextView>(R.id.soDotKhoiHanhTV).text = soDot.toString()
        }

        view.findViewById<View>(R.id.btnThongBao).setOnClickListener {
            Toast.makeText(requireContext(), "Thông báo", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        ngheDon?.remove()
        ngheDon = null
        ngheDot?.remove()
        ngheDot = null
        super.onDestroyView()
    }

    /**
     * Vẽ biểu đồ thanh ngang đơn giản bằng View, chiều rộng tính theo tỉ lệ doanhThu / maxDoanhThu.
     */
    private fun veBieuDoNgang(container: LinearLayout, duLieu: List<DoanhThuThang>) {
        container.removeAllViews()
        val ctx = requireContext()
        val density = resources.displayMetrics.density
        fun dp(giaTri: Int): Int = (giaTri * density).toInt()

        val mauPrimary = MaterialColors.getColor(container, androidx.appcompat.R.attr.colorPrimary)
        val mauPrimaryContainer = MaterialColors.getColor(container, com.google.android.material.R.attr.colorPrimaryContainer)
        val mauNenKhung = MaterialColors.getColor(container, com.google.android.material.R.attr.colorSurfaceVariant)
        val mauChu = MaterialColors.getColor(container, com.google.android.material.R.attr.colorOnSurface)
        val mauChuNhat = MaterialColors.getColor(container, com.google.android.material.R.attr.colorOnSurfaceVariant)

        val maxDoanhThu = duLieu.maxOfOrNull { it.doanhThu } ?: 0L

        duLieu.forEachIndexed { index, muc ->
            val laThangHienTai = index == duLieu.lastIndex

            val hang = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    topMargin = if (index == 0) 0 else dp(8)
                }
            }

            // Nhãn tháng bên trái (vd. T11)
            val nhanThangTV = TextView(ctx).apply {
                text = getString(R.string.a11_nhan_thang, muc.thang)
                textSize = 12f
                setTextColor(if (laThangHienTai) mauPrimary else mauChuNhat)
                if (laThangHienTai) setTypeface(typeface, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(dp(36), LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            hang.addView(nhanThangTV)

            // Rãnh chứa thanh ngang (weightSum = 1f để chiều rộng thanh tỉ lệ tự động)
            val ranhThanh = LinearLayout(ctx).apply {
                orientation = LinearLayout.HORIZONTAL
                weightSum = 1f
                background = GradientDrawable().apply {
                    cornerRadius = dp(6).toFloat()
                    setColor(mauNenKhung)
                }
                layoutParams = LinearLayout.LayoutParams(0, dp(16), 1f).apply {
                    marginStart = dp(8)
                    marginEnd = dp(8)
                }
            }

            val tiLe = when {
                maxDoanhThu <= 0L || muc.doanhThu <= 0L -> 0f
                else -> (muc.doanhThu.toFloat() / maxDoanhThu.toFloat()).coerceIn(0.04f, 1f)
            }
            if (tiLe > 0f) {
                val thanhView = View(ctx).apply {
                    background = GradientDrawable().apply {
                        cornerRadius = dp(6).toFloat()
                        setColor(if (laThangHienTai) mauPrimary else mauPrimaryContainer)
                    }
                    layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, tiLe)
                }
                ranhThanh.addView(thanhView)
            }
            hang.addView(ranhThanh)

            // Số tiền bên phải
            val soTienTV = TextView(ctx).apply {
                text = dinhDangTien(muc.doanhThu)
                textSize = 12f
                gravity = Gravity.END
                setTextColor(if (laThangHienTai) mauChu else mauChuNhat)
                if (laThangHienTai) setTypeface(typeface, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(dp(96), LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            hang.addView(soTienTV)

            container.addView(hang)
        }
    }
}
