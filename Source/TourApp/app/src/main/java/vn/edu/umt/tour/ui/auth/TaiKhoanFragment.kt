package vn.edu.umt.tour.ui.auth

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.AnhTour
import vn.edu.umt.tour.model.NguoiDung
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.ui.khung.KhungTabActivity
import vn.edu.umt.tour.util.laMatKhauHopLe
import vn.edu.umt.tour.util.laSoDienThoaiHopLe

class TaiKhoanFragment : Fragment(R.layout.fragment_a10_tai_khoan) {

    private var hopThoaiMatKhau: AlertDialog? = null
    private var uidChupAnh: String? = null
    private val chupAnh = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { anh ->
        val uid = uidChupAnh
        uidChupAnh = null
        if (uid != null && anh != null && FirebaseAuth.getInstance().currentUser?.uid == uid) {
            luuAnhDaiDien(uid, anh)
        }
    }

    private val xinQuyenMayAnh = registerForActivityResult(ActivityResultContracts.RequestPermission()) { daCap ->
        if (daCap && uidChupAnh == FirebaseAuth.getInstance().currentUser?.uid && uidChupAnh != null) {
            moMayAnh()
        } else {
            uidChupAnh = null
            if (!daCap && isAdded) thongBao(R.string.a10_can_quyen_may_anh)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        uidChupAnh = savedInstanceState?.getString("uid_chup_anh")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("uid_chup_anh", uidChupAnh)
        super.onSaveInstanceState(outState)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val auth = FirebaseAuth.getInstance()
        val trongTourApp = activity is KhungTabActivity
        val nguoiDung = auth.currentUser.takeIf { trongTourApp }
        val dangXuat = view.findViewById<View>(R.id.dangXuatLL)

        view.findViewById<View>(R.id.caiDatIV).setOnClickListener { moCaiDat() }
        view.findViewById<View>(R.id.caiDatLL).setOnClickListener { moCaiDat() }
        if (!trongTourApp) {
            hienBanXemThu(view)
            return
        }
        dangXuat.setOnClickListener {
            auth.signOut()
            veManHinhDangNhap(requireActivity())
        }
        if (nguoiDung == null) {
            hienTaiKhoanKhach(view)
            return
        }

        docHoSo(view, nguoiDung)
    }

    override fun onDestroyView() {
        hopThoaiMatKhau?.dismiss()
        hopThoaiMatKhau = null
        super.onDestroyView()
    }

    private fun hienBanXemThu(view: View) {
        hienTen(view, DuLieuMau.HO_TEN)
        view.findViewById<TextView>(R.id.emailTV).text = DuLieuMau.EMAIL
        view.findViewById<TextInputLayout>(R.id.hoTenTIL).editText?.setText(DuLieuMau.HO_TEN)
        view.findViewById<TextInputLayout>(R.id.soDienThoaiTIL).editText?.setText(DuLieuMau.SO_DIEN_THOAI)
        view.findViewById<View>(R.id.doiAnhIV).setOnClickListener { thongBao(R.string.a10_doi_anh) }
        view.findViewById<View>(R.id.luuBtn).setOnClickListener { thongBao(R.string.a10_luu_thay_doi) }
        view.findViewById<View>(R.id.doiMatKhauLL).setOnClickListener { thongBao(R.string.a10_doi_mat_khau) }
        view.findViewById<View>(R.id.dangXuatLL).setOnClickListener {
            startActivity(Intent(requireContext(), AuthActivity::class.java))
            requireActivity().finish()
        }
    }

    private fun hienTaiKhoanKhach(view: View) {
        view.findViewById<TextView>(R.id.hoTenTV).setText(R.string.a10_chua_dang_nhap)
        view.findViewById<TextView>(R.id.anhDaiDienTV).text = "?"
        for (id in listOf(
            R.id.doiAnhIV, R.id.thongTinTV, R.id.hoTenTIL, R.id.soDienThoaiTIL,
            R.id.luuBtn, R.id.doiMatKhauLL
        )) {
            view.findViewById<View>(id).isVisible = false
        }
        view.findViewById<TextView>(R.id.dangXuatTV).setText(R.string.a06_dang_nhap)
        view.findViewById<View>(R.id.dangXuatLL).isVisible = activity is KhungTabActivity
    }

    private fun docHoSo(view: View, nguoiDung: FirebaseUser) {
        val hoTenTIL = view.findViewById<TextInputLayout>(R.id.hoTenTIL)
        val dienThoaiTIL = view.findViewById<TextInputLayout>(R.id.soDienThoaiTIL)
        val luuBtn = view.findViewById<Button>(R.id.luuBtn)
        val doiAnh = view.findViewById<ImageView>(R.id.doiAnhIV)
        val doiMatKhau = view.findViewById<View>(R.id.doiMatKhauLL)
        val hoTenTV = view.findViewById<TextView>(R.id.hoTenTV)

        hoTenTV.setText(R.string.a10_dang_tai)
        luuBtn.isEnabled = false
        hoTenTIL.isEnabled = false
        dienThoaiTIL.isEnabled = false
        doiAnh.isEnabled = false
        doiMatKhau.isEnabled = false

        val hienLoiDocHoSo = {
            luuBtn.isEnabled = true
            hoTenTV.setText(R.string.a06_loi_doc_ho_so)
            luuBtn.setText(R.string.a00_thu_lai)
            luuBtn.setOnClickListener { docHoSo(view, nguoiDung) }
        }
        hoSoTaiKhoan(nguoiDung.uid).get().addOnSuccessListener { document ->
            if (!dangHien(view, nguoiDung.uid)) return@addOnSuccessListener
            val hoSo = document.toObject(NguoiDung::class.java)
            if (hoSo == null) {
                hienLoiDocHoSo()
                return@addOnSuccessListener
            }

            hienTen(view, hoSo.hoTen)
            view.findViewById<TextView>(R.id.emailTV).text = hoSo.email.ifBlank { nguoiDung.email.orEmpty() }
            hoTenTIL.editText?.setText(hoSo.hoTen)
            dienThoaiTIL.editText?.setText(hoSo.soDienThoai)

            hoTenTIL.isEnabled = true
            dienThoaiTIL.isEnabled = true
            doiMatKhau.isEnabled = true
            doiMatKhau.setOnClickListener { moDoiMatKhau(nguoiDung) }
            doiAnh.setOnClickListener { batDauChupAnh(nguoiDung.uid) }
            viewLifecycleOwner.lifecycleScope.launch {
                val anh = withContext(Dispatchers.Default) { AnhTour.giaiMa(hoSo.anhDaiDien) }
                if (dangHien(view, nguoiDung.uid)) {
                    if (anh != null) hienAnh(view, anh)
                    doiAnh.isEnabled = true
                }
            }
            luuBtn.isEnabled = true
            luuBtn.setText(R.string.a10_luu_thay_doi)
            luuBtn.setOnClickListener {
                luuHoSo(view, nguoiDung.uid, hoTenTIL, dienThoaiTIL, luuBtn)
            }
        }.addOnFailureListener {
            if (dangHien(view, nguoiDung.uid)) hienLoiDocHoSo()
        }
    }

    private fun luuHoSo(
        view: View,
        uid: String,
        hoTenTIL: TextInputLayout,
        dienThoaiTIL: TextInputLayout,
        luuBtn: Button
    ) {
        val hoTen = hoTenTIL.editText?.text?.toString().orEmpty().trim()
        val soDienThoai = dienThoaiTIL.editText?.text?.toString().orEmpty().replace(" ", "")

        hoTenTIL.error = if (hoTen.isBlank()) getString(R.string.a07_loi_ho_ten) else null
        dienThoaiTIL.error = if (!soDienThoai.laSoDienThoaiHopLe()) {
            getString(R.string.a07_loi_so_dien_thoai)
        } else null
        if (hoTenTIL.error != null || dienThoaiTIL.error != null) return

        luuBtn.isEnabled = false
        hoSoTaiKhoan(uid).update(mapOf("hoTen" to hoTen, "soDienThoai" to soDienThoai))
            .addOnSuccessListener {
                if (!dangHien(view, uid)) return@addOnSuccessListener
                luuBtn.isEnabled = true
                hienTen(view, hoTen)
                thongBao(R.string.a10_da_luu)
            }.addOnFailureListener {
                if (!dangHien(view, uid)) return@addOnFailureListener
                luuBtn.isEnabled = true
                thongBao(R.string.a10_loi_luu)
            }
    }

    private fun hienTen(view: View, hoTen: String) {
        view.findViewById<TextView>(R.id.hoTenTV).text = hoTen
        val kyTuTen = hoTen.trim().substringAfterLast(' ').take(1).uppercase()
        view.findViewById<TextView>(R.id.anhDaiDienTV).text = kyTuTen
    }

    private fun batDauChupAnh(uid: String) {
        uidChupAnh = uid
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            moMayAnh()
        } else {
            xinQuyenMayAnh.launch(Manifest.permission.CAMERA)
        }
    }

