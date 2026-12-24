# Celestial Forge 5/5 — kiểm thử phát hành 0.3.21

Ngày 24-12-2026, Java 17, Forge 47.4.28, Minecraft 1.20.1. Tất cả world và dữ liệu người chơi sử dụng cho kiểm thử là fixture riêng, không sửa world đang chơi.

## Kiểm thử local trên bản ứng viên
- JAR sạch 0.3.21 SHA-256 `3f03fb4e23ad3c678e6748a7cb075547b6ef1ab866372099e56cd8f5ad9323c1`; không chứa lớp probe, client/server dùng cùng binary. Game chạy thực tế, Alt+V đã mở nhiều lần, chuyển giữa các chế độ, tắt lớp âm thanh và lưu `mode=2/layers=31`. Đã thoát world, toàn bộ dimension lưu sạch.
- 9.504 model nền, 2.016 trạng thái bổ sung và 764 đường dẫn cũ qua kiểm tra. 6.048 ngữ cảnh combat, 256 cài đặt FX, cánh chuyển trạng thái/thời gian khung hình, kiểm tra 104 G/48 arrow, 5 chế độ fairness, 46 nhóm trang bị qua kiểm thử logic.
- Dedicated Forge fresh world `celestialQA36`: 14 nhóm native có damage hook, giữ nguyên NBT và giá cosmetic; 96 lượt G đánh trúng, 80 lượt không cần khóa, 16 mục tiêu bị khóa từ chối; mana, không spam, xuyên tường, 5 người nhận giả lập, hiệu ứng theo phòng; khiên, nội tại, 384 món theo rarity, 40 giáp, 24 cast; 51 smithing, 119 đồ chặn, 170 đồ legacy, 9 sửa chữa; chapter, vật phẩm Sao, native projectile và damage, craft/cắt/fusion/định giá. Giao dịch chuyển đổi legacy, đồ gỗ/đá và 2.522 recipe đã PASS. Server thoát code 0, lưu toàn bộ dimension.
- 10 gói release được kiểm SHA, mod native cũ giữ nguyên từng byte, clean server không có world và EULA chưa đồng ý, Smart thay ISEKAI chính và index tương ứng. Update/Pair 0.3.20 → 0.3.21 thực tế trên fixture host/client qua Java, lỗi cố ý, rollback, cập nhật lặp, giữ dữ liệu, RPG repair, backup giftcode và rotation đều PASS. Không kiểm chứng hiệu năng trên 5 người chơi thật hoặc FPS phần cứng của người dùng.
- Sửa fixture `ConversionForgeCheck` chạy datapack load khi scoreboard chưa có ở thời điểm ServerStarted trên world mới; không làm yếu kiểm thử giá hay sửa logic cửa hàng.
- Alt+V raw Forge chord xử lý trùng V và giữ khả năng đổi phím; protocol 206 buộc client/server đồng bộ. Không thay bộ BAT đang chạy, cập nhật tự nhận Latest.

## Cổng downstream
Chỉ phát hành sau build lại sạch trên GitHub Actions, test dedicated Forge, updater Windows và kiểm SHA. Sau phát hành chạy updater thực tế CLIENT/SERVER/BOTH và xác minh public assets trước fast-forward main. Bản 0.3.20 vẫn Latest trong khi chờ kiểm thử prepublish.

## Xác nhận khởi động lại
Mở world QA đã lưu bằng chính JAR sạch có SHA ở trên, vào game thành công, Alt+V mở lúc 14:46:54 ICT. Chế độ Nhẹ và tắt riêng lớp âm thanh được giữ nguyên byte config sau khởi động lại. Ảnh chụp F2 thực tế, không phải concept.
