"""Chạy thử firestore.rules (cùng thư mục) trên Firestore Emulator (không đụng project thật).

Cần Node.js và Java 21 trở lên (dùng JBR của Android Studio cũng được). Trong thư mục này chạy:

    npx firebase-tools@15 emulators:exec --only firestore --project demo-tourapp "python3 test_luat.py"

Mỗi dòng in ra là một thao tác của app (A2 đăng ký, C1 đặt tour, E4 ghi thanh toán…) hoặc một thao tác
phải bị chặn (khách tự đổi vaiTro, sửa tổng tiền, đọc đơn người khác…). Gọi REST của Emulator,
khách và quản trị giả lập bằng token không ký (Emulator chấp nhận).
"""
import json, urllib.request, urllib.error, base64, time, sys
P = "demo-tourapp"
GOC = f"http://127.0.0.1:8085/v1/projects/{P}/databases/(default)/documents"
TEN = f"projects/{P}/databases/(default)/documents"

def b64(o): return base64.urlsafe_b64encode(json.dumps(o).encode()).decode().rstrip("=")
def token(uid, email=None):
    if uid == "owner": return "owner"
    now = int(time.time())
    pl = {"iss": f"https://securetoken.google.com/{P}", "aud": P, "iat": now, "exp": now + 3600,
          "auth_time": now, "sub": uid, "user_id": uid, "email": email or f"{uid}@example.test",
          "firebase": {"sign_in_provider": "password", "identities": {}}}
    return b64({"alg": "none", "typ": "JWT"}) + "." + b64(pl) + "."

def gt(v):
    if isinstance(v, bool): return {"booleanValue": v}
    if isinstance(v, int): return {"integerValue": str(v)}
    if isinstance(v, float): return {"doubleValue": v}
    if isinstance(v, str): return {"stringValue": v}
    if isinstance(v, list): return {"arrayValue": {"values": [gt(x) for x in v]}}
    if isinstance(v, dict): return {"mapValue": {"fields": {k: gt(x) for k, x in v.items()}}}
    if v is None: return {"nullValue": None}
def fields(d): return {k: gt(v) for k, v in d.items()}

def goi(method, url, uid=None, body=None):
    h = {"Content-Type": "application/json"}
    if uid: h["Authorization"] = "Bearer " + token(uid)
    req = urllib.request.Request(url, method=method, headers=h, data=json.dumps(body).encode() if body is not None else None)
    try:
        with urllib.request.urlopen(req) as r: return r.status, json.loads(r.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}")

def lay(uid, coll, ma): return goi("GET", f"{GOC}/{coll}/{ma}", uid)
def query(uid, coll, field=None, val=None):
    q = {"from": [{"collectionId": coll}]}
    if field: q["where"] = {"fieldFilter": {"field": {"fieldPath": field}, "op": "EQUAL", "value": gt(val)}}
    return goi("POST", f"{GOC}:runQuery", uid, {"structuredQuery": q})
def ghi_set(coll, ma, d, tao=False):
    w = {"update": {"name": f"{TEN}/{coll}/{ma}", "fields": fields(d)}}
    if tao: w["currentDocument"] = {"exists": False}
    return w
def ghi_sua(coll, ma, d):
    return {"update": {"name": f"{TEN}/{coll}/{ma}", "fields": fields(d)}, "updateMask": {"fieldPaths": list(d)}}
def commit(uid, *writes): return goi("POST", f"{GOC}:commit", uid, {"writes": list(writes)})

