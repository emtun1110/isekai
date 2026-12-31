# Tháp Vọng Tinh • ISEKAI 0.3.53

- Quái trong tháp có Lv = tầng, chỉ số nền cố định toàn server, không phụ thuộc cấp nhân vật. Quái thường tầng 1 có 1 HP; mỗi tầng mới bốc cộng 1–5 HP theo tỷ lệ 15/20/30/20/15%, lưu vĩnh viễn.
- Mỗi 10 tầng tăng một trong công, giáp, tốc độ; cân xác suất chống lặp. Công cộng 0,25–1 (mỗi mức 22,5%) hoặc 2 (10%), giáp cộng 0,1–0,5 (trần 30), tốc độ cộng 0,1–0,5% (trần +50%). Tinh anh HP ×2, công ×1,3, giáp +2 tối đa 30; boss giữ đường HP trước đây.
- XP quái thường = round(100 + 10T + 24T²/(T+500)), tinh anh ×3, boss ×10. Tầng 2500: 75.100 / 225.300 / 751.000 XP gốc. Chia theo đóng góp và kết liễu, giữ quy tắc thưởng vượt tầng/thử lại; XP ngoài tháp không đổi.
- Độ khó tổ đội theo số người 1–5: ×1/1,75/2,5/3,25/4,5 tổng sức mạnh, không nhân trùng số quái và mọi chỉ số. Vai trò quái xuất hiện sớm, thêm đội hình và kỹ năng tinh anh.
- Boss chống ép góc, phát cảnh báo, tự đổi vị trí, bộ chiêu và giai đoạn chiến đấu riêng. **Giữ model boss cũ nguyên vẹn**, không đưa model thử mới vào bản này.
- HUD hiện chỉ số HP hiện tại/tối đa và giáp thật, cả khi HP hàng triệu; trần hút máu trang bị giảm 12% xuống 8%.
- Kế thừa toàn bộ Ultimate 0.3.51 và Launcher/BAT 1.0.0 từ 0.3.52. Giữ world, tiến trình, vật phẩm, settings và model riêng. Cập nhật cả Client và Server cùng phiên bản; sao lưu world trước khi cập nhật.
