package vn.edu.umt.tour.ui.quantri.tour

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.Tour

// Một thẻ ở A13: tour đọc từ Firestore kèm số đợt đang mở của tour đó
data class DongTour(val tour: Tour, val soDotMo: Int)

// Adapter cho danh sách tour quản trị ở A13 (item_a13_tour.xml).
// Trùng tên với TourAdapter của module B nhưng khác package nên không sao.
class TourAdapter(private val tours: List<DongTour>) :
    RecyclerView.Adapter<TourAdapter.ViewHolder>() {

    // Fragment gán hai hàm này để biết người dùng bấm vào thẻ hay bấm nút tùy chọn.
    // nut là nút tùy chọn vừa bấm, để Fragment mở menu ngay dưới nút đó.
    var onTourClick: ((DongTour) -> Unit)? = null
    var onTuyChonClick: ((nut: View, dong: DongTour) -> Unit)? = null

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tenTV = itemView.findViewById<TextView>(R.id.tenTV)
        val moTaTV = itemView.findViewById<TextView>(R.id.moTaTV)
        val trangThaiTV = itemView.findViewById<TextView>(R.id.trangThaiTV)
        val noiBatTV = itemView.findViewById<TextView>(R.id.noiBatTV)
        val soDotTV = itemView.findViewById<TextView>(R.id.soDotTV)
        val tuyChonIV = itemView.findViewById<ImageView>(R.id.tuyChonIV)

        init {
            // NO_POSITION xảy ra khi bấm đúng lúc danh sách đang đổi: bỏ qua
            itemView.setOnClickListener {
                val viTri = bindingAdapterPosition
                if (viTri != RecyclerView.NO_POSITION) onTourClick?.invoke(tours[viTri])
            }
            tuyChonIV.setOnClickListener {
                val viTri = bindingAdapterPosition
                if (viTri != RecyclerView.NO_POSITION) onTuyChonClick?.invoke(tuyChonIV, tours[viTri])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(R.layout.item_a13_tour, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int {
        return tours.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val dong = tours[position]
        val tour = dong.tour
        val context = holder.itemView.context
        holder.tenTV.text = tour.ten
        // "Đà Lạt, 3 ngày 2 đêm"
        holder.moTaTV.text = context.getString(R.string.a13_mo_ta_dong, tour.tenDiemDen, tour.soNgay, tour.soDem)
        holder.soDotTV.text = context.getString(R.string.a13_so_dot, dong.soDotMo)

        // Dòng được dùng lại khi cuộn nên phải gán đủ cả hai trường hợp
        if (tour.hienThi) {
            holder.trangThaiTV.setText(R.string.a13_dang_hien)
            holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_xanh)
            holder.trangThaiTV.setTextColor(ContextCompat.getColor(context, R.color.on_trang_thai_tot))
        } else {
            holder.trangThaiTV.setText(R.string.a13_dang_an)
            holder.trangThaiTV.setBackgroundResource(R.drawable.bg_nhan_xam)
            holder.trangThaiTV.setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
        }

        if (tour.noiBat) {
            holder.noiBatTV.visibility = View.VISIBLE
        } else {
            holder.noiBatTV.visibility = View.GONE
        }
    }
}
