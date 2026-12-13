# Hoàng — Module A: Tài khoản, phiên, cài đặt

## A1. Khởi động (A00)

**Trạng thái:** PR #51

**Mô tả:** Kiểm tra phiên Firebase Authentication khi mở ứng dụng. Nếu có phiên, ứng dụng đọc lại vai trò và trạng thái tài khoản từ Firestore để mở phần khách hoặc quản trị.

![A00 kiểm tra phiên khi mở ứng dụng](hinh/a1-khoi-dong.png) ![A06 khi chưa có phiên](hinh/a1-chua-co-phien.png)

**Luồng sự kiện chính:**

1. Người dùng mở Đặt Tour. A00 hiển thị trong lúc ứng dụng kiểm tra phiên Firebase.
2. Nếu chưa đăng nhập, ứng dụng mở A06. Nếu đã đăng nhập, ứng dụng lấy hồ sơ nguoi_dung theo UID và mở phần tương ứng với vai trò.
3. Nếu thiếu hồ sơ hoặc tài khoản bị khóa, ứng dụng kết thúc phiên, thông báo và mở A06. Nếu không đọc được hồ sơ, người dùng có thể thử lại hoặc đăng xuất.

## A2. Đăng ký (A07)

**Trạng thái:** PR #51

**Mô tả:** Tạo tài khoản bằng email và mật khẩu trong Firebase Authentication. Ứng dụng tạo hồ sơ khách với UID tương ứng trong Firestore.

![A07 hiển thị lỗi ở các trường bắt buộc](hinh/a2-dang-ky.png)

**Luồng sự kiện chính:**

1. Từ A06, người dùng chọn Đăng ký, điền họ tên, email, số điện thoại, mật khẩu và xác nhận mật khẩu, rồi đồng ý điều khoản.
2. Người dùng bấm Đăng ký. Nếu hợp lệ, ứng dụng tạo tài khoản và ghi hồ sơ với vai trò KHACH. Sau khi ghi thành công, ứng dụng mở phần khách.
3. Nếu nhập sai, A07 hiện lỗi dưới trường cần sửa. Nếu lần đăng ký trước bị gián đoạn khi ghi hồ sơ, người dùng có thể dùng đúng email và mật khẩu để hoàn tất hồ sơ còn thiếu.

## A3. Đăng nhập (A06)

**Trạng thái:** PR #51

**Mô tả:** Xác thực email và mật khẩu, kiểm tra trạng thái khóa và mở phần ứng dụng theo vai trò trong Firestore.

![Trang chủ sau khi tài khoản khách đăng nhập](hinh/a3-khach.png) ![Trang tổng quan sau khi tài khoản quản trị đăng nhập](hinh/a3-quan-tri.png)

**Luồng sự kiện chính:**

1. Người dùng nhập email, mật khẩu và bấm Đăng nhập. Nút gửi tạm khóa trong lúc chờ Firebase xác thực.
2. Sau khi xác thực, ứng dụng dùng UID lấy hồ sơ. Tài khoản KHACH vào trang chủ khách và tài khoản QUAN_TRI vào trang tổng quan.
3. Nếu thông tin đăng nhập sai, A06 hiển thị lỗi. Nếu thiếu hồ sơ, hồ sơ bị khóa hoặc không đọc được hồ sơ, ứng dụng kết thúc phiên vừa tạo và hiển thị lý do.

## A4. Tài khoản, đổi mật khẩu (A10)

**Trạng thái:** PR #62

**Mô tả:** Xem hồ sơ, cập nhật họ tên và số điện thoại, đổi mật khẩu sau khi xác thực lại và đăng xuất khỏi Firebase.

![A10 hiển thị hồ sơ của tài khoản kiểm thử](hinh/a4-tai-khoan.png)

**Luồng sự kiện chính:**

1. Người dùng mở tab Tài khoản. A10 hiển thị email Firebase và dữ liệu hồ sơ Firestore.
2. Người dùng sửa họ tên hoặc số điện thoại rồi bấm Lưu thay đổi. Ứng dụng kiểm tra họ tên và số điện thoại trước khi ghi. Nếu ghi thất bại, ứng dụng báo lỗi và cho lưu lại.
3. Khi chọn Đổi mật khẩu, người dùng nhập mật khẩu hiện tại, mật khẩu mới và xác nhận. Firebase xác thực lại trước khi cập nhật. Nếu mật khẩu hiện tại sai, ứng dụng báo ngay tại ô nhập.
4. Khi chọn Đăng xuất, ứng dụng kết thúc phiên và mở A06.

## A5. Ảnh đại diện

**Trạng thái:** PR #65

**Mô tả:** Chụp ảnh bằng máy ảnh của thiết bị, nén JPEG, mã hóa thành chuỗi Base64 và lưu vào trường anhDaiDien của hồ sơ Firestore.

