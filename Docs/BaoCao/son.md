# Sơn — Module B: Khám phá tour

> Phần của Sơn trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Mô tả viết sẵn theo Proposal và PR; sửa lại cho đúng điều mình đã làm. Chỗ `[ĐIỀN: …]` điền xong thì xóa cả cặp ngoặc.

## B1. Trang chủ (A01)

**Trạng thái:** PR #49, #57, #74

**Mô tả:** Màn hình đầu tiên của phần khách: các điểm đến (cuộn ngang) và tour nổi bật đọc từ Firestore. Mỗi thẻ tour có ảnh, giá thấp nhất, nhãn lịch khởi hành và nút tim yêu thích. Ô điểm đến lấy ảnh của tour đầu tiên đi tới điểm đó.

![A01 Trang chủ: điểm đến có ảnh và tour nổi bật](hinh/b1-trang-chu.jpg)

**Luồng sự kiện chính:**

1. Khách đăng nhập, hoặc chọn “Xem tour không cần đăng nhập”, rồi vào tab Trang chủ.
2. App đọc diem_den, tour, dot_khoi_hanh trên Firestore, hiện các điểm đến đang có tour bán và các tour được đánh dấu nổi bật; chưa tour nào nổi bật thì hiện mọi tour đang bán.
3. Bấm một thẻ tour: mở A03 Chi tiết tour theo mã tour. Bấm tim: lưu hoặc bỏ yêu thích (B5).
4. Bấm một điểm đến: mở A02 đã lọc sẵn điểm đến đó. Bấm ô tìm: mở A02 và bật bàn phím. Bấm “Xem tất cả”: mở A02 với mọi tour. Bấm chuông: sang tab Đơn của tôi.
5. Mất mạng: app hiện các tour đã tải lần trước vì Firestore lưu sẵn trên máy. Máy chưa tải lần nào thì app báo lỗi mạng kèm nút Thử lại; có mạng rồi bấm nút là đọc lại.
6. Xoay ngang dùng bố cục riêng: ô tìm và điểm đến bên trái, tour nổi bật bên phải.

## B2. Tìm, lọc, sắp xếp tour (A02, Bộ lọc)

**Trạng thái:** PR #30, #49

**Mô tả:** Tìm tour theo tên hoặc điểm đến mà không cần gõ dấu (gõ “da lat” vẫn ra “Đà Lạt”). Bộ lọc theo điểm đến, khoảng giá, tháng khởi hành, số ngày; sắp xếp theo giá tăng, giá giảm hoặc ngày đi gần nhất.

![A02 gõ “da lat” không dấu vẫn ra 2 tour Đà Lạt](hinh/b2-tim.jpg) ![Bộ lọc: chọn tháng 12, sắp xếp giá tăng dần](hinh/b2-bo-loc.jpg)

**Luồng sự kiện chính:**

1. Khách gõ từ khóa rồi bấm tìm trên bàn phím: danh sách tour khớp hiện ra.
2. Bấm chip Bộ lọc (hoặc chip điểm đến, tháng, số ngày, sắp xếp): mở bảng Bộ lọc, chọn điều kiện, nút Xem cho biết số tour khớp.
3. Bấm Xem: kết quả gửi về A02 (setFragmentResult), chip ghi số mục đang lọc, ví dụ “Bộ lọc (2)”. Xóa lọc thì về danh sách đầy đủ.
4. Xoay máy vẫn giữ từ khóa và bộ lọc; màn hình ngang đặt ô tìm, bộ lọc bên trái, danh sách tour bên phải. Bấm một tour: mở A03.
5. Xử lý lỗi: giá “Từ” lớn hơn giá “Đến” thì báo lỗi ngay dưới ô, chưa lọc. Không có tour khớp thì hiện “Không có tour phù hợp”, gợi ý đổi từ khóa hoặc bỏ bớt bộ lọc. Mất mạng vẫn tìm, lọc được trên các tour đã tải lần trước; máy chưa tải lần nào thì báo lỗi mạng kèm nút Thử lại.

