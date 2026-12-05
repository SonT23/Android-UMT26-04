package vn.edu.umt.tour.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import vn.edu.umt.tour.R
import vn.edu.umt.tour.ui.khung.AuthActivity
import vn.edu.umt.tour.util.laEmailHopLe

class QuenMatKhauFragment : Fragment(R.layout.fragment_a20_quen_mat_khau) {

    private val guiEmail: QuenMatKhauViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val emailTIL = view.findViewById<TextInputLayout>(R.id.emailTIL)
        val huongDanTV = view.findViewById<TextView>(R.id.huongDanTV)
        val guiEmailBtn = view.findViewById<Button>(R.id.guiEmailBtn)

        view.findViewById<ImageView>(R.id.quayLaiIV).setOnClickListener { quayLai() }
        emailTIL.editText?.doAfterTextChanged { emailTIL.error = null }
        guiEmailBtn.setOnClickListener {
            if (guiEmail.trangThai.value == R.string.a20_da_gui) {
                quayLai()
                return@setOnClickListener
            }
            val email = emailTIL.editText?.text?.toString().orEmpty().trim()
            if (!email.laEmailHopLe()) {
                emailTIL.error = getString(R.string.a07_loi_email)
            } else if (activity is AuthActivity) {
                guiEmail.gui(email, resources.configuration.locales[0].language)
            } else {
                Toast.makeText(requireContext(), R.string.a06_dung_launcher_chinh, Toast.LENGTH_SHORT).show()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                guiEmail.trangThai.collect { trangThai ->
                    val daGui = trangThai == R.string.a20_da_gui
                    val dangGui = trangThai == R.string.a20_dang_gui
                    emailTIL.isVisible = !daGui
                    emailTIL.isEnabled = !dangGui
                    guiEmailBtn.isEnabled = !dangGui
                    guiEmailBtn.setText(when {
                        daGui -> R.string.a20_ve_dang_nhap
                        dangGui -> R.string.a20_dang_gui
                        else -> R.string.a20_gui_email
                    })
                    huongDanTV.setText(when (trangThai) {
                        R.string.a20_da_gui, R.string.a20_loi_gui -> trangThai
                        else -> R.string.a20_huong_dan
                    })
                }
            }
        }
    }

    private fun quayLai() {
        requireActivity().onBackPressedDispatcher.onBackPressed()
    }
}

internal class QuenMatKhauViewModel : ViewModel() {
    private val ketQua = MutableStateFlow<Int?>(null)
    val trangThai = ketQua.asStateFlow()

    fun gui(email: String, ngonNgu: String) {
        if (ketQua.value == R.string.a20_dang_gui) return
        ketQua.value = R.string.a20_dang_gui
        val auth = FirebaseAuth.getInstance()
        auth.setLanguageCode(ngonNgu)
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener { ketQua.value = R.string.a20_da_gui }
            .addOnFailureListener { loi ->
                ketQua.value = if (loi is FirebaseAuthInvalidUserException) {
                    R.string.a20_da_gui
                } else {
                    R.string.a20_loi_gui
                }
            }
    }
}
