# Module D: Quản trị tour (Phúc)

Đọc [README.md](README.md) của thư mục này trước. File này chỉ ghi phần riêng của module D.

## Nơi làm việc

| Mục | Giá trị |
|---|---|
| Branch | `feature/layout-quan-tri-tour` |
| Package Kotlin | `Source/TourApp/app/src/main/java/vn/edu/umt/tour/ui/quantri/tour/` |
| File đăng ký màn hình | `ui/quantri/tour/ManHinhD.kt` |
| File chuỗi | `res/values/strings_quantritour.xml` (tự tạo; bản tiếng Anh ở `res/values-en/` làm sau cũng được) |
| Ảnh thiết kế | [Docs/ThietKe/D-quan-tri-tour/](../ThietKe/D-quan-tri-tour/) |

## Các màn hình cần làm

| Mã | Ảnh thiết kế | Layout | Lớp Kotlin | Trạng thái |
|---|---|---|---|---|
| A12 | [A12-diem-den.png](../ThietKe/D-quan-tri-tour/A12-diem-den.png) | `fragment_a12_diem_den.xml`, `item_a12_diem_den.xml` | `DiemDenFragment`, `DiemDenAdapter` | Đã xong |
| A12 | (bảng "Sửa điểm đến" trong cùng ảnh) | `dialog_a12_sua_diem_den.xml` | `SuaDiemDenFragment` | Đã xong |
| A13 | [A13-danh-sach-tour.png](../ThietKe/D-quan-tri-tour/A13-danh-sach-tour.png) | `fragment_a13_danh_sach_tour.xml`, `item_a13_tour.xml` | `DanhSachTourFragment`, `TourAdapter` | Đã xong |
| A15 | [A15-dot-khoi-hanh.png](../ThietKe/D-quan-tri-tour/A15-dot-khoi-hanh.png) | `fragment_a15_dot_khoi_hanh.xml`, `item_a15_dot.xml` | `DotKhoiHanhFragment`, `DotAdapter` | Đã xong |
| A14 | [A14-them-sua-tour.png](../ThietKe/D-quan-tri-tour/A14-them-sua-tour.png) | `fragment_a14_them_sua_tour.xml`, `item_a14_ngay.xml` | `ThemSuaTourFragment`, `NgayAdapter` | Đã xong |
| A24 | [A24-chon-vi-tri.png](../ThietKe/D-quan-tri-tour/A24-chon-vi-tri.png) | `fragment_a24_chon_vi_tri.xml` | `ChonViTriFragment` | Đã xong |

Từ tuần 9, A12, A13, A14, A15 đọc, ghi Firestore qua `KhoQuanTriTour.kt` (xem mục "Tuần 9: nối Firestore" ở cuối). A24 là bản đồ OpenStreetMap thật (D8, xem mục "D8 Chọn vị trí trên bản đồ"). Màu đều lấy từ thuộc tính theme nên giao diện tối tự đổi theo.

Chỗ khác với ảnh thiết kế:

- A12: "Sửa điểm đến" là màn hình riêng thay cho bảng trượt. Nút ba chấm mở menu Sửa, Xóa (D1).
- A13: nút ba chấm của thẻ mở menu Sửa, Đợt khởi hành, Ẩn hoặc Hiện (D2). Chip lọc và ô tìm (bấm nút tìm trên bàn phím) lọc trên dữ liệu Firestore.
- A15: đọc các đợt của tour từ Firestore (D4). Nút "Đóng đợt", "Hủy đợt" hỏi lại rồi đổi `trangThai`; thêm, sửa đợt ở màn hình riêng `SuaDotFragment` (chọn ngày bằng MaterialDatePicker).
- A14: ảnh chụp bằng CameraX hoặc chọn trong máy (D6); dải báo lưu nháp hiện khi có bản nháp (D7). Lịch trình kéo thả, sửa, xóa ngày được (D5). Bấm "Lưu" kiểm tra tên trống, số ngày từ 1, số đêm không lớn hơn số ngày, rồi ghi lên Firestore (D3).
- A24: bản đồ OpenStreetMap (osmdroid, dùng chung với B8) thay cho Google Maps, vì không cần khóa API và tài khoản thanh toán.
- A14 có thêm mục "Điểm tập trung" và màn hình "Điểm dừng" của từng ngày (D8), không có trong ảnh thiết kế.

