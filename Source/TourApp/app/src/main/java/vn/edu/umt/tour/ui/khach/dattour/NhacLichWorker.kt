package vn.edu.umt.tour.ui.khach.dattour

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import vn.edu.umt.tour.R
import java.util.concurrent.TimeUnit

class NhacLichWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val maDon = inputData.getString(KEY_MA_DON).orEmpty()
        val tenTour = inputData.getString(KEY_TEN_TOUR).orEmpty()
        if (maDon.isBlank() || tenTour.isBlank()) return Result.failure()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val coQuyen = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!coQuyen) return Result.success()
        }

        taoKenhThongBao(applicationContext)

        val thongBao = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar)
            .setContentTitle(applicationContext.getString(R.string.c_nhac_lich_tieu_de))
            .setContentText(applicationContext.getString(R.string.c_nhac_lich_noi_dung, tenTour, maDon))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(maDon.hashCode(), thongBao)
        return Result.success()
    }

    companion object {
        const val CHANNEL_ID = "kenh_nhac_lich_tour"
        private const val KEY_MA_DON = "ma_don"
        private const val KEY_TEN_TOUR = "ten_tour"
        private const val MOT_NGAY_MS = 24L * 60L * 60L * 1000L

        private fun tenCongViec(maDon: String) = "nhac_lich_$maDon"

        fun taoKenhThongBao(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.c_nhac_lich_kenh_ten),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.c_nhac_lich_kenh_mo_ta)
                }
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(channel)
            }
        }

        /**
         * Lên lịch nhắc trước ngày khởi hành 1 ngày bằng OneTimeWorkRequest + setInitialDelay.
         * Trả về true nếu đã đặt lịch thành công (ngày đi còn ở tương lai).
         */
        fun datLichNhac(
            context: Context,
            maDon: String,
            tenTour: String,
            ngayDiMs: Long
        ): Boolean {
            val hienTai = System.currentTimeMillis()
            if (ngayDiMs <= hienTai) return false

            val thoiDiemNhac = ngayDiMs - MOT_NGAY_MS
            val treMs = (thoiDiemNhac - hienTai).coerceAtLeast(0L)

            val yeuCau = OneTimeWorkRequestBuilder<NhacLichWorker>()
                .setInitialDelay(treMs, TimeUnit.MILLISECONDS)
                .setInputData(
                    workDataOf(
                        KEY_MA_DON to maDon,
                        KEY_TEN_TOUR to tenTour
                    )
                )
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(tenCongViec(maDon), ExistingWorkPolicy.REPLACE, yeuCau)
            return true
        }

        /** Hủy lịch nhắc nếu đơn đã bị hủy. */
        fun huyLichNhac(context: Context, maDon: String) {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(tenCongViec(maDon))
        }
    }
}