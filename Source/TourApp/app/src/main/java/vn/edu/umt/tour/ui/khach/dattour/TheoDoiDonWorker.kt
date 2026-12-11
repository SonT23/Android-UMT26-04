package vn.edu.umt.tour.ui.khach.dattour

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import vn.edu.umt.tour.R
import vn.edu.umt.tour.data.Collections
import vn.edu.umt.tour.data.local.AppDatabase
import vn.edu.umt.tour.data.local.TrangThaiDon
import vn.edu.umt.tour.model.DonDat
import vn.edu.umt.tour.ui.auth.CaiDatLuu
import vn.edu.umt.tour.ui.khung.SplashActivity
import java.util.concurrent.TimeUnit

/** Đồng bộ trạng thái đơn định kỳ khi ứng dụng ở nền. */
class TheoDoiDonWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val uid = inputData.getString(KEY_UID).orEmpty()
        if (uid.isBlank() || FirebaseAuth.getInstance().currentUser?.uid != uid) return Result.success()

        return try {
            val snapshot = Tasks.await(
                FirebaseFirestore.getInstance().collection(Collections.DON_DAT)
                    .whereEqualTo("maKhach", uid)
                    .get()
            )
            runBlocking {
                snapshot.documents.forEach { doc ->
                    doc.toObject(DonDat::class.java)?.let { don ->
                        TheoDoiDonXuLy.xuLy(applicationContext, don)
                    }
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        private const val KEY_UID = "uid_khach"
        private const val UNIQUE_WORK = "theo_doi_don_"

        /** Đăng ký một worker định kỳ cho tài khoản đang đăng nhập. */
        fun datLichTheoDoi(context: Context) {
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
            val request = PeriodicWorkRequestBuilder<TheoDoiDonWorker>(15, TimeUnit.MINUTES)
                .setConstraints(
                    Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
                )
                .setInputData(workDataOf(KEY_UID to uid))
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_WORK + uid,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}

/** Dùng chung cho snapshot realtime và worker nền để chỉ báo khi trạng thái đã biết thay đổi. */
internal object TheoDoiDonXuLy {
    private val mutex = Mutex()
    private const val CHANNEL_ID = "kenh_cap_nhat_don"

    suspend fun xuLy(context: Context, don: DonDat) = mutex.withLock {
        if (don.id.isBlank()) return@withLock
        val appContext = context.applicationContext
        val dao = AppDatabase.layDatabase(appContext).trangThaiDonDao()
        val cu = dao.layTheoMaDon(don.id)
        if (cu == null) {
            dao.luu(TrangThaiDon(don.id, don.trangThai))
            return@withLock
        }
        if (cu.trangThai == don.trangThai) return@withLock

        dao.luu(TrangThaiDon(don.id, don.trangThai))
        if (don.trangThai == DonDat.DA_HUY) {
            NhacLichWorker.huyLichNhac(appContext, don.id)
        }
        if (CaiDatLuu.capNhatDonBat(appContext)) guiThongBao(appContext, don)
    }

    private fun guiThongBao(context: Context, don: DonDat) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.c_cap_nhat_don_kenh_ten),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = context.getString(R.string.c_cap_nhat_don_kenh_mo_ta) }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val moApp = Intent(context, SplashActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, don.id.hashCode(), moApp, PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle(context.getString(R.string.c_cap_nhat_don_tieu_de))
            .setContentText(context.getString(
                R.string.c_cap_nhat_don_noi_dung,
                don.tenTour,
                KhoDatTour.tenTrangThaiDon(context, don.trangThai)
            ))
            .setContentIntent(pendingIntent)
            .setOnlyAlertOnce(true)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(
            "cap_nhat_don_${don.id}", don.id.hashCode(), notification
        )
    }
}
