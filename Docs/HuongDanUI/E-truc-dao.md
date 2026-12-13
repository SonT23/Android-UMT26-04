# Module E: Quản trị đơn, khách, thống kê (Trúc Đào)

Đọc [README.md](README.md) của thư mục này trước. File này chỉ ghi phần riêng của module E.

## Nơi làm việc

| Mục | Giá trị |
|---|---|
| Branch | `feature/layout-quan-tri-don` |
| Package Kotlin | `Source/TourApp/app/src/main/java/vn/edu/umt/tour/ui/quantri/don/` |
| File đăng ký màn hình | `ui/quantri/don/ManHinhE.kt` |
| File chuỗi | `res/values/strings_quantridon.xml` (tự tạo; bản tiếng Anh ở `res/values-en/` làm sau cũng được) |
| Ảnh thiết kế | [Docs/ThietKe/E-quan-tri-don/](../ThietKe/E-quan-tri-don/) |

## Các màn hình cần làm

| Mã | Ảnh thiết kế | Layout | Lớp Kotlin |
|---|---|---|---|
| A16 | [A16-danh-sach-don.png](../ThietKe/E-quan-tri-don/A16-danh-sach-don.png) | `fragment_a16_danh_sach_don.xml`, `item_a16_don.xml` | `DanhSachDonFragment`, `DonAdapter` |
| A18 | [A18-khach-hang.png](../ThietKe/E-quan-tri-don/A18-khach-hang.png) | `fragment_a18_khach_hang.xml`, `item_a18_khach_hang.xml` | `KhachHangFragment`, `KhachHangAdapter` |
| A17 | [A17-xu-ly-don.png](../ThietKe/E-quan-tri-don/A17-xu-ly-don.png) | `fragment_a17_xu_ly_don.xml` | `XuLyDonFragment` |
| A11 | [A11-tong-quan.png](../ThietKe/E-quan-tri-don/A11-tong-quan.png) | `fragment_a11_tong_quan.xml`, `item_a11_tour_ban_chay.xml` | `TongQuanFragment`, `TourBanChayAdapter` |
| A23 | [A23-quet-qr-checkin.png](../ThietKe/E-quan-tri-don/A23-quet-qr-checkin.png) | `fragment_a23_quet_qr.xml` | `QuetQrFragment` |

Nên làm theo thứ tự trong bảng: hai màn hình danh sách trước, rồi màn hình chi tiết A17, sau đó A11 và A23 là hai màn hình có phần giữ chỗ.

Tên lớp `DonAdapter` trùng với lớp của module C nhưng khác package nên không sao. Tên file layout thì không được trùng, vì vậy luôn kèm mã màn hình.

Dữ liệu mẫu đặt trong file `DuLieuMau.kt` của package mình: các lớp `DonMau`, `KhachMau`, `TourBanChayMau` và hàm tạo danh sách như trong ảnh. Xem cách viết ở `ui/khach/khampha/DuLieuMau.kt`.

## Chỉ dẫn từng màn hình

### A16 Danh sách đơn

- Tiêu đề, `ic_filter_list` bên phải.
- Ô tìm: `EditText` nền `@drawable/bg_o_tim` có `ic_search` bên trái (xem ô tìm trong `fragment_a01_trang_chu.xml`).
- Hàng chip lọc: `ChipGroup` 3 chip.
- `RecyclerView` chiếm phần còn lại. Mỗi dòng (`item_a16_don.xml`) là `MaterialCardView`: mã đơn, nhãn trạng thái ở góc phải, tên khách chữ đậm, dòng tour và ngày, số khách, tổng tiền căn phải màu `?attr/colorTertiary`.
- Nhãn trạng thái đổi nền trong `onBindViewHolder` bằng `setBackgroundResource`: "Chờ xác nhận" dùng `R.drawable.bg_nhan`, "Đã xác nhận" dùng `R.drawable.bg_nhan_xanh_duong`, "Đã hủy" dùng `R.drawable.bg_nhan_do`.
- Adapter viết theo mẫu `ui/khach/khampha/TourNoiBatAdapter.kt`.
- **Không vẽ thanh điều hướng dưới** có trong ảnh (áp dụng cho cả A11 và A18).

### A18 Khách hàng