Nên làm theo thứ tự trong bảng: ba màn hình danh sách trước, form dài A14 sau, A24 cuối.

Tên lớp `DiemDenAdapter` và `TourAdapter` trùng với lớp của module B nhưng khác package nên không sao. Tên file layout thì không được trùng, vì vậy luôn kèm mã màn hình.

Dữ liệu mẫu đặt trong file `DuLieuMau.kt` của package mình: các lớp `DiemDenMau`, `TourMau`, `DotMau` và hàm tạo danh sách như trong ảnh. Xem cách viết ở `ui/khach/khampha/DuLieuMau.kt`.

## Chỉ dẫn từng màn hình

### A12 Điểm đến

- Thanh trên: `ic_arrow_back`, tiêu đề, `ic_add` bên phải.
- `RecyclerView` dọc. Mỗi dòng (`item_a12_diem_den.xml`): ảnh giữ chỗ 48dp (`ImageView` nền `@drawable/bg_anh_trong`, hình `@drawable/ic_image`), tên điểm đến, dòng "Lâm Đồng, 2 tour", `ic_more_vert` bên phải. Dưới mỗi dòng có `View` cao 1dp làm đường kẻ.
- Adapter viết theo mẫu `ui/khach/khampha/DiemDenAdapter.kt`.

### A12 Sửa điểm đến

- Trong ảnh đây là bảng trượt từ dưới lên. Giai đoạn này dựng thành một màn hình riêng, đăng ký là `ManHinh("A12", "Sửa điểm đến")`.
- Tiêu đề, ô "Tên điểm đến" (`TextInputLayout`), "Tỉnh thành" (`Spinner` với `ArrayAdapter` và mảng tên tỉnh mẫu), ô "Mô tả" nhiều dòng.
- Dòng "Vị trí trên bản đồ" kèm tọa độ bên trái, nút viền "Chọn trên bản đồ" bên phải.
- Hai nút cuối căn phải: nút chữ "Hủy", nút chính "Lưu".

### A13 Danh sách tour

- Tiêu đề, `ic_add` và `ic_more_vert` bên phải.
- Ô tìm: `EditText` nền `@drawable/bg_o_tim` có `ic_search` bên trái (xem ô tìm trong `fragment_a01_trang_chu.xml`).
- Hàng chip lọc: `ChipGroup` 4 chip.
- `RecyclerView` chiếm phần còn lại. Mỗi dòng (`item_a13_tour.xml`) là `MaterialCardView`: ảnh giữ chỗ 80dp; tên; dòng mô tả; hàng nhãn; dòng "2 đợt đang mở"; `ic_more_vert` ở góc phải.
- Nhãn: "Đang hiện" nền `bg_nhan_xanh` chữ `@color/on_trang_thai_tot`; "Nổi bật" nền `bg_nhan`; "Đang ẩn" nền `bg_nhan_xam`. Nhãn "Nổi bật" ẩn hiện bằng `visibility` trong `onBindViewHolder`.
- Nút nổi "Thêm tour": `ExtendedFloatingActionButton` neo góc dưới phải, `app:icon="@drawable/ic_add"`.
- **Không vẽ thanh điều hướng dưới** có trong ảnh.

### A15 Đợt khởi hành

