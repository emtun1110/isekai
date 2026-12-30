# Astral G trượng · nhánh thử trên 0.3.49

Chỉ thay cách client vẽ G. Phượng Viêm có cánh và đuôi lửa, Huyết Nguyệt có các dòng xoáy hướng vào trăng, Băng Liên có ba tầng cánh, Lôi Vực có sét phân nhánh, Tinh Môn có vòng xoáy và mảnh lơ lửng. Họ 19 dùng đường dự phòng hiện hữu, không thêm trang bị hay cách mở khóa.

## Dựng và kiểm tra

Dùng Java 17, Python 3 và ECJ 3.38.0 từ thư mục gốc repo trong Bash. Dùng JAR mod 0.3.49 gốc và tên đầu ra chưa tồn tại. Script kiểm tra SHA-256 hai đầu vào, biên dịch bản sao AstralGearPolish cùng StaffArt, kiểm tra CRC và đối chiếu mọi mục ngoài phần biên dịch.

```bash
set -e
python3 v2/staff-art/build.py Isekai-0.3.49.jar ecj.jar staff.jar
mkdir -p verifyStaff
java -jar ecj.jar -17 -encoding UTF-8 -nowarn -proc:none -cp staff.jar -d verifyStaff \
  v2/staff-art/StaffArtCheck.java v2/astral14/qa/ExtendedVfxTest.java \
  v2/astral049/qa/Continuity49.java v2/tests/{StaffSpellCheck,StaffIdentity045Check,CinematicGear0329Check}.java
for t in StaffArtCheck Continuity49 StaffSpellCheck StaffIdentity045Check CinematicGear0329Check ExtendedVfxTest; do
  java -Xmx512m -ea -cp verifyStaff:staff.jar vn.isekai.$t
done
```

## Bàn giao

- PactGearClient gọi staffScene khi nhận chiêu và meshFrame khi vẽ. Danh sách StaffArt giữ các phần gốc để tương thích. Cần giữ nguyên đối tượng Scene khi chuyển qua Ribbon để meshFrame nhận được dữ liệu riêng của G.
- Vòng ngoài lấy bán kính từ PactStaffSpell.ultimate. Thời lượng 28 tick. Mỗi khung tối đa 288 mặt ở mức đầy đủ hoặc 104 ở mức thấp, luôn theo hạn mức còn lại. Dưới 96 mặt dùng hình rút gọn, ưu tiên biên khi gần hết hạn mức. Không thêm shader, gói mạng hay mã máy chủ.
- JAR thử giữ số phiên bản cũ. Chưa tích hợp vào quy trình phát hành. Nếu main đã đổi, chuyển hai điểm nối trong build.py và StaffArt sang nguồn mới, tránh ghi đè các thay đổi sau 0.3.49.
- Trước khi phát hành cần thử Forge trong thế giới thật ở góc nhìn người tung chiêu và người đứng bên, kiểm tra nền dốc, che khuất, nhiều người dùng G cùng lúc, FPS và chế độ giảm chuyển động. Các bài kiểm tra Java chỉ đo dữ liệu hình học và logic.
