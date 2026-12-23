# Khôi phục cấp quái

Base: main 0.3.5 (0d7c2b638f1d7d3e679ecd979f90ca1a7f952976).
Đã chốt: khôi phục Lv và số sao ngoài Thế giới chính, áp đúng thống kê RPG theo cấp đã được chọn, không đếm trùng Champions hoặc thay đổi XP. Tháp hiện cấp theo tầng thực tế, giữ nguyên thống kê và tiến độ, không chạy MobScaler trong Tháp. Giữ nguyên tên riêng, quái đã sinh được sửa khi tải lại, không tác động thú nuôi/NPC/triệu hồi.
Cách đã chọn: gắn nhãn đồng bộ ở luồng sinh/tải quái và luồng đổi tên theo pha; áp hệ số RPG theo cấp đã lưu đúng một lần, giữ tỷ lệ máu. Không bật lại nguyên luồng MobScaler vì sẽ đổi cấp/hạng và tính trùng.
