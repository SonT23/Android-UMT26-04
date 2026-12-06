"""Ghép các file .md trong Docs/BaoCao thành báo cáo Word theo template của thầy.

Cách chạy (Python 3.8+, không cần cài thêm thư viện):
    python3 Docs/BaoCao/tao_bao_cao.py "<đường dẫn>/#Project-Template_group.docx" BaoCao_Nhom04.docx

Template lấy trên Drive môn học, không đưa vào repo. File Word tạo ra cũng không commit.
Cú pháp các file .md: xem README.md cùng thư mục.
"""
import os
import re
import struct
import sys
import zipfile

THU_MUC = os.path.dirname(os.path.abspath(__file__))
TEN_DO_AN = "TourApp – Ứng dụng đặt tour du lịch trong nước (Nhóm 04)"
GIAO_VIEN = "ThS. Nguyễn Lê Hoàng Dũng"
CHAN_TRANG = "Nhóm 04 – TourApp"
THANH_VIEN = [  # (file, mssv, họ tên); thứ tự này dùng cho bìa và bảng công việc
    ("hoang.md", "2403700142", "Trần Văn Hoàng"),
    ("son.md", "2403700087", "Trần Quang Sơn"),
    ("thinh.md", "2403700246", "Nguyễn Phú Thịnh"),
    ("phuc.md", "2403700245", "Huỳnh Hoàn Phúc"),
    ("truc-dao.md", "2403700020", "Nguyễn Ngọc Trúc Đào"),
]
# Chương 2: chức năng chính trước (khách xem, đặt tour; quản trị), tài khoản sau cùng
THU_TU_CHUONG_2 = ["son.md", "thinh.md", "phuc.md", "truc-dao.md", "hoang.md"]
EMU_INCH = 914400


# ---------------------------------------------------------------- đọc markdown

def doc_khoi(duong_dan):
    """Đọc file .md thành danh sách mục: (tiêu đề ##, [khối]). Khối: (loại, nội dung)."""
    muc, hien_tai, khoi = [], None, None
    for dong in open(duong_dan, encoding="utf-8").read().splitlines():
        if dong.startswith(">"):
            continue  # ghi chú cho người điền
        s = dong.strip()
        if dong.startswith("# "):
            continue
        if dong.startswith("## "):
            hien_tai = [dong[3:].strip(), []]
            muc.append(hien_tai)
            khoi = None
            continue
        if hien_tai is None:
            continue
        ds = hien_tai[1]
        if not s:
            khoi = None
        elif dong.startswith("### "):
            ds.append(["nhom", s[4:]]); khoi = None
        elif re.match(r"\d+\.\s", s):
            khoi = ["so", re.sub(r"^\d+\.\s+", "", s)]; ds.append(khoi)
        elif re.match(r"[-*]\s", s):
            khoi = ["gach", s[2:].strip()]; ds.append(khoi)
        elif s.startswith("!["):
            ds.append(["hinh", s]); khoi = None
        elif s.startswith("|"):
            o = [c.strip() for c in s.strip("|").split("|")]
            if not all(re.fullmatch(r":?-+:?", c) for c in o):
                ds.append(["bang", o])
            khoi = None
        elif khoi is not None and khoi[0] in ("doan", "so", "gach"):
            khoi[1] += " " + s  # dòng nối tiếp
        else:
            khoi = ["doan", s]; ds.append(khoi)
    return muc


# ---------------------------------------------------------------- tách template

THE = re.compile(r"<(/?)w:(p|tbl)([ >/])")


def tach(body):
    """Tách thân văn bản thành các khối cấp cao (đoạn hoặc bảng), giữ nguyên XML."""
    khoi, depth, start = [], 0, None
    for m in THE.finditer(body):
        dong = m.group(1)
        if not dong:
            end = body.find(">", m.start())
            if body[end - 1] == "/":
                if depth == 0:
                    khoi.append(body[m.start():end + 1])
                continue
            if depth == 0:
                start = m.start()
            depth += 1
        else:
            depth -= 1
            if depth == 0:
                khoi.append(body[start:body.find(">", m.start()) + 1])
    return khoi


def chu(k):
    return "".join(re.findall(r"<w:t(?: [^>]*)?>([^<]*)</w:t>", k))


# ---------------------------------------------------------------- tạo XML

