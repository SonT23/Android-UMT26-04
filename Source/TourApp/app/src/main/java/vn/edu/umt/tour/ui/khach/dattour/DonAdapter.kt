package vn.edu.umt.tour.ui.khach.dattour

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import vn.edu.umt.tour.util.dinhDangTien

class DonAdapter(
    private var danhSachDon: List<DonDat> = emptyList(),
    private val onClick: (DonDat) -> Unit
) : RecyclerView.Adapter<DonAdapter.DonViewHolder>() {

    class DonViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvMaDon: TextView = view.findViewById(R.id.tv_ma_don)
        val tvTrangThai: TextView = view.findViewById(R.id.tv_trang_thai)
        val tvTenTour: TextView = view.findViewById(R.id.tv_ten_tour)
        val tvNgay: TextView = view.findViewById(R.id.tv_ngay)
        val tvSoNguoi: TextView = view.findViewById(R.id.tv_so_nguoi)
        val tvTongTien: TextView = view.findViewById(R.id.tv_tong_tien)
    }

    fun capNhat(danhSachMoi: List<DonDat>) {
        danhSachDon = danhSachMoi
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DonViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_a08_don, parent, false)
        return DonViewHolder(view)
    }

    override fun onBindViewHolder(holder: DonViewHolder, position: Int) {
        val context = holder.itemView.context
        val don = danhSachDon[position]
        holder.tvMaDon.text = don.id
        holder.tvTenTour.text = don.tenTour
        holder.tvNgay.text = if (don.ngayDi > 0L) dinhDangNgay(don.ngayDi) else ""
        holder.tvSoNguoi.text = KhoDatTour.dinhDangSoNguoi(
            context,
            don.soNguoiLon.toInt(),
            don.soTreEm.toInt()
        )
        holder.tvTongTien.text = dinhDangTien(don.tongTien)

        holder.tvTrangThai.text = KhoDatTour.tenTrangThaiDon(context, don.trangThai)
        holder.tvTrangThai.setBackgroundResource(KhoDatTour.nenTrangThaiDon(don.trangThai))

        holder.itemView.setOnClickListener { onClick(don) }
    }

    override fun getItemCount() = danhSachDon.size
}