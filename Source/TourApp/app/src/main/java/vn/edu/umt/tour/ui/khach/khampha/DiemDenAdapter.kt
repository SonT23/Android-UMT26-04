package vn.edu.umt.tour.ui.khach.khampha

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R

// Một ô điểm đến ở A01: tên lấy từ collection diem_den, ảnh mượn ảnh đại diện của một tour
// đến nơi đó (collection diem_den chưa có ảnh). Rỗng thì hiện hình giữ chỗ.
class DiemDenMau(val ten: String, var anh: String = "")

// Ảnh cho ô điểm đến: ảnh đại diện của tour đầu tiên đến nơi đó mà có ảnh, không có thì "".
fun anhDiemDen(ten: String, tours: List<TourMau>): String =
    tours.firstOrNull { it.diemDen == ten && it.anh != "" }?.anh ?: ""

// Adapter cho danh sách điểm đến cuộn ngang ở A01
class DiemDenAdapter(private val diemDen: List<DiemDenMau>) :
    RecyclerView.Adapter<DiemDenAdapter.ViewHolder>() {

    // Bấm một điểm đến: TrangChuFragment mở A02 lọc sẵn theo điểm đến đó
    var onDiemDenClick: ((String) -> Unit)? = null

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tenTV = itemView.findViewById<TextView>(R.id.tenTV)
        val anhTourIV = itemView.findViewById<ImageView>(R.id.anhTourIV)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(R.layout.item_a01_diem_den, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return diemDen.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val muc = diemDen[position]
        holder.tenTV.text = muc.ten
        hienAnhTour(holder.anhTourIV, muc.anh, ANH_NHO)
        holder.itemView.setOnClickListener { onDiemDenClick?.invoke(muc.ten) }
    }
}
