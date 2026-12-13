# Đồ án Android — BIT202V1 Lập trình ứng dụng di động

UMT · Học kỳ 1, 2026–2027

**Đề tài:** TourApp, ứng dụng Android đặt tour du lịch trong nước. Project ở [Source/TourApp/](Source/TourApp/).
**Thành viên:** Hoàng · Sơn · Thịnh · Phúc · Trúc Đào (chi tiết trong [Docs/ThanhVien/](Docs/ThanhVien/))

## Cấu trúc thư mục

| Thư mục | Nội dung |
|---|---|
| `Source/` | Project Android Studio (Kotlin, giao diện XML) |
| `Release/` | File APK bản nộp |
| `Docs/` | Báo cáo, cấu trúc dữ liệu và luật bảo mật Firestore, ảnh thiết kế màn hình, thông tin thành viên |
| `Videos/` | Video demo. GitHub không nhận file trên 100 MB, video lớn thì để link Google Drive/YouTube trong một file `.md` ở đây |
| `References/` | Tài liệu tham khảo, nguồn ảnh và icon đã dùng |

## Cài app và chạy mã nguồn

- **Cài app:** tải APK trong [Release/](Release/) về điện thoại Android 7.0 (API 24) trở lên rồi cài. Máy cần Internet.
- **Chạy mã nguồn:** mở thư mục `Source/TourApp` bằng Android Studio. Chi tiết ở [Source/TourApp/README.md](Source/TourApp/README.md).
- **Xem không cần tài khoản:** ở màn hình đăng nhập bấm **Xem tour không cần đăng nhập**.

## Tình trạng

Đã đủ 40 chức năng theo Proposal, mỗi người 8 chức năng, trong đó 1 chức năng khó (★). Từ 13/12/2026 chỉ sửa lỗi, không thêm chức năng. Vấn đáp: 17/12/2026.

| Module | Người làm |
|---|---|
| A: Tài khoản, phiên, cài đặt | Hoàng |
| B: Khám phá tour | Sơn |
| C: Đặt tour, đơn của khách | Thịnh |
| D: Quản trị tour | Phúc |
| E: Quản trị đơn, khách, thống kê | Trúc Đào |

Tài liệu: [cấu trúc dữ liệu Firestore](Docs/Firestore.md), [luật bảo mật](Docs/LuatBaoMat/), [báo cáo](Docs/BaoCao/), [ảnh thiết kế màn hình](Docs/ThietKe/).

## Làm việc với Git

Đọc **[CONTRIBUTING.md](CONTRIBUTING.md)** trước khi code. Tóm tắt:

- Phần ai làm thì người đó **tự commit, tự push bằng tài khoản của mình**. Lịch sử commit là bằng chứng đóng góp.
- Mỗi chức năng một branch → pull request → review → merge. Không push thẳng lên `main`.
- Commit có tiền tố `[+]` thêm, `[-]` xóa, `[m]` sửa.
- Kiểm tra máy mình đã cài đúng chưa: `bash kiem-tra-git.sh`.
