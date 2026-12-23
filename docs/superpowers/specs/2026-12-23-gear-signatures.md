# ISEKAI — Trang bị có bản sắc

Phạm vi: 34 họ trang bị và 12 phẩm hiếm hiện có. Không đổi mã vật phẩm, NBT, seed/affix, nâng cấp, phù phép, ngọc, tỉ lệ thưởng, giá hoặc dữ liệu nhân vật.

- B1–4: chỉ số nền và nội tại đơn giản; không chiêu G.
- B5–8: nội tại đậm nét; G chỉ dành cho nhóm vũ khí chủ động đã chọn.
- B9–12: tăng sức mạnh đòn đánh thường, đặc trưng rõ; nhóm thụ động có một nội tại mạnh hoặc hai nội tại phối hợp. Nhóm chủ động có một nội tại và chiêu G. Khiên và trang bị tay phụ tuyệt đối không điều khiển G; khiên nhận phòng thủ bị động, từ bậc 9 thêm phản chấn.
- Chỉ số ngẫu nhiên và tổng trần cũ giữ nguyên; sức mạnh theo bậc bổ sung vào đòn vật lý/phép/đạn thông thường, không nhân lên chiêu nghề, sát thương G hoặc phản chấn. Hiệu ứng nội tại có giới hạn, áp dụng đúng nguồn sát thương, không có hại aoe thêm hoặc hồi máu không giới hạn.
- Dấu hiệu khi cầm và khi đánh/trúng hoặc đỡ đòn: vệt hào quang theo họ, hình học và màu theo phẩm; giữ tooltip màu hiện tại và hiển thị quy tắc thực. Không ghi đè model của mod khác. Không cấp particle vô hạn; dùng ngân sách client chung, rate-limit hiệu ứng trúng đòn ở server.
- Tương thích world cũ: không đổi metadata affix, cơ chế mới suy ra từ họ/phẩm hiện tại. Không bỏ tính năng ngoại trừ G của nhóm thụ động/khiên theo yêu cầu.
- Duy trì trần phòng thủ và anti-friendly/other-room/cooldown; xác minh 34×12 profile, progression, dạng đồ chủ động/thụ động, giữ dữ liệu NBT và toàn bộ CI Forge.

## Bổ sung 0.3.12 đã duyệt
G không dùng mana hoặc yêu cầu mana; thời điểm hồi chung đã lưu trong NBT vẫn giữ. Phần mana nghề 1–5 không đổi. Cộng minh vũ khí dựa trên dòng công cùng loại ở chính món đó (không đòi bộ). B9–12 rèn +10 mở hóa dạng nội tại theo họ; chỉ suy ra từ cấp rèn hiện tại, không tạo item hoặc đổi seed. Sao Băng tích mục tiêu bằng mũi tên; Long Hỏa tích nhiệt bằng đòn vật lý. Ba đòn hợp lệ trong 3 giây tạo trạng thái để chiêu G tiêu thụ, dạng mưa sao/quét lửa có giới hạn ba mục tiêu, không đánh đồng minh hoặc phòng khác. B9–12 chưa rèn +10 vẫn có đặc trưng lực/FX theo bậc; khi thức tỉnh thêm sức mạnh nội tại. Không dùng mana khi thi triển G, kể cả tại 0 MP. Giữ cơ chế hồi chiêu và loại bỏ MP G khỏi mô tả.

Cộng minh phối hợp (tùy chọn): một món hỗ trợ B5+ đang mặc/cầm khiên/đeo Curios phù hợp bổ sung 3% sát thương thường, tối đa một món có hiệu lực. Vũ khí vật lý phối hợp phòng thủ (giáp/giảm đòn/đỡ/kháng đẩy lùi); cung với tốc chạy/tốc đánh; trượng với mana nghề/hồi mana. Không yêu cầu bộ và không tăng kỹ năng nghề/G. Giáp di vật hiện hữu vẫn giữ nguồn thưởng 10 bậc; hệ chung, vũ khí/vật phẩm tháp giữ 12 phẩm, không tạo thêm bậc giáp ngoài cơ chế thưởng đã duyệt.
