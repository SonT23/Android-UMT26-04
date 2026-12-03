package vn.edu.umt.tour.ui.khach.khampha

import vn.edu.umt.tour.model.NgayLichTrinh
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// B8 Bản đồ lịch trình (A22): các hàm tính toán không cần bản đồ, không cần máy ảo nên unit test được
// (xem BanDoTest.kt). Màn hình BanDoLichTrinhFragment dùng các hàm này rồi vẽ lên bản đồ.

// Một điểm dừng sẽ ghim lên bản đồ: thuộc ngày thứ mấy, tên, giờ, tọa độ
class DiemTrenBanDo(
    val ngay: Long,
    val ten: String,
    val gio: String,
    val viDo: Double,
    val kinhDo: Double
)

// Các điểm dừng có tọa độ của ngày được chọn, theo đúng thứ tự trong lịch trình.
// viTri = 0 là cả hành trình (mọi ngày nối nhau), viTri = 1, 2, 3… là phần tử thứ 1, 2, 3… của lichTrinh.
// Điểm chưa có tọa độ (viDo, kinhDo đều bằng 0, tức là quản trị chưa chọn ở D8) thì bỏ qua.
fun diemDungTheoNgay(lichTrinh: List<NgayLichTrinh>, viTri: Int): ArrayList<DiemTrenBanDo> {
    val ketQua = ArrayList<DiemTrenBanDo>()
    for (i in lichTrinh.indices) {
        if (viTri != 0 && viTri != i + 1) continue
        val ngay = lichTrinh[i]
        for (diem in ngay.diemDung) {
            if (coToaDo(diem.viDo, diem.kinhDo)) {
                ketQua.add(DiemTrenBanDo(ngay.ngay, diem.ten, diem.gio, diem.viDo, diem.kinhDo))
            }
        }
    }
    return ketQua
}

// Tọa độ mặc định của model là 0, 0 (giữa biển, gần châu Phi), nghĩa là chưa chọn
fun coToaDo(viDo: Double, kinhDo: Double): Boolean {
    return viDo != 0.0 || kinhDo != 0.0
}

// Khoảng cách đường thẳng giữa hai điểm (km), công thức haversine trên mặt cầu bán kính 6371 km.
// Đường đi thật bằng xe sẽ dài hơn.
fun khoangCachKm(viDo1: Double, kinhDo1: Double, viDo2: Double, kinhDo2: Double): Double {
    val banKinh = 6371.0
    val dViDo = Math.toRadians(viDo2 - viDo1)
    val dKinhDo = Math.toRadians(kinhDo2 - kinhDo1)
    val a = sin(dViDo / 2) * sin(dViDo / 2) +
            cos(Math.toRadians(viDo1)) * cos(Math.toRadians(viDo2)) * sin(dKinhDo / 2) * sin(dKinhDo / 2)
    return 2 * banKinh * asin(sqrt(a))
}

// Link chỉ đường của Google Maps (dạng "Maps URLs", không cần khóa API).
// Không ghi điểm xuất phát nên Google Maps tự lấy vị trí hiện tại của máy; đi qua các điểm theo thứ tự,
// điểm cuối là đích. Google Maps nhận tối đa 9 điểm đi qua, các điểm thừa ở giữa bị bỏ.
// Dấu | giữa các điểm phải viết là %7C trong link.
fun linkChiDuong(diem: List<DiemTrenBanDo>): String {
    val dich = diem.last()
    var link = "https://www.google.com/maps/dir/?api=1&destination=${dich.viDo},${dich.kinhDo}"
    val diQua = diem.dropLast(1).take(9)
    if (diQua.isNotEmpty()) {
        link += "&waypoints=" + diQua.joinToString("%7C") { "${it.viDo},${it.kinhDo}" }
    }
    return link
}
