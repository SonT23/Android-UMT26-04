package vn.edu.umt.tour.ui.quantri.don

import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import vn.edu.umt.tour.R
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.util.dinhDangNgay
import java.io.File

// E7: hai hàm dùng chung cho A16 (mọi đơn) và A15 (đơn của một tour)

/** Hộp thoại chọn một đợt trong các đơn đưa vào (bỏ đơn đã hủy), đợt đi sớm nhất lên đầu. */
fun Fragment.chonDotCoDon(dsDon: List<DonDat>, sauKhiChon: (String) -> Unit) {
    val theoDot = dsDon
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

/** Ghi file CSV danh sách khách của một đợt vào cacheDir/csv rồi mở bảng chia sẻ (Zalo, Gmail, Drive...). */
fun Fragment.xuatCsvKhach(dsDon: List<DonDat>, maDot: String) {
    val donCuaDot = dsDon.filter { it.maDot == maDot }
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
