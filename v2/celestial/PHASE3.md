# ISEKAI Celestial Forge 3/5 — cơ chế chiến đấu, chỉ số và kinh tế

Tiếp nối `a4ad156`; nhánh `celestial-forge-3-5`. Latest 0.3.20 giữ nguyên đến khi đủ các cổng QA.

- 14 nhóm mở rộng có hồ sơ nội tại theo ID chuẩn xác, thay nội tại chung khi có đòn PvE trực tiếp từ món đang cầm. Nội tại khác nhau theo đòn mở, chuỗi, đòn thứ hai/ba, cự ly, HP, xuyên giáp, làm chậm, hồi sức. Cơ chế thận trọng: không giả định nguồn kỹ năng/phóng vật chưa được ghi nhận; không can thiệp năng lực gốc Simply Swords, Cataclysm, Iron's Spells. Không áp dụng cho đồ giả ID Tháp, đồ chương/mua Sao. Không thêm NBT, không thay seed, dòng chỉ số, độ hiếm, số lượng, độ bền hoặc ngạch vật phẩm. Mẫu tùy chọn hình ảnh không tác động combat.
- 19 nhóm Tháp vẫn có nội tại, kỹ năng G đã định danh, vai trò nội tại đơn/kép của bản nền. G giữ nguyên 0 mana, chung hồi chiêu chống đổi đồ (bao gồm khi cầm khiên). Đòn G dạng LINE giới hạn hành lang thực theo khoảng cách và bề rộng mục tiêu, không thu hút mục tiêu xa bên cạnh trục. Không tăng sát thương/damage cap hay thêm chiêu G vào nhóm chỉ nội tại. Tooltip mô tả cooldown chung và nội tại mới.
- Định giá không tăng theo kiểu ngoại hình. Giữ hệ giá, giới hạn bán lại và các giao dịch bảo vệ đã có; sửa phép cộng giá trị ở biên số lớn bằng long để tránh tràn. Không đổi tỷ lệ quay, tiền thưởng, giá mua/bán hợp lệ, vật phẩm đã lưu. Không điều chỉnh kinh tế dựa trên mẫu cosmetic client-local.

## Checkpoint đầu
ECJ biên dịch sạch lỗi (cảnh báo Minecraft getter và API deprecated). `CombatProfileCheck` PASS 14 × 12 bậc và 6.048 ngữ cảnh đòn đánh, giới hạn hiệu ứng, nguồn không xác thực, không phụ phí cosmetic, hành lang G, tràn số. Cần xác nhận các bài Forge thực tế và cổng phát hành trên world riêng trước khi công bố Latest mới.