def nap():
    goi("DELETE", f"http://127.0.0.1:8085/emulator/v1/projects/{P}/databases/(default)/documents")
    nd = lambda ten, vt, khoa=False: {"hoTen": ten, "email": "x@example.test", "soDienThoai": "0900000000",
                                       "vaiTro": vt, "biKhoa": khoa, "anhDaiDien": "", "taoLuc": 1}
    s, r = commit("owner",
        ghi_set("nguoi_dung", "qt1", nd("Quan tri", "QUAN_TRI")),
        ghi_set("nguoi_dung", "k1", nd("Khach 1", "KHACH")),
        ghi_set("nguoi_dung", "k2", nd("Khach 2", "KHACH")),
        ghi_set("nguoi_dung", "kk", nd("Khach khoa", "KHACH", True)),
        ghi_set("diem_den", "DD01", {"ten": "Da Lat"}),
        ghi_set("tour", "T01", {"ten": "Tour hien", "hienThi": True, "giaTu": 2500000}),
        ghi_set("tour", "T03", {"ten": "Tour an", "hienThi": False}),
        ghi_set("dot_khoi_hanh", "DT08", {"maTour": "T01", "giaNguoiLon": 2500000, "giaTreEm": 1500000,
                                          "tongCho": 20, "daDat": 2, "trangThai": "MO", "ngayDi": 1}),
        ghi_set("dot_khoi_hanh", "DT01", {"maTour": "T01", "giaNguoiLon": 2500000, "giaTreEm": 1500000,
                                          "tongCho": 4, "daDat": 3, "trangThai": "DONG", "ngayDi": 1}),
        ghi_set("don_dat", "DON_K1", don("k1", nl=2, te=0, tien=5000000)),
        ghi_set("don_dat", "DON_K1_XN", dict(don("k1"), trangThai="DA_XAC_NHAN")),
        ghi_set("don_dat", "DON_K2", don("k2")),
    )
    assert s == 200, r

def don(uid, dot="DT08", nl=1, te=0, tien=2500000, **them):
    d = {"maKhach": uid, "tenKhach": "Ten", "soDienThoai": "0900000000", "maTour": "T01", "tenTour": "Tour hien",
         "maDot": dot, "ngayDi": 1, "soNguoiLon": nl, "soTreEm": te, "tongTien": tien, "daThanhToan": 0,
         "ghiChu": "", "trangThai": "CHO_XAC_NHAN", "datLuc": 1, "daCheckIn": False, "checkInLuc": 0}
    d.update(them); return d

ket = []
def kt(ten, ketqua, mong):
    s, r = ketqua
    if isinstance(r, list):  # runQuery trả mảng; lỗi quyền nằm trong phần tử đầu
        loi = any("error" in x for x in r)
        duoc = s == 200 and not loi
    else:
        duoc = s in (200, 404) and s != 403
    dung = duoc == mong
    ket.append(dung)
    print(("ĐẠT " if dung else "SAI ") + ("cho phép" if mong else "chặn   ") + " | " + ten + ("" if dung else f"  → {s} {str(r)[:160]}"))

nap()
print("== Khách chưa đăng nhập")
kt("A01 tour đang hiện (whereEqualTo hienThi)", query(None, "tour", "hienThi", True), True)
kt("đọc tất cả tour, không lọc", query(None, "tour"), False)
kt("A03 tour đang hiện", lay(None, "tour", "T01"), True)
kt("A03 tour đang ẩn", lay(None, "tour", "T03"), False)
kt("A03 tour không có (báo không tìm thấy)", lay(None, "tour", "T99"), True)
kt("đợt đang mở", query(None, "dot_khoi_hanh", "trangThai", "MO"), True)
kt("đợt của một tour", query(None, "dot_khoi_hanh", "maTour", "T01"), True)
kt("điểm đến", query(None, "diem_den"), True)
kt("đọc nguoi_dung", lay(None, "nguoi_dung", "k1"), False)
kt("đọc đơn", query(None, "don_dat", "maKhach", "k1"), False)
kt("tạo đơn", commit(None, ghi_set("don_dat", "X0", don("k1"), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 3})), False)
kt("sửa tour", commit(None, ghi_sua("tour", "T01", {"ten": "hack"})), False)

