# Part 2: Tháp – sửa lỗi thoát và retry round
Base chính thức 0.3.6 / 750bca294485788f2903fd70d555eaadbd08ad76.
Khi chết/thua/rời và mở lượt mới: lưu mỗi round đã thắng; round đang đánh phải trở về đầu, cùng seed/roster theo tầng, HP đầy, boss pha 1, không cộng lại sát thương/timer/phần thưởng dở. Không ảnh hưởng đội đang chiến đấu, cứu đồng đội hợp lệ và reconnect 300 giây trong đúng phòng đang sống. Bảo toàn mốc cũ đã ghi; không xóa dữ liệu nhân vật.
Khắc phục gate bán kính 25 cũ bằng giới hạn thực tế của phòng; hồi về điểm an toàn khi bị đẩy ra sát biên; báo lý do khi thật sự thoát. Không đổi điều kiện thắng, luật né, sức mạnh, XP hoặc mana.
Boss: chỉnh di chuyển/theo mục tiêu dịu hơn, khắc phục tầm truy đuổi ở phòng rộng; tăng tín hiệu tụ lực, vùng nguy hiểm và đòn va chạm có motif phân biệt, giữ hiệu ứng nhẹ. Chưa phát hành cho đến khi người dùng duyệt.
