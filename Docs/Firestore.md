# Cấu trúc dữ liệu trên Firestore

> **Bản nháp 21/11 (Sơn soạn, Thịnh xem và sửa).** Lớp trong `model/` của Thịnh đặt tên thuộc tính **giống hệt** tên trường dưới đây, để Firestore đọc thẳng vào lớp được (`document.toObject(Tour::class.java)`). Đổi tên trường thì sửa file này trước, báo nhóm, rồi mới sửa code.

## Quy ước chung

| Loại dữ liệu | Kiểu | Ví dụ |
|---|---|---|
| Mã (id) | `String`, cũng là id của document. Đơn đặt và thanh toán dùng id Firestore tự sinh (20 ký tự) | `"T01"`, `"Xk3f9QbL2mZ7pR1aT0vC"` |
| Tiền | `Long`, tính bằng đồng | `2500000` |
| Ngày giờ | `Long`, mili giây (`System.currentTimeMillis()`) | `1795132800000` |
| Tọa độ | `Double` | `viDo = 11.9404`, `kinhDo = 108.4583` |
| Trạng thái | `String` viết hoa, khai báo hằng số trong `model/` | `"CHO_XAC_NHAN"` |

- Tên collection viết thường, nối bằng `_`. Tên trường viết kiểu `camelCase`, không dấu.
- Mọi thuộc tính trong `model/` có giá trị mặc định (`val ten: String = ""`), vì Firestore tạo đối tượng rỗng rồi mới điền từng trường.
- Giá tiền hiển thị thì định dạng bằng `util/` của Trúc Đào, không lưu chuỗi `"2.500.000 ₫"` vào Firestore.

## Các collection

### `nguoi_dung` — id document = `uid` của Firebase Authentication

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `hoTen` | String | |
| `email` | String | |
| `soDienThoai` | String | 10 số, bắt đầu bằng 0 |
| `vaiTro` | String | `KHACH` hoặc `QUAN_TRI`. A00, A06 đọc trường này để mở `KhachActivity` hay `QuanTriActivity` |
| `biKhoa` | Boolean | E5 khóa, mở tài khoản |
| `anhDaiDien` | String | A5, ảnh JPEG nén dạng `data:image/jpeg;base64,...` như `tour.anh` (nén bằng `AnhTour.nen`, không dùng Cloud Storage), để trống nếu chưa có |
| `taoLuc` | Long | |

### `diem_den` — id `"DD01"`…

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `ten` | String | `"Đà Lạt"` |
| `tinhThanh` | String | `"Lâm Đồng"` |
| `moTa` | String | |
| `viDo`, `kinhDo` | Double | D8 ghi (chọn trên bản đồ ở A24) |
| `anh` | String | |

### `tour` — id `"T01"`…

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `ten` | String | |
| `maDiemDen`, `tenDiemDen` | String | Lưu cả tên để danh sách không phải đọc thêm `diem_den` |
| `soNgay`, `soDem` | Long | |
| `giaTu` | Long | Giá người lớn thấp nhất trong các đợt đang mở |
| `moTa` | String | |
| `anh` | List\<String\> | Ảnh đầu tiên là ảnh đại diện. Mỗi phần tử là ảnh JPEG nén nhỏ dạng `data:image/jpeg;base64,...` (cạnh dài ≤ 720 px, khoảng 70 KB), tối đa 5 ảnh, D6 ghi. Hiện ảnh: `AnhTour.giaiMa(chuoi)` trong `data/AnhTour.kt` trả Bitmap |
| `noiBat` | Boolean | Hiện ở mục Tour nổi bật của A01 |
| `hienThi` | Boolean | `false` thì khách không thấy (D2 ẩn tour) |
| `diemTapTrung` | Map: `ten`, `viDo`, `kinhDo` | D8 ghi, B8 đọc |
| `lichTrinh` | List các Map, mỗi phần tử là một ngày | Xem bên dưới |

Mỗi ngày trong `lichTrinh`: `ngay` (Long, 1, 2, 3…), `tieuDe`, `moTa`, `diemDung` (List các Map: `ten`, `gio` dạng `"08:00"`, `viDo`, `kinhDo`). D5 soạn, B3 và B8 đọc.

### `dot_khoi_hanh` — id `"DT01"`…

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `maTour` | String | |
| `ngayDi`, `ngayVe` | Long | |
| `giaNguoiLon`, `giaTreEm` | Long | |
| `tongCho`, `daDat` | Long | Còn chỗ = `tongCho - daDat` |
| `trangThai` | String | `MO`, `DONG`, `HUY` |

### `don_dat` — id tự sinh, ví dụ `"Xk3f9QbL2mZ7pR1aT0vC"`