- Tiêu đề, ô tìm, hàng chip 3 chip, `RecyclerView`.
- Mỗi dòng (`item_a18_khach_hang.xml`): ảnh đại diện là `TextView` 40dp chứa chữ cái đầu, nền `@drawable/bg_tron_nhat`, chữ căn giữa; tên; email; dòng "3 đơn"; `ic_phone` màu `?attr/colorPrimary`; `MaterialSwitch` bên phải. Dưới mỗi dòng có `View` cao 1dp làm đường kẻ.
- Khách đã khóa: công tắc tắt, dòng "0 đơn, đã khóa" đổi sang màu đỏ. Đặt trong `onBindViewHolder`, nhớ viết cả nhánh khách không bị khóa vì dòng được dùng lại khi cuộn.
- Bấm công tắc lúc này chỉ cần đổi giá trị trong dữ liệu mẫu và gọi `notifyItemChanged`.

### A17 Xử lý đơn

- Gốc là `ConstraintLayout`: hai nút "Hủy đơn" và "Xác nhận đơn" ghim sát đáy, phía trên là `ScrollView` cao `0dp`.
- Thanh trên: `ic_arrow_back`, mã đơn và thời điểm đặt (2 dòng), `ic_more_vert`.
- Nhãn trạng thái "Chờ xác nhận" (`bg_nhan`).
- Thẻ khách: `MaterialCardView` chứa ảnh đại diện chữ cái, tên, số điện thoại, email, và 2 nút tròn `ic_phone`, `ic_message` trên nền `bg_tron_nhat`.
- 5 dòng thông tin: mỗi dòng là `LinearLayout` ngang gồm nhãn bên trái (`layout_weight="1"`) và giá trị bên phải, giữa các dòng có đường kẻ 1dp. Tổng tiền màu `?attr/colorTertiary`.
- "THANH TOÁN": thẻ chứa dòng "Đã nhận 0 / 6.500.000 ₫", `ProgressBar` kiểu ngang, nút nhạt "Ghi nhận thanh toán" có `app:icon="@drawable/ic_add"`.
- Nút "Hủy đơn": nút viền, thêm `android:textColor="?attr/colorError"`. Hai nút đáy nằm ngang, mỗi nút `layout_weight="1"`.

### A11 Tổng quan

- Tiêu đề, `ic_notifications` bên phải. Phần còn lại bọc trong `ScrollView`.
- 4 ô số liệu: 2 `LinearLayout` ngang, mỗi hàng 2 ô `layout_weight="1"`. Mỗi ô là `LinearLayout` dọc gồm nhãn nhỏ và số lớn. Nền bo góc tự tạo, mỗi màu một file: `bg_a11_o_cam.xml` (`?attr/colorTertiaryContainer`), `bg_a11_o_xanh.xml` (`?attr/colorPrimaryContainer`), `bg_a11_o_xam.xml` (`?attr/colorSurfaceVariant`); chép từ `bg_anh_trong.xml` rồi đổi màu.
- Biểu đồ cột: thư viện biểu đồ (chức năng E1) làm ở tuần 9. Giờ dựng hình giữ chỗ: một `LinearLayout` ngang cao 160dp có `android:gravity="bottom"`, bên trong là 6 `View` rộng 24dp với chiều cao khác nhau, nền `?attr/colorPrimaryContainer`, cột cuối `?attr/colorPrimary`. Hàng nhãn T6 đến T11 đặt ngay bên dưới.
- "TOUR BÁN CHẠY": `RecyclerView` có `android:nestedScrollingEnabled="false"`, mỗi dòng gồm số thứ tự, tên tour, số khách căn phải.

### A23 Quét QR check-in

- Camera thật (chức năng E8) làm ở tuần 9, và theo Proposal màn hình này sẽ là `QuetQrActivity`. Giờ dựng thành Fragment để xem thử; sau này dùng lại nguyên file layout.
- Nền cả màn hình màu đen (`android:background="@color/black"`), chữ màu trắng. Thanh trên: `ic_close`, tiêu đề "Check-in đợt 20/11".
- Khung ngắm: `View` vuông 260dp ở giữa nửa trên. Nền tự tạo `bg_a23_khung.xml`: `<shape>` có `<stroke android:width="3dp" android:color="@color/white" />` và không có `<solid>`.
- Dòng "Đưa mã QR của khách vào khung" bên dưới khung.
- Khối kết quả sát đáy nền `?attr/colorSurface`: dòng "Đã đến 12/20 khách", `ProgressBar` kiểu ngang, thẻ báo check-in thành công (nền `bg_nhan_xanh`, có `ic_check`), nút viền "Nhập mã đơn thủ công".

