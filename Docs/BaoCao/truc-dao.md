# Trúc Đào — Module E: Quản trị đơn, khách, thống kê

> Phần của Trúc Đào trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Hình chụp trên máy ảo với dữ liệu thật trên Firestore ngày 11/12/2026.

## E1. Tổng quan và biểu đồ (A11)

**Trạng thái:** PR #46

**Mô tả:** Màn hình tổng quan quản trị đọc thời gian thực từ `don_dat` và `dot_khoi_hanh` để tính 4 chỉ số (đơn chờ xác nhận, đơn đã xác nhận, doanh thu tháng hiện tại, số đợt khởi hành đang mở trong 7 ngày tới), vẽ biểu đồ thanh ngang doanh thu 6 tháng gần nhất và liệt kê tối đa 5 tour bán chạy.

![A11 tổng quan số đơn, biểu đồ doanh thu 6 tháng và tour bán chạy](hinh/e1-tong-quan-va-bieu-do.png)

**Luồng sự kiện chính:**

1. Quản trị mở tab Tổng quan (A11): app khởi tạo các chỉ số mặc định về 0 rồi đăng ký nghe thời gian thực collection `don_dat` và `dot_khoi_hanh` trên Firestore.
2. Khi dữ liệu trả về: app tính số đơn chờ xác nhận, số đơn đã xác nhận, doanh thu tháng hiện tại (chỉ tính đơn đã xác nhận và hoàn thành), đồng thời đếm số đợt đang mở có ngày đi trong 7 ngày tới.
3. Biểu đồ thanh ngang tự vẽ lại cho 6 tháng gần nhất (theo múi giờ Việt Nam) với độ dài thanh tỉ lệ theo doanh thu cao nhất và làm nổi bật tháng hiện tại; bên dưới hiện tối đa 5 tour bán chạy nhất (bỏ đơn đã hủy, sắp theo số đơn rồi doanh thu).
4. Chưa có tour bán chạy: hiện dòng thông báo danh sách trống. Mất mạng hoặc đọc Firestore lỗi: app hiện thông báo lỗi.

## E2. Danh sách đơn (A16)

**Trạng thái:** PR #38, #42

**Mô tả:** Danh sách toàn bộ đơn đặt tour đọc thời gian thực từ `don_dat`, sắp đơn mới nhất lên đầu. Hỗ trợ tìm kiếm ngay khi gõ theo mã đơn, tên khách hoặc số điện thoại, và lọc theo chip trạng thái.

![A16 danh sách đơn đặt tour với các trạng thái Chờ xác nhận, Đã xác nhận và Đã hủy](hinh/e2-danh-sach-don.png)

**Luồng sự kiện chính:**

1. Quản trị mở tab Đơn hàng (A16): app nghe thời gian thực `don_dat` trên Firestore và hiện danh sách đơn mới đặt nhất lên đầu.
2. Gõ từ khóa vào ô tìm kiếm (mã đơn, tên khách hoặc số điện thoại) hoặc chọn chip trạng thái (Tất cả, Chờ xác nhận, Đã xác nhận, Hoàn thành, Đã hủy): danh sách lọc lại ngay lập tức; xoay máy vẫn giữ nguyên bộ lọc đang chọn.
3. Bấm vào một đơn: mở màn hình A17 Xử lý đơn (E3) theo mã đơn. Từ thanh công cụ cũng có thể mở Xuất CSV (E7) hoặc Quét QR check-in (★E8).
4. Không có đơn nào khớp từ khóa hoặc bộ lọc: hiện thông báo không có đơn. Mất mạng hoặc đọc lỗi: app báo lỗi tải danh sách đơn.

## E3. Xử lý đơn (A17)

**Trạng thái:** PR #43, #94

**Mô tả:** Xem chi tiết một đơn đặt tour (thông tin khách kèm email từ `nguoi_dung`, tour, đợt, số người, tổng tiền, đã thanh toán) và thực hiện xác nhận, hủy hoặc hoàn thành đơn bằng giao dịch Firestore (`runTransaction`); khi hủy thì tự động trả lại số chỗ cho đợt khởi hành tương ứng.

![A17 chi tiết đơn đặt tour sau khi xác nhận](hinh/e3-xu-ly-don.png)

**Luồng sự kiện chính:**

