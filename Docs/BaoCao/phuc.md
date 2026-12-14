# Phúc — Module D: Quản trị tour

> Phần của Phúc trong báo cáo. Cách điền: README.md cùng thư mục. Dòng bắt đầu bằng `>` là ghi chú, không đưa vào báo cáo.
> Hình chụp trên máy ảo API 37 với dữ liệu thật trên Firestore ngày 06/12/2026.

## D1. Điểm đến (A12)

**Trạng thái:** PR #27, #40

**Mô tả:** Quản trị xem, thêm, sửa, xóa điểm đến trên collection diem_den. Danh sách tự cập nhật khi Firestore thay đổi. Sửa tên điểm đến thì tên điểm đến trong các tour liên quan cũng đổi theo; điểm đến còn tour thì không cho xóa.

![A12 danh sách điểm đến, mỗi dòng có số tour](hinh/d1-diem-den.jpg) ![A12 sửa điểm đến Đà Lạt](hinh/d1-sua-diem-den.jpg)

**Luồng sự kiện chính:**

1. Quản trị mở A12: app nghe collection diem_den và tour, hiện mỗi điểm đến kèm tỉnh và số tour đang dùng điểm đến đó.
2. Bấm nút thêm (+) hoặc chọn Sửa trong menu của một dòng: mở màn hình Sửa điểm đến với tên, tỉnh thành, mô tả và vị trí trên bản đồ (chọn ở A24, chức năng D8).
3. Bấm Lưu: app kiểm tra tên không trống và không trùng tên trong cùng tỉnh, rồi ghi lên Firestore; điểm đến mới được cấp mã DDxx kế tiếp. Nếu đổi tên, app đổi luôn tenDiemDen trong các tour của điểm đến đó trong cùng một lô ghi.
4. Chọn Xóa: app hỏi lại, rồi kiểm tra trên Firestore còn tour nào dùng điểm đến này không. Còn thì báo số tour và không xóa.
5. Mất mạng hoặc ghi lỗi: app báo "Không lưu được" kèm lý do, dữ liệu trên form giữ nguyên.

## D2. Danh sách tour (A13)

**Trạng thái:** PR #40

**Mô tả:** Danh sách tour cho quản trị, đọc từ Firestore: ảnh đại diện, điểm đến, số ngày đêm, nhãn đang hiện/đang ẩn, nhãn nổi bật và số đợt đang mở. Có ô tìm theo tên, chip lọc, và menu để sửa, xem đợt khởi hành, ẩn hoặc hiện tour.

![A13 danh sách tour có ảnh đại diện và số đợt đang mở](hinh/d2-danh-sach-tour.jpg)

**Luồng sự kiện chính:**

1. Quản trị mở A13: app nghe collection tour và các đợt khởi hành đang mở, hiện từng tour kèm số đợt đang mở.
2. Gõ tên tour rồi bấm tìm, hoặc chọn chip Đang hiện, Đang ẩn, Nổi bật: danh sách lọc ngay trên dữ liệu đã đọc.
3. Bấm một thẻ hoặc chọn Sửa: mở A14. Chọn Đợt khởi hành: mở A15 của tour đó.
4. Chọn Ẩn hoặc Hiện: app chỉ đổi trường hienThi; tour ẩn thì khách không thấy, nhãn trên thẻ đổi ngay.
5. Không có tour nào khớp bộ lọc: hiện dòng báo không có tour. Đọc lỗi: app báo không đọc được dữ liệu.

## D3. Thêm, sửa tour (A14)

**Trạng thái:** PR #40

**Mô tả:** Màn hình soạn tour: ảnh, tên, điểm đến, số ngày, số đêm, nổi bật trên trang chủ, hiện cho khách, điểm tập trung và lịch trình. Bấm Lưu thì kiểm tra dữ liệu rồi ghi lên Firestore; dữ liệu đang soạn nằm trong ViewModel nên xoay máy không mất.

![A14 sửa tour Đà Lạt 3 ngày 2 đêm](hinh/d3-sua-tour.jpg)

**Luồng sự kiện chính:**

1. Quản trị mở A14 từ A13: thêm mới thì form trống với sẵn Ngày 1; sửa thì app đọc tour và danh sách điểm đến từ Firestore rồi điền vào form.
2. Sửa thông tin, chọn điểm đến trong danh sách, bật tắt hai công tắc.
3. Bấm Lưu: app kiểm tra tên không trống, số ngày từ 1, số đêm không lớn hơn số ngày. Sai thì báo lỗi ngay dưới ô.
4. Hợp lệ: thêm mới thì cấp mã Txx kế tiếp; sửa thì chỉ ghi các trường có trên A14, giữ nguyên giá từ (do D4 tính) và mô tả. Lưu xong quay lại A13.
5. Mất mạng khi bấm Lưu: app lưu nháp và gửi sau (chức năng D7).

## D4. Đợt khởi hành (A15)

**Trạng thái:** PR #41

