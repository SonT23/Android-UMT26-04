# Thịnh — Module C: Đặt tour, đơn của khách

> Phần của Thịnh trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Mô tả viết theo Proposal và các PR đã có. Các dòng `[ĐIỀN hình: …]` được giữ lại để chèn ảnh sau.

## C1. Đặt tour (A04)

**Trạng thái:** PR #39, #50, #58, #83

**Mô tả:** Khách chọn số người lớn, trẻ em, nhập họ tên và số điện thoại; app tính tổng tiền và tạo đơn trong giao dịch Firestore để không vượt số chỗ còn lại.

![A04 điền thông tin demo và chọn số người](hinh/c1-dat-tour.png)

**Luồng sự kiện chính:**

1. Khách chọn đợt khởi hành và số lượng người; app cập nhật chỗ còn lại cùng tổng tiền.
2. Khách nhập hoặc kiểm tra thông tin liên hệ, rồi xác nhận trong hộp thoại. App tạo đơn và cập nhật số chỗ trong cùng một giao dịch Firestore.
3. Ô thông tin không hợp lệ sẽ hiện lỗi ngay dưới ô. Nếu mất mạng, thiếu quyền hoặc số chỗ vừa thay đổi, app báo lỗi và không xác nhận đặt thành công.

## C2. Đặt thành công (A05)

**Trạng thái:** PR #39, #50

**Mô tả:** Sau khi đặt, hiện mã đơn, số người và tổng tiền; từ đây xem đơn hoặc thêm vào Lịch.

![A05 đặt tour thành công với mã đơn và tổng tiền](hinh/c2-dat-thanh-cong.png)

**Luồng sự kiện chính:**

1. Sau khi Firestore tạo đơn thành công, app hiển thị mã đơn, tour, ngày khởi hành, số người và tổng tiền.
2. Nếu công tắc nhắc lịch đang bật, app lên lịch nhắc bằng WorkManager; khách có thể mở danh sách đơn hoặc quay về trang chủ.
3. Nếu đặt đơn thất bại, app ở lại biểu mẫu và hiển thị thông báo lỗi để khách có thể thử lại.

## C3. Đơn của tôi (A08)

**Trạng thái:** PR #50

**Mô tả:** Danh sách đơn của khách đang đăng nhập, đọc từ don_dat trên Firestore.

![A08 hiển thị danh sách và trạng thái các đơn đặt tour](hinh/c3-don-cua-toi.png)

**Luồng sự kiện chính:**

1. App nghe các đơn có mã khách trùng với tài khoản đang đăng nhập và xếp đơn mới nhất lên đầu.
2. Khách có thể lọc theo trạng thái; chọn một đơn sẽ mở màn hình chi tiết.
3. Chưa đăng nhập thì app nhắc đăng nhập kèm nút mở màn hình Đăng nhập. Khi chưa có đơn hoặc bộ lọc không có kết quả, app hiện nội dung tương ứng. Lỗi mạng và quyền Firestore được đổi thành thông báo dễ hiểu.

## C4. Chi tiết, hủy đơn (A09)

**Trạng thái:** PR #50

**Mô tả:** Xem chi tiết một đơn; đơn đang chờ xác nhận thì hủy được, hủy xong trả lại chỗ cho đợt khởi hành.

![A09 hiển thị hộp thoại xác nhận khi khách chọn Hủy đơn](hinh/c4-chi-tiet.png)

**Luồng sự kiện chính:**

1. Khách mở một đơn để xem trạng thái, mã QR, ngày đi, số người và tổng tiền.
2. Đơn đang chờ xác nhận có thể được hủy sau khi khách xác nhận hộp thoại; Firestore cập nhật trạng thái và hoàn lại chỗ trong giao dịch.
3. Đơn đã hủy không còn mã QR hay nút thêm vào Lịch; lịch nhắc bị hủy. Nếu giao dịch thất bại, app giữ nguyên đơn và báo lỗi.

## C5. Mã QR của đơn

**Trạng thái:** PR #71

**Mô tả:** Hiện mã QR chứa mã đơn để quản trị quét check-in (★E8).