![A10 hiển thị ảnh đã chụp của tài khoản kiểm thử](hinh/a5-anh-dai-dien.png)

**Luồng sự kiện chính:**

1. Ở A10, người dùng bấm biểu tượng máy ảnh. Ứng dụng xin quyền máy ảnh nếu cần, rồi mở màn hình chụp.
2. Người dùng chụp và xác nhận ảnh. Ứng dụng nén ảnh, lưu vào Firestore và cập nhật hình đại diện sau khi ghi thành công. Lần mở A10 sau, ứng dụng đọc và hiển thị lại ảnh đã lưu.
3. Nếu hủy chụp, ảnh hiện có được giữ nguyên. Nếu không được cấp quyền, máy ảnh không mở được hoặc lưu ảnh thất bại, ứng dụng hiển thị thông báo tương ứng.

## A6. Quên mật khẩu (A20)

**Trạng thái:** PR #63

**Mô tả:** Yêu cầu Firebase Authentication gửi email chứa liên kết đặt lại mật khẩu.

![A20 hiển thị thông báo sau khi xử lý yêu cầu đặt lại mật khẩu](hinh/a6-quen-mat-khau.png)

**Luồng sự kiện chính:**

1. Ở A06, người dùng chọn Quên mật khẩu, nhập email ở A20 và bấm Gửi email. A20 kiểm tra định dạng địa chỉ trước khi gọi Firebase.
2. Sau khi xử lý yêu cầu, A20 hướng dẫn kiểm tra hộp thư. Người dùng mở liên kết trong email để đặt mật khẩu mới rồi quay về A06.
3. Nếu gửi thất bại, ứng dụng báo lỗi để người dùng thử lại. Thông báo gửi không tiết lộ địa chỉ nào đã đăng ký tài khoản.

## A7. Cài đặt ngôn ngữ, giao diện (A19)

**Trạng thái:** PR #64

**Mô tả:** Lưu ngôn ngữ Tiếng Việt hoặc English và chế độ Sáng, Tối hoặc Theo máy trong SharedPreferences trên thiết bị.

![A19 sau khi chọn English và giao diện Tối](hinh/a7-cai-dat-ngon-ngu.png)

**Luồng sự kiện chính:**

1. Từ A10, người dùng mở Cài đặt, chọn một chế độ giao diện và mở hộp thoại Ngôn ngữ nếu muốn đổi ngôn ngữ.
2. Khi người dùng chọn một giá trị, ứng dụng áp dụng ngay và lưu lựa chọn. Các màn hình có chuỗi dịch hiển thị theo ngôn ngữ đã chọn.
3. Khi mở lại ứng dụng, các lựa chọn được đọc và áp dụng. Nếu chọn Theo máy, chế độ sáng hoặc tối theo cài đặt Android.

## ★A8. Mở khóa vân tay/khuôn mặt, chức năng khó

**Trạng thái:** Khó. PR #66

**Mô tả:** Dùng BiometricPrompt để mở khóa phiên Firebase đã lưu bằng sinh trắc học mạnh do Android hỗ trợ. Phần khó là giữ nội dung ẩn khi màn hình trở lại từ nền, quản lý yêu cầu xác thực qua vòng đời Activity và chỉ mở khóa đúng UID đang đăng nhập.

![Hộp thoại Android yêu cầu xác nhận vân tay khi bật mở khóa ở A19](hinh/a8-hop-thoai-van-tay.png) ![A19 sau khi xác thực và bật Mở khóa bằng vân tay](hinh/a8-mo-khoa-van-tay.png)

**Luồng sự kiện chính:**

1. Khi đã đăng nhập, người dùng bật Mở khóa bằng vân tay ở A19 và xác thực qua hộp thoại Android. Ứng dụng lưu tùy chọn theo UID trên thiết bị sau khi xác thực thành công.
2. Khi phần khách hoặc quản trị trở lại từ nền hoặc ứng dụng được mở lại với phiên đang lưu, nội dung được ẩn. Android yêu cầu xác thực sinh trắc học trước khi hiển thị nội dung.
3. Nếu chọn Dùng mật khẩu, hủy xác thực hoặc thiết bị không còn sinh trắc học khả dụng, ứng dụng kết thúc phiên và mở A06 để đăng nhập lại. Nếu thiết bị chưa thiết lập sinh trắc học, công tắc ở A19 không bật được.

## Công việc khác

- Khung điều hướng cho A00, phần xác thực và hai khu khách, quản trị — PR #48
- Xóa màn hình cũ khỏi ngăn xếp khi chuyển vào phần khách hoặc quản trị — PR #61
- Ảnh thiết kế và layout Module A — PR #10, #16