**Mô tả:** Xem, thêm, sửa, đóng, hủy các đợt khởi hành của một tour (ngày đi, ngày về, giá người lớn, giá trẻ em, tổng chỗ). Sau mỗi thay đổi, giá từ của tour được tính lại bằng giá người lớn thấp nhất trong các đợt đang mở.

![A15 các đợt đang mở của tour Đà Lạt, có đợt mới sau 17/12](hinh/d4-dot-khoi-hanh.jpg)

**Luồng sự kiện chính:**

1. Quản trị chọn Đợt khởi hành ở A13: A15 hiện các đợt của tour theo ngày đi, mỗi đợt có giá, thanh số chỗ đã đặt và nút Sửa, Đóng đợt, Hủy đợt; chip lọc Đang mở, Đã đóng, Đã hủy.
2. Bấm Thêm đợt hoặc Sửa: chọn ngày đi và ngày về bằng lịch, nhập giá và tổng chỗ, rồi Lưu. Đợt mới được cấp mã DTxx và số chỗ đã đặt bằng 0.
3. Nhập sai thì báo dưới từng ô: chưa chọn ngày, ngày về trước ngày đi, giá trẻ em lớn hơn giá người lớn, tổng chỗ ít hơn số chỗ đã đặt.
4. Bấm Hủy đợt: app hỏi lại rồi hủy trong một transaction, đọc lại số chỗ đã đặt ngay lúc ghi; đợt đã có khách đặt thì không cho hủy, chỉ cho đóng.
5. Lưu, đóng, hủy xong: giá từ của tour trên A13 và trang khách đổi theo.

## D5. Soạn lịch trình, kéo thả

**Trạng thái:** PR #28, #87

**Mô tả:** Trong A14, thêm, sửa tiêu đề, xóa ngày trong lịch trình và kéo thả để đổi thứ tự; các ngày tự đánh số lại. Từ menu của mỗi ngày mở màn hình Điểm dừng để thêm các điểm dừng có giờ và vị trí trên bản đồ.

![Lịch trình 3 ngày, mỗi ngày có số điểm dừng](hinh/d5-lich-trinh.jpg) ![Điểm dừng ngày 1, xếp theo giờ](hinh/d5-diem-dung.jpg)

**Luồng sự kiện chính:**

1. Bấm Thêm ngày: ngày mới xuất hiện ở cuối danh sách.
2. Giữ biểu tượng kéo ở đầu dòng rồi kéo lên, xuống: đổi thứ tự, thả tay thì các ngày được đánh số lại 1, 2, 3.
3. Chọn Sửa trong menu của ngày: hộp thoại sửa tiêu đề; để trống thì báo lỗi và không đóng hộp thoại.
4. Chọn Xóa: app hỏi lại, xóa rồi đánh số lại các ngày phía sau. Lịch trình còn một ngày thì không cho xóa.
5. Chọn Điểm dừng: mở danh sách điểm dừng của ngày; thêm điểm bằng cách chọn vị trí trên bản đồ (D8) rồi nhập tên và giờ (gõ "1530" tự thành "15:30"). Lịch trình lên Firestore khi bấm Lưu ở A14.

## D6. Ảnh tour (CameraX)

**Trạng thái:** PR #55

**Mô tả:** Thêm ảnh tour bằng cách chụp với CameraX hoặc chọn ảnh trong máy (Photo Picker, không cần quyền đọc bộ nhớ). Ảnh được nén còn cạnh dài tối đa 720 px, khoảng 70 KB, rồi lưu thẳng vào tour.anh trên Firestore (không dùng Firebase Storage vì cần gói trả phí), nên khách ở máy khác cũng thấy. Mỗi tour tối đa 5 ảnh, ảnh đầu là ảnh đại diện.

![Chọn cách thêm ảnh](hinh/d6-chon-cach-them.jpg) ![Màn hình chụp ảnh bằng CameraX](hinh/d6-chup-anh.jpg)

**Luồng sự kiện chính:**

1. Bấm ô Thêm ảnh ở A14: hộp thoại cho chọn Chụp ảnh hoặc Chọn ảnh trong máy.
2. Chụp ảnh: lần đầu app xin quyền camera; màn hình xem trước CameraX hiện ra, có nút đổi camera trước, sau. Bấm nút chụp: app xoay ảnh đúng chiều, nén nhỏ rồi quay về A14 với ảnh mới.
3. Chọn ảnh trong máy: Photo Picker của Android mở ra, chọn một ảnh thì app đọc, nén và thêm vào hàng ảnh.
4. Bấm một ảnh: chọn Đặt làm ảnh đại diện (chuyển lên đầu) hoặc Xóa ảnh. Ảnh lên Firestore khi bấm Lưu; A13 và trang khách hiện ảnh đại diện.
5. Từ chối quyền camera: app báo cần quyền và quay lại A14. Đã đủ 5 ảnh: app báo phải xóa bớt trước khi thêm.

## D7. Nháp khi mất mạng (Room, WorkManager)

**Trạng thái:** PR #56