1. Từ A16 bấm một đơn: A17 nghe thời gian thực document đơn trên `don_dat`, đọc thêm email khách trong `nguoi_dung` và hiển thị đầy đủ thông tin cùng các nút thao tác phù hợp với trạng thái đơn.
2. Bấm **Xác nhận**: app chạy giao dịch Firestore kiểm tra đơn đang ở trạng thái chờ xác nhận, đổi sang `DA_XAC_NHAN`, báo thành công và tự ẩn nút Xác nhận.
3. Bấm **Hủy đơn**: app hiện hộp thoại xác nhận nêu rõ mã đơn và số chỗ sẽ trả lại; bấm đồng ý thì chạy giao dịch đổi đơn sang `DA_HUY` và trừ `soNguoiLon + soTreEm` khỏi `daDat` của đợt tương ứng trong `dot_khoi_hanh` (không để âm).
4. Đơn đã xác nhận và khách đã check-in thì hiện nút **Hoàn thành**: app hỏi lại, đọc lại đơn trong giao dịch rồi đổi sang `HOAN_THANH`. Đơn đã hoàn thành không hủy được nữa.
5. Đơn không tồn tại, đã bị thay đổi trạng thái từ máy khác, đã hoàn thành hoặc mất mạng: giao dịch không ghi dữ liệu và app hiện thông báo lỗi.

## E4. Ghi nhận thanh toán

**Trạng thái:** PR #44

**Mô tả:** Quản trị nhập số tiền khách đã thanh toán ngay trên màn hình A17; app kiểm tra hợp lệ rồi chạy giao dịch Firestore để vừa thêm bản ghi mới vào `thanh_toan`, vừa cộng dồn vào trường `daThanhToan` của đơn trong `don_dat`.

![A17 cập nhật số tiền đã thanh toán sau khi ghi nhận 1.000.000 ₫](hinh/e4-ghi-nhan-thanh-toan.png)

**Luồng sự kiện chính:**

1. Trên màn hình A17, quản trị nhập số tiền (chấp nhận cả dấu chấm, dấu phẩy hoặc khoảng trắng phân tách) rồi bấm **Ghi nhận thanh toán**.
2. App kiểm tra số tiền phải lớn hơn 0, sau đó chạy giao dịch Firestore: xác nhận đơn còn tồn tại và chưa bị hủy, tạo bản ghi mới trong `thanh_toan` (kèm thời điểm và UID quản trị) và cộng số tiền vào `daThanhToan` của đơn.
3. Ghi nhận thành công: xóa trắng ô nhập, hiện thông báo thành công và số tiền đã thanh toán trên màn hình tự cập nhật ngay.
4. Nhập rỗng, ký tự không phải số hoặc số `<= 0`: báo lỗi ngay dưới ô nhập, không gọi Firestore. Đơn đã hủy thì khóa ô nhập và nút ghi nhận; mất mạng thì hiện thông báo lỗi.

## E5. Khách hàng, khóa/mở (A18)

**Trạng thái:** PR #45

**Mô tả:** Danh sách khách hàng đọc thời gian thực từ `nguoi_dung` (`vaiTro = KHACH`) kèm số đơn đã đặt của từng khách tính từ `don_dat`; hỗ trợ tìm kiếm, lọc theo trạng thái hoạt động/bị khóa và bật/tắt khóa tài khoản.

![A18 danh sách khách hàng kèm số đơn và công tắc khóa, mở tài khoản (đã che thông tin liên hệ)](hinh/e5-khach-hang.png)

**Luồng sự kiện chính:**

1. Quản trị mở tab Khách hàng (A18): app nghe thời gian thực `nguoi_dung` (lọc `vaiTro = KHACH`, sắp theo họ tên) và `don_dat` để hiển thị danh sách khách cùng số đơn của mỗi người.
2. Gõ từ khóa (họ tên, số điện thoại hoặc email) hoặc chọn chip (Tất cả, Hoạt động, Bị khóa): danh sách và bộ đếm số khách cập nhật ngay theo kết quả lọc.
3. Gạt công tắc khóa/mở trên dòng khách: app cập nhật trường `biKhoa` lên Firestore và hiện thông báo đã khóa hoặc đã mở khóa tài khoản.
4. Không có khách khớp bộ lọc: hiện thông báo danh sách trống. Mất mạng hoặc cập nhật lỗi: app báo lỗi và hoàn nguyên trạng thái công tắc trên giao diện.

## E6. Gọi, nhắn khách

**Trạng thái:** PR #37

**Mô tả:** Mở nhanh ứng dụng gọi điện (`ACTION_DIAL`) và nhắn tin (`ACTION_SENDTO`) từ màn hình chi tiết đơn A17, điền sẵn số điện thoại khách và nội dung tin nhắn mẫu có tên khách, mã đơn, tên tour và ngày khởi hành.

![Mở ứng dụng gọi điện điền sẵn số điện thoại khách từ A17](hinh/e6-goi.png)

**Luồng sự kiện chính:**