## Đăng ký màn hình và commit

Sau mỗi màn hình, thêm một dòng vào `ui/quantri/don/ManHinhE.kt`:

```kotlin
val manHinhE: List<ManHinh> = listOf(
    ManHinh("A16", "Danh sách đơn") { DanhSachDonFragment() },
    ManHinh("A18", "Khách hàng") { KhachHangFragment() },
)
```

Commit từng màn hình, ví dụ cho A16:

```bash
git add Source/TourApp/app/src/main/res/layout/fragment_a16_danh_sach_don.xml
git add Source/TourApp/app/src/main/res/layout/item_a16_don.xml
git add Source/TourApp/app/src/main/res/values/strings_quantridon.xml
git add Source/TourApp/app/src/main/java/vn/edu/umt/tour/ui/quantri/don/
git commit -m "[+] Layout A16 Danh sách đơn"
git push -u origin feature/layout-quan-tri-don
```

Các commit tiếp theo: `[+] Layout A18 Khách hàng`, `[+] Layout A17 Xử lý đơn`, `[+] Layout A11 Tổng quan`, `[+] Layout A23 Quét QR check-in`.

## E7 Xuất CSV danh sách khách của một đợt (A16)

- **Thư viện / thành phần Android**: `androidx.core.content.FileProvider` (khai báo trong `AndroidManifest.xml`, đường dẫn trong `res/xml/file_paths.xml`), `Intent.ACTION_SEND` + `Intent.createChooser`.
- **File đã tạo / sửa**:
  - `AndroidManifest.xml` (khai báo `FileProvider` dùng chung `${applicationId}.fileprovider`), `res/xml/file_paths.xml` (`<cache-path name="csv" path="csv/" />`).
  - `ui/quantri/don/KhoQuanTriDon.kt` (`oCsv`, `taoCsvKhachCuaDot`).
  - `res/layout/fragment_a16_danh_sach_don.xml` (thêm nút `btnXuatCsv` và `btnQuetQr` trên thanh tiêu đề).
  - `ui/quantri/don/DanhSachDonFragment.kt` (`chonDot`, `xuatCsv`).
  - `res/values/strings_quantridon.xml`, `res/values-en/strings_quantridon.xml`.
  - `test/.../ui/quantri/don/KhoQuanTriDonTest.kt` (`oCsv_bocKhiCoDauPhayVaNgoacKep`, `taoCsv_boDonHuy_sapTheoTen`).
- **Cách làm**:
  - Bấm nút chia sẻ ở A16 → hộp thoại `chonDot` gom các đơn chưa hủy theo `maDot`, xếp đợt đi sớm nhất lên đầu.
  - Tạo nội dung CSV gồm 9 cột (`STT`, `Mã đơn`, `Họ tên`, `Số điện thoại`, `Người lớn`, `Trẻ em`, `Còn phải thu`, `Đã đến`, `Ghi chú`), bỏ đơn `DA_HUY`, sắp theo tên khách. Ô chứa dấu phẩy, ngoặc kép hoặc xuống dòng được bọc trong `"..."` và nhân đôi `"`.
  - Ghi file `cacheDir/csv/khach_<maDot>.csv` kèm ký tự BOM (`\uFEFF`) ở đầu để Excel đọc đúng UTF-8 tiếng Việt; lưu trong `cacheDir` nên không cần xin quyền bộ nhớ.
  - Đổi `File` sang `content://` qua `FileProvider.getUriForFile`, gắn `FLAG_GRANT_READ_URI_PERMISSION`, rồi mở bảng chia sẻ Android (`text/csv`).
- **Cách thử**:
  - Mở A16 → bấm nút chia sẻ → chọn một đợt → bảng chia sẻ hiện file `khach_<maDot>.csv`.
  - Gửi qua Gmail hoặc Drive, mở bằng Google Sheets hoặc Excel kiểm tra 9 cột, bỏ đơn đã hủy và hiển thị đúng tiếng Việt.

## ★E8 Quét QR check-in (A23)

