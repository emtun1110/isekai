# [ISEKAI 3.7.0 • Thiên giới](PLAY21.md)

[Tải bản 3.7.0](https://github.com/emtun1110/isekai/releases/tag/v3.7.0) · [Thay đổi](RELEASE-370.md)

**M → VQMM • Rương** có vòng vũ khí, phụ kiện và sự kiện ngẫu nhiên kéo dài 4 giờ.

Mở **M → Điểm danh** để xem quà tự nhận mỗi ngày, các mốc 1, 3, 7, 15, 30 và danh hiệu tích lũy.

## Tài liệu lưu trữ cho bản 2.0.0

### ISEKAI 2.0.0 • Vân Mây

Minecraft 1.20.1 · Forge 47.4.28 · Java 17 · Nền Beta 6.5

[Tải JAR](https://raw.githubusercontent.com/emtun1110/isekai/main/v2/Isekai-2.0.0.jar) · [Tạo gói Windows](https://raw.githubusercontent.com/emtun1110/isekai/main/v2/Tao-goi.ps1)

**Phạm vi phát hành** gồm JAR và công cụ tạo gói Client và Server Local. Máy chủ mặc định ở 127.0.0.1, online-mode=false. Giữ nguyên địa chỉ cục bộ. Không mở cổng ra Internet với cấu hình này.

## Cài đặt và nâng cấp

1. Tắt game và server. Sao lưu toàn bộ instance và world. Thử trên bản sao hoặc tạo world mới. Khi quay lại 6.5 hãy khôi phục bản sao cũ vì 2.0 có dimension riêng.
2. Nếu đã cài 6.5 hoặc bản thử 2.0, chuyển JAR Isekai cũ ra ngoài mods và đặt JAR mới vào mods trên cả hai phía. Giữ các mod phụ thuộc. Nếu dùng trình khởi động Server Local có kiểm tra SHA, hãy tạo gói mới theo mục dưới vì trình cũ yêu cầu đúng tên và hash 6.5.
3. Khởi động lại. Mở M, tìm “Kỷ nguyên 2.0” hoặc nhập `/trigger i2` sau một giây. Bấm T để chọn nút trong chat. Mỗi giây xử lý một lựa chọn. Không cần OP.
4. Chọn Chương I. Câu cá, đào quặng sắt thường hoặc làm bánh mì để nhận hai đơn nghề, sau đó chọn Chương II. Cứ 5 mạng quái nhận 2 tinh sa.
5. Từ Overworld chọn Đến Vân Mây, Gia nhập tổ tháp, Mở tầng. Đứng gần tâm đảo khi boss chết. Lối ra đưa về gần **0,0 Overworld**, hãy ghi lại tọa độ nhà trước khi đi. Tránh xây tại tâm đấu trường.

## Tạo gói đầy đủ

- Windows có thể lưu Tao-goi.ps1 vào thư mục mới, đọc script rồi chạy bằng PowerShell. Script tải gói chính thức 6.5 và JAR 2.0, kiểm SHA-256 và tạo hai tệp trong thư mục con mới. Chưa thử PowerShell trên Windows.
- Trên Linux, cài Forge Server 47.4.28, đặt biến môi trường `ISEKAI_LIBRARIES` trỏ tới đường dẫn tuyệt đối của thư mục libraries đã cài. Từ gốc repo với Python 3.10+ và Java 17, chạy `python3 v2/build.py packs`. Kết quả nằm tại output/V2. Bỏ tham số packs nếu chỉ cần JAR. Chạy `python3 v2/verify.py` sau build để kiểm cú pháp lệnh bằng Minecraft 1.20.1. Không chạy Python với -O.
- Import mrpack vào trình quản lý hỗ trợ Modrinth. Giải nén Server Local vào thư mục mới. Làm theo trình khởi động và đọc EULA của Minecraft trước khi quyết định chạy server.
- JAR SHA-256 `09cfd7b83785a78da6988524005c839ab972e023df8b3d1b5f2a5d8e13e7bd1e`.

## Mốc tiến trình

| Hệ thống | Quy tắc 2.0.0 |
|---|---|
| Di vật | Gắn với nhân vật. 8 phẩm, +0 đến +20, 3 rune thay nhau, tẩy 4 nội tại. Nội tại hoạt động từ +1. Tổng cấp rèn, chỉ số phẩm 0–7 và số lần chuyển sinh mở hiệu ứng ở 4, 10, 18, 25, 32. |
| Tháp | Một trận chung, 120 giây. 4 biến thể thường, mỗi tầng 8 của người mở có Thủ vệ. Cần người chơi hạ boss. Thành viên trong 48 khối tăng một tầng riêng. Sau mỗi 5 phút có người online, nếu đội ở đảo và sân trống sẽ gọi Vua bão. Hai boss lớn cho Vân Kiếm theo phẩm di vật. Phân rã sẽ xóa kiếm đang cầm. |
| Thức tỉnh | Tầng 3 mở ba hướng dùng chung các nghề cũ. Tuyệt kỹ kéo dài 10 giây, hồi 45 giây. Tầng 20 cho chuyển sinh tối đa 10 lần, về tầng 0 và giữ di vật, nghề, kỷ lục. |
| Linh thú | Ấp Mầm Sao, cần hai sói trong 6 khối và 20 tinh sa để tạo Sói Sao. Tầng 8 mở Thiên Lang. Hiệu ứng lưu riêng với thú 6.5. |
| Kinh tế | Tạo xưởng tối đa 3 cấp, mỗi cấp cho 1 tinh sa mỗi 5 phút online. Mời một dân làng thợ công cụ. Đấu giá khối ngọc lục bảo 60 giây, mỗi lượt +5. Người dẫn đầu phải online và đủ tiền lúc chốt, nếu không phiên hủy. |
| Phe | Nhật hoặc Nguyệt chọn một lần. Hiến 3 chiến công được 1 điểm phe và gạch. Sau 3 lần hiến nhận Kháng II. Kết truyện khác phần thưởng theo phe. |
| Mùa | 56 ngày tích lũy khi có người online. Đặt lại điểm phe và kỷ lục mùa, giữ tầng, kỷ lục trọn đời, trả 10 tinh sa nếu đạt tầng 10 mùa trước. Kỷ lục online liệt kê người đang chơi. |

## Phạm vi hỗ trợ

Bản này dùng scoreboards i2 và hàm dữ liệu trong JAR. Không chỉnh NBT nghề cũ. Không xóa objective hoặc tag i2 khi đang chơi. Tránh dùng chung với pack chiếm namespace i2. Nên thử ở Normal hoặc Hard.

Đã kiểm tra cấu trúc JAR, cú pháp 135 hàm, ZIP, manifest và danh sách SHA server. Cần thử đăng nhập Forge, đi và về dimension, chết và hồi sinh, lưu rồi mở lại world, đánh boss tổ đội và đấu giá hai tài khoản trước khi vận hành. Chưa đo hiệu năng hoặc kiểm chứng nâng world thật.

Các phần còn thiếu gồm hầm ngục sinh phòng, cây nghề riêng, di truyền thú, chợ người chơi, bảo hộ đất, công thành PvP, bang hội tích hợp, bảng xếp hạng sắp thứ tự và bộ trang bị nhiều món. Các con số cân bằng là cấu hình thử nghiệm.

## Kiểm tra khi nâng cấp

Bản chính thức 2.0.0 giữ nguyên gameplay RC 2. [Báo cáo 2.0.0](TEST-2.0.0.md). Đã khởi động Forge trên Java 17 với world thử cục bộ. Xem [kết quả kiểm tra](TEST-RC2.md). Trình kiểm tra ngoại tuyến đã đọc được dimension và advancement hạ boss. Chạy thêm `python3 v2/regression.py` sau build để kiểm tra các điều kiện bảo vệ trong JAR.

- Tách đúng một kim cương thường ra tay chính để bán. Từ chối xấp lớn và vật phẩm có tag. Chỉ cộng tiền khi xóa vật phẩm thành công.
- Khi dọn boss, gỡ nhãn boss trước khi hạ. Người kết liễu phải thuộc đội tháp, ở trong sân và không ở chế độ khán giả. Nếu boss biến mất, bộ đếm dừng.
- Không phát lại 12 tinh sa khi mất nhãn khởi tạo nhưng ví vẫn còn. Giữ nguyên tên các mục điểm Alpha 1.

Trước khi nâng world lâu dài, cần kiểm tra trên bản sao với hai tài khoản.

1. Ghi số dư, tầng, kho, linh thú, vị trí và nghề ở bản cũ. Nâng cả client và server. Đối chiếu sau khi chết, đăng nhập lại, lưu và khởi động lại hai lần.
2. Thử bán kim cương thường, kim cương đổi tên, xấp hai viên và tay trống. Chỉ lần đầu được cộng đúng 5 tinh sa.
3. Chạy một trận thắng, một trận hết giờ, một trận đội rời đảo rồi quay lại. Kiểm tra mỗi người chỉ nhận một phần thưởng mỗi lần thắng.
4. Hai tài khoản đấu giá, người dẫn đầu thoát trước lúc chốt. Kiểm tra không mất tiền hoặc nhân đôi đồ. Lặp lại khi cả hai online.
5. Thử chuyển mùa và chuyển sinh trên dữ liệu thử. Đối chiếu số dư, đồ và kỷ lục sau khi mở lại. Theo dõi log, bộ nhớ và thời gian tick khi chạy nhiều giờ. Thử phục hồi bản sao lưu trước khi nâng world chính.
