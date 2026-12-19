# Kiểm thử 3.0.0

JAR phát hành có SHA-256 `a27418c64ebffd9d442728bb6769b911b019a4606e2c6c0eae84ccb5efca8d30`. Mã kiểm thử Upgrade222 chỉ có trong probe.jar riêng.

- Chạy `python3 v2/build.py` với thư viện Forge 47.4.28 và stubs của quy trình 6.5. Patch300 dùng ASM để thêm các lời gọi vào lớp cũ trong lúc đóng gói. Mỗi điểm gắn kiểm tra chữ ký và dừng build nếu thiếu. JAR đầu vào 6.5 và 2.0.0 được đối chiếu SHA-256.
- `python3 v2/verify.py` phân tích 564 hàm bằng bộ lệnh Minecraft 1.20.1, 0 lỗi cú pháp. Kiểm tra 50.000 lượt chọn bố cục, 96 loại thư, giá, điều kiện, thứ tự ghi thư và mã nhận của 48 món.
- `bash v2/tests/run.sh` kiểm tra Java2D ở 24 kích thước, 29 nhóm và trang chính, 48 xác nhận mua, 5 bảng tỷ lệ, gói tin thưởng, điều hướng, đổi kích thước và giá đấu. Mô phỏng dùng font và bề mặt vẽ thử.
- Forge localhost trên bản sao world 2.3.0 với probe.jar thử mốc bảo đảm cho cả 100 giá trị mỗi loại vé, vé rỗng, tiêu vé một lần, tổng tỷ lệ từng rương, 17 trang động, mua khi thiếu hàng đợi thư, đủ tiền và mua lại khi hết tiền. Lần đầu phát hiện trừ tiền trước khi có hàng đợi. Đổi thứ tự, chạy lại đạt LUCK300, FORGE300, UPGRADE300.
- Dựng phòng 5, 15, 55, 105, 500, 525. Kiểm tra sàn và tường ngoài, mở lại trúng cache 6/6. Gọi 5 thủ vệ Hầm Sao và kiểm tra HP, hạ thủ vệ thử Vân Mây đưa i2limit về 0.
- Chạy JAR phát hành trên bản sao riêng, đọc 337 Tinh sa của Check222 và lưu các chiều. SHA-256 của data/isekai_pact6.dat trước và sau đều là `27d56a57ba405b42ca09371355a9d408c0c96e36b6b420a9097e962d78c209fd`. Đo lúc không người chơi được 20 TPS, trung bình 1,893 ms/tick. Đây là world thử, chưa kiểm tra dữ liệu máy chủ thật của người chơi.
- Đóng gói bằng pack21.py từ hai gói 2.0.1. Kiểm tra CRC, JAR trong cả hai gói, manifest, online-mode=true, tối đa 5 người, white-list=false, eula=false và không kèm world thử.

## Giới hạn

Máy thử localhost không kết nối được dịch vụ khóa Mojang và dịch vụ ngoài của Iron's Lib. Chưa xác nhận đăng nhập online, hiệu ứng trong client đồ họa, FPS, né chiêu trong trận thật, cân bằng dài hạn hoặc tải đủ 5 người. Luôn nâng cấp trên bản sao.
