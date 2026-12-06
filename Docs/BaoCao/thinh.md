# Thịnh — Module C: Đặt tour, đơn của khách

> Phần của Thịnh trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Mô tả viết sẵn theo Proposal và PR; sửa lại cho đúng điều mình đã làm. Chỗ `[ĐIỀN: …]` điền xong thì xóa cả cặp ngoặc.

## C1. Đặt tour (A04)

**Trạng thái:** PR #39, #50, #58 [chờ merge]

**Mô tả:** Khách chọn số người lớn, trẻ em, nhập họ tên và số điện thoại; app tính tổng tiền và tạo đơn trong giao dịch Firestore để không vượt số chỗ còn lại.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c1-dat-tour.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## C2. Đặt thành công (A05)

**Trạng thái:** PR #39, #50

**Mô tả:** Sau khi đặt, hiện mã đơn, số người và tổng tiền; từ đây xem đơn hoặc thêm vào Lịch.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c2-dat-thanh-cong.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## C3. Đơn của tôi (A08)

**Trạng thái:** PR #50

**Mô tả:** Danh sách đơn của khách đang đăng nhập, đọc từ don_dat trên Firestore.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c3-don-cua-toi.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## C4. Chi tiết, hủy đơn (A09)

**Trạng thái:** PR #50

**Mô tả:** Xem chi tiết một đơn; đơn đang chờ xác nhận thì hủy được, hủy xong trả lại chỗ cho đợt khởi hành.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c4-chi-tiet.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## C5. Mã QR của đơn

**Trạng thái:** [chưa làm]

**Mô tả:** Hiện mã QR chứa mã đơn để quản trị quét check-in (★E8).

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c5-ma-qr-cua-don.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## C6. Thêm vào Lịch

**Trạng thái:** PR #39

**Mô tả:** Mở ứng dụng Lịch với sự kiện điền sẵn tên tour, thời gian đi và về (Intent ACTION_INSERT).

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c6-them-vao-lich.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## C7. Nhắc lịch (WorkManager)

**Trạng thái:** [chưa làm]

**Mô tả:** Thông báo nhắc khách trước ngày khởi hành.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c7-nhac-lich.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## ★C8. Theo dõi đơn chạy nền, chức năng khó

**Trạng thái:** Khó. [chưa làm]

**Mô tả:** Báo cho khách khi trạng thái đơn trên Firestore thay đổi (xác nhận, hủy). [ĐIỀN: vì sao đây là chức năng khó: kỹ thuật chưa học, xử lý phức tạp…]

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/c8-theo-doi-don-chay.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Package model/ (data class theo Firestore) — PR #36, #47
- Figma, layout module C — PR #9, #14