- Thanh trên: `ic_arrow_back`, tiêu đề hai dòng (tên màn hình và tên tour), `ic_download` bên phải.
- Hàng chip lọc 4 chip, `RecyclerView`, nút nổi "Thêm đợt".
- Mỗi dòng (`item_a15_dot.xml`) là `MaterialCardView`: ngày đi và về; nhãn "Mở" (`bg_nhan_xanh`) hoặc "Đã đóng" (`bg_nhan_xam`); dòng giá; thanh tiến độ; dòng "Đã đặt 3/4 chỗ, còn 1 chỗ"; hàng nút chữ "Sửa", "Đóng đợt", "Hủy đợt".
- Thanh tiến độ: `ProgressBar` kiểu ngang (đoạn XML ở bảng tra trong README của TourApp). Trong `onBindViewHolder` đặt `max` bằng tổng số chỗ và `progress` bằng số chỗ đã đặt.
- Nút "Hủy đợt" thêm `android:textColor="?attr/colorError"`. Đợt đã đóng thì ẩn cả hàng nút.

### A14 Thêm, sửa tour

- Thanh trên: `ic_arrow_back`, tiêu đề, chữ "Lưu" màu `?attr/colorPrimary` bên phải. Phần còn lại bọc trong `ScrollView`.
- Dải báo lưu nháp: `TextView` nền `?attr/colorTertiaryContainer`, chữ `?attr/colorOnTertiaryContainer`.
- "ẢNH": `HorizontalScrollView` chứa `LinearLayout` ngang gồm 3 ảnh giữ chỗ 72dp và ô "Thêm ảnh" (`ic_add` kèm chữ). Chụp và chọn ảnh thật (D3, D6) làm sau.
- "THÔNG TIN": ô "Tên tour"; "Điểm đến" là `Spinner`; "Số ngày" và "Số đêm" là 2 ô nhập nằm ngang, mỗi ô `layout_weight="1"`, `android:inputType="number"`.
- Hai công tắc "Nổi bật trên trang chủ" và "Hiện tour cho khách": `MaterialSwitch`.
- "LỊCH TRÌNH": `RecyclerView` có `android:nestedScrollingEnabled="false"`. Mỗi dòng (`item_a14_ngay.xml`): `ic_drag_handle`, "Ngày 1", tiêu đề ngày, `ic_more_vert`. Kéo thả đổi thứ tự (D5) làm sau.
- Nút viền "Thêm ngày" có `app:icon="@drawable/ic_add"`. Bấm thì thêm một phần tử vào danh sách và gọi `notifyItemInserted` là thấy dòng mới.

### A24 Chọn vị trí

- Bản đồ: `org.osmdroid.views.MapView` chiếm cả màn hình (D8).
- Ô tìm bo tròn phía trên có `ic_arrow_back`; `ImageView` `ic_place` màu `?attr/colorPrimary` ở chính giữa; dòng gợi ý "Kéo bản đồ để đặt ghim"; nút tròn `ic_my_location` (nền `bg_tron_trang`).
- Khối thông tin sát đáy nền `?attr/colorSurface`: nhãn "Vị trí điểm đến", tên địa điểm, tọa độ, nút chính "Dùng vị trí này".

## Đăng ký màn hình và commit

Sau mỗi màn hình, thêm một dòng vào `ui/quantri/tour/ManHinhD.kt`:

```kotlin
val manHinhD: List<ManHinh> = listOf(
    ManHinh("A12", "Điểm đến") { DiemDenFragment() },
    ManHinh("A12", "Sửa điểm đến") { SuaDiemDenFragment() },
)
```

Commit từng màn hình, ví dụ cho A12:

```bash
git add Source/TourApp/app/src/main/res/layout/fragment_a12_diem_den.xml
git add Source/TourApp/app/src/main/res/layout/item_a12_diem_den.xml
git add Source/TourApp/app/src/main/res/values/strings_quantritour.xml
git add Source/TourApp/app/src/main/java/vn/edu/umt/tour/ui/quantri/tour/
git commit -m "[+] Layout A12 Điểm đến"
git push -u origin feature/layout-quan-tri-tour
```

Các commit tiếp theo: `[+] Layout A12 Sửa điểm đến`, `[+] Layout A13 Danh sách tour`, `[+] Layout A15 Đợt khởi hành`, `[+] Layout A14 Thêm, sửa tour`, `[+] Layout A24 Chọn vị trí`.

## Tuần 9: nối Firestore (D1, D2, D3, D4)

