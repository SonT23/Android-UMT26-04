# Module B: Khám phá tour (Sơn)

Đọc [README.md](README.md) của thư mục này trước. File này chỉ ghi phần riêng của module B.

## Nơi làm việc

| Mục | Giá trị |
|---|---|
| Branch | `feature/layout-kham-pha` |
| Package Kotlin | `Source/TourApp/app/src/main/java/vn/edu/umt/tour/ui/khach/khampha/` |
| File đăng ký màn hình | `ui/khach/khampha/ManHinhB.kt` |
| File chuỗi | `res/values/strings_khampha.xml` và `res/values-en/strings_khampha.xml` (đã có) |
| Ảnh thiết kế | [Docs/ThietKe/B-kham-pha/](../ThietKe/B-kham-pha/) |

## Các màn hình cần làm

| Mã | Ảnh thiết kế | Layout | Lớp Kotlin | Trạng thái |
|---|---|---|---|---|
| A01 | [A01-trang-chu.png](../ThietKe/B-kham-pha/A01-trang-chu.png) | `fragment_a01_trang_chu.xml`, `item_a01_tour_noi_bat.xml`, `item_a01_diem_den.xml` | `TrangChuFragment`, `TourNoiBatAdapter`, `DiemDenAdapter` | Đã xong, dùng làm mẫu cho cả nhóm |
| A02 | [A02-tim-tour.png](../ThietKe/B-kham-pha/A02-tim-tour.png) | `fragment_a02_tim_tour.xml`, `item_a02_tour.xml` | `TimTourFragment`, `TourAdapter` | Đã xong |
| A02 | [A02-tim-tour-bo-loc.png](../ThietKe/B-kham-pha/A02-tim-tour-bo-loc.png) | `dialog_a02_bo_loc.xml` | `BoLocFragment` | Đã xong |
| A03 | [A03-chi-tiet-tour.png](../ThietKe/B-kham-pha/A03-chi-tiet-tour.png) | `fragment_a03_chi_tiet_tour.xml`, `item_a03_lich_trinh.xml`, `item_a03_dot_khoi_hanh.xml` | `ChiTietTourFragment`, `LichTrinhAdapter`, `DotKhoiHanhAdapter` | Đã xong |
| A21 | [A21-yeu-thich-va-da-xem.png](../ThietKe/B-kham-pha/A21-yeu-thich-va-da-xem.png) | `fragment_a21_yeu_thich.xml`, `item_a21_da_xem.xml` | `YeuThichFragment`, `DaXemAdapter` | Đã xong |
| A22 | [A22-ban-do-lich-trinh.png](../ThietKe/B-kham-pha/A22-ban-do-lich-trinh.png) | `fragment_a22_ban_do_lich_trinh.xml` (dọc và `layout-land/` ngang), `item_a22_diem_dung.xml`, `item_a22_chip_ngay.xml` | `BanDoLichTrinhFragment`, `DiemDungAdapter`, `BanDo.kt` | Đã xong (B8) |

Từ tuần 9, A01, A02, A03 đọc Firestore qua `KhoTour.kt` (collection `tour`, `dot_khoi_hanh`, `diem_den`, chỉ đọc). `DuLieuMau.kt` còn các lớp hiển thị (`TourMau`, `DotMau`, `LichTrinhMau`, `DiemDungMau`…). A22 cũng đọc tour qua `KhoTour.kt` (B8).

Chỗ khác với ảnh thiết kế, sẽ làm khi nối chức năng:

- A02: chip lọc ghi tên mục ("Điểm đến", "Tháng") thay vì giá trị đang chọn; chưa có dòng "Đang tải thêm…".
- A02 Bộ lọc: màn hình riêng thay cho bảng trượt; khoảng giá là 2 ô nhập "Từ / Đến" thay cho thanh kéo.
- A03: một ảnh giữ chỗ thay cho ảnh vuốt ngang, chưa có dấu chấm chỉ trang ảnh.
- A21: dải báo mất mạng ẩn khi chạy, chỉ hiện trong bản xem trước của Layout Editor.
- A22: nền xám và biểu tượng ghim thay cho bản đồ thật; chưa vẽ đường nối giữa các điểm.

## Chỉ dẫn từng màn hình

### A02 Tìm tour

- Tiêu đề, ô tìm (`EditText` nền `@drawable/bg_o_tim`, biểu tượng `ic_search` bên trái, `ic_close` bên phải).
- Hàng chip lọc: `HorizontalScrollView` chứa `ChipGroup`. Chip "Bộ lọc (2)" có `app:chipIcon="@drawable/ic_tune"`.
- Dòng "12 tour" bên trái, "Giá tăng dần" bên phải (`TextView` màu `?attr/colorPrimary`).
- `RecyclerView` dọc chiếm phần còn lại. Mỗi dòng (`item_a02_tour.xml`) là `MaterialCardView`: ảnh giữ chỗ 80dp bên trái; bên phải là tên, dòng mô tả, giá (`?attr/colorTertiary`), nhãn "Còn N chỗ" (`bg_nhan`) hoặc "Hết chỗ" (`bg_nhan_xam`); biểu tượng tim ở góc phải.
- Dòng "Đang tải thêm…" ở cuối danh sách làm khi nối API.

