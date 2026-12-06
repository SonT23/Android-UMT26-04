# Phúc — Module D: Quản trị tour

> Phần của Phúc trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Mô tả viết sẵn theo Proposal và PR; sửa lại cho đúng điều mình đã làm. Chỗ `[ĐIỀN: …]` điền xong thì xóa cả cặp ngoặc.

## D1. Điểm đến (A12)

**Trạng thái:** PR #27, #40

**Mô tả:** Quản trị thêm, sửa, xóa điểm đến trên Firestore.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d1-diem-den.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## D2. Danh sách tour (A13)

**Trạng thái:** PR #40

**Mô tả:** Danh sách tour cho quản trị, đọc từ Firestore.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d2-danh-sach-tour.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## D3. Thêm, sửa tour (A14)

**Trạng thái:** PR #40

**Mô tả:** Nhập thông tin tour và ghi lên Firestore.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d3-them.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## D4. Đợt khởi hành (A15)

**Trạng thái:** PR #41

**Mô tả:** Thêm, sửa, đóng, hủy các đợt khởi hành của một tour.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d4-dot-khoi-hanh.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## D5. Soạn lịch trình, kéo thả

**Trạng thái:** PR #28

**Mô tả:** Thêm, sửa, xóa ngày trong lịch trình; kéo thả để đổi thứ tự ngày.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d5-soan-lich-trinh.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## D6. Ảnh tour (CameraX)

**Trạng thái:** PR #55

**Mô tả:** Chụp bằng CameraX hoặc chọn ảnh trong máy, nén nhỏ rồi lưu vào tour.anh.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d6-anh-tour.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## D7. Nháp khi mất mạng (Room, WorkManager)

**Trạng thái:** PR #56

**Mô tả:** Tự lưu nháp tour vào Room khi rời màn hình; mất mạng thì WorkManager gửi lên khi có mạng lại.

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d7-nhap-khi-mat-mang.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## ★D8. Chọn tọa độ trên bản đồ (A24), chức năng khó

**Trạng thái:** Khó. PR #54

**Mô tả:** Chọn vị trí điểm đến, điểm tập trung, điểm dừng trên bản đồ osmdroid; tọa độ này được ★B8 dùng. [ĐIỀN: vì sao đây là chức năng khó: kỹ thuật chưa học, xử lý phức tạp…]

[ĐIỀN hình: chụp màn hình có dữ liệu thật → hinh/d8-chon-toa-do-tren.png]

**Luồng sự kiện chính:**

1. [ĐIỀN: người dùng làm gì → app hiện gì]
2. [ĐIỀN: bước tiếp theo]
3. [ĐIỀN: khi lỗi (mất mạng, nhập sai…) thì sao]

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Nền Firebase: Gradle, google-services.json, dữ liệu mẫu — PR #35
- Figma, layout module D — PR #5, #19