![QR đơn demo hiển thị trên màn hình A09](hinh/c5-ma-qr-cua-don.png)

**Luồng sự kiện chính:**

1. Khi khách mở chi tiết đơn, app tạo mã QR chứa chính mã đơn Firestore.
2. Nhân viên quản trị có thể quét mã để tra cứu đơn và thực hiện check-in.
3. Nếu không tạo được mã QR, app hiện thông báo lỗi. Đơn đã hủy không hiển thị mã QR.

## C6. Thêm vào Lịch

**Trạng thái:** PR #39, #85

**Mô tả:** Mở ứng dụng Lịch với sự kiện điền sẵn tên tour, thời gian đi và về (Intent ACTION_INSERT).

![Biểu mẫu Lịch điền sẵn tour Đà Lạt từ 07:00 ngày 19/12 đến 18:00 ngày 21/12/2026](hinh/c6-them-vao-lich.png)

**Luồng sự kiện chính:**

1. Khách chọn Thêm vào Lịch; app mở ứng dụng Lịch bằng ACTION_INSERT với tên tour, bắt đầu lúc 07:00 ngày đi và kết thúc lúc 18:00 ngày về theo đợt khởi hành.
2. Khách xem lại thông tin sự kiện trong ứng dụng Lịch và tự lưu.
3. Nếu không tải được ngày đi và ngày về, app báo để khách thử lại. Nếu thiết bị thiếu ứng dụng Lịch, app báo ứng dụng chưa được cài.

## C7. Nhắc lịch (WorkManager)

**Trạng thái:** PR #71

**Mô tả:** Thông báo nhắc khách trước ngày khởi hành.

![Thông báo nhắc khởi hành C7 trên máy ảo, kiểm thử với độ trễ 10 giây](hinh/c7-nhac-lich.png)

**Luồng sự kiện chính:**

1. Khi đơn được đặt, app tạo công việc một lần bằng WorkManager để nhắc lúc 08:00 sáng ngày trước khởi hành.
2. Công tắc A19 cho phép khách bật hoặc tắt nhắc lịch; trên Android 13 trở lên app kiểm tra quyền thông báo trước khi gửi.
3. Nếu đơn bị hủy, công việc nhắc được hủy. Worker cũng kiểm tra lại công tắc và quyền ngay trước khi gửi thông báo.

## ★C8. Theo dõi đơn chạy nền, chức năng khó

**Trạng thái:** Khó. PR #81, #85

**Mô tả:** Room lưu trạng thái đã biết của từng đơn. Khi trạng thái Firestore đổi, app cập nhật Room, hủy lời nhắc nếu đơn bị hủy và gửi thông báo qua kênh cập nhật riêng. Phần khó là phối hợp dữ liệu cục bộ với Firestore realtime và worker chạy nền để chỉ báo khi trạng thái thực sự thay đổi, đồng thời không báo các đơn cũ ở lần đồng bộ đầu.

![Thông báo Cập nhật đơn đặt tour khi đơn Đà Lạt được xác nhận](hinh/c8-theo-doi-don-chay.png) ![Cùng đơn hiển thị trạng thái Đã xác nhận trên máy khách](hinh/c8-don-da-xac-nhan.png)

**Luồng sự kiện chính:**

1. Khi ứng dụng mở, listener Firestore cập nhật đơn realtime; khi ứng dụng chạy nền, worker có mạng kiểm tra lại danh sách đơn theo chu kỳ tối thiểu 15 phút.
2. App so sánh trạng thái mới với Room. Lần đầu chỉ lưu mốc hiện tại; lần sau khi có thay đổi thì cập nhật Room và gửi thông báo nếu khách bật cập nhật đơn.
3. Nếu đơn chuyển sang Đã hủy, app hủy nhắc lịch. Khi mất mạng, listener/worker thử đồng bộ lại sau; nếu khách chưa cấp quyền thông báo, trạng thái vẫn được lưu nhưng hệ thống không hiển thị thông báo.

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Package model/ (data class theo Firestore) — PR #36, #47
- Ảnh thiết kế, layout module C — PR #9, #14