print("== Khách k1")
kt("A1, A3 đọc hồ sơ của mình", lay("k1", "nguoi_dung", "k1"), True)
kt("đọc hồ sơ người khác", lay("k1", "nguoi_dung", "k2"), False)
kt("A4 sửa họ tên, số điện thoại", commit("k1", ghi_sua("nguoi_dung", "k1", {"hoTen": "Moi", "soDienThoai": "0911111111"})), True)
kt("A5 sửa ảnh đại diện", commit("k1", ghi_sua("nguoi_dung", "k1", {"anhDaiDien": "data:image/jpeg;base64,AAA"})), True)
kt("tự đổi vaiTro thành QUAN_TRI", commit("k1", ghi_sua("nguoi_dung", "k1", {"vaiTro": "QUAN_TRI"})), False)
kt("tự đổi biKhoa", commit("k1", ghi_sua("nguoi_dung", "k1", {"biKhoa": True})), False)
kt("A2 đọc hồ sơ chưa có (trong transaction)", lay("k3", "nguoi_dung", "k3"), True)
hs = {"hoTen": "K3", "email": "k3@example.test", "soDienThoai": "0900000000", "vaiTro": "KHACH", "biKhoa": False, "anhDaiDien": "", "taoLuc": 1}
kt("A2 đăng ký làm QUAN_TRI", commit("k3", ghi_set("nguoi_dung", "k3", dict(hs, vaiTro="QUAN_TRI"), True)), False)
kt("A2 tạo hồ sơ cho uid khác", commit("k3", ghi_set("nguoi_dung", "k4", hs, True)), False)
kt("A2 thêm trường lạ", commit("k3", ghi_set("nguoi_dung", "k3", dict(hs, laAdmin=True), True)), False)
kt("A2 tạo hồ sơ khách của mình", commit("k3", ghi_set("nguoi_dung", "k3", hs, True)), True)

kt("C1 đặt 2 người lớn + 1 trẻ em, đợt +3", commit("k1", ghi_set("don_dat", "X1", don("k1", nl=2, te=1, tien=6500000), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 5})), True)
kt("C1 sửa tổng tiền rẻ hơn", commit("k1", ghi_set("don_dat", "X2", don("k1", tien=1000), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 6})), False)
kt("C1 tạo đơn mà không trừ chỗ", commit("k1", ghi_set("don_dat", "X3", don("k1"), True)), False)
kt("C1 đặt hộ người khác (maKhach k2)", commit("k1", ghi_set("don_dat", "X4", don("k2"), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 6})), False)
kt("C1 tạo đơn đã xác nhận sẵn", commit("k1", ghi_set("don_dat", "X5", don("k1", trangThai="DA_XAC_NHAN"), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 6})), False)
kt("C1 đặt đợt DONG", commit("k1", ghi_set("don_dat", "X6", don("k1", dot="DT01"), True), ghi_sua("dot_khoi_hanh", "DT01", {"daDat": 4})), False)
kt("C1 đặt vượt số chỗ (16 người, còn 15)", commit("k1", ghi_set("don_dat", "X7", don("k1", nl=16, tien=40000000), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 21})), False)
kt("C1 0 người", commit("k1", ghi_set("don_dat", "X8", don("k1", nl=0, tien=0), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 5})), False)
kt("khách tự sửa đợt: đổi giá", commit("k1", ghi_sua("dot_khoi_hanh", "DT08", {"giaNguoiLon": 1})), False)
kt("khách tự sửa đợt: mở lại đợt DONG", commit("k1", ghi_sua("dot_khoi_hanh", "DT01", {"trangThai": "MO"})), False)

kt("C3 A08 đơn của mình (whereEqualTo maKhach)", query("k1", "don_dat", "maKhach", "k1"), True)
kt("đọc mọi đơn, không lọc", query("k1", "don_dat"), False)
kt("C4 A09 đọc đơn của mình", lay("k1", "don_dat", "DON_K1"), True)
kt("đọc đơn của k2", lay("k1", "don_dat", "DON_K2"), False)
kt("C4 hủy mà không trả chỗ", commit("k1", ghi_sua("don_dat", "DON_K1", {"trangThai": "DA_HUY"})), False)
kt("C4 hủy đơn đã xác nhận", commit("k1", ghi_sua("don_dat", "DON_K1_XN", {"trangThai": "DA_HUY"}), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 4})), False)
kt("tự sửa tổng tiền đơn của mình", commit("k1", ghi_sua("don_dat", "DON_K1", {"tongTien": 1})), False)
kt("tự check-in", commit("k1", ghi_sua("don_dat", "DON_K1", {"daCheckIn": True})), False)
kt("hủy đơn của k2", commit("k1", ghi_sua("don_dat", "DON_K2", {"trangThai": "DA_HUY"}), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 4})), False)
kt("đọc thanh_toan", query("k1", "thanh_toan"), False)
kt("ghi điểm đến", commit("k1", ghi_set("diem_den", "DD99", {"ten": "x"})), False)
kt("đọc khách hàng (E5)", query("k1", "nguoi_dung", "vaiTro", "KHACH"), False)

