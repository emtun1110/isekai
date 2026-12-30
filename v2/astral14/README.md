# Astral VFX — ứng viên tích hợp Test 14 R12 (Forge 1.20.1)

**Chưa phát hành chính thức. Không nhập nhánh này vào main hoặc đổi tag/release/updater chỉ vì bài kiểm thử hình học đạt.**

Nền chính thức v0.3.47 (JAR từ Server ZIP, SHA-256 khóa trong manifest). R12 là bản test riêng đã gửi chủ dự án, chỉ dành cho instance thử. Không chứa bộ 58 ngoại trang, world, dữ liệu người chơi, thông tin đăng nhập hoặc JAR mod bên thứ ba. Giữ Photon 1.1.17, không shader. Bản phát hành hiện tại và quy trình updater không thay đổi.

## Dựng lại chính xác phần đã kiểm thử

Lấy `Isekai-0.3.47.jar` từ [release chính thức](https://github.com/emtun1110/isekai/releases/tag/v0.3.47). Chạy Python 3.10+:

```
python v2/astral14/apply_overlay.py /path/Isekai-0.3.47.jar /path/isolated/Astral14-R12.jar
```

Không dùng đầu ra này để ghi đè host thật. Script kiểm checksum nền và 51 mục thay đổi (12 thay thế, 39 mới), kiểm CRC, không cho ghi đè output, đối chiếu SHA-256 từng mục. JAR tái đóng gói có thể khác checksum tổng vì thứ tự/metadata ZIP; nội dung mọi entry phải khớp ứng viên ban đầu. `r12-overlay.zip` được giao riêng cho chủ dự án, không đính kèm vào nhánh công khai này. Đặt tệp đã xác minh cạnh manifest; đó chỉ là các entry ISEKAI đã thay đổi, không phải pack. `src/` gồm mã Java của các cải tiến đã lưu và công cụ vá, chưa phải bộ nguồn đầy đủ có thể biên dịch toàn bộ overlay độc lập. `qa/` chứa các fixture Java đã dùng để kiểm cả 155 kỹ năng, cần classpath Forge/Photon/JOML và các lớp test phù hợp. `test_overlay.py` kiểm tạo lại và chặn đầu vào sai, với biến môi trường `ASTRAL_BASE` và `ASTRAL_R12` chỉ đến JAR gốc và JAR R12 đã cung cấp.

## Phạm vi mỹ thuật

- Ba mẫu chủ dự án chọn: Nguyệt Nhận (lưỡi trăng), Nhật Giáng (phượng hoàng), Băng Kỷ Vỡ (tinh thể băng). R12 thay thân, lửa bám cánh/đuôi và ngân sách lửa nhiều mục tiêu. R10 video là chuẩn mỹ thuật mô phỏng được duyệt, không phải cảnh quay Minecraft.
- 155 kỹ năng có chuỗi hình học riêng từ nền thử; **152 kỹ năng chưa được thiết kế lại theo chất lượng mẫu mới**. Chưa coi việc kiểm 155 chuỗi là kiểm vẻ đẹp của từng chiêu.
- Boss, hiệu ứng trang bị, staff, đòn đánh, phân lớp và số sát thương kế thừa phần thử trước, còn cần rà hình ảnh theo cảnh thật.
- Kiểm thử Java không xác nhận FPS/GPU. Forge khởi động tới EULA, chưa xác nhận giao tranh hai client hay hình ảnh thực tế của R12.

## Kết quả kiểm lại ngày 30/12

- Script tái tạo: 2/2 test, gồm kiểm hash toàn bộ 17.173 entry, từ chối file sai/tamper/ghi đè.
- 155 chuỗi hình học riêng (4.650 mẫu), sweep 446.400 lượt, tối đa 144 mặt; 12.960 mẫu chuyển động; 88.200 frame boss/50 profile; 103 ô atlas, 104.160 biến đổi, 18.600 bước chi tiết.
- Không có xác nhận native gameplay/FPS; 152 kỹ năng chưa nâng cấp mỹ thuật theo mẫu.

## Cổng phát hành (phải hoàn thành trước bản chính thức)

- [ ] Thiết kế lại từng nhóm trong 31 nghề/155 chiêu: silhouette, pha chuẩn bị, chuyển động, kết thúc, màu/vệt/hạt và hiệu ứng va chạm. Không chỉ đổi màu cùng một đường cong. Đối chiếu đủ tên/ô kỹ năng; giữ riêng nghề/nhóm nguyên tố.
- [ ] So với concept đã duyệt và ánh sáng trong Minecraft; ưu tiên phượng hoàng tự nhiên, mềm, thân rõ, lửa gắn vào cánh. Kiểm cảnh đội, nhiều quái, góc người thứ nhất/thứ ba, ngoài trời/trong tháp.
- [ ] Hoàn thiện các hiệu ứng boss, vùng báo nguy hiểm, G, đánh thường, đạn, phép, khiên, hỗ trợ và HUD; không làm mất tín hiệu gameplay. Duy trì bốn preset /ivfx, giới hạn hiệu ứng, không đổi sát thương, hitbox, hồi chiêu, MP/Mana hoặc dữ liệu.
- [ ] Kiểm thử Forge thật với client và server đúng JAR, ít nhất hai người; đo FPS/frame time và TPS/tick time đối chứng. Kiểm toàn bộ nghề, hủy kỹ năng, nhiều mục tiêu, reconnect, world upgrade và trạng thái hiệu ứng.
- [ ] Rebase nguồn lên release/main mới nhất; bảo lưu thay đổi menu/HUD, khả năng sở hữu và hiển thị model; không gộp file model riêng/public. Dựng từ nguồn, kiểm soát những lớp core bị vá; tránh dùng file JAR thử như một bản nâng cấp mù.
- [ ] Chạy CI/Windows updater, kiểm bộ client/server, 10 tệp chính thức và SHA-256, mới đưa main/tag/releases. Giữ bản sao lưu và không đổi updater-on-entry.