def esc(s):
    return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")


def r(text, b=False, i=False, vang=False, style=None):
    pr = ""
    if style: pr += f'<w:rStyle w:val="{style}"/>'
    if b: pr += "<w:b/>"
    if i: pr += "<w:i/>"
    if vang: pr += '<w:highlight w:val="yellow"/>'
    pr = f"<w:rPr>{pr}</w:rPr>" if pr else ""
    return f'<w:r>{pr}<w:t xml:space="preserve">{esc(text)}</w:t></w:r>'


CHO_TRONG = r"\[[^\]]{2,}\](?!\()"  # [ĐIỀN: …] còn sót: tô vàng


def runs(text, b=False, i=False):
    """**đậm**, `mã` (bỏ dấu `), [chỗ trống] tô vàng."""
    out = []
    for phan in re.split(r"(\*\*.+?\*\*|`[^`]+`|" + CHO_TRONG + ")", text):
        if not phan:
            continue
        if phan.startswith("**") and phan.endswith("**") and len(phan) > 4:
            out.append(runs(phan[2:-2], b=True, i=i))
        elif phan.startswith("`") and phan.endswith("`"):
            out.append(r(phan[1:-1], b=b, i=i))
        elif re.fullmatch(CHO_TRONG, phan):
            out.append(r(phan, b=b, i=i, vang=True))
        else:
            out.append(r(phan, b=b, i=i))
    return "".join(out)


def p(noi, jc="both", ind=None, giu_lien=False, sau=None):
    pr = "<w:keepNext/>" if giu_lien else ""
    if sau is not None:
        pr += f'<w:spacing w:before="0" w:after="{sau}"/>'
    if ind: pr += ind
    if jc: pr += f'<w:jc w:val="{jc}"/>'
    return f"<w:p><w:pPr>{pr}</w:pPr>{noi}</w:p>"


def gach(noi):  # danh sách gạch đầu dòng của template (numId 4)
    return ('<w:p><w:pPr><w:pStyle w:val="ListParagraph"/><w:numPr><w:ilvl w:val="0"/><w:numId w:val="4"/>'
            f'</w:numPr><w:jc w:val="both"/></w:pPr>{noi}</w:p>')


def so(n, noi, thut=567):
    return p(r(f"{n}.\t") + noi, ind=f'<w:ind w:left="{thut}" w:hanging="{min(thut, 397)}"/>')


def h2(text):  # tiêu đề cấp 2 có đánh số của template (numId 12)
    return ('<w:p><w:pPr><w:pStyle w:val="Heading2"/><w:numPr><w:ilvl w:val="1"/><w:numId w:val="12"/></w:numPr>'
            f"</w:pPr>{runs(text)}</w:p>")


# ---------------------------------------------------------------- hình

def kich_thuoc(du_lieu):
    if du_lieu[:8] == b"\x89PNG\r\n\x1a\n":
        return struct.unpack(">II", du_lieu[16:24])
    if du_lieu[:2] == b"\xff\xd8":
        i = 2
        while i < len(du_lieu) - 9:
            if du_lieu[i] != 0xFF:
                i += 1; continue
            loai = du_lieu[i + 1]
            dai = struct.unpack(">H", du_lieu[i + 2:i + 4])[0]
            if loai in (0xC0, 0xC1, 0xC2):
                h, w = struct.unpack(">HH", du_lieu[i + 5:i + 9])
                return w, h
            i += 2 + dai
    return None