## B3. Chi tiết tour (A03)

**Trạng thái:** PR #22, #49, #52

**Mô tả:** Hiện đầy đủ một tour theo mã: ảnh, giá, mô tả, lịch trình từng ngày và các đợt khởi hành sắp tới, mỗi đợt có nút Đặt. Từ đây khách thích, chia sẻ, xem bản đồ lịch trình.

![A03 ảnh tour (1/2), giá, lịch trình và đợt khởi hành](hinh/b3-chi-tiet-tour.jpg) ![A03 mở chi tiết Ngày 2, hai đợt khởi hành có nút Đặt](hinh/b3-lich-trinh-mot-ngay.jpg)

**Luồng sự kiện chính:**

1. Từ A01, A02 hoặc A21 bấm một tour: A03 đọc tour và các đợt của tour đó trên Firestore.
2. Bấm Đặt ở một đợt: đã đăng nhập thì mở A04 Đặt tour (module C) kèm mã tour và mã đợt; chưa đăng nhập thì hiện hộp thoại “Cần đăng nhập”, chọn Đăng nhập thì mở A06.
3. Tour đã bị xóa hoặc ẩn (mở lại từ Yêu thích, Đã xem): app báo rồi quay lại.
4. Mỗi lần mở A03, tour được ghi vào Đã xem gần đây (B6).
5. Tour chưa có đợt sắp tới thì hiện “Chưa có đợt khởi hành sắp tới”; đợt hết chỗ thì không bấm Đặt được. Mất mạng vẫn xem được tour đã mở trước đó, nhưng chờ lâu hơn; đọc lỗi thì app báo không tải được dữ liệu.

## B4. Lịch sử tìm và gợi ý khi gõ (Room)

**Trạng thái:** PR #31

**Mô tả:** Từ khóa đã tìm được lưu trong bảng lich_su_tim của Room trên máy. Khi gõ, ô tìm (AutoCompleteTextView) gợi ý từ lịch sử tìm, tên điểm đến và tên tour.

![A02 ô tìm trống: chip lịch sử tìm, mới nhất trước](hinh/b4-lich-su-tim.jpg) ![Gõ “nh”: gợi ý từ lịch sử, điểm đến, tên tour](hinh/b4-goi-y-khi-go.jpg)

**Luồng sự kiện chính:**

1. Khách tìm một từ khóa: từ khóa được lưu vào lich_su_tim, bảng chỉ giữ 10 từ khóa mới nhất.
2. Lần sau mở A02: các từ đã tìm hiện thành chip; bấm chip để tìm lại, bấm dấu x để xóa từ đó.
3. Gõ vài chữ: danh sách gợi ý hiện ra, chọn một gợi ý để tìm ngay.
4. Tắt app mở lại, lịch sử vẫn còn vì lưu trên máy.

## B5. Yêu thích (Room)

**Trạng thái:** PR #24

**Mô tả:** Bấm tim ở thẻ tour hoặc ở A03 để lưu tour vào bảng yeu_thich của Room. Tab Yêu thích (A21) liệt kê các tour đã lưu, dùng được cả khi chưa đăng nhập.

![A21 tab Yêu thích có 3 tour đã lưu](hinh/b5-yeu-thich.jpg)

**Luồng sự kiện chính:**

1. Bấm tim: tim tô đầy, tour được lưu; bấm lại thì bỏ lưu.
2. Mở tab Yêu thích: hiện các tour đã lưu. Bấm tim ở đây thì tour bị xóa khỏi danh sách.
3. Bấm một tour: mở A03. Tour đã bị xóa hoặc ẩn thì app báo “Tour này hiện không còn mở bán” rồi quay lại.
4. Chưa lưu tour nào thì hiện chữ hướng dẫn bấm tim để lưu. Danh sách nằm trên máy nên mất mạng vẫn xem được.

## B6. Đã xem gần đây (Room)

**Trạng thái:** PR #29

