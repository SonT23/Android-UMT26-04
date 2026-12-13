# Bản cài TourApp

| File | Phiên bản | Ngày xuất | Build từ commit | SHA-256 |
|---|---|---|---|---|
| `TourApp-v1.0.apk` | 1.0 | 13/12/2026 (bản cuối) | `c0db012` | `7cca5d2586a20defbe0f893e24651f63f3976f852db88159c6a14325e7fed913` |

## Cài lên điện thoại

1. Điện thoại Android 7.0 (API 24) trở lên, có Internet.
2. Tải file APK về máy, mở file rồi cho phép cài ứng dụng từ nguồn này.
3. Máy báo **không cài được** hoặc **xung đột với gói hiện có**: gỡ bản TourApp đang có (bản chạy từ Android Studio) rồi cài lại. Hai bản ký bằng khóa khác nhau nên không cài đè được.

Chưa có tài khoản thì ở màn hình đăng nhập bấm **Xem tour không cần đăng nhập**.

## Xuất lại khi có sửa code

APK không tự cập nhật theo `main`. Có PR sửa code được merge thì Sơn xuất lại trước khi nộp. Luôn xuất trên cùng một máy để người đã cài có thể cài đè.

```bash
cd Source/TourApp
./gradlew clean assembleRelease
cp app/build/outputs/apk/release/app-release.apk ../../Release/TourApp-v1.0.apk
```

Cài thử lên điện thoại, rồi cập nhật ngày, commit và SHA-256 trong bảng trên.
