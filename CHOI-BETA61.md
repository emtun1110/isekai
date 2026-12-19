# ISEKAI 1.1.2 Beta 6.1 • Khế Ước Đồng Hành

**Bản thử nghiệm cho Minecraft 1.20.1, Forge 47.4.28 và Java 17.** Mỗi người nhập Client.mrpack vào hồ sơ mới trong Prism. Chủ nhóm chọn một ZIP server. Team cho nhóm Tailscale tin cậy, Local chỉ cho máy host, Online dùng xác thực Minecraft. Team và Local tắt xác thực, tuyệt đối không mở công khai. Xem [cấu hình mạng](https://github.com/emtun1110/isekai/blob/v1.1.2-beta.6/CHOI-BETA6.md).

## Nâng từ Beta 6

1. Yêu cầu cả nhóm rời Tháp, Raid và minigame, hoàn tất trao đổi. Gõ `stop`, đợi lưu xong và sao lưu toàn bộ thư mục server cũ. Khôi phục bằng bản sao này khi cần.
2. Giải nén gói mới vào thư mục trống. Chép bản sao world, config và danh sách người chơi cần giữ vào Server. Dùng đúng level-name, chế độ xác thực, tên nhân vật và cấu hình kết nối cũ. Giữ mods, tập lệnh và SHA256 của bản mới. Không cài hai JAR Isekai.
3. Chạy CHAY-SERVER.bat, chỉ chấp nhận EULA nếu đồng ý. Đợi Done và WARM total. Dùng client 6.1 cùng server 6.1 vì có thêm kênh HUD. Kiểm tra cấp, tiền, Sao, bang, kho và vị trí trên bản sao trước khi chuyển hẳn.
4. Giữ lệnh `/sao` và `/khue`. Dữ liệu dùng chung khóa lưu của Beta 6. Trận và lời mời ngắn hạn có thể hết khi dừng máy. Không mở world đã nâng bằng JAR cũ.

## Chơi nhanh

- Nhấn **K** để xem ba nhánh kỹ năng, di chuột đọc hiệu ứng, yêu cầu, mana và hồi chiêu. Nhấn biểu tượng để học, mũi tên để gắn Z X C V, R dùng tuyệt kỹ. Đổi phím ở Controls. HUD hiển thị phím mặc định. **U** hoặc `/khue hud` bật/tắt. `/khue fps` giảm hiệu ứng của người khác. Tắt chế độ ẩn HUD cũ nếu chưa thấy thanh mới.
- Nhấn **P** để mời, chuyển trưởng nhóm, đánh dấu, đồng ý dịch chuyển hoặc cứu đồng đội. Xem hướng, nghề, máu và thời gian cứu trên HUD. `/khue roll` tung số. **`/khue chia xacnhan` chuyển ngay vật đang cầm** cho một đồng đội ngẫu nhiên ở gần đang trống tay. Chỉ dùng khi muốn tặng đồ.
- Vào Mây Đào bằng **Alt + V** rồi dùng `/khue hoiquan`. Hỏi thư ký hoặc nhấn **J**. Đọc manh mối nghề ẩn ở kệ sách. Đội trưởng nhận hợp đồng khi nhóm ở gần và đã hoàn thành hoặc hủy nhiệm vụ trước. Hủy riêng bằng `/khue huy`. Mỗi người cần đóng góp. Các hợp đồng mới có điều kiện theo boss, độ khó, tuyến đường, loại quặng, cổng còn máu hoặc địa điểm tìm vật. Hộ tống cần theo mốc X/Z. Điều tra và tìm bia cổ cần đến gần mốc. Với nhiệm vụ cứu làng, giữ cổng trong `/khue raid 9 1`, từ đợt hai đến Z13 bấm vào dân làng hoặc dùng `/khue cuu`, sau đó thắng trận.
- **G** quản lý bang. `/khue bang tao TenBang` lập bang. Bang chủ mở `/khue nhahoi` lần đầu ở Mây Đào. Đóng góp Sao, xây Đại sảnh, sau đó mở các công trình khác. Vào lại nhà hội sau khi nâng để dựng thêm gian và đèn cấp. Bấm công trình để mở menu. `/khue bang quyen Ten` đổi quyền rút kho. `/khue bang tuan` kiểm tra săn quái tuần. `/khue raid 11 1` gọi boss bang. Điểm hẹn cũ `/khue bang nha` và `/khue bang ve` vẫn riêng biệt.
- Thủ Mây Đào có năm đợt ở phòng riêng. Trong 45 giây đầu dùng `/khue thuong 1` đến `/khue thuong 5` tương ứng tháp, rào, lính, bẫy và thuốc. Đứng theo phía trái hoặc phải để chọn bên bố trí. Mỗi lần tốn 1 Sao. Tháp và lính đánh theo đợt, bẫy đẩy lùi và rào hấp thụ mất máu cổng.

## Sân chơi Mây Đào

Tại Mây Đào, mỗi người vào cùng sân bằng `/khue san N`. Người đầu tiên chờ thông báo tải xong rồi các thành viên còn lại vào. Khi cả nhóm đã tập hợp, từng người dùng `/khue choi N` trong 15 giây. Trên đảo, hãy dùng đúng số trò của sân. Ngoài sân, lệnh choi vẫn dùng địa hình tự chuẩn bị như trước. `/khue roi` rời trận. Đợi hết trạng thái chiến đấu và dùng `/khue vesanh` để về điểm trước khi lên đảo.

| N | Trò | Cách chơi trên sân |
|---|---|---|
| 1 | Đua thú | Cưỡi ngựa qua bốn cổng theo X/Z. |
| 2 | Trốn tìm | Người tìm bị hạn chế tầm nhìn 10 giây đầu. Chạm người trốn trong mê cung. |
| 3 | Câu cá | Mang cần câu. Tính điểm theo loại đồ câu được. |
| 4 | Parkour | Nhảy 24 bậc qua 4 cờ vàng. Rơi xuống sẽ về mốc. |
| 5 | Đấu tay đôi | Hai người tự đăng ký, chạm 10 lần trong tầm 3 ô. Tính điểm thay sát thương giữa hai người, không thay trang bị. |
| 6 | Bắn cung | Mang cung và tên, đứng sau Z20. Ba bia di động cho 1–3 điểm. |
| 7 | Sàn biến mất | Di chuyển trong vùng kính xanh. Kính dưới chân biến mất, rơi hoặc ra ngoài bị loại. |
| 8 | Ma sói | Từ 3 người. Dùng `/khue vote Ten`. Nửa sau mỗi vòng 30 giây, sói dùng `/khue can Ten`. |
| 9 | Kho báu đội | Từ 4 người. Hai đội dò nóng lạnh tìm 5 cổ vật. Đây cũng là sân nhiệm vụ bia cổ. |
| 10 | Đầu bếp | Mang nguyên liệu làm bánh mì, bánh quy, bánh kem theo thứ tự. |

## Giới hạn

Dựng đảo lần đầu cần sinh địa hình. Hãy mở trước từng sân cần chơi khi ít người, tránh yêu cầu nhiều đảo cùng lúc. Nếu có công trình sẵn ở vị trí dự kiến, hệ thống có thể từ chối tạo đảo. Không tự xây trong sân. Các vật tư tiêu hao trong trò câu cá, bắn cung và nấu ăn vẫn dùng quy tắc Minecraft.

Hoạt ảnh dùng động tác Better Combat cho cận chiến, âm thanh Iron’s Spells và hiệu ứng hạt theo nhánh. Chưa có bộ hoạt ảnh xương riêng cho từng chiêu. Cây kỹ năng và quản lý đội dùng menu ô vật phẩm có gợi ý. Các nhiệm vụ có 30 tên và mục tiêu trên 10 nhóm cơ chế. Công trình là các gian chức năng trên đảo. Tháp và lính dùng mô hình cùng logic phòng thủ, chưa có AI chiến thuật riêng. Một số nghề và thử thách vẫn dùng cơ chế chung của Beta 6.

[Tra lệnh Beta 6](https://github.com/emtun1110/isekai/blob/v1.1.2-beta.6/CHOI-BETA6.md) · [Bố cục HUD mô phỏng bằng Java2D](https://github.com/emtun1110/isekai/blob/v1.1.2-beta.6.1/docs/hud-beta61.png)

## Kết quả kiểm tra

JAR phát hành mở và lưu bản sao world thử Beta 6 trên Forge 47.4.28. Mẫu không người chơi ghi 20 TPS, trung bình 11,914 ms/tick. Khi dựng thử liên tiếp năm đảo mới, Forge có cảnh báo chậm tới 5,896 giây. Con số TPS lúc rảnh không đại diện cho trận có nhiều người.

Đã kiểm tra tạo nhóm, kho, menu, dữ liệu HUD, 30 mô tả nhiệm vụ, 18 nhánh, bốn phòng Raid và khởi tạo các sân trên server thử. Kiểm tra Java2D ở chiều rộng 320, 480 và 640 chỉ dùng dữ liệu minh họa. Chưa thử trực tiếp trên client Minecraft, chưa xác nhận mọi trận và tương tác với người chơi thật. Máy thử không tải được khóa xác thực Mojang, chưa xác nhận đăng nhập Online. Hãy thử trên bản sao world riêng trước.
