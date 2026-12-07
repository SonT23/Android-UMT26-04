# Báo cáo đồ án

Báo cáo nộp thầy theo template `#Project-Template_group.docx`. Mỗi người viết phần của mình trong file riêng dưới đây, commit và push bằng tài khoản của mình như mọi chức năng khác (branch → PR → 1 người duyệt → merge). Vì mỗi người một file nên điền cùng lúc không bị xung đột. Cuối kỳ Sơn chạy `tao_bao_cao.py` ghép tất cả thành file Word đúng template.

| File | Ai sửa | Nội dung |
|---|---|---|
| `hoang.md` | Hoàng | A1–★A8, việc khác |
| `son.md` | Sơn | B1–★B8, việc khác |
| `thinh.md` | Thịnh | C1–★C8, việc khác |
| `phuc.md` | Phúc | D1–★D8, việc khác |
| `truc-dao.md` | Trúc Đào | E1–★E8, việc khác |
| `chung.md` | Cả nhóm | Tự chấm, tỉ lệ đóng góp, thông tin chạy chương trình, thay đổi so với Proposal, điểm đặc biệt, tham khảo |
| `hinh/` | Mọi người | Ảnh chụp màn hình |

## Điền một chức năng

Mỗi chức năng là một mục `##` đã có sẵn tiêu đề, trạng thái và mô tả ngắn. Việc của mỗi người:

1. **Mô tả:** 1–3 câu, chức năng này làm gì. Sửa lại câu viết sẵn cho đúng điều mình đã làm. Chức năng ★ ghi thêm vì sao khó.
2. **Hình:** chụp trên máy ảo hoặc điện thoại, **có dữ liệu thật** (thầy không chấp nhận màn hình trống). Lưu PNG hoặc JPG vào `hinh/`, tên chữ thường không dấu, mã chức năng ở đầu, ví dụ `a4-tai-khoan.png`. Thay dòng `[ĐIỀN hình: …]` bằng:

   ```markdown
   ![A10 sau khi lưu họ tên mới](hinh/a4-tai-khoan.png)
   ```

   Nhiều hình đặt trên **cùng một dòng** thì nằm cạnh nhau: `![Trước khi lưu](hinh/a4-truoc.png) ![Sau khi lưu](hinh/a4-sau.png)`. Chữ trong `![…]` là chú thích in dưới hình.
3. **Luồng sự kiện chính:** danh sách `1.` `2.`…, mỗi bước "người dùng làm gì → app hiện gì". Thêm bước cho trường hợp lỗi (mất mạng, nhập sai, không có dữ liệu).
4. **Trạng thái:** số PR. Khi PR đã merge thì xóa chữ `[chờ merge]`.

Ví dụ một mục đã điền xong:

```markdown
## A4. Tài khoản, đổi mật khẩu (A10)

**Trạng thái:** PR #62

**Mô tả:** Khách sửa họ tên, số điện thoại và đổi mật khẩu. Đổi mật khẩu phải nhập mật khẩu cũ để Firebase xác thực lại.

![A10 sau khi lưu họ tên mới](hinh/a4-tai-khoan.png) ![Hộp thoại đổi mật khẩu](hinh/a4-doi-mat-khau.png)

**Luồng sự kiện chính:**

1. Khách mở tab Tài khoản: app đọc hồ sơ trong `nguoi_dung` và hiện họ tên, email, số điện thoại.
2. Sửa họ tên rồi bấm Lưu: app ghi lên Firestore, báo "Đã lưu".
3. Số điện thoại không đủ 10 số: báo lỗi ngay dưới ô, không lưu.
```

## Quy ước để script đọc được

- `## ` mở một mục; giữ nguyên mã ở đầu tiêu đề (`## A4. …`). Thứ tự mục giữ như trong file.
- `**Trạng thái:** …` đưa vào cột Chú ý của bảng công việc, không in ở chương 2 (trừ khi còn `[…]`).
- `**Nhãn:** chữ` là đoạn có nhãn đậm. `**Luồng sự kiện chính:**` đứng riêng một dòng.
- `1. …` danh sách đánh số, `- …` gạch đầu dòng, `**đậm**` giữ đậm.
- Mục `## Công việc khác`: mỗi dòng `- Việc — Chú ý` thành một dòng trong bảng "Chi tiết các công việc".
- Tham khảo trong `chung.md`: `- [Tiêu đề](link) — truy cập dd/mm/yyyy`, hoặc `- [Tiêu đề](link) — mô tả` (tác giả, giấy phép ảnh…), thêm `— truy cập dd/mm/yyyy` ở cuối nếu cần. Link có ngoặc tròn vẫn đọc được.
- Dòng bắt đầu bằng `>` là ghi chú cho người điền, không đưa vào báo cáo.
- Chỗ `[…]` còn sót sẽ hiện **nền vàng** trong file Word để dễ thấy. Điền xong thì xóa cả cặp ngoặc.
- **Không ghi mật khẩu, tài khoản demo vào đây** (repo public). Tài khoản demo điền thẳng vào file Word lúc nộp.

## Ghép file Word (Sơn, hoặc ai cũng chạy được)

Cần Python 3.8+, không cài thêm gì. Template lấy trên Drive môn học (không đưa vào repo):

```bash
python3 Docs/BaoCao/tao_bao_cao.py "<đường dẫn>/#Project-Template_group.docx" ~/BaoCao_Nhom04.docx
```

Script báo số hình đã chèn và số chỗ `[…]` còn thiếu. File Word tạo ra không commit; bản PDF cuối cùng bỏ vào `Docs/` khi chốt.

## Hạn

| Mốc | Việc |
|---|---|
| Thứ Năm 10/12 | Mô tả, luồng sự kiện cho các chức năng đã xong code |
| 13/12 | Đủ hình (sau đổi chéo và nạp dữ liệu demo) |
| 14–15/12 | Cả nhóm chốt `chung.md` (điểm tự chấm, tỉ lệ đóng góp); Sơn ghép, xuất PDF |
