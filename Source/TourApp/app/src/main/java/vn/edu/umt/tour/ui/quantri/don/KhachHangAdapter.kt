package vn.edu.umt.tour.ui.quantri.don

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.materialswitch.MaterialSwitch
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.NguoiDung

class KhachHangAdapter(private val danhSachKhach: List<NguoiDung>) :
    RecyclerView.Adapter<KhachHangAdapter.KhachViewHolder>() {

    var soDonTheoKhach: Map<String, Int> = emptyMap()
    var onKhachClick: ((NguoiDung) -> Unit)? = null
    var onDoiKhoa: ((NguoiDung, Boolean) -> Unit)? = null

    class KhachViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val avatarTV: TextView = itemView.findViewById(R.id.avatarTV)
        val tenTV: TextView = itemView.findViewById(R.id.tenTV)
        val thongTinTV: TextView = itemView.findViewById(R.id.thongTinTV)
        val soTourTV: TextView = itemView.findViewById(R.id.soTourTV)
        val trangThaiTV: TextView = itemView.findViewById(R.id.trangThaiTV)
        val switchHoatDong: MaterialSwitch = itemView.findViewById(R.id.switchHoatDong)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KhachViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_a18_khach_hang, parent, false)
        return KhachViewHolder(view)
    }

    override fun onBindViewHolder(holder: KhachViewHolder, position: Int) {
        val khach = danhSachKhach[position]
        val context = holder.itemView.context
        val soDon = soDonTheoKhach[khach.id] ?: 0

        val kyTuDau = khach.hoTen.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"
        holder.avatarTV.text = kyTuDau
        holder.tenTV.text = khach.hoTen
        holder.thongTinTV.text = listOf(khach.soDienThoai, khach.email)
            .filter { it.isNotBlank() }
            .joinToString(" · ")

        if (khach.biKhoa) {
            holder.soTourTV.text = context.getString(R.string.a18_so_don_da_khoa, soDon)
            holder.soTourTV.setTextColor(Color.parseColor("#FFBA1A1A"))
            holder.trangThaiTV.text = context.getString(R.string.e_bi_khoa)
            holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_do)
        } else {
            holder.soTourTV.text = context.getString(R.string.a18_so_don, soDon)
            holder.soTourTV.setTextColor(Color.parseColor("#FF43474E"))
            holder.trangThaiTV.text = context.getString(R.string.e_hoat_dong)
            holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_xanh)
        }

        // Gỡ listener cũ trước khi đặt lại trạng thái để tránh gọi Firestore khi cuộn danh sách
        holder.switchHoatDong.setOnCheckedChangeListener(null)
        holder.switchHoatDong.isChecked = !khach.biKhoa
        holder.switchHoatDong.setOnCheckedChangeListener { _, isChecked ->
            val biKhoaMoi = !isChecked
            if (biKhoaMoi != khach.biKhoa) {
                onDoiKhoa?.invoke(khach, biKhoaMoi)
            }
        }

        holder.itemView.setOnClickListener {
            onKhachClick?.invoke(khach)
        }
    }

    override fun getItemCount(): Int = danhSachKhach.size
}