- Mọi câu đọc, ghi của module D nằm trong `ui/quantri/tour/KhoQuanTriTour.kt`. Màn hình không gọi `FirebaseFirestore` trực tiếp.
- A12, A13 **nghe thay đổi** (`addSnapshotListener`), nên thêm, sửa, ẩn ở màn hình khác xong quay lại là thấy ngay. Màn hình gọi `remove()` trong `onDestroyView` để thôi nghe.
- Đọc bằng lớp trong `model/` (`toObject(Tour::class.java)`), rồi gán `id` bằng id của document. Ghi bằng `Map` để không lưu thêm trường `id`.
- Mã mới: `DD` hoặc `T` cộng số lớn nhất đang có cộng 1 (`maTiepTheo`, có unit test).
- D1: sửa tên điểm đến thì đổi luôn `tenDiemDen` trong các tour của điểm đến đó (một lô ghi). Xóa thì hỏi lại Firestore còn tour nào dùng điểm đến này không, còn thì không xóa.
- D2: Ẩn hoặc Hiện chỉ đổi trường `hienThi`.
- D3: mở bằng `ThemSuaTourFragment.newInstance(maTour)`, mã `null` là thêm mới. Sửa chỉ đổi các trường có trên A14; `giaTu` (D4 tính), `moTa`, `anh` (D6), `diemTapTrung` (D8) giữ nguyên. Lịch trình giữ `moTa` và `diemDung` của từng ngày. Dữ liệu đang soạn nằm trong `ThemSuaTourViewModel` nên xoay máy không mất.

- D4: A15 mở bằng `DotKhoiHanhFragment.newInstance(maTour)` (menu "Đợt khởi hành" ở A13). Thêm đợt mã mới `DTxx`, `daDat = 0`; sửa không đụng `daDat`. Kiểm tra: ngày về không trước ngày đi, giá trẻ em từ 0 đến giá người lớn, tổng chỗ không ít hơn số đã đặt, đợt đã có người đặt thì chỉ đóng, không hủy. Nút "Hủy đợt" chạy trong transaction, đọc lại `daDat` ngay lúc ghi. Sau mỗi lần lưu, đóng, hủy: `giaTu` của tour = giá người lớn thấp nhất trong các đợt đang mở (không còn đợt mở thì giữ giá cũ).
- Ngày đi, ngày về lưu là 0:00 giờ Việt Nam như dữ liệu mẫu. MaterialDatePicker trả 0:00 giờ UTC nên đổi qua `ngayChonSangGioVN`, `gioVNSangNgayChon` (có unit test), hiện bằng `ngayVN` để máy đặt múi giờ khác vẫn đúng ngày.

## D8 Chọn vị trí trên bản đồ (A24)

- Bản đồ OpenStreetMap bằng osmdroid, cấu hình giống B8 (`userAgentValue` là tên gói, ảnh bản đồ để trong cache). Dòng "© OpenStreetMap contributors" luôn hiện ngay trên khối dưới.
- Ghim đứng yên, người dùng kéo bản đồ. Tọa độ là điểm nằm dưới **mũi ghim**: `setMapCenterOffset` dời tâm bản đồ về mũi ghim để `setCenter` đặt điểm đúng chỗ, còn đọc tọa độ thì dùng `projection.fromPixels` tại mũi ghim (`mapCenter` của osmdroid lấy giữa khung, không tính phần dời).
- Dừng kéo 0,4 giây (`DelayedMapListener`) thì Geocoder tìm tên địa điểm. Ô tìm: Geocoder đổi chữ ra tọa độ, tên lấy đúng chữ người dùng gõ. Nút tròn: xin quyền vị trí rồi về vị trí của máy (`LocationManagerCompat.getCurrentLocation`). Máy không có Geocoder hoặc mất mạng thì vẫn chọn được, chỉ không có tên.
- Mở bằng `ChonViTriFragment.newInstance(khoaKetQua, viDo, kinhDo, ten, nhan)`; bấm "Dùng vị trí này" thì gửi `ViTriChon` qua `setFragmentResult(khoaKetQua, ...)` rồi đóng. Màn hình gọi đăng ký `setFragmentResultListener` trong `onCreate` (theo vòng đời Fragment, vì view của nó bị hủy khi mở A24).
- Tọa độ làm tròn 6 chữ số. Chưa kéo bản đồ thì giữ đúng tọa độ cũ.
- Nơi dùng: A12 Sửa điểm đến (`diem_den.viDo`, `kinhDo`); A14 Điểm tập trung (`tour.diemTapTrung`, bấm tên để sửa); A14 Điểm dừng, mở từ menu của mỗi ngày (`tour.lichTrinh[].diemDung[]`: tên, giờ `HH:mm`, tọa độ, xếp theo giờ). Điểm dừng chỉ lên Firestore khi bấm Lưu ở A14.
- Hàm thuần ở `ViTri.kt` (làm tròn, kiểm tra và chuẩn hóa giờ, ghép tên địa chỉ, bỏ mã Plus Code) có unit test `ViTriTest`.