- **Thư viện**: `com.journeyapps:zxing-android-embedded:4.3.0` (`gradle/libs.versions.toml`, `app/build.gradle.kts`), dùng chung với C5 (tạo QR ở A09). Quyền `CAMERA` đã có sẵn trong `AndroidManifest.xml` (từ D6).
- **Lý do đổi từ CameraX + ML Kit (ghi trong Proposal) sang zxing-android-embedded**: dùng một thư viện duy nhất cho cả tạo mã (`BarcodeEncoder` ở C5) và quét mã (`BarcodeView` ở E8), ít code hơn, không phải tự phân tích từng khung hình camera.
- **File đã sửa**:
  - `gradle/libs.versions.toml`, `app/build.gradle.kts`.
  - `ui/quantri/don/KhoQuanTriDon.kt` (`kiemTraCheckIn`, `laMaDonHopLe`, `checkIn`, `ngheDonCuaDot`, `demKhachDaDen`).
  - `res/layout/fragment_a23_quet_qr.xml` (thêm `BarcodeView` làm view con đầu tiên nằm dưới khung ngắm; thêm id `dotTV`, `daDenTV`, `phanTramTV`, `tienDoPB`, `checkInTV`).
  - `ui/quantri/don/QuetQrFragment.kt` (`newInstance(maDot)`, xin quyền camera lúc chạy, vòng đời `onResume`/`onPause`, chống quét lặp, nhập mã thủ công trên Firestore, xem danh sách đã check-in).
  - `ui/quantri/don/DanhSachDonFragment.kt` (gắn `btnQuetQr` chọn đợt rồi mở A23), `ui/quantri/don/ManHinhE.kt` (`QuetQrFragment.newInstance("DT02")`).
  - `res/values/strings_quantridon.xml`, `res/values-en/strings_quantridon.xml`.
  - `test/.../ui/quantri/don/KhoQuanTriDonTest.kt` (`kiemTraCheckIn_cacTruongHop`, `laMaDonHopLe_chanChuoiRongVaDauGach`, `demKhachDaDen_chiTinhDonDaXacNhan`).
- **Cách làm**:
  - Xin quyền `CAMERA` lúc chạy bằng `ActivityResultContracts.RequestPermission()`. Nếu người dùng từ chối vẫn dùng được nút nhập mã thủ công.
  - Vòng đời camera: `onResume` mở `quetQrView.resume()` (khi đã có quyền), `onPause` tắt `quetQrView.pause()` để trả camera và tiết kiệm pin.
  - Chống quét lặp bằng cờ `dangXuLy` và `maVuaQuet` (nhập tay đặt lại `maVuaQuet = ""`, không gọi `.uppercase()` vì ID Firestore phân biệt hoa thường).
  - `KhoQuanTriDon.checkIn` kiểm tra `laMaDonHopLe` (chặn chuỗi rỗng, chứa `/`, quá 100 ký tự), sau đó chạy `db.runTransaction` đọc đơn, gọi `kiemTraCheckIn` (kiểm tra tồn tại, đúng `maDot`, không hủy, đã xác nhận, chưa check-in), hợp lệ thì cập nhật `daCheckIn = true` và `checkInLuc`.
  - `ngheDonCuaDot` dùng `whereEqualTo("maDot", maDot)` + `addSnapshotListener` (không thêm `orderBy` để không phải tạo composite index) nên nhiều máy cùng check-in một đợt sẽ tự cập nhật số khách đã đến theo thời gian thực.
- **Cách thử**:
  - **Máy ảo**: A16 → nút camera → chọn đợt (hoặc Xem thử → A23) → cấp quyền camera → thấy hình camera giả; nhập tay mã không tồn tại báo "Không tìm thấy", chuỗi chứa `/` không văng, mã đơn chờ xác nhận báo "chưa được xác nhận"; xoay máy không văng.
  - **Điện thoại thật**: tạo mã QR chứa đúng ID một đơn đã xác nhận (hoặc dùng QR từ A09 của C5) → quét lần 1 hiện thẻ xanh tên + số khách và tăng thanh tiến độ; quét lại báo "đã check-in lúc…"; quét đơn đợt khác báo "không thuộc đợt này"; mở A23 trên 2 máy cùng đợt để kiểm tra đồng bộ số đếm.
