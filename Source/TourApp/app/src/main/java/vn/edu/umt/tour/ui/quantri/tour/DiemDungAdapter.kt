package vn.edu.umt.tour.ui.quantri.tour

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DiemDung

// Adapter cho danh sách điểm dừng của một ngày ở A14 Điểm dừng (item_a14_diem_dung.xml)
class DiemDungAdapter(private val ds: List<DiemDung>) :
    RecyclerView.Adapter<DiemDungAdapter.ViewHolder>() {

    // Fragment gán: bấm nút tùy chọn của điểm nào (nut để mở menu ngay dưới nút đó)
    var onTuyChonClick: ((nut: View, viTri: Int) -> Unit)? = null

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val gioTV = itemView.findViewById<TextView>(R.id.gioTV)
        val tenTV = itemView.findViewById<TextView>(R.id.tenTV)
        val toaDoTV = itemView.findViewById<TextView>(R.id.toaDoTV)

        init {
            val tuyChonIV = itemView.findViewById<ImageView>(R.id.tuyChonIV)
            tuyChonIV.setOnClickListener {
                val viTri = bindingAdapterPosition
                if (viTri != RecyclerView.NO_POSITION) onTuyChonClick?.invoke(tuyChonIV, viTri)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_a14_diem_dung, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = ds.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val diem = ds[position]
        holder.gioTV.text = diem.gio
        holder.tenTV.text = diem.ten
        holder.toaDoTV.text = chuoiToaDo(diem.viDo, diem.kinhDo)
            ?: holder.itemView.context.getString(R.string.a12_chua_chon_vi_tri)
    }
}
