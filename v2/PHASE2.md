# Tháp Vọng Tinh · Đợt 2 thử nghiệm

Nhánh phase2-tower dựa trên phase1-033 (d1409ea). Bản này giữ metadata 0.3.3 cho bộ thử. Không phát hành hoặc dùng trên world chính khi chưa qua kiểm tra client ở trang 4–5 của kế hoạch.

## Thử cùng bạn bè

1. Sao chép riêng cả client và server 0.3.3. Giữ một bản sao nguyên vẹn của thư mục world, dữ liệu người chơi, cấu hình và các mod.
2. Trong từng bản thử, chuyển JAR Isekai cũ ra ngoài mods. Cài cùng một JAR đợt 2 ở hai bên. Không thêm probe.jar, không chạy trình cập nhật cũ.
3. Khi quay lui, phục hồi đồng thời world và mod gốc. Không đưa bản lưu đã mở bằng bản thử trở lại máy chủ chính.

## Cơ chế

- Chiến dịch T1–2500, Vô tận từ T2501. Mỗi chương có 100 boss. Dùng bảng phase1-hp.csv cho chế độ thường. HP đầu chương mới bằng nửa HP cuối chương trước. Giữ bộ nhân 1 / 1,5 / 3 / 4,5 / 5,5.
- Kết chương có 10, 20, 25, 30 và 40 pha. Origin dùng kết giới. Phân thân của Abyssion là mô hình đánh lạc hướng. Chronos đổi chỗ người chơi. Eternity phối hợp các cơ chế ở tám hình thái.
- Nhật ký liệt kê dấu ấn kết chương và bảng vinh danh. Xu và vé cấp một lần. Kiếm nhận từ nhật ký, tự khảm theo chương. Kiếm chương V lấy hiệu ứng của kiếm cuối chương II–IV đã nhận khi khảm. Đây là cách triển khai thử gọn. Cánh và hào quang hiện là dấu ấn nhật ký. Chưa có giao diện chế tạo riêng hoặc trang bị cánh có hoạt ảnh.
- Phiên bản địa hình 2 sinh phòng theo tầng, seed, số người và nhóm quái. Bố cục có thể thay đổi khi đổi đội ở tầng thấp. Phòng lớn dựng dần ngoài sảnh, sau đó khép tường và đặt vật cản. Dọn vùng ngoài theo hàng khi đóng phòng. Chưa bảo đảm ngân sách khối cứng cho từng tick khi nhiều phòng mở cùng lúc.

## Kiểm tra lại

Dùng Java 17 và bộ server thử Forge 1.20.1 47.4.28 riêng. build_harbor.py cần nền dựng gốc của dự án. Không ghép overlay phase1.py vào bản này.

```bash
python3 v2/build_harbor.py work/run/baseline-mod.jar work/run/Server
python3 v2/verify.py
python3 v2/tests/boss-models.py output/V2/Isekai-0.3.3.jar
bash v2/tests/run.sh
bash v2/tests/skill-tree-release.sh
ISEKAI_TEST_RESTART=write bash v2/test341.sh work/run/Server output/probe.jar --skill-tree
cp output/forge341.log output/write.log
ISEKAI_TEST_RESTART=read bash v2/test341.sh work/run/Server output/probe.jar --skill-tree
```

Dùng world QA mới cho lượt ghi và giữ nguyên world đó cho lượt đọc. Chỉ dùng probe trong môi trường thử. Bộ thử ghi dữ liệu quà và tài khoản giả.

## Điều kiện còn lại trước đợt 3

- Ghi hình năm trận cuối chương trên client thật, các mốc P6, P11, P16 và P26 nếu có. Đối chiếu HUD, vùng an toàn, nhịp sát thương, âm báo và âm trúng đòn ở hai chế độ hạt. Kiểm tra đổi chỗ khi có người ẩn thân, bị hạ hoặc rời mạng.
- Đi thử từng họ phòng và hai biên 15×15, 100×100 với năm người. Đo độ trễ khi nhiều đội mở phòng. Đối chiếu lối đi thực tế qua cầu, bẫy, vật cản, cổng động. Kiểm tra tái tạo khi đổi đội, ngắt kết nối và khởi động lại.
- Kiểm tra trên bản sao world 0.3.3 có kỷ lục Vô tận cũ. So sánh kho, ví, vé, kiếm, thư, tiến độ và bảng xếp hạng trước sau. Hoàn thiện phần thưởng trang bị và hiệu ứng sau khi xem client.