### A02 Bộ lọc

- Trong ảnh đây là bảng trượt từ dưới lên. Giai đoạn này dựng thành một màn hình riêng (`BoLocFragment`), đăng ký là `ManHinh("A02", "Bộ lọc")`.
- "Điểm đến": `Spinner`. "Khoảng giá": hai `EditText` nhập giá thấp nhất và cao nhất (thanh kéo hai đầu làm sau).
- "Tháng khởi hành", "Số ngày", "Sắp xếp": mỗi mục một `ChipGroup`.
- Hai nút cuối: nút chữ "Xóa lọc" và nút chính "Xem 12 tour".

### A03 Chi tiết tour

- Bọc trong `ScrollView`. Ảnh đầu trang: `ImageView` cao 260dp nền `?attr/colorSurfaceVariant` (vuốt ngang nhiều ảnh làm sau). Ba nút tròn đè lên ảnh: `ic_arrow_back`, `ic_share`, `ic_favorite` trên nền `bg_tron_trang`.
- Tên tour, dòng địa điểm có `ic_place`, giá.
- "LỊCH TRÌNH": `RecyclerView` với `android:nestedScrollingEnabled="false"`, mỗi dòng gồm "Ngày 1" và tiêu đề ngày.
- Nút viền "Xem bản đồ lịch trình" có `app:icon="@drawable/ic_map"`.
- "ĐỢT KHỞI HÀNH": `RecyclerView` thứ hai, mỗi dòng gồm ngày, giá, nhãn chỗ trống và nút "Đặt". Đợt hết chỗ: nút đặt `android:enabled="false"`.

### A21 Yêu thích và đã xem

- Hai tab "Yêu thích (3)" và "Đã xem gần đây": hai `TextView` nằm ngang, tab đang chọn có `View` gạch chân màu `?attr/colorPrimary`.
- Dải báo mất mạng: `TextView` nền `?attr/colorTertiaryContainer`.
- Danh sách yêu thích: `RecyclerView` dùng lại `item_a02_tour.xml` và `TourAdapter`.
- "ĐÃ XEM GẦN ĐÂY": `RecyclerView` ngang, mỗi ô (`item_a21_da_xem.xml`) gồm ảnh giữ chỗ, tên, thời điểm xem có `ic_schedule`.

### A22 Bản đồ lịch trình

- Bản đồ thật bằng thư viện osmdroid (bản đồ OpenStreetMap, không cần khóa API, không cần tài khoản thanh toán như Google Maps SDK): `org.osmdroid.views.MapView` chiếm cả màn hình, ghim `ic_ghim_ban_do`, đường nối các điểm (`Polyline`), dòng "© OpenStreetMap contributors" (`CopyrightOverlay`, bắt buộc).
- Ô tiêu đề bo tròn phía trên có `ic_arrow_back`; chip "Tất cả" có sẵn, chip "Ngày 1, 2…" tạo trong code theo `lichTrinh` của tour; nút tròn `ic_xem_ca` đưa bản đồ về vừa khít các điểm (thay cho `ic_my_location` trong ảnh thiết kế, vì "vị trí của tôi" phải xin quyền vị trí).
- Khối thông tin phía dưới: tên ngày, `RecyclerView` các điểm dừng (số thứ tự trong vòng tròn `bg_tron_nhat`, tên, giờ, khoảng cách đường thẳng tới điểm trước), nút chính "Chỉ đường bằng Google Maps" (mở app Google Maps bằng Intent, không cần khóa API). Màn hình ngang: khối này nằm bên phải (`layout-land/`).

## Đăng ký màn hình và commit

```kotlin
val manHinhB: List<ManHinh> = listOf(
    ManHinh("A01", "Trang chủ") { TrangChuFragment() },
    ManHinh("A02", "Tìm tour") { TimTourFragment() },
)
```

Mỗi màn hình một commit: `[+] Layout A02 Tìm tour`, `[+] Layout A02 Bộ lọc`, `[+] Layout A03 Chi tiết tour`, `[+] Layout A21 Yêu thích và đã xem`, `[+] Layout A22 Bản đồ lịch trình`.

## Việc làm sau, không thuộc giai đoạn này

Gọi API, kéo xuống để làm mới, tải thêm khi cuộn, Room (yêu thích, đã xem, lịch sử tìm), chia sẻ tour, bản đồ thật.
