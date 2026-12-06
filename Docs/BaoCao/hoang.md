# Hoàng — Module A: Tài khoản, phiên, cài đặt

> Phần của Hoàng trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Mô tả viết sẵn theo Proposal và PR; sửa lại cho đúng điều mình đã làm. Chỗ `[ĐIỀN: …]` điền xong thì xóa cả cặp ngoặc.

## A1. Khởi động (A00)

**Trạng thái:** PR #51

**Mô tả:** Kiểm tra phiên đăng nhập của Firebase Authentication, đọc vai trò trong nguoi_dung để mở phần khách hoặc quản trị.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a1-khoi-dong.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## A2. Đăng ký (A07)

**Trạng thái:** PR #51

**Mô tả:** Tạo tài khoản bằng email và mật khẩu, ghi hồ sơ nguoi_dung với vai trò khách; kiểm tra từng ô nhập.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a2-dang-ky.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## A3. Đăng nhập (A06)

**Trạng thái:** PR #51

**Mô tả:** Đăng nhập, đọc vai trò và trạng thái khóa, mở phần khách hoặc quản trị.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a3-dang-nhap.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## A4. Tài khoản, đổi mật khẩu (A10)

**Trạng thái:** PR #62 [chờ merge]

**Mô tả:** Sửa họ tên, số điện thoại; đổi mật khẩu sau khi xác thực lại; đăng xuất.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a4-tai-khoan.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## A5. Ảnh đại diện

**Trạng thái:** PR #65 [chờ merge]

**Mô tả:** Chụp ảnh bằng camera, nén nhỏ và lưu vào hồ sơ trên Firestore.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a5-anh-dai-dien.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## A6. Quên mật khẩu (A20)

**Trạng thái:** PR #63 [chờ merge]

**Mô tả:** Gửi email đặt lại mật khẩu của Firebase tới địa chỉ khách nhập.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a6-quen-mat-khau.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## A7. Cài đặt ngôn ngữ, giao diện (A19)

**Trạng thái:** PR #64 [chờ merge]

**Mô tả:** Chọn tiếng Việt hoặc English, giao diện sáng, tối hoặc theo máy; lựa chọn được giữ khi mở lại app.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a7-cai-dat-ngon-ngu.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## ★A8. Mở khóa vân tay/khuôn mặt, chức năng khó

**Trạng thái:** Khó. PR #66 [chờ merge]

**Mô tả:** Bật trong Cài đặt; những lần mở app sau phải xác thực sinh trắc học (BiometricPrompt) mới vào được. [ĐIỀN: vì sao đây là chức năng khó: kỹ thuật chưa học, xử lý phức tạp…]

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/a8-mo-khoa-van-tay.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Khung điều hướng: Splash, Auth, phần khách và quản trị 5 tab — PR #48, #61 [chờ merge]
- Figma, layout module A — PR #10, #16