**Mô tả:** Rời A14 khi đang sửa dở thì app tự lưu nháp cả form vào bảng nhap_tour (Room); mở lại tour đó thì khôi phục bản nháp. Bấm Lưu lúc mất mạng thì lưu nháp và hẹn WorkManager tự gửi lên Firestore khi có mạng lại, kể cả khi app đã ở nền.

![Mở lại tour đang sửa dở, dải báo bản nháp](hinh/d7-ban-nhap.jpg) ![Chạm dải báo để bỏ nháp](hinh/d7-bo-nhap.jpg)

**Luồng sự kiện chính:**

1. Quản trị sửa tên tour rồi bấm Quay lại mà không Lưu: app so form với lúc mở, khác thì lưu nháp vào Room. Mở rồi thoát mà không sửa gì thì không sinh nháp.
2. Mở lại tour đó: app đọc Firestore, thấy có bản nháp thì đổ bản nháp vào form và hiện dải báo "Đang mở bản nháp lưu lúc…".
3. Chạm dải báo: hộp thoại Bỏ bản nháp; đồng ý thì xóa nháp và đọc lại dữ liệu trên Firestore.
4. Mất mạng, bấm Lưu: app lưu nháp ở trạng thái chờ gửi, dải báo "Đã lưu nháp lúc… Mất mạng, sẽ gửi khi có mạng lại".
5. Có mạng lại: WorkManager chạy GuiNhapTourWorker, gửi bản nháp lên Firestore rồi xóa nháp; gửi lỗi thì để WorkManager thử lại sau.

## ★D8. Chọn tọa độ trên bản đồ (A24), chức năng khó

**Trạng thái:** Khó. PR #54

**Mô tả:** Chọn vị trí trên bản đồ OpenStreetMap (thư viện osmdroid, dùng chung với ★B8) cho điểm đến, điểm tập trung của tour và từng điểm dừng trong lịch trình; tọa độ này được ★B8 Bản đồ lịch trình đọc để ghim lên bản đồ. Đây là chức năng khó vì:

- osmdroid là thư viện ngoài chương trình học. Ghim đứng yên còn bản đồ di chuyển, nên tọa độ phải lấy đúng điểm dưới mũi ghim: dời tâm bản đồ về mũi ghim (setMapCenterOffset) và đổi pixel ra tọa độ bằng phép chiếu của bản đồ, vì hàm lấy tâm có sẵn không tính phần dời.
- Tên địa điểm lấy bằng Geocoder: tọa độ ra tên khi dừng kéo, tên ra tọa độ khi tìm. Geocoder chạy bất đồng bộ (coroutine), cách gọi khác nhau từ Android 13, và máy không có dịch vụ hoặc mất mạng vẫn phải chọn được.
- Nút về vị trí của máy cần xin quyền vị trí lúc chạy. Kết quả trả về A12, A14 qua Fragment Result API, trong khi view của màn hình gọi đã bị hủy lúc mở bản đồ.

![A24 chọn vị trí điểm đến Đà Lạt](hinh/d8-chon-toa-do.jpg) ![A24 chọn điểm tập trung của tour](hinh/d8-diem-tap-trung.jpg)

**Luồng sự kiện chính:**

1. Bấm "Chọn trên bản đồ" ở A12 (điểm đến), A14 (điểm tập trung) hoặc màn hình Điểm dừng: A24 mở ở vị trí đã lưu; chưa có tọa độ thì mở ở toàn Việt Nam.
2. Kéo bản đồ: ghim đứng yên, dừng kéo khoảng 0,4 giây thì tọa độ dưới mũi ghim cập nhật và Geocoder điền tên địa điểm.
3. Gõ địa chỉ vào ô tìm (ví dụ "Chợ Đà Lạt"): bản đồ bay tới đúng chỗ. Bấm nút vị trí của tôi: app xin quyền vị trí rồi đưa bản đồ về vị trí của máy.
4. Bấm "Dùng vị trí này": tọa độ (làm tròn 6 chữ số) và tên gửi về màn hình đã mở A24; bấm Lưu ở đó thì ghi lên Firestore.
5. Không tìm thấy địa chỉ, chưa cấp quyền vị trí hoặc định vị đang tắt: app báo rõ từng trường hợp, vẫn chọn tay trên bản đồ được. Xoay máy vẫn giữ vị trí đang chọn.

## Công việc khác

> Việc ngoài 8 chức năng, đưa vào bảng "Chi tiết các công việc". Mỗi dòng: `- Việc — Chú ý`.

- Nền Firebase: Gradle, google-services.json, dữ liệu mẫu — PR #35
- Ảnh thiết kế, layout module D — PR #5, #19
- Nạp dữ liệu demo cho module D: 10 đợt khởi hành ngày đi sau 17/12, điểm dừng có tọa độ cho tour T02–T05, ảnh minh họa cho 5 tour (nguồn ghi ở phần Tham khảo) — 06/12/2026
- Nối nút xuất danh sách khách ở A15 (dùng hàm của E7) — PR #95