**Mô tả:** Mỗi lần mở A03, tour được ghi vào bảng da_xem kèm thời điểm xem. Tab Đã xem trong A21 hiện 20 tour xem gần nhất, mới nhất ở trên, có nút Xóa lịch sử.

![A21 tab Đã xem gần đây, tour mới xem nằm trước](hinh/b6-da-xem-gan-day.jpg)

**Luồng sự kiện chính:**

1. Khách xem vài tour ở A03.
2. Vào A21, chọn tab Đã xem: các tour hiện theo thứ tự xem gần nhất.
3. Bấm Xóa lịch sử: bảng da_xem bị xóa hết, màn hình hiện “Chưa xem tour nào”.

## B7. Chia sẻ tour

**Trạng thái:** PR #23

**Mô tả:** Nút chia sẻ ở A03 gửi tên, mô tả và giá tour sang ứng dụng khác (Zalo, Messenger, Gmail…) bằng Intent ACTION_SEND.

![Bảng chia sẻ của Android với nội dung giới thiệu tour điền sẵn](hinh/b7-chia-se-tour.jpg)

**Luồng sự kiện chính:**

1. Ở A03 bấm biểu tượng chia sẻ.
2. Bảng chọn ứng dụng hiện ra (Intent.createChooser).
3. Chọn một ứng dụng: nội dung giới thiệu tour đã được điền sẵn.
4. Tour chưa tải xong (mạng chậm) thì nút chưa mở bảng chia sẻ, tránh gửi đi nội dung trống.

## ★B8. Bản đồ lịch trình (A22), chức năng khó

**Trạng thái:** Khó. PR #53

**Mô tả:** Hiện lộ trình tour trên bản đồ OpenStreetMap bằng thư viện osmdroid (chưa học trên lớp, không cần khóa API): ghim các điểm dừng theo ngày, nối theo thứ tự đi, ghi khoảng cách giữa các điểm, nút Chỉ đường mở Google Maps. Tọa độ do quản trị chọn ở ★D8.

![A22 cả hành trình Đà Lạt 3 ngày 2 đêm, khoảng cách giữa các điểm](hinh/b8-ban-do-ca-hanh-trinh.jpg) ![A22 chọn Ngày 2: ghim, đường nối, giờ và khoảng cách](hinh/b8-ban-do-ngay-2.jpg)

**Luồng sự kiện chính:**

1. Ở A03 bấm “Xem bản đồ lịch trình”: A22 đọc tour.lichTrinh[].diemDung[] trên Firestore.
2. Chip “Tất cả” hiện cả hành trình; chip “Ngày 1”, “Ngày 2”… chỉ hiện điểm dừng của ngày đó. Bản đồ tự thu phóng cho vừa các điểm; bấm ghim thì hiện tên và giờ.
3. Danh sách bên dưới ghi giờ và khoảng cách (km) tới điểm trước, tính từ tọa độ.
4. Bấm Chỉ đường: mở Google Maps chỉ đường từ vị trí hiện tại qua các điểm theo thứ tự.
5. Xử lý lỗi: ngày chưa có tọa độ thì báo chưa có điểm dừng, ghi điểm tập trung và khóa nút Chỉ đường. Máy không có ứng dụng mở được bản đồ thì app báo, không văng. Đọc lỗi thì báo không tải được dữ liệu.
6. Xoay ngang dùng bố cục riêng, bản đồ bên trái, danh sách bên phải.

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Tạo repo, cấu trúc thư mục, hướng dẫn Git, ruleset; khung project TourApp — PR #1, #3
- Khung Xem thử màn hình (đã gỡ ở bản nộp), hướng dẫn giao diện và điều hướng cho nhóm — PR #7, #12, #21
- Thiết kế cấu trúc dữ liệu Firestore (Docs/Firestore.md) — PR #25, #70
- Luật bảo mật Firestore và bộ thử trên Emulator (Docs/LuatBaoMat) — PR #73
- Khung báo cáo và script ghép báo cáo Word (Docs/BaoCao) — PR #67, #69
- Ảnh thiết kế (vẽ bằng SVG) và layout module B — PR #6, #13
