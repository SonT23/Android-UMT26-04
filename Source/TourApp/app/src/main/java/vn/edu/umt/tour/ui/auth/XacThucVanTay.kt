package vn.edu.umt.tour.ui.auth

import android.content.Context
import androidx.annotation.StringRes
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt

internal object XacThucVanTay {
    private const val PHUONG_THUC = BiometricManager.Authenticators.BIOMETRIC_STRONG

    fun khaDung(context: Context): Boolean =
        BiometricManager.from(context).canAuthenticate(PHUONG_THUC) == BiometricManager.BIOMETRIC_SUCCESS

    fun thongTin(context: Context, @StringRes tieuDe: Int, @StringRes nutHuy: Int): BiometricPrompt.PromptInfo =
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(context.getString(tieuDe))
            .setAllowedAuthenticators(PHUONG_THUC)
            .setNegativeButtonText(context.getString(nutHuy))
            .build()
}