    private fun moMayAnh() {
        try {
            chupAnh.launch(null)
        } catch (_: ActivityNotFoundException) {
            uidChupAnh = null
            thongBao(R.string.a10_khong_co_may_anh)
        }
    }

    private fun luuAnhDaiDien(uid: String, anh: Bitmap) {
        val doiAnh = view?.findViewById<ImageView>(R.id.doiAnhIV)
        doiAnh?.isEnabled = false
        lifecycleScope.launch {
            val anhNen = withContext(Dispatchers.Default) { AnhTour.nen(anh) }
            if (FirebaseAuth.getInstance().currentUser?.uid != uid) return@launch

            hoSoTaiKhoan(uid).update("anhDaiDien", anhNen).addOnSuccessListener {
                val giaoDien = view ?: return@addOnSuccessListener
                if (!dangHien(giaoDien, uid)) return@addOnSuccessListener
                hienAnh(giaoDien, anh)
                giaoDien.findViewById<ImageView>(R.id.doiAnhIV).isEnabled = true
            }.addOnFailureListener {
                val giaoDien = view ?: return@addOnFailureListener
                if (!dangHien(giaoDien, uid)) return@addOnFailureListener
                giaoDien.findViewById<ImageView>(R.id.doiAnhIV).isEnabled = true
                thongBao(R.string.a10_loi_luu_anh)
            }
        }
    }

