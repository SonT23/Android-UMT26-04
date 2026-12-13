# Ảnh thiết kế màn hình

Ảnh thiết kế 25 màn hình, làm trước khi dựng layout (13/11/2026). Mỗi người làm ảnh các màn hình của module mình và tự commit. Nhóm không có file Figma chung, nên ảnh PNG trong thư mục này là bản thiết kế duy nhất.

| Thư mục | Module | Người làm | Màn hình (theo Proposal) |
|---|---|---|---|
| `A-tai-khoan/` | A: Tài khoản, phiên, cài đặt | Hoàng | A00 Khởi động, A06 Đăng nhập, A07 Đăng ký, A10 Tài khoản, A19 Cài đặt, A20 Quên mật khẩu |
| `B-kham-pha/` | B: Khám phá tour | Sơn | A01 Trang chủ, A02 Tìm tour, A03 Chi tiết tour, A21 Yêu thích và đã xem, A22 Bản đồ lịch trình |
| `C-dat-tour/` | C: Đặt tour, đơn của khách | Thịnh | A04 Đặt tour, A05 Đặt thành công, A08 Đơn của tôi, A09 Chi tiết đơn |
| `D-quan-tri-tour/` | D: Quản trị tour | Phúc | A12 Điểm đến, A13 Danh sách tour, A14 Thêm, sửa tour, A15 Đợt khởi hành, A24 Chọn vị trí |
| `E-quan-tri-don/` | E: Quản trị đơn, khách, thống kê | Trúc Đào | A11 Tổng quan, A16 Danh sách đơn, A17 Xử lý đơn, A18 Khách hàng, A23 Quét QR check-in |

## Quy ước

- Tên file: mã màn hình + tên không dấu, nối bằng `-`, vd. `A01-trang-chu.png`. Màn hình có nhiều trạng thái thì thêm hậu tố, vd. `A02-tim-tour-bo-loc.png`.
- Kích thước 412 × 917, khổ **Android Compact**, gần với máy ảo `Medium_Phone` nhóm đang dùng.
- Màu lấy từ bộ màu chung trong `Source/TourApp/app/src/main/res/values/colors.xml`.

## Nguồn tham khảo

Ai dùng UI kit, icon hoặc ảnh lấy từ bên ngoài thì ghi tên, tác giả và link vào đây và vào báo cáo.