Mã đơn chính là id này: 20 ký tự chữ và số, **phân biệt chữ hoa, chữ thường**. C1 tạo bằng `db.collection(Collections.DON_DAT).document()` trong `runTransaction` (`KhoDatTour`), nên hai khách đặt cùng lúc không bị trùng mã. Không tự đặt mã kiểu `DH00124` nữa.

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `maKhach` | String | `uid` của khách |
| `tenKhach`, `soDienThoai` | String | Thông tin liên hệ nhập ở A04 |
| `maTour`, `tenTour` | String | |
| `maDot` | String | |
| `ngayDi` | Long | Chép từ đợt, để danh sách đơn không phải đọc thêm |
| `soNguoiLon`, `soTreEm` | Long | |
| `tongTien` | Long | |
| `daThanhToan` | Long | Tổng các lần ghi nhận ở E4 |
| `ghiChu` | String | |
| `trangThai` | String | `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `HOAN_THANH`, `DA_HUY` |
| `datLuc` | Long | |
| `daCheckIn` | Boolean | E8 đặt thành `true` |
| `checkInLuc` | Long | `0` nếu chưa check-in |

### `thanh_toan` — id tự sinh

| Trường | Kiểu | Ghi chú |
|---|---|---|
| `maDon` | String | |
| `soTien` | Long | |
| `hinhThuc` | String | `CHUYEN_KHOAN`, `TIEN_MAT` |
| `ghiChu` | String | |
| `ghiNhanLuc` | Long | |
| `ghiNhanBoi` | String | `uid` của quản trị |

## Hai chỗ nối giữa các module (đã chốt)

- **Mã QR của đơn (C5 tạo, E8 quét):** nội dung QR chỉ là **nguyên id của đơn**, ví dụ `Xk3f9QbL2mZ7pR1aT0vC`, không kèm gì khác, không đổi hoa thường, không cắt bớt. E8 quét được chuỗi đó thì đọc `don_dat/Xk3f9QbL2mZ7pR1aT0vC`, kiểm tra `maDot` đúng đợt đang check-in rồi đặt `daCheckIn = true`, `checkInLuc`. Chuỗi quét hoặc nhập tay có dấu `/` thì báo mã không hợp lệ, không gọi `document(...)` (`laMaDonHopLe`). Nhập tay ở A23 phải gõ đúng hoa thường.
- **Tọa độ (D8 ghi, B8 đọc):** trường `viDo`, `kinhDo` (kiểu Double) trong `diem_den`, trong `tour.diemTapTrung` và trong từng `diemDung` của `tour.lichTrinh`.

## Ai đọc, ai ghi

| Collection | Khách | Quản trị |
|---|---|---|
| `nguoi_dung` | Tạo document của chính mình khi đăng ký (`vaiTro = KHACH`, `biKhoa = false`); đọc, sửa document của chính mình nhưng chỉ các trường `hoTen`, `soDienThoai`, `anhDaiDien` (A4, A5), không tự đổi `vaiTro`, `biKhoa` | Đọc tất cả; sửa `biKhoa` |
| `diem_den`, `tour`, `dot_khoi_hanh` | Chỉ đọc, kể cả khi chưa đăng nhập (tour chỉ đọc được khi `hienThi = true`). Riêng `dot_khoi_hanh.daDat`: được tăng khi đặt (C1), giảm khi hủy (C4), không vượt `tongCho` | Đọc, ghi |
| `don_dat` | Tạo đơn mới cho chính mình, đúng giá của đợt, cùng lúc cộng chỗ cho đợt; đọc đơn của mình; hủy đơn đang chờ xác nhận và trả chỗ | Đọc, ghi tất cả |
| `thanh_toan` | Không | Đọc, ghi |

Tài khoản bị khóa (`biKhoa = true`) vẫn đọc được hồ sơ của mình (để A3 báo "bị khóa") nhưng không đặt, hủy đơn được.

## Luật bảo mật

Luật viết theo bảng trên nằm ở [`LuatBaoMat/firestore.rules`](LuatBaoMat/firestore.rules). Chủ project áp dụng bằng cách: Firebase console → Firestore Database → **Rules** → dán toàn bộ file → **Publish**. Sửa luật thì sửa file trong repo trước (qua PR), rồi mới dán lại.

- **Chạy thử trước khi dán:** [`LuatBaoMat/test_luat.py`](LuatBaoMat/test_luat.py) chạy luật trên Firestore Emulator (trên máy, không đụng project thật) với 67 trường hợp: mọi thao tác app đang làm phải được phép, các thao tác gian lận phải bị chặn. Cách chạy ghi ở đầu file.
- **Sau khi áp dụng:** danh sách "Xem thử màn hình" mở màn hình quản trị (A11–A18, A23, D) khi chưa đăng nhập sẽ báo lỗi quyền. Đăng nhập tài khoản quản trị ở app trước rồi mới mở Xem thử.
- **Chức năng mới đọc, ghi Firestore** (ví dụ ★C8 nghe `don_dat` của khách) phải lọc đúng như luật: khách luôn `whereEqualTo("maKhach", uid)`, không đọc cả collection.

## Dữ liệu chỉ lưu trên máy (Room, không lên Firestore)

`yeu_thich` (B5, đã có), `da_xem` (B6), `lich_su_tim` (B4), `trang_thai_don` (C8), `nhap_tour` (D7). Tất cả nằm trong `data/local/AppDatabase.kt`.