1. Trên màn hình A17, quản trị bấm **Gọi điện**: app tạo Implicit Intent `ACTION_DIAL` với URI `tel:<số điện thoại>` để mở màn hình quay số đã điền sẵn số khách (quản trị tự bấm gọi, không cần quyền `CALL_PHONE`).
2. Bấm **Nhắn tin**: app tạo Implicit Intent `ACTION_SENDTO` với URI `smsto:<số điện thoại>` và đính kèm `sms_body` là tin nhắn mẫu chứa tên khách, mã đơn, tên tour, ngày khởi hành.
3. Đơn không có số điện thoại thì bỏ qua; thiết bị không cài ứng dụng gọi hoặc nhắn tin (ví dụ máy tính bảng) thì bắt `ActivityNotFoundException` và hiện thông báo không mở được thay vì văng ứng dụng.

## E7. Xuất danh sách khách ra CSV

**Trạng thái:** PR #59, #94

**Mô tả:** Xuất danh sách khách còn hiệu lực của một đợt khởi hành ra file CSV chuẩn UTF-8 (có BOM để Excel mở đúng tiếng Việt) lưu trong `cacheDir/csv` và chia sẻ qua `FileProvider` tới ứng dụng khác (Zalo, Gmail, Drive…).

![Bảng chia sẻ Android đính kèm file CSV danh sách khách của đợt](hinh/e7-xuat-danh-sach-khach.png)

**Luồng sự kiện chính:**

1. Trên màn hình A16, quản trị bấm nút **Xuất CSV**: app gom các đơn chưa bị hủy theo từng đợt (sắp đợt đi sớm nhất lên đầu) và hiện hộp thoại chọn đợt khởi hành.
2. Chọn một đợt: app lọc bỏ đơn đã hủy, sắp khách theo tên, tạo nội dung CSV gồm STT, mã đơn, tên khách, SĐT, người lớn, trẻ em, còn thiếu, đã check-in, ghi chú (tự bọc ngoặc kép các ô chứa dấu phẩy, ngoặc kép hoặc xuống dòng).
3. Ghi file `khach_<maDot>.csv` kèm BOM `\uFEFF`, cấp quyền đọc tạm qua `FileProvider` và mở bảng chọn ứng dụng chia sẻ (`Intent.createChooser`).
4. Chưa có đợt nào có đơn hợp lệ: app hiện thông báo chưa có đợt và không tạo file.

## ★E8. Quét QR check-in (A23), chức năng khó

**Trạng thái:** Khó. PR #60

**Mô tả:** Quét mã QR trên đơn đặt của khách bằng camera (hoặc nhập tay mã đơn) để check-in tại điểm tập trung và theo dõi tiến độ khách đã đến theo thời gian thực. Đây là chức năng khó vì phải tích hợp thư viện `zxing-android-embedded` (`BarcodeView`) chưa học trên lớp, quản lý vòng đời camera và quyền `CAMERA` lúc chạy, chống quét trùng liên tiếp trên từng khung hình, đồng thời dùng giao dịch Firestore (`runTransaction`) để nhiều máy cùng quét một mã vẫn không ghi đè hai lần và đồng bộ tiến độ giữa các thiết bị.

![A23 quét QR check-in thành công, cập nhật tiến độ và danh sách đã check-in](hinh/e8-quet-qr-check-in.png)

**Luồng sự kiện chính:**

1. Từ A16 bấm **Quét QR** và chọn đợt khởi hành: mở màn hình A23, xin quyền `CAMERA` nếu chưa có, bật camera quét mã QR liên tục và nghe thời gian thực các đơn của đợt để hiện thanh tiến độ (số khách đã đến / tổng số khách và phần trăm).
2. Đưa mã QR của khách vào khung camera (hoặc bấm **Nhập thủ công** để gõ mã đơn phân biệt hoa thường): app kiểm tra mã hợp lệ rồi chạy giao dịch Firestore xác nhận đơn tồn tại, đúng đợt, đã xác nhận và chưa check-in; hợp lệ thì đặt `daCheckIn = true` kèm thời điểm `checkInLuc`, hiện thẻ xác nhận kèm tên khách, số người và cập nhật thanh tiến độ.
3. Bấm **Xem danh sách**: mở hộp thoại liệt kê các khách đã check-in theo thời gian kèm số người và giờ đến (chưa có ai thì báo chưa có khách đến).
4. Từ chối quyền camera: app hiện thông báo cần quyền camera (vẫn dùng nút Nhập thủ công được). Quét nhầm mã không tồn tại, sai đợt, đơn chưa xác nhận, đơn đã hủy hoặc đơn đã check-in trước đó (kèm giờ check-in): app báo đúng lý do và không ghi đè. Mất mạng: báo lỗi và cho phép quét lại ngay mã đó.

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Package util/ (kiểm tra dữ liệu, định dạng) kèm unit test; điều hướng đơn — PR #32, #33
- Ảnh thiết kế, layout module E — PR #11, #17
