package vn.edu.umt.tour.ui.quantri.tour

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import vn.edu.umt.tour.data.local.AppDatabase
import vn.edu.umt.tour.data.local.NhapTour
import vn.edu.umt.tour.model.Tour
import kotlin.coroutines.resume

/**
 * D7 Nháp khi mất mạng: đọc, ghi bảng nhap_tour (Room) và hẹn gửi bản nháp khi có mạng lại.
 * Ghi, xóa chạy trên phạm vi riêng (không theo màn hình) để rời A14 xong vẫn ghi xong.
 */
object KhoNhapTour {

    private val phamVi = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val TEN_VIEC = "gui_nhap_tour"

    private fun dao(context: Context) = AppDatabase.layDatabase(context).nhapTourDao()

    suspend fun lay(context: Context, khoa: String): NhapTour? = dao(context).lay(khoa)

    fun luu(context: Context, nhap: NhapTour) {
        val ctx = context.applicationContext
        phamVi.launch { dao(ctx).luu(nhap) }
    }

    fun xoa(context: Context, khoa: String) {
        val ctx = context.applicationContext
        phamVi.launch { dao(ctx).xoa(khoa) }
    }

    /** Máy có mạng dùng được không (đã kết nối và Android đã kiểm tra ra được Internet) */
    fun coMang(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val kha = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return kha.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            kha.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /** Hẹn WorkManager gửi các bản nháp chờ gửi khi có mạng (đóng app vẫn chạy) */
    fun henGui(context: Context) {
        val viec = OneTimeWorkRequestBuilder<GuiNhapTourWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(TEN_VIEC, ExistingWorkPolicy.REPLACE, viec)
    }
}

/**
 * Chạy khi có mạng: gửi từng bản nháp chờ gửi lên Firestore bằng KhoQuanTriTour.luuTour,
 * gửi được thì xóa bản nháp. Lỗi (mạng chập chờn) thì để WorkManager thử lại sau.
 */
class GuiNhapTourWorker(context: Context, thamSo: WorkerParameters) : CoroutineWorker(context, thamSo) {

    override suspend fun doWork(): Result {
        val dao = AppDatabase.layDatabase(applicationContext).nhapTourDao()
        var conLoi = false
        for (nhap in dao.layChoGui()) {
            val tour = banNhapTuJson(nhap.duLieu)
                ?.thanhTour(if (nhap.khoa == KHOA_TOUR_MOI) "" else nhap.khoa)
            if (tour == null) {
                dao.xoa(nhap.khoa) // bản nháp hỏng, không gửi được bao giờ
                continue
            }
            if (guiLen(tour)) dao.xoa(nhap.khoa) else conLoi = true
        }
        return if (conLoi) Result.retry() else Result.success()
    }

    private suspend fun guiLen(tour: Tour): Boolean = suspendCancellableCoroutine { tiep ->
        KhoQuanTriTour.luuTour(tour) { ma, _ -> if (tiep.isActive) tiep.resume(ma != null) }
    }
}