print("== Khách bị khóa kk")
kt("đặt tour khi bị khóa", commit("kk", ghi_set("don_dat", "X9", don("kk"), True), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 6})), False)
kt("vẫn đọc được hồ sơ của mình (A3 báo bị khóa)", lay("kk", "nguoi_dung", "kk"), True)
kt("tài khoản bị khóa tự mở khóa", commit("kk", ghi_sua("nguoi_dung", "kk", {"biKhoa": False})), False)

print("== Quản trị qt1")
kt("D2 đọc mọi tour (cả tour ẩn)", query("qt1", "tour"), True)
kt("D3 sửa tour, ẩn tour", commit("qt1", ghi_sua("tour", "T01", {"hienThi": False}), ghi_sua("tour", "T01", {"hienThi": True})), True)
kt("D1 thêm điểm đến", commit("qt1", ghi_set("diem_den", "DD02", {"ten": "Nha Trang"})), True)
kt("D4 thêm, đóng đợt", commit("qt1", ghi_set("dot_khoi_hanh", "DT20", {"maTour": "T01", "tongCho": 10, "daDat": 0, "trangThai": "MO"}), ghi_sua("dot_khoi_hanh", "DT01", {"trangThai": "DONG"})), True)
kt("nạp dữ liệu mẫu (batch)", commit("qt1", ghi_set("tour", "T05", {"ten": "x", "hienThi": True}), ghi_set("diem_den", "DD05", {"ten": "y"})), True)
kt("E2, E1 đọc mọi đơn", query("qt1", "don_dat"), True)
kt("E8 đơn của một đợt", query("qt1", "don_dat", "maDot", "DT08"), True)
kt("E5 danh sách khách", query("qt1", "nguoi_dung", "vaiTro", "KHACH"), True)
kt("E3 đọc hồ sơ khách", lay("qt1", "nguoi_dung", "k1"), True)
kt("E5 khóa khách", commit("qt1", ghi_sua("nguoi_dung", "k2", {"biKhoa": True})), True)
kt("quản trị sửa họ tên khách", commit("qt1", ghi_sua("nguoi_dung", "k1", {"hoTen": "x"})), False)
kt("E3 xác nhận đơn", commit("qt1", ghi_sua("don_dat", "DON_K1", {"trangThai": "DA_XAC_NHAN"})), True)
kt("E4 ghi thanh toán + cộng daThanhToan", commit("qt1", ghi_set("thanh_toan", "TT1", {"maDon": "DON_K1", "soTien": 1000000}, True), ghi_sua("don_dat", "DON_K1", {"daThanhToan": 1000000})), True)
kt("E8 check-in", commit("qt1", ghi_sua("don_dat", "DON_K1", {"daCheckIn": True, "checkInLuc": 5})), True)
kt("E3 hủy đơn, trả chỗ", commit("qt1", ghi_sua("don_dat", "DON_K2", {"trangThai": "DA_HUY"}), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 4})), True)
kt("A4 quản trị sửa hồ sơ của mình", commit("qt1", ghi_sua("nguoi_dung", "qt1", {"hoTen": "QT moi"})), True)

nap()
print("== Hủy đơn đúng (dữ liệu mới)")
kt("C4 hủy đơn chờ xác nhận, trả 2 chỗ", commit("k1", ghi_sua("don_dat", "DON_K1", {"trangThai": "DA_HUY"}), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 0})), True)
nap()
kt("C4 hủy nhưng trả sai số chỗ", commit("k1", ghi_sua("don_dat", "DON_K1", {"trangThai": "DA_HUY"}), ghi_sua("dot_khoi_hanh", "DT08", {"daDat": 1})), False)
kt("khách bị khóa sau khi quản trị khóa k2 (dữ liệu mới: k2 mở)", lay("k2", "don_dat", "DON_K2"), True)

print(f"\nTổng: {sum(ket)}/{len(ket)} đạt")
sys.exit(0 if all(ket) else 1)
