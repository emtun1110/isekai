# ISEKAI 1.1.2 Beta 6.4 • Hội ngộ Mây Đào

Minecraft 1.20.1 · Forge 47.4.28 · Java 17 · [Tải bản thử nghiệm](https://github.com/emtun1110/isekai/releases/tag/v1.1.2-beta.6.4)

## Bắt đầu

| Mở | Tính năng |
|---|---|
| P → Tìm đội hoặc `/khue timdoi` | Xem tin tuyển, lọc mục tiêu, gửi đơn |
| J → Việc ngày hoặc `/khue ngay` | Nhiệm vụ ngày, sự kiện, thành tựu |
| G → Danh vọng đảo hoặc `/khue dao` | Tiến độ mở trạm bang |
| `/khue nhahoi` tại Mây Đào | Đến đảo và dựng trạm đã mở |
| `/khue thanhtuu` | Chọn danh hiệu để hiện với tổ đội |
| `/khue sukien` | Tiến độ chung, thời gian còn lại |
| `/khue linh` | Xem linh thú, kỹ năng và thời gian hồi |

### Tìm đội

Đội trưởng lập đội bằng P hoặc `/khue doi tao`, bấm Đăng tuyển rồi chọn mục tiêu. Tin tồn tại 10 phút. Lệnh `/khue tuyen N` nhận 1 Tự do, 2 Raid, 3 Hợp đồng, 4 Minigame hoặc 5 Săn quái. Dùng 0 để rút tin hoặc đơn.

Người chưa có đội nhấn đầu người chơi trên bảng hoặc dùng `/khue xin TenTruong`. Đơn tồn tại 60 giây, mỗi người giữ một đơn. Đội trưởng bấm biểu tượng mũ vàng hoặc dùng `/khue duyet TenNguoiChoi`. Người xin vào vẫn phải chọn P → Nhận lời trong 60 giây. Tối đa 6 thành viên. Làm mới bảng để xem tin và đơn mới. Bảng hiển thị tối đa 18 tin và 9 đơn một lượt. Tin và đơn không lưu qua lần tắt server.

### Việc ngày và thành tựu

Mỗi nhân vật có 3 việc tự nhận, đổi lúc **00:00 giờ Việt Nam**. Hai việc đầu chọn hai mục tiêu khác nhau trong nhóm hạ 8 quái, câu thành công 3 lần, đào 12 quặng tại thế giới chính. Mỗi việc thưởng 2 Sao và 150 xu. Việc cuối là thắng 1 Raid 6.x, hoàn thành 1 hợp đồng hoặc kết 5 chuỗi cá nhân. Thưởng 4 Sao và 300 xu. Không tính khi đang chơi minigame. Làm mới menu hay đăng nhập lại trong ngày không đổi đề. Hợp đồng đang làm vẫn giữ tiến độ riêng.

Mỗi thành tựu thưởng 2 Sao một lần. Nhấn huy chương để đeo danh hiệu, dùng `/khue hieu 0` để ẩn. Danh hiệu xuất hiện ở hồ sơ và dòng đồng đội trên HUD.

| Danh hiệu | Điều kiện | Danh hiệu | Điều kiện |
|---|---|---|---|
| Thợ săn | 50 quái | Cần thủ | 20 lần câu |
| Thợ mỏ | 100 quặng | Chinh phạt | 3 Raid |
| Người giữ lời | 5 hợp đồng | Vũ điệu kiếm | 30 lần kết chuỗi |
| Chăm chỉ | 7 việc ngày | Người dẫn đường | 3 sự kiện thành công |
| Kiến trúc sư | 50 điểm đảo | Tri kỷ | Linh thú bậc 3 |
| Hộ tinh | 20 lần dùng kỹ năng thú | Thủ thành | Thắng Thủ Mây Đào |

Mốc Raid, hợp đồng, tiến hóa và thủ thành có xét bộ đếm cũ. Các bộ đếm mới bắt đầu từ 6.4.

### Đảo bang hội

Bang chủ mở nhà hội lần đầu ở Mây Đào. Khi bang đã có đảo, thành viên kiếm danh vọng bằng săn quái, câu cá, đào quặng (1 điểm), hoàn tất hợp đồng (4 điểm) hoặc thắng Raid (6 điểm). Tối đa 20 điểm một người mỗi ngày, kể cả khi đổi bang. Không trừ quỹ Sao hoặc đặt lại cấp công trình cũ.

Vào lại bằng `/khue nhahoi` sau khi đạt mốc. Từ điểm đáp, đi 4 ô theo hướng trong bảng và nhấn phải khối giữa. Chỉ thành viên đúng bang được sử dụng. Mỗi trạm thưởng dùng một lần mỗi ngày cho mỗi người.

| Điểm | Trạm | Hướng | Công dụng |
|---:|---|---|---|
| 0 | Bảng hội | Bắc, Z− | Mở bảng danh vọng |
| 20 | Suối sao | Tây, X− | Hồi đầy mana khi thiếu và đã chọn nghề |
| 60 | Vườn linh thú | Đông, X+ | Thêm 3 điểm gắn bó |
| 120 | Đài viễn chinh | Nam, Z+ | Thêm 3 Sao |

Máy chủ chỉ đặt khối vào ô trống. Nếu có công trình cũ chắn vị trí, trạm có thể không hiện đầy đủ. Không phá hoặc dọn công trình trên world gốc để thử.

### Sự kiện thế giới

Khi có người online, máy chủ luân phiên **Dòng sông bạc** (4 lần câu), **Mạch pha lê** (16 quặng) và **Đêm săn sao** (10 quái). Mục tiêu nhân theo số người online khi bắt đầu, tối đa x8. Mỗi đợt kéo dài tối đa 10 phút. Đợt mới bắt đầu sau 30 phút tính từ lúc mở đợt trước, hoặc khi có người trở lại nếu mốc đã qua.

Cùng làm mục tiêu ở thế giới chính. Khi đạt mốc, mỗi người có đóng góp nhận 4 Sao. Người đã thoát nhận khi đăng nhập lại. Tiến độ và thời hạn được lưu theo giờ thực, thời gian vẫn trôi khi máy chủ tắt. Các hoạt động cũ của /sao vẫn riêng biệt.

### Linh thú đồng hành

Trong `/khue linh`, mở **Đổi, hiện hoặc ẩn tinh linh** để dùng hệ thú đang có. Cần mở nghề gốc và có tinh linh đang theo trong 12 ô. Xem tiến hóa bằng `/sao pet`. Không sinh thêm thực thể thú. Các kỹ năng này dùng ở thế giới chính hoặc Raid 6.x, không hoạt động trong minigame.

| Chế độ | Hiệu ứng từ bậc 0 đến 4 | Khi tự động |
|---|---|---|
| 0 Nghỉ ngơi | Ngừng kỹ năng | Không kích hoạt |
| 1 Hộ chủ | Hồi 3–7 HP | Dưới 60% máu |
| 2 Tiếp sức | Hồi 10–26 MP | Đã chọn nghề và dưới 45 MP |
| 3 Dẫn đường | Đánh dấu 2–6 quái gần, tăng tốc 6–10 giây | Có quái trong tầm |

Chọn `/khue linh N`, dùng `/khue goi` hoặc bật `/khue tudong`. Tự động mặc định tắt, kiểm tra mỗi 5 giây. Ba kỹ năng dùng chung hồi chiêu 35–27 giây theo bậc. Đổi chế độ không đặt lại thời gian hồi.

## Nâng cấp từ 6.3

1. Ra khỏi Raid, Tháp và minigame, hoàn tất giao dịch. Chạy `save-all flush` và `stop`. Chờ dừng hẳn. Sao lưu toàn bộ server và hồ sơ client trước khi thử.
2. Giải nén ZIP 6.4 cùng chế độ vào thư mục mới. Local chỉ cho máy chủ, Team cho nhóm riêng tin cậy qua Tailscale. Không mở công khai hai chế độ tắt xác thực này. Online yêu cầu xác thực Minecraft.
3. Chép **bản sao** nguyên thư mục world, gồm playerdata, data, dimensions, serverconfig và level.dat. Giữ level-name, tài khoản, UUID, tên và chế độ xác thực. Chuyển config và danh sách người chơi, quyền quản trị, friends.properties nếu dùng. Giữ mods, SHA256.txt và CHAY-SERVER.bat của gói mới.
4. Nhập Client.mrpack vào hồ sơ Prism mới. Nếu chơi đơn, chép bản sao world vào saves. Chỉ dùng một JAR Isekai. Đọc và chỉ chấp nhận EULA nếu đồng ý. Chờ Done và WARM total.
5. Kiểm tra vị trí, đồ, xu, Sao, nghề, kỹ năng, kho bang, đảo, thú và hợp đồng trước khi chuyển hẳn. Khôi phục bằng toàn bộ bản sao cũ khi cần. Không mở world đã nâng bằng JAR 6.3.

[Cách chơi chiến đấu 6.3](CHOI-BETA63.md) · [Dựng từ mã nguồn](work/v64/README.md)
