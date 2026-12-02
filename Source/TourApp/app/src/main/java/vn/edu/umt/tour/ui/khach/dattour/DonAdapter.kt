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
        val don = danhSachDon[position]
        holder.tvMaDon.text = don.id
        holder.tvTenTour.text = don.tenTour
        holder.tvNgay.text = if (don.ngayDi > 0L) dinhDangNgay(don.ngayDi) else ""
        holder.tvSoNguoi.text = if (don.soTreEm > 0L) {
            "${don.soNguoiLon} người lớn, ${don.soTreEm} trẻ em"
        } else {
            "${don.soNguoiLon} người lớn"
        }
        holder.tvTongTien.text = dinhDangTien(don.tongTien)

        when (don.trangThai) {
            DonDat.CHO_XAC_NHAN -> {
                holder.tvTrangThai.text = "Chờ xác nhận"
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xam)
            }
            DonDat.DA_XAC_NHAN -> {
                holder.tvTrangThai.text = "Đã xác nhận"
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xanh_duong)
            }
            DonDat.HOAN_THANH -> {
                holder.tvTrangThai.text = "Hoàn thành"
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xanh)
            }
            DonDat.DA_HUY -> {
                holder.tvTrangThai.text = "Đã hủy"
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_do)
            }
            else -> {
                holder.tvTrangThai.text = don.trangThai
                holder.tvTrangThai.setBackgroundResource(R.drawable.bg_nhan_xam)
            }
        }

        holder.itemView.setOnClickListener { onClick(don) }
    }

    override fun getItemCount() = danhSachDon.size
}