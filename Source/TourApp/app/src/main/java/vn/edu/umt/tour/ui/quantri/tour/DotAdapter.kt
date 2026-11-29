package vn.edu.umt.tour.ui.quantri.tour

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DotKhoiHanh
import vn.edu.umt.tour.util.dinhDangTien

// Adapter cho danh sách đợt khởi hành ở A15 (item_a15_dot.xml)
class DotAdapter(private val dots: List<DotKhoiHanh>) :
    RecyclerView.Adapter<DotAdapter.ViewHolder>() {

    // Fragment gán ba hàm này để biết người dùng bấm nút nào của đợt nào
    var onSuaClick: ((DotKhoiHanh) -> Unit)? = null
    var onDongClick: ((DotKhoiHanh) -> Unit)? = null
    var onHuyClick: ((DotKhoiHanh) -> Unit)? = null

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ngayTV = itemView.findViewById<TextView>(R.id.ngayTV)
        val trangThaiTV = itemView.findViewById<TextView>(R.id.trangThaiTV)
        val giaTV = itemView.findViewById<TextView>(R.id.giaTV)
        val choPB = itemView.findViewById<ProgressBar>(R.id.choPB)
        val soChoTV = itemView.findViewById<TextView>(R.id.soChoTV)
        val nutLL = itemView.findViewById<LinearLayout>(R.id.nutLL)
        val huyBtn = itemView.findViewById<Button>(R.id.huyBtn)

        init {
            // NO_POSITION xảy ra khi bấm đúng lúc danh sách đang đổi: bỏ qua
            fun dotDangBam(): DotKhoiHanh? =
                bindingAdapterPosition.takeIf { it != RecyclerView.NO_POSITION }?.let { dots[it] }
            itemView.findViewById<Button>(R.id.suaBtn).setOnClickListener {
                dotDangBam()?.let { onSuaClick?.invoke(it) }
            }
            itemView.findViewById<Button>(R.id.dongBtn).setOnClickListener {
                dotDangBam()?.let { onDongClick?.invoke(it) }
            }
            huyBtn.setOnClickListener {
                dotDangBam()?.let { onHuyClick?.invoke(it) }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(R.layout.item_a15_dot, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return dots.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dot = dots[position]
        val context = holder.itemView.context
        // "20/11/2026 đến 22/11/2026", "Người lớn 2.500.000 ₫, trẻ em 1.500.000 ₫"
        holder.ngayTV.text = context.getString(R.string.a15_ngay_di_ve, ngayVN(dot.ngayDi), ngayVN(dot.ngayVe))
        holder.giaTV.text = context.getString(R.string.a15_gia, dinhDangTien(dot.giaNguoiLon), dinhDangTien(dot.giaTreEm))

        // Thanh tiến độ: tổng số chỗ là max, số chỗ đã đặt là progress
        val tongCho = dot.tongCho.toInt()
        val daDat = dot.daDat.toInt()
        holder.choPB.max = tongCho
        holder.choPB.progress = daDat

        val conLai = tongCho - daDat
        if (daDat > 0 && conLai > 0) {
            holder.soChoTV.text = context.getString(R.string.a15_da_dat_con, daDat, tongCho, conLai)
        } else {
            holder.soChoTV.text = context.getString(R.string.a15_da_dat, daDat, tongCho)
        }

        // Nhãn và hàng nút theo trạng thái. Dòng được dùng lại khi cuộn nên gán đủ mọi trường hợp.
        when (dot.trangThai) {
            DotKhoiHanh.MO -> {
                holder.trangThaiTV.setText(R.string.a15_mo)
                holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_xanh)
                holder.trangThaiTV.setTextColor(ContextCompat.getColor(context, R.color.on_trang_thai_tot))
                holder.nutLL.visibility = View.VISIBLE
                // Chỉ hủy được đợt chưa có ai đặt
                if (dot.daDat == 0L) {
                    holder.huyBtn.visibility = View.VISIBLE
                } else {
                    holder.huyBtn.visibility = View.GONE
                }
            }
            DotKhoiHanh.DONG -> {
                holder.trangThaiTV.setText(R.string.a15_da_dong)
                holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_xam)
                holder.trangThaiTV.setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
                holder.nutLL.visibility = View.GONE
            }
            else -> {
                holder.trangThaiTV.setText(R.string.a15_da_huy)
                holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_do)
                holder.trangThaiTV.setTextColor(ContextCompat.getColor(context, R.color.error))
                holder.nutLL.visibility = View.GONE
            }
        }

        // Đợt đã đóng hoặc đã hủy thì làm mờ chữ ngày cho khác đợt đang mở
        if (dot.trangThai == DotKhoiHanh.MO) {
            holder.ngayTV.alpha = 1f
        } else {
            holder.ngayTV.alpha = 0.6f
        }
    }
}