    private fun hienAnh(view: View, anh: Bitmap) {
        val anhIV = view.findViewById<ImageView>(R.id.anhDaiDienIV)
        anhIV.clipToOutline = true
        anhIV.setImageBitmap(anh)
        anhIV.isVisible = true
        view.findViewById<TextView>(R.id.anhDaiDienTV).isVisible = false
    }

    private fun moDoiMatKhau(nguoiDung: FirebaseUser) {
        val email = nguoiDung.email ?: return
        val form = layoutInflater.inflate(R.layout.dialog_a10_doi_mat_khau, null)
        val matKhauCu = form.findViewById<TextInputLayout>(R.id.matKhauCuTIL)
        val matKhauMoi = form.findViewById<TextInputLayout>(R.id.matKhauMoiTIL)
        val nhapLai = form.findViewById<TextInputLayout>(R.id.nhapLaiTIL)
        val hopThoai = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.a10_doi_mat_khau)
            .setView(form)
            .setNegativeButton(R.string.a19_huy, null)
            .setPositiveButton(R.string.a10_doi_mat_khau, null)
            .show()
        hopThoaiMatKhau = hopThoai

        val nutLuu = hopThoai.getButton(AlertDialog.BUTTON_POSITIVE)
        val nutHuy = hopThoai.getButton(AlertDialog.BUTTON_NEGATIVE)
        nutLuu.setOnClickListener {
            val cu = matKhauCu.editText?.text?.toString().orEmpty()
            val moi = matKhauMoi.editText?.text?.toString().orEmpty()
            val xacNhan = nhapLai.editText?.text?.toString().orEmpty()

            matKhauCu.error = if (cu.isEmpty()) getString(R.string.a06_nhap_mat_khau) else null
            matKhauMoi.error = if (!moi.laMatKhauHopLe()) getString(R.string.a07_loi_mat_khau) else null
            nhapLai.error = if (xacNhan != moi) getString(R.string.a07_loi_nhap_lai) else null
            if (matKhauCu.error != null || matKhauMoi.error != null || nhapLai.error != null) {
                return@setOnClickListener
            }

            hopThoai.setCancelable(false)
            nutLuu.isEnabled = false
            nutHuy.isEnabled = false
            nguoiDung.reauthenticate(EmailAuthProvider.getCredential(email, cu))
                .onSuccessTask { nguoiDung.updatePassword(moi) }
                .addOnSuccessListener {
                    if (!hopThoai.isShowing || !isAdded) return@addOnSuccessListener
                    hopThoai.dismiss()
                    thongBao(R.string.a10_da_doi_mat_khau)
                }.addOnFailureListener { loi ->
                    if (!hopThoai.isShowing || !isAdded) return@addOnFailureListener
                    hopThoai.setCancelable(true)
                    nutLuu.isEnabled = true
                    nutHuy.isEnabled = true
                    when (loi) {
                        is FirebaseAuthRecentLoginRequiredException -> {
                            hopThoai.dismiss()
                            thongBao(R.string.a10_can_dang_nhap_lai)
                            FirebaseAuth.getInstance().signOut()
                            veManHinhDangNhap(requireActivity())
                        }
                        is FirebaseAuthInvalidCredentialsException ->
                            matKhauCu.error = getString(R.string.a10_mat_khau_cu_sai)
                        else -> thongBao(R.string.a10_loi_doi_mat_khau)
                    }
                }
        }
    }

    private fun dangHien(view: View, uid: String): Boolean =
        this.view === view && FirebaseAuth.getInstance().currentUser?.uid == uid

    private fun moCaiDat() {
        parentFragmentManager.beginTransaction()
            .replace(R.id.khung, CaiDatFragment())
            .addToBackStack(null)
            .commit()
    }

    private fun thongBao(chuoi: Int) {
        Toast.makeText(requireContext(), chuoi, Toast.LENGTH_SHORT).show()
    }
}
