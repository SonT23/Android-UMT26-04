# Trúc Đào — Module E: Quản trị đơn, khách, thống kê

> Phần của Trúc Đào trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Mô tả viết sẵn theo Proposal và PR; sửa lại cho đúng điều mình đã làm. Chỗ `[ĐIỀN: …]` điền xong thì xóa cả cặp ngoặc.

## E1. Tổng quan và biểu đồ (A11)

**Trạng thái:** PR #46

**Mô tả:** Tính số đơn và doanh thu theo tháng từ danh sách đơn, vẽ biểu đồ.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e1-tong-quan-va-bieu.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## E2. Danh sách đơn (A16)

**Trạng thái:** PR #38, #42

**Mô tả:** Danh sách đơn đọc từ don_dat, lọc theo trạng thái và tìm kiếm.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e2-danh-sach-don.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## E3. Xử lý đơn (A17)

**Trạng thái:** PR #43

**Mô tả:** Xác nhận hoặc hủy đơn; hủy thì trả lại chỗ cho đợt.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e3-xu-ly-don.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## E4. Ghi nhận thanh toán

**Trạng thái:** PR #44

**Mô tả:** Kiểm tra số tiền, thêm bản ghi thanh_toan và cộng vào số đã thanh toán của đơn.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e4-ghi-nhan-thanh-toan.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## E5. Khách hàng, khóa/mở (A18)

**Trạng thái:** PR #45

**Mô tả:** Danh sách khách từ nguoi_dung; khóa hoặc mở tài khoản.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e5-khach-hang.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## E6. Gọi, nhắn khách

**Trạng thái:** PR #37

**Mô tả:** Gọi điện (ACTION_DIAL) và nhắn tin có nội dung mẫu (ACTION_SENDTO) cho khách của đơn.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e6-goi.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## E7. Xuất danh sách khách ra CSV

**Trạng thái:** PR #59 [chờ merge]

**Mô tả:** Xuất danh sách khách của một đợt ra file CSV và chia sẻ qua FileProvider.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e7-xuat-danh-sach-khach.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## ★E8. Quét QR check-in (A23), chức năng khó

**Trạng thái:** Khó. PR #60 [chờ merge]

**Mô tả:** Quét QR bằng camera hoặc nhập mã, check-in đơn bằng giao dịch Firestore, đếm số khách đã đến của đợt. [ĐIỀN: vì sao đây là chức năng khó: kỹ thuật chưa học, xử lý phức tạp…]

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/e8-quet-qr-check-in.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Package util/ (kiểm tra dữ liệu, định dạng) kèm unit test; điều hướng đơn — PR #32, #33
- Figma, layout module E — PR #11, #17
