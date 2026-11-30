package vn.edu.umt.tour.ui.quantri.don

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien

class DonAdapter(private val danhSachDon: List<DonDat>) :
    RecyclerView.Adapter<DonAdapter.DonViewHolder>() {

    var onDonClick: ((DonDat) -> Unit)? = null

    class DonViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val maDonTV: TextView = itemView.findViewById(R.id.maDonTV)
        val trangThaiTV: TextView = itemView.findViewById(R.id.trangThaiTV)
        val tenKhachTV: TextView = itemView.findViewById(R.id.tenKhachTV)
        val tenTourTV: TextView = itemView.findViewById(R.id.tenTourTV)
        val tongTienTV: TextView = itemView.findViewById(R.id.tongTienTV)
        val soKhachTV: TextView = itemView.findViewById(R.id.soKhachTV)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_a16_don, parent, false)
        return DonViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonViewHolder, position: Int) {
        val don = danhSachDon[position]
        val context = holder.itemView.context

        holder.maDonTV.text = don.id
        holder.trangThaiTV.text = KhoQuanTriDon.tenTrangThaiDon(context, don.trangThai)
        holder.trangThaiTV.setBackgroundResource(KhoQuanTriDon.nenTrangThaiDon(don.trangThai))

        holder.tenKhachTV.text = if (don.soDienThoai.isNotBlank()) {
            "${don.tenKhach} · ${don.soDienThoai}"
        } else {
            don.tenKhach
        }
        holder.tenTourTV.text = if (don.ngayDi > 0L) {
            "${don.tenTour} · ${dinhDangNgay(don.ngayDi)}"
        } else {
            don.tenTour
        }
        holder.tongTienTV.text = dinhDangTien(don.tongTien)
        val soKhach = don.soNguoiLon + don.soTreEm
        holder.soKhachTV.text = "$soKhach ${context.getString(R.string.e_khach)}"

        holder.itemView.setOnClickListener {
            onDonClick?.invoke(don)
        }
    }

    override fun getItemCount(): Int = danhSachDon.size
}