## D6 Ảnh tour (A14)

- Không dùng Firebase Storage (cần gói trả phí). Ảnh được nén nhỏ rồi lưu thẳng trong `tour.anh` trên Firestore, dạng `data:image/jpeg;base64,...`, nên khách ở máy khác cũng thấy. Mỗi ảnh cạnh dài tối đa 720 px, JPEG giảm chất lượng từ 80 tới khi không quá 70 KB; tối đa 5 ảnh để document không vượt 1 MB. Hàm nén, giải mã ở `data/AnhTour.kt` (dùng chung, module B gọi `AnhTour.giaiMa` để hiện ảnh).
- Ô "Thêm ảnh" hỏi: Chụp ảnh (màn hình `ChupAnhFragment`: CameraX `PreviewView` + `ImageCapture`, đổi camera trước/sau, xin quyền camera khi mở) hoặc Chọn ảnh trong máy (Photo Picker, không phải xin quyền bộ nhớ).
- Ảnh camera trả về kèm số độ cần xoay (`imageInfo.rotationDegrees`), `AnhTour.nen` xoay lại cho đúng chiều. Ảnh chọn trong máy đọc bằng `ImageDecoder` (tự xoay theo EXIF từ Android 9).
- Bấm một ảnh: Đặt làm ảnh đại diện (chuyển lên đầu) hoặc Xóa. Ảnh lên Firestore khi bấm Lưu ở A14. A13 hiện ảnh đại diện trên thẻ tour.
- Unit test `AnhTourTest` (kích thước thu nhỏ, hệ số lấy mẫu, nhận dạng chuỗi ảnh).

## D7 Nháp khi mất mạng (A14)

- Bảng Room `nhap_tour` (`data/local/NhapTour.kt`, `NhapTourDao.kt`), `AppDatabase` lên version 4. Mỗi tour một dòng: khóa là mã tour, tour đang thêm mới dùng khóa `MOI`; cột `du_lieu` là cả form dạng JSON (`BanNhap.kt`, có unit test `BanNhapTest`).
- Rời A14 (Back, mở màn hình khác, tắt app) khi form khác lúc mở thì tự lưu nháp. Mở lại tour đó thì đổ bản nháp vào form, dải báo "Đang mở bản nháp lưu lúc…"; chạm dải để bỏ nháp và đọc lại Firestore.
- Bấm Lưu lúc mất mạng (`KhoNhapTour.coMang`): lưu nháp với `cho_gui = 1`, dải báo "Đã lưu nháp lúc… sẽ gửi khi có mạng lại", và hẹn WorkManager (`GuiNhapTourWorker`, điều kiện có mạng). Có mạng lại (kể cả đã đóng app) thì worker gửi bằng `KhoQuanTriTour.luuTour` rồi xóa bản nháp.
- Lưu lên Firestore thành công thì xóa bản nháp của tour đó.
- Giới hạn: chỉ giữ một bản nháp cho tour thêm mới (khóa `MOI`).