class Hinh:
    def __init__(self):
        self.tep, self.rels, self.dem = [], [], 0

    def dong_hinh(self, dong):
        """Một dòng gồm một hay nhiều ![chú thích](đường dẫn): các hình nằm cạnh nhau, chú thích bên dưới."""
        cac = re.findall(r"!\[([^\]]*)\]\(([^)]+)\)", dong)
        cao_toi_da = 4.2 if len(cac) == 1 else 3.6
        hinh, chu_thich, thieu = [], [], []
        for cap, duong in cac:
            duong_that = os.path.normpath(os.path.join(THU_MUC, duong))
            if not os.path.isfile(duong_that):
                thieu.append(f"[Thiếu hình {duong}: {cap}]"); continue
            du_lieu = open(duong_that, "rb").read()
            kt = kich_thuoc(du_lieu)
            if not kt:
                thieu.append(f"[Không đọc được hình {duong} (chỉ nhận PNG, JPG)]"); continue
            self.dem += 1
            n = self.dem
            duoi = "png" if du_lieu[:4] == b"\x89PNG" else "jpg"
            ten = f"bc_hinh{n}.{duoi}"
            self.tep.append((ten, du_lieu))
            rid = f"rIdBcHinh{n}"
            self.rels.append(f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/image" Target="media/{ten}"/>')
            w, h = kt
            ti_le = min(cao_toi_da / (h / 96), (6.2 / len(cac)) / (w / 96), 1.0 if w < 600 else 99)
            cx, cy = int(w / 96 * ti_le * EMU_INCH), int(h / 96 * ti_le * EMU_INCH)
            hinh.append(
                f'<w:r><w:drawing><wp:inline distT="0" distB="0" distL="57150" distR="57150"><wp:extent cx="{cx}" cy="{cy}"/>'
                f'<wp:docPr id="{9000 + n}" name="Hình {n}"/><a:graphic xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main">'
                '<a:graphicData uri="http://schemas.openxmlformats.org/drawingml/2006/picture">'
                '<pic:pic xmlns:pic="http://schemas.openxmlformats.org/drawingml/2006/picture">'
                f'<pic:nvPicPr><pic:cNvPr id="{9000 + n}" name="{ten}"/><pic:cNvPicPr/></pic:nvPicPr>'
                f'<pic:blipFill><a:blip r:embed="{rid}"/><a:stretch><a:fillRect/></a:stretch></pic:blipFill>'
                f'<pic:spPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="{cx}" cy="{cy}"/></a:xfrm>'
                '<a:prstGeom prst="rect"><a:avLst/></a:prstGeom></pic:spPr></pic:pic></a:graphicData></a:graphic>'
                '</wp:inline></w:drawing></w:r>')
            if cap:
                chu_thich.append(cap)
        out = ""
        if hinh:
            out += p("".join(hinh), jc="center", giu_lien=True, sau=60)
            if chu_thich:
                out += p(r("Hình: " + "; ".join(chu_thich), i=True), jc="center")
        for t in thieu:
            out += p(runs(t, i=True), jc="center")
        return out


# ---------------------------------------------------------------- dựng các phần

def khoi_thanh_xml(ds, hinh):
    """Khối chung (đoạn, danh sách, hình) → XML."""
    out, dem = [], 0
    for loai, nd in ds:
        if loai != "so":
            dem = 0
        if loai == "doan":
            if re.fullmatch(r"\*\*[^*]+:\*\*", nd):  # nhãn đứng riêng, vd **Luồng sự kiện chính:**
                out.append(p(runs(nd), giu_lien=True, sau=60))
            elif re.fullmatch(CHO_TRONG, nd) and "hình" in nd.lower():
                out.append(p(runs(nd, i=True), jc="center"))
            else:
                out.append(p(runs(nd)))
        elif loai == "so":
            dem += 1
            out.append(so(dem, runs(nd)))
        elif loai == "gach":
            out.append(gach(runs(nd)))
        elif loai == "hinh":
            out.append(hinh.dong_hinh(nd))
        elif loai == "nhom":
            out.append(p(r(nd, b=True), giu_lien=True))
    return "".join(out)


def trang_thai_cua(ds):
    for loai, nd in ds:
        m = re.match(r"\*\*Trạng thái:\*\*\s*(.*)", nd) if loai == "doan" else None
        if m:
            return m.group(1)
    return ""


def viec_khac(ds):
    out = []
    for loai, nd in ds:
        if loai == "gach":
            viec, _, chu_y = nd.partition(" — ")
            out.append((viec.strip(), chu_y.strip()))
    return out


def tim_muc(muc, tu_khoa):
    for tieu_de, ds in muc:
        if tieu_de.lower().startswith(tu_khoa):
            return ds
    return []


def dien_bang(k, dong_moi, giu_cuoi):
    """Dòng 1 của bảng template làm mẫu; dong_moi: [(chữ, {b, gop}), …] cho từng ô."""
    rows = re.findall(r"<w:tr[ >].*?</w:tr>", k, re.S)
    tieu_de = rows[0]
    if "<w:tblHeader/>" not in tieu_de:
        if "<w:trPr>" in tieu_de:
            tieu_de = tieu_de.replace("<w:trPr>", "<w:trPr><w:tblHeader/>", 1)
        else:
            tieu_de = re.sub(r"^(<w:tr[^>]*>)", r"\1<w:trPr><w:tblHeader/></w:trPr>", tieu_de)
    mau = rows[1]
    dau_row = mau[:re.search(r"<w:tc[ >]", mau).start()]
    dau_row = re.sub(r"<w:trPr>.*?</w:trPr>", "", dau_row, flags=re.S) + "<w:trPr><w:cantSplit/></w:trPr>"
    o_mau = re.findall(r"<w:tc(?: [^>]*)?>.*?</w:tc>", mau, re.S)
    moi = []
    for gia_tri in dong_moi:
        cells = []
        for cell, (text, kieu) in zip(o_mau, gia_tri):
            cell = re.sub(r"<w:r(?: [^>]*)?>.*?</w:r>", "", cell, flags=re.S)
            gop = kieu.get("gop")
            if gop:
                the = '<w:vMerge w:val="restart"/>' if gop == "dau" else "<w:vMerge/>"
                cell = re.sub(r"(<w:tcW [^>]*/>)", r"\1" + the, cell, count=1)
            noi = runs(text, b=kieu.get("b", False)) if text else ""
            cells.append(cell.replace("</w:pPr></w:p>", "</w:pPr>" + noi + "</w:p>", 1))
        moi.append(dau_row + "".join(cells) + "</w:tr>")
    cuoi = rows[-1] if giu_cuoi else ""
    return k[:k.find(rows[0])] + tieu_de + "".join(moi) + cuoi + "</w:tbl>"


def doi_chu(k, moi):
    """Giữ định dạng đoạn của template, thay chữ."""
    rpr = re.search(r"<w:r(?: [^>]*)?>(<w:rPr>.*?</w:rPr>)?", k, re.S).group(1) or ""
    k = re.sub(r"<w:r(?: [^>]*)?>.*</w:r>", "", k, flags=re.S)
    return k.replace("</w:p>", f'<w:r>{rpr}<w:t xml:space="preserve">{esc(moi)}</w:t></w:r></w:p>')


def main(template, dau_ra):
    md = {f: doc_khoi(os.path.join(THU_MUC, f)) for f, _, _ in THANH_VIEN}
    chung = doc_khoi(os.path.join(THU_MUC, "chung.md"))
    ten_cua = {f: ten for f, _, ten in THANH_VIEN}
    hinh = Hinh()

    z = zipfile.ZipFile(template)
    tep = {n: z.read(n) for n in z.namelist()}
    x = tep["word/document.xml"].decode("utf-8")
    a = x.find("<w:body>") + len("<w:body>")
    b = x.rfind("<w:sectPr")
    dau, body, duoi = x[:a], x[a:b], x[b:]
    ks = tach(body)
    mong_doi = {30: "Điểm tự đánh giá", 78: "Tỉ lệ", 84: "SV thực hiện", 87: "Liệt kê các thông tin",
                106: "Tên chức năng thứ nhất", 137: "Chuỗi", 156: "1.", 190: "SÁCH", 197: "BÀI VIẾT"}
    if len(ks) != 207 or any(t not in chu(ks[i]) for i, t in mong_doi.items()):
        sys.exit("Template khác bản #Project-Template_group.docx script được viết cho, không ghép được.")

    # Bìa (bản DrawingML và bản VML dự phòng đều nằm trong khối 12)
    def sua_txbx(m):
        noi = m.group(0)
        for para in re.findall(r"<w:p[ >].*?</w:p>", noi, re.S):
            t = chu(para)
            mo = para[:para.find(">") + 1]
            ppr = re.sub(r"<w:tabs>.*?</w:tabs>", "", re.search(r"<w:pPr>.*?</w:pPr>", para, re.S).group(0), flags=re.S)
            moi = None
            if t.startswith("Tên đồ án"):
                moi = mo + ppr + r("Tên đồ án: ") + r(TEN_DO_AN, b=True) + "</w:p>"
            elif re.match(r"MSSV\s*\d", t):
                n = int(re.match(r"MSSV\s*(\d)", t).group(1))
                def dong(k, mo_p):
                    return mo_p + ppr + r(f"MSSV {k}: ") + r(THANH_VIEN[k - 1][1], b=True) + r(" – ") + r(THANH_VIEN[k - 1][2], b=True) + "</w:p>"
                moi = dong(n, mo)
                if n == 4:
                    for k in range(5, len(THANH_VIEN) + 1):
                        moi += dong(k, re.sub(r' w14:(paraId|textId)="[^"]*"', "", mo))
            elif t.startswith("Họ tên g"):
                moi = mo + ppr + r("Giáo viên vấn đáp: ") + r(GIAO_VIEN, b=True) + "</w:p>"
            if moi:
                noi = noi.replace(para, moi, 1)
        return noi
    ks[12] = re.sub(r"<w:txbxContent>.*?</w:txbxContent>", sua_txbx, ks[12], flags=re.S)

    # Tự đánh giá
    ds = tim_muc(chung, "tự đánh giá")
    diem = next((re.sub(r"\*\*Điểm:\*\*\s*", "", nd) for l, nd in ds if l == "doan" and nd.startswith("**Điểm:**")), "")
    if diem and not re.search(CHO_TRONG, diem):
        ks[30] = ks[30].replace("… / ", esc(diem.split("/")[0].strip()) + " / ", 1)
    elif diem:
        ks[30] += p(runs(diem, i=True))
    ks[30] += khoi_thanh_xml([k for k in ds if not k[1].startswith("**Điểm:**")], hinh)

    # Tỉ lệ đóng góp
    ds = tim_muc(chung, "tỉ lệ")
    hang = [o for l, o in ds if l == "bang"][1:]  # bỏ dòng tiêu đề
    N = {}
    ks[78] = dien_bang(ks[78], [[(f"{i + 1:02d}", N), (h[0], N), (h[1], N), (h[2] if len(h) > 2 else "", N)]
                                for i, h in enumerate(hang)], True)
    ks[78] += khoi_thanh_xml([k for k in ds if k[0] != "bang"], hinh)

    # Bảng công việc: chức năng (tiêu đề ## + Trạng thái) và Công việc khác của từng người, rồi Công việc chung
    dong = []
    for f, _, ten in THANH_VIEN:
        viec = []
        for tieu_de, ds in md[f]:
            if tieu_de.lower().startswith("công việc khác"):
                viec += viec_khac(ds)
            else:
                viec.append((tieu_de, trang_thai_cua(ds)))
        for j, (v, cy) in enumerate(viec):
            gop = {} if len(viec) == 1 else {"gop": "dau"} if j == 0 else {"gop": "tiep"}
            dong.append([(str(len(dong) + 1), N), (ten if j == 0 else "", gop), (v, {"b": v.startswith("★")}), (cy, N)])
    for v, cy in viec_khac(tim_muc(chung, "công việc chung")):
        dong.append([(str(len(dong) + 1), N), ("Cả nhóm", N), (v, N), (cy, N)])
    ks[84] = dien_bang(ks[84], dong, False)

    # Thông tin để chạy chương trình, thay đổi so với Proposal
    ks[87] = khoi_thanh_xml(tim_muc(chung, "thông tin"), hinh)
    for tieu_de, ds in chung:
        if tieu_de.lower().startswith("thay đổi"):
            ks[87] += h2(tieu_de) + khoi_thanh_xml(ds, hinh)

    # Chương 2: các chức năng
    cn = []
    for f in THU_TU_CHUONG_2:
        for tieu_de, ds in md[f]:
            if tieu_de.lower().startswith("công việc khác"):
                continue
            tt = trang_thai_cua(ds)
            cn.append(h2(tieu_de))
            cn.append(p(r("Người thực hiện: ", b=True) + r(ten_cua[f])
                        + (r("  ") + runs(tt) if re.search(CHO_TRONG, tt) else ""), giu_lien=True, sau=60))
            cn.append(khoi_thanh_xml([k for k in ds if not k[1].startswith("**Trạng thái:**")], hinh))
    ks[106:138] = ["".join(cn)] + [""] * 31

    # Những điểm đặc biệt
    ks[156] = khoi_thanh_xml(tim_muc(chung, "những điểm đặc biệt"), hinh).replace(
        'w:left="567" w:hanging="397"', 'w:left="397" w:hanging="397"')
    for j in range(157, 179):
        ks[j] = ""
    ks[179] = '<w:p><w:r><w:br w:type="page"/></w:r></w:p>'  # chương 4 sang trang mới

    # Tham khảo
    rels = tep["word/_rels/document.xml.rels"].decode("utf-8")
    them_rels = []
    tk, dem = [], 0
    for loai, nd in tim_muc(chung, "tham khảo"):
        if loai == "nhom":
            if tk:
                tk.append(p(""))
            tk.append(doi_chu(ks[190], nd.upper()))
            dem = 0
        elif loai == "so":
            dem += 1
            tk.append(p(r(f"{dem}. ") + runs(nd)))
        elif loai == "gach":
            # - [Tiêu đề](link) — truy cập 06/12/2026
            # - [Tiêu đề](link) — mô tả (tác giả, giấy phép…), có thể thêm "— truy cập …" ở cuối
            # Link được có ngoặc tròn bên trong, vd tên file ảnh trên Wikimedia Commons.
            m = re.match(r"\[([^\]]+)\]\(((?:[^()\s]|\([^()\s]*\))+)\)", nd)
            if not m:
                tk.append(p(runs(nd))); continue
            dem += 1
            tieu, url = m.groups()
            con_lai = re.sub(r"^—\s*", "", nd[m.end():].strip())
            mo_ta, ngay = con_lai, ""
            if re.match(r"truy cập\b", con_lai):
                mo_ta, ngay = "", re.sub(r"^truy cập\s*", "", con_lai)
            elif "— truy cập" in con_lai:
                mo_ta, _, ngay = con_lai.partition("— truy cập")
            rid = f"rIdBcLink{len(them_rels) + 1}"
            them_rels.append(f'<Relationship Id="{rid}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/hyperlink" Target="{esc(url)}" TargetMode="External"/>')
            tk.append(p(r(f"{dem}. ") + r(tieu, b=True), giu_lien=True, sau=0))
            tk.append(f'<w:p><w:pPr><w:keepNext/></w:pPr><w:hyperlink r:id="{rid}" w:history="1">'
                      f'{r(url, style="Hyperlink")}</w:hyperlink></w:p>')
            if mo_ta.strip():
                tk.append(p(runs(mo_ta.strip()), giu_lien=bool(ngay.strip())))
            if ngay.strip():
                tk.append(p(r("Lần truy cập cuối: ") + runs(ngay.strip())))
        else:
            tk.append(khoi_thanh_xml([[loai, nd]], hinh))
    ks[190:207] = ["".join(tk)] + [""] * 16

    # Ghi file
    tep["word/document.xml"] = (dau + "".join(ks) + duoi).encode("utf-8")
    tep["word/_rels/document.xml.rels"] = rels.replace(
        "</Relationships>", "".join(them_rels + hinh.rels) + "</Relationships>").encode("utf-8")
    ct = tep["[Content_Types].xml"].decode("utf-8")
    for duoi_tep, kieu in (("png", "image/png"), ("jpg", "image/jpeg")):
        if f'Extension="{duoi_tep}"' not in ct:
            ct = ct.replace("<Default ", f'<Default Extension="{duoi_tep}" ContentType="{kieu}"/><Default ', 1)
    tep["[Content_Types].xml"] = ct.encode("utf-8")
    for ten, du_lieu in hinh.tep:
        tep[f"word/media/{ten}"] = du_lieu
    for n in list(tep):
        if re.fullmatch(r"word/footer\d*\.xml", n):
            tep[n] = tep[n].decode("utf-8").replace("[Type the company name]", CHAN_TRANG).replace(
                "<w:showingPlcHdr/>", "").encode("utf-8")
    with zipfile.ZipFile(dau_ra, "w", zipfile.ZIP_DEFLATED) as out:
        out.writestr("[Content_Types].xml", tep.pop("[Content_Types].xml"))
        for n, du_lieu in tep.items():
            if not n.endswith("/"):
                out.writestr(n, du_lieu)

    con_trong = len(re.findall(CHO_TRONG, "".join(ks)))
    print(f"Đã tạo {dau_ra}: {hinh.dem} hình, còn {con_trong} chỗ [..] chưa điền (nền vàng trong file Word).")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        sys.exit(__doc__)
    main(sys.argv[1], sys.argv[2])
