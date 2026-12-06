package vn.edu.umt.tour.ui.quantri.don

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.firestore.ListenerRegistration
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import java.io.File

class DanhSachDonFragment : Fragment() {

    private lateinit var adapter: DonAdapter
    private val danhSachGoc = mutableListOf<DonDat>()
    private val danhSachHienThi = mutableListOf<DonDat>()
    private var ngheDon: ListenerRegistration? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_a16_danh_sach_don, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rv = view.findViewById<RecyclerView>(R.id.danhSachDonRV)
        rv.layoutManager = LinearLayoutManager(requireContext())
        adapter = DonAdapter(danhSachHienThi)
        rv.adapter = adapter

        adapter.onDonClick = { don ->
            moManHinhCon(XuLyDonFragment.newInstance(don.id))
        }

        // E7: chọn đợt rồi xuất CSV
        view.findViewById<View>(R.id.btnXuatCsv).setOnClickListener {
            chonDot { maDot -> xuatCsv(maDot) }
        }

        // E8: chọn đợt rồi mở A23 quét QR
        view.findViewById<View>(R.id.btnQuetQr).setOnClickListener {
            chonDot { maDot -> moManHinhCon(QuetQrFragment.newInstance(maDot)) }
        }

        val timKiemET = view.findViewById<EditText>(R.id.timKiemET)
        timKiemET.addTextChangedListener { text ->
            locDanhSach(view, text.toString(), layTrangThaiHienTai(view))
        }

        // Đổi chip nào cũng lọc lại. Listener này còn được gọi khi xoay máy
        // (Android tự chọn lại chip cũ), nên danh sách lọc lại đúng.
        view.findViewById<ChipGroup>(R.id.chipGroup).setOnCheckedStateChangeListener { _, _ ->
            locDanhSach(view, timKiemET.text.toString(), layTrangThaiHienTai(view))
        }

        // E2: Đọc danh sách đơn thật từ collection don_dat trên Firestore
        ngheDon = KhoQuanTriDon.ngheDanhSachDon { danhSach, loi ->
            if (!isAdded) return@ngheDanhSachDon
            if (loi != null) {
                Toast.makeText(
                    requireContext(),
                    getString(R.string.a16_loi_tai_don, loi.localizedMessage ?: ""),
                    Toast.LENGTH_SHORT
                ).show()
                return@ngheDanhSachDon
            }
            danhSachGoc.clear()
            if (danhSach != null) {
                danhSachGoc.addAll(danhSach)
            }
            locDanhSach(view, timKiemET.text.toString(), layTrangThaiHienTai(view))
        }
    }

    override fun onDestroyView() {
        ngheDon?.remove()
        ngheDon = null
        super.onDestroyView()
    }

    private fun layTrangThaiHienTai(view: View): String? {
        return when {
            view.findViewById<Chip>(R.id.chipChoXacNhan).isChecked -> DonDat.CHO_XAC_NHAN
            view.findViewById<Chip>(R.id.chipDaXacNhan).isChecked -> DonDat.DA_XAC_NHAN
            view.findViewById<Chip>(R.id.chipHoanThanh).isChecked -> DonDat.HOAN_THANH
            view.findViewById<Chip>(R.id.chipDaHuy).isChecked -> DonDat.DA_HUY
            else -> null
        }
    }

    private fun locDanhSach(view: View, keyword: String, trangThai: String?) {
        val tuKhoa = keyword.trim()
        danhSachHienThi.clear()
        danhSachHienThi.addAll(danhSachGoc.filter { don ->
            val matchKeyword = tuKhoa.isEmpty() ||
                    don.id.contains(tuKhoa, true) ||
                    don.tenKhach.contains(tuKhoa, true) ||
                    don.soDienThoai.contains(tuKhoa, true)
            matchKeyword && (trangThai == null || don.trangThai == trangThai)
        })
        adapter.notifyDataSetChanged()

        // Không còn đơn nào thì hiện chữ báo
        val khongCoDonTV = view.findViewById<TextView>(R.id.khongCoDonTV)
        khongCoDonTV.visibility = if (danhSachHienThi.isEmpty()) View.VISIBLE else View.GONE
    }

    // Hộp thoại chọn một đợt trong các đơn đang có (bỏ đơn đã hủy), đợt đi sớm nhất lên đầu
    private fun chonDot(sauKhiChon: (String) -> Unit) {
        val theoDot = danhSachGoc
            .filter { it.trangThai != DonDat.DA_HUY && it.maDot.isNotBlank() }
            .groupBy { it.maDot }
        if (theoDot.isEmpty()) {
            Toast.makeText(requireContext(), R.string.e_chua_co_dot, Toast.LENGTH_SHORT).show()
            return
        }
        val cacMaDot = theoDot.keys.sortedBy { theoDot.getValue(it).first().ngayDi }
        val cacNhan = cacMaDot.map { maDot ->
            val donDau = theoDot.getValue(maDot).first()
            getString(
                R.string.e_nhan_dot,
                donDau.tenTour,
                dinhDangNgay(donDau.ngayDi),
                theoDot.getValue(maDot).size
            )
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.e_chon_dot)
            .setItems(cacNhan.toTypedArray()) { _, viTri -> sauKhiChon(cacMaDot[viTri]) }
            .setNegativeButton(R.string.e_dong, null)
            .show()
    }

    // E7: ghi file CSV vào cacheDir/csv rồi mở bảng chia sẻ (Zalo, Gmail, Drive...)
    private fun xuatCsv(maDot: String) {
        val donCuaDot = danhSachGoc.filter { it.maDot == maDot }
        if (donCuaDot.isEmpty()) return
        val tieuDe = resources.getStringArray(R.array.e_cot_csv).toList()
        val noiDung = KhoQuanTriDon.taoCsvKhachCuaDot(donCuaDot, tieuDe)

        val thuMuc = File(requireContext().cacheDir, "csv")
        thuMuc.mkdirs()
        val file = File(thuMuc, "khach_$maDot.csv")
        file.writeText("\uFEFF" + noiDung) // BOM ở đầu file để Excel đọc đúng tiếng Việt (UTF-8)

        val uri = FileProvider.getUriForFile(
            requireContext(), requireContext().packageName + ".fileprovider", file
        )
        val guiFile = Intent(Intent.ACTION_SEND)
        guiFile.type = "text/csv"
        guiFile.putExtra(Intent.EXTRA_STREAM, uri)
        guiFile.putExtra(
            Intent.EXTRA_SUBJECT,
            getString(R.string.e_tieu_de_csv, donCuaDot.first().tenTour)
        )
        guiFile.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        startActivity(Intent.createChooser(guiFile, getString(R.string.e_gui_csv_qua)))
    }
}
