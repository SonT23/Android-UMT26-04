# Phần chung của báo cáo

> Cả nhóm sửa qua PR như các file khác. Điểm tự chấm và tỉ lệ đóng góp chốt cùng nhau 14–15/12. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.

## Tự đánh giá

**Điểm:** [ĐIỀN: … / 10, cả nhóm thống nhất 14–15/12]

> Theo bảng tiêu chí của thầy: mỗi người 7–10 chức năng, có 1–3 chức năng khó thì ở mức 9–10. Hiện mỗi người có 1 chức năng khó (★).

## Tỉ lệ đóng góp

| MSSV | Họ và tên | Tỉ lệ |
|---|---|---|
| 2403700142 | Trần Văn Hoàng | […%] |
| 2403700087 | Trần Quang Sơn | […%] |
| 2403700246 | Nguyễn Phú Thịnh | […%] |
| 2403700245 | Huỳnh Hoàn Phúc | […%] |
| 2403700020 | Nguyễn Ngọc Trúc Đào | […%] |

> Tổng 100%, không chia đều (template cấm 5-5). Số liệu tham khảo đến tối 14/12/2026 (GitHub, sau PR #96): PR đã merge: Sơn 32, Trúc Đào 18, Hoàng 15, Phúc 15, Thịnh 14 (PR #92 do Sơn mở nhưng commit là của Thịnh). Review PR: Sơn 53, Phúc 33, Thịnh 2. Commit trên main (không tính merge): Sơn 67, Phúc 44, Hoàng 43, Trúc Đào 29, Thịnh 24 (hai tên Phu-Thinh và Nguyễn Phú Thịnh cộng lại). Cập nhật lại bằng GitHub Insights → Contributors hoặc `git shortlog -sne --no-merges main` trước khi chốt.

## Thông tin cần thiết để thực thi chương trình

- Cài file Release/TourApp-v1.0.apk trong repo lên điện thoại Android 7.0 (API 24) trở lên. Máy cần Internet. App xin quyền camera (A5, D6, E8), vị trí (D8) và thông báo (C7, C8) khi dùng tới.
- Mã nguồn: https://github.com/SonT23/Android-UMT26-04, thư mục Source/TourApp. Mở bằng Android Studio, chờ Gradle Sync rồi chạy cấu hình app. File google-services.json (project Firebase tourapp-934a7) đã có sẵn trong repo, không cần cài gì thêm.
- Dữ liệu dùng chung lưu trên Firebase: Authentication (email và mật khẩu) và Cloud Firestore với 6 collection nguoi_dung, diem_den, tour, dot_khoi_hanh, don_dat, thanh_toan (mô tả trong Docs/Firestore.md). Dữ liệu riêng trên máy lưu bằng Room (yêu thích, đã xem, lịch sử tìm, nháp tour…). Không cần cài cơ sở dữ liệu.
- Tài khoản demo: [điền tài khoản khách và tài khoản quản trị khi nộp; không ghi vào repo]. Khách cũng có thể bấm “Xem tour không cần đăng nhập” ở màn hình đăng nhập để xem tour.
- Bản đồ (B8, D8) dùng OpenStreetMap qua thư viện osmdroid nên không cần khóa API Google Maps.

## Thay đổi so với Proposal (nộp 03/11/2026)

- Lưu dữ liệu: Proposal ghi REST API và PostgreSQL dùng chung với môn Web và Database Programming. Từ 19/11/2026 đồ án không còn làm chung và thầy cho tự chọn, nhóm chuyển sang Firebase Authentication và Cloud Firestore: khách đặt trên máy này thì quản trị thấy ngay trên máy khác, không phải tự viết và chạy server, và khớp nội dung Firebase học ở tuần 8.
- Chọn Cloud Firestore thay cho Realtime Database trong slide: lọc theo trường (whereEqualTo), giao dịch runTransaction để không bán quá số chỗ và không check-in hai lần, dữ liệu chia theo collection giống bảng.
- Ảnh (A5, D6): Cloud Storage phải nâng lên gói trả phí Blaze, nên ảnh được nén nhỏ (JPEG, cạnh dài tối đa 720 px) và lưu thẳng trong Firestore dạng data:image/jpeg;base64.
- Bản đồ (B8, D8): đổi Google Maps SDK sang osmdroid (OpenStreetMap), không cần khóa API và tài khoản thanh toán.
- A6 Quên mật khẩu: Firebase gửi email chứa liên kết đặt lại mật khẩu thay cho mã OTP 6 số.
- E8 Quét QR: dùng zxing-android-embedded (dùng chung với C5) thay cho ML Kit. Mã đơn là id Firestore tự sinh 20 ký tự.
- Thiết kế giao diện: Proposal ghi vẽ 25 màn hình trong một file thiết kế chung và nối thành prototype. Thực tế mỗi người làm ảnh thiết kế các màn hình của mình (Docs/ThietKe/), không có file chung và không làm prototype.

## Công việc chung

> Việc cả nhóm cùng làm, đưa vào cuối bảng công việc. Mỗi dòng: `- Việc — Chú ý`.

- Proposal — Nộp 03/11/2026
- Review pull request — Sơn 53 PR, Phúc 33 PR, Thịnh 2 PR
- Gộp pull request vào main — Sơn, Phúc
- Test chéo trước khi nộp — Hoàng: module B; Sơn: module C; Thịnh: module D; Phúc: module E; Trúc Đào: module A
- Test toàn app, phân công, theo dõi tiến độ — Sơn
- Báo cáo — Mỗi người viết phần của mình; Sơn làm khung và gộp (PR #67, #69, #89)
- Đóng gói APK — Sơn (PR #86, #91, #96)

## Những điểm đặc biệt trong đồ án

> Đề xuất từ những gì đã có trong code; nhóm chọn, sửa và bổ sung. Mỗi điểm: `1. **Tiêu đề.** giải thích`.

1. **Giao dịch Firestore (runTransaction) cho dữ liệu nhiều người cùng ghi.** Đặt và hủy đơn (Thịnh, C1, C4), xác nhận và hủy đơn (Trúc Đào, E3), check-in (Trúc Đào, ★E8) đều chạy trong giao dịch: không bán quá số chỗ, hai máy quét cùng một mã không ghi hai lần.
2. **Bản đồ OpenStreetMap bằng osmdroid, kỹ thuật chưa học trên lớp.** ★B8 (Sơn) hiện lộ trình theo ngày, tính khoảng cách từ tọa độ, mở chỉ đường Google Maps; ★D8 (Phúc) dùng lại để chọn tọa độ. Không cần khóa API hay tài khoản thanh toán.
3. **Ảnh nén lưu thẳng trong Firestore thay cho Cloud Storage.** D6 (Phúc) nén ảnh JPEG cạnh dài tối đa 720 px, lưu dạng base64; A5 (Hoàng) và module B (Sơn) dùng chung lớp AnhTour để nén và giải mã thu nhỏ.
4. **Làm việc khi mất mạng.** D7 (Phúc) lưu nháp tour bằng Room và dùng WorkManager tự gửi lên khi có mạng lại.
5. **Tìm kiếm không dấu và gợi ý từ lịch sử tìm.** B2, B4 (Sơn): chuẩn hóa chữ bằng Normalizer để “da lat” khớp “Đà Lạt”; gợi ý lấy từ Room và dữ liệu Firestore.
6. **Khóa bằng sinh trắc học và hai ngôn ngữ, giao diện tối.** ★A8, A7 (Hoàng): BiometricPrompt, đổi ngôn ngữ trong app bằng AppCompatDelegate.setApplicationLocales. Cả 5 module đều có đủ chuỗi tiếng Anh.
7. **Quy trình Git và kiểm thử.** Mỗi chức năng một branch và một pull request, ruleset bắt buộc một thành viên khác duyệt trước khi merge, tiền tố commit [+]/[m]/[-]; hơn 80 pull request. Hơn 50 unit test cho phần xử lý dữ liệu: tìm và lọc tour, bản đồ, giờ nhắc lịch, tour, đợt khởi hành và bản nháp, đơn đặt, ảnh, kiểm tra và định dạng dữ liệu.
8. **Luật bảo mật Firestore theo vai trò.** Viết và thử bằng 67 trường hợp trên Firestore Emulator (Sơn, Docs/LuatBaoMat). Khách chỉ đọc tour đang bán và đơn của mình; đơn mới phải đúng giá của đợt và cộng đúng số chỗ; khách không tự đổi được vai trò. Chỉ quản trị sửa tour, xác nhận đơn và ghi thanh toán.
9. **Theo dõi đơn chạy nền.** ★C8 (Thịnh): nghe thay đổi của đơn trên Firestore khi app mở, dùng WorkManager kiểm tra định kỳ khi app chạy nền, so với trạng thái đã lưu trong Room nên chỉ báo khi đơn thực sự đổi trạng thái.

## Tham khảo

### Tài liệu môn học

1. ThS. Nguyễn Lê Hoàng Dũng. Slide môn Lập trình ứng dụng di động (BIT202V1), Trường Đại học Quản lý và Công nghệ TP.HCM (UMT), HK1 2026–2027, đặc biệt các bài A15.2 Firebase Authentication, A15.3 Realtime Database và Cloud Storage, A14.1 Đa luồng, A14.2 Kotlin Coroutines.

### Phần mềm, thư viện

1. Android Studio (Kotlin, giao diện XML/Views), Gradle.
2. Firebase: Authentication, Cloud Firestore (project tourapp-934a7).
3. GitHub (quản lý mã nguồn, pull request, review).
4. Thư viện: AndroidX Room, WorkManager, CameraX, Biometric, osmdroid, zxing-android-embedded, Material Components.

### Bài viết / bài hướng dẫn

> Mỗi dòng: `- [Tiêu đề](link) — truy cập dd/mm/yyyy`. Ai dùng thêm tài liệu nào thì thêm dòng.

- [Cloud Firestore – Firebase Documentation](https://firebase.google.com/docs/firestore) — truy cập 06/12/2026
- [Transactions and batched writes – Cloud Firestore](https://firebase.google.com/docs/firestore/manage-data/transactions) — truy cập 06/12/2026
- [Authenticate with Firebase using Password-Based Accounts on Android](https://firebase.google.com/docs/auth/android/password-auth) — truy cập 06/12/2026
- [Save data in a local database using Room](https://developer.android.com/training/data-storage/room) — truy cập 06/12/2026
- [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager) — truy cập 06/12/2026
- [CameraX overview](https://developer.android.com/media/camera/camerax) — truy cập 06/12/2026
- [Show a biometric authentication dialog](https://developer.android.com/identity/sign-in/biometric-auth) — truy cập 06/12/2026
- [Per-app language preferences](https://developer.android.com/guide/topics/resources/app-languages) — truy cập 06/12/2026
- [FileProvider – Android Developers](https://developer.android.com/reference/androidx/core/content/FileProvider) — truy cập 06/12/2026
- [Kotlin coroutines on Android](https://developer.android.com/kotlin/coroutines) — truy cập 06/12/2026
- [osmdroid – OpenStreetMap-Tools for Android](https://github.com/osmdroid/osmdroid) — truy cập 06/12/2026
- [ZXing Android Embedded](https://github.com/journeyapps/zxing-android-embedded) — truy cập 06/12/2026

### Công cụ AI

> Mỗi người tự khai, đúng sự thật: có dùng công cụ AI hay code trên mạng không, dùng cho phần nào. Không dùng thì ghi "Không dùng".

1. Hoàng: [ĐIỀN: có dùng công cụ AI không, dùng cho phần nào]
2. Sơn: có dùng Claude hỗ trợ viết code module B (B1–★B8), luật bảo mật Firestore, script ghép báo cáo, tài liệu và nội dung báo cáo; hỗ trợ kiểm tra PR, test trên máy ảo; soạn hướng dẫn kèm code mẫu cho E3, E7, ★E8.
3. Thịnh: [ĐIỀN: có dùng công cụ AI không, dùng cho phần nào]
4. Phúc: có dùng Claude hỗ trợ viết code và tài liệu module D (D6, D7, ★D8, bản tiếng Anh, sửa D5, nút xuất ở A15); tự chạy thử và giải thích được code.
5. Trúc Đào: [ĐIỀN: có dùng công cụ AI không, dùng cho phần nào]

### Ảnh minh họa tour (dữ liệu demo)

> Ảnh lấy từ Wikimedia Commons, giấy phép cho dùng lại, đã thu nhỏ và nén để lưu trong tour.anh (D6). Giấy phép CC BY, CC BY-SA bắt buộc ghi tác giả và nguồn.

- [Da Lat - Xuan Huong Lake.jpg](https://commons.wikimedia.org/wiki/File:Da_Lat_-_Xuan_Huong_Lake.jpg) — P. Hughes, CC BY 4.0; ảnh tour T01 Đà Lạt 3 ngày 2 đêm
- [Datanla Waterfall 1.jpg](https://commons.wikimedia.org/wiki/File:Datanla_Waterfall_1.jpg) — Du Tran, CC BY 2.0; ảnh tour T01 Đà Lạt 3 ngày 2 đêm
- [Templo Po Nagar 13.jpg](https://commons.wikimedia.org/wiki/File:Templo_Po_Nagar_13.jpg) — RG72, CC BY-SA 4.0; ảnh tour T02 Nha Trang biển đảo 4 ngày
- [Nha Trang Beach 10.jpg](https://commons.wikimedia.org/wiki/File:Nha_Trang_Beach_10.jpg) — Christophe95, CC BY-SA 4.0; ảnh tour T02 Nha Trang biển đảo 4 ngày
- [Hon Mun island (Hòn Mun), Cam Ranh, Nha Trang, Việt Nam 20140518 105634 (taken with Samsung Galaxy Note 3).jpg](https://commons.wikimedia.org/wiki/File:Hon_Mun_island_(H%C3%B2n_Mun),_Cam_Ranh,_Nha_Trang,_Vi%E1%BB%87t_Nam_20140518_105634_(taken_with_Samsung_Galaxy_Note_3).jpg) — Nguyen Hung Vu, CC BY 2.0; ảnh tour T02 Nha Trang biển đảo 4 ngày
- [1 Phu Quoc beach Saigon Phu Quoc Resort and Spa.jpg](https://commons.wikimedia.org/wiki/File:1_Phu_Quoc_beach_Saigon_Phu_Quoc_Resort_and_Spa.jpg) — Elmschrat, CC0; ảnh tour T03 Phú Quốc nghỉ dưỡng 4 ngày
- [Bai-sao-phu-quoc-tuonglamphotos.jpg](https://commons.wikimedia.org/wiki/File:Bai-sao-phu-quoc-tuonglamphotos.jpg) — Trantuonglam, CC BY-SA 4.0; ảnh tour T03 Phú Quốc nghỉ dưỡng 4 ngày
- [Dinh Cậu Phú Quốc.jpg](https://commons.wikimedia.org/wiki/File:Dinh_C%E1%BA%ADu_Ph%C3%BA_Qu%E1%BB%91c.jpg) — Hoangvantoanajc, CC BY-SA 3.0; ảnh tour T03 Phú Quốc nghỉ dưỡng 4 ngày
- [Halong Bay in Vietnam.jpg](https://commons.wikimedia.org/wiki/File:Halong_Bay_in_Vietnam.jpg) — Thomas Hirsch, CC BY-SA 3.0; ảnh tour T04 Hạ Long du thuyền 2 ngày
- [Sung Sot Cave, Ha Long Bay, Vietnam, 20240128 1607 3880.jpg](https://commons.wikimedia.org/wiki/File:Sung_Sot_Cave,_Ha_Long_Bay,_Vietnam,_20240128_1607_3880.jpg) — Jakub Hałun, CC BY 4.0; ảnh tour T04 Hạ Long du thuyền 2 ngày
- [View of sea from Titov Island, Ha Long Bay, Vietnam, 20240128 1337 3732.jpg](https://commons.wikimedia.org/wiki/File:View_of_sea_from_Titov_Island,_Ha_Long_Bay,_Vietnam,_20240128_1337_3732.jpg) — Jakub Hałun, CC BY 4.0; ảnh tour T04 Hạ Long du thuyền 2 ngày
- [Golden Valley in morning fog.jpg](https://commons.wikimedia.org/wiki/File:Golden_Valley_in_morning_fog.jpg) — Nguyễn Tấn Phát, CC BY-SA 3.0; ảnh tour T05 Đà Lạt săn mây 2 ngày 1 đêm
- [Thien vien Truc Lam o Da Lat.jpg](https://commons.wikimedia.org/wiki/File:Thien_vien_Truc_Lam_o_Da_Lat.jpg) — Trần Huy Phương, CC BY 3.0; ảnh tour T05 Đà Lạt săn mây 2 ngày 1 đêm
- [Tuyen Lam Lake 01.jpg](https://commons.wikimedia.org/wiki/File:Tuyen_Lam_Lake_01.jpg) — Diane Selwyn, Public domain; ảnh tour T05 Đà Lạt săn mây 2 ngày 1 đêm
