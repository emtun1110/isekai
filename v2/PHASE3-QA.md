# Đợt 3 — khôi phục từ R2 b61fff5

Nhánh thử nghiệm, chưa đóng gói. Không cài probe hoặc datapack thử vào world đang chơi.

## Tái hiện trên máy thử

Dùng quy trình dựng R2 trong PHASE2.md. Chỉ dùng server riêng có server-ip=127.0.0.1 và level-name=qa-341-only, world mới. Từ thư mục gốc, trước khi chạy Forge:

```bash
set -euo pipefail
server=work/run/Server
name=champions-forge-1.20.1-2.1.10.2.jar
curl -fL "https://cdn.modrinth.com/data/VJZc5cJx/versions/lC2uBBu2/$name" -o "work/$name"
python3 v2/tests/champions_pack.py "work/$name" "$server"
cp "work/$name" "$server/mods/"
bash v2/tests/restart-exit.sh
export ISEKAI_CHAMPIONS_QA=1
ISEKAI_TEST_RESTART=write bash v2/test341.sh "$server" output/probe.jar --skill-tree
cp output/forge341.log output/phase3-write.log
ISEKAI_TEST_RESTART=read ISEKAI_REQUIRE_CHAPTERS=1 bash v2/test341.sh "$server" output/probe.jar --skill-tree
```

Trình tạo datapack xác minh SHA-512 trước khi đọc JAR, giữ các mục Minecraft trong allow_champions và thay hai hệ số JSON. Phép đo đầu áp dụng tăng trưởng hạng 5 trực tiếp cho zombie chưa vào world. Mục tiêu tạm thời là 40 HP và 4,5 sát thương cơ bản, chưa tính cấp RPG, phụ tố, trang bị hay độ khó.

Phép đo tiếp theo gọi trực tiếp trình xử lý EntityJoinLevelEvent của Champions với ba zombie gán sẵn hạng 5 và không có phụ tố. Zombie thường phải đạt 40 HP và 4,5 sát thương. Hai zombie mang nhãn ik_foe hoặc ik_chief phải giữ 20 HP và 3 sát thương. Cả lượt ghi và đọc phải có PHASE3 CHAMPIONS PASS khi bật ISEKAI_CHAMPIONS_QA=1. Phép thử này chưa bao quát thứ tự chạy của các mod khác trên event bus.

## Bản thử 03A–F từ 01058db

Tài liệu đối chiếu là ISEKAI-3-dot-2500-tang.pdf trang 6–8. Minecraft 1.20.1, Forge 47.4.28, Java 17. Máy chủ thử dùng 4 CPU logic cho JVM và heap tối đa 3 GiB. JAR Champions 2.1.10.2 khai báo LGPL-3.0 trong mods.toml. Repo chỉ lưu mã tích hợp và SHA-512. Không phát hành lại JAR bên thứ ba trong commit này.

- PactWild nhận các lượt sinh tự nhiên ở Overworld của chín loài liệt kê trong TYPES và các quái sự kiện. Ghi cấp một lần vào rpgleveling_level để MobScaler bỏ qua lần tăng chỉ số thứ hai. Vùng cách điểm hồi sinh dưới 256 ô có cấp 1–10 và không có sao. Từ đó đến dưới 1.024 ô là cấp 5–100, xa hơn là 20–500. Hạng được chọn một lần, truyền sang Champions qua ChampionsData. Đầu vào 0–99.999 chia thành 95.000 / 3.000 / 1.250 / 500 / 200 / 50 trước khi áp dụng giới hạn mật độ.
- Khi đánh quái lần đầu, thanh hành động báo cấp và hạng. Mỗi quái có một quỹ XP nhân vật, dùng xpKillBase + xpPerMobLevel × cấp làm gốc, phù thủy và kẻ biện hộ có hệ số 2. Chỉ dùng hệ số cấp bổ sung khi xpPerMobLevel bằng 0. Áp dụng hệ số sao và lặp rồi làm tròn một lần. Nhóm đánh cùng mục tiêu chia theo sát thương và 50% lượng máu thực hồi cho người đã tham chiến qua các kỹ năng nghề hỗ trợ. Chia theo phần dư lớn nhất. Nếu quỹ đủ, bảo đảm mỗi người đóng góp dương nhận ít nhất 1 XP. Nếu quỹ nhỏ hơn số người, có thể có người nhận 0. XP Minecraft rơi ra độc lập. Không thay đổi XP trong Tháp.
- Hệ số lặp dựa vào người đóng góp cao nhất, cùng loài và vùng 64×64, khoảng cách hai lần dưới 60 giây. Sau 10 lần còn 70%, sau 25 lần còn 40%. Theo dõi từng nguồn độc lập để luân phiên loài không xóa chuỗi cũ. Bộ nhớ lặp xóa khi dừng server. Thưởng sao rơi một lần tại xác quái, gồm nguyên liệu hoặc vật chứa có sẵn đồ. Vương miện là mũ vàng có tên riêng.
- PactWildEvents thử đồng bằng và sa mạc. Tìm ở tám hướng trong khoảng cao độ ±8 ô. Chỉ xét đất thoáng đã tải, cách điểm hồi sinh ít nhất 300 ô. Loại chunk đã nhận của Realm và tám chunk kề cả lúc báo trước lẫn ngay trước khi sinh từng quái. Mỗi đợt tối đa ba quái, cảnh báo 20 giây, thời gian chờ 10 phút, xét số quái tự nhiên khi chặn ở 12. Dừng lịch sinh khi phát hiện tick chậm. Sau 4 phút quái sự kiện không còn mục tiêu sẽ tự biến mất. Không dùng API hoàn thành tầng hoặc thưởng kiếm.

## Các điều kiện chưa đạt để phát hành

- Chưa xác nhận vùng bảo vệ do mod khác quản lý. Cần thử tìm điểm khi địa hình dốc, giao vùng, tải lại chunk, quái đã di chuyển, mất kết nối và thứ tự gắn nhãn. Hai phân thân hiện dùng quái Minecraft và tên riêng. Chưa xác nhận độ khó, tỷ lệ sao thực tế, cân bằng vật phẩm và độ ổn định lâu dài.
- Cần đo riêng từng mod, so sánh trước và sau khi tải lại cùng UUID quái. Cần thử world cũ trên bản sao và đo XP/giờ với v0.3.3. Phép thử 400 tick ở Tháp không thay thế bài đo 30 phút với 1–5 người ở thế giới chính, tập trung rồi tách nhóm.
- Chưa xác minh FPS, hiển thị, cài mới, BAT cập nhật, đăng nhập lại và phối hợp trên Windows. Giữ các điều kiện đợt 2 ở PHASE2.md. Chưa đóng gói hay đổi Latest.
- Để quay lui môi trường thử, tắt server và dùng lại bộ mod cùng bản sao world trước thử. Không chép dữ liệu qa-341-only sang world chơi.

## Trích log Forge trên world QA mới

Hai lượt ghi và đọc kết thúc với mã thoát 0. Log còn lỗi mạng khi lấy khóa Yggdrasil và kết nối Iron’s Lib.

~~~
final3-write.log
JOB SKILLS FORGE PASS
PHASE3 zombie tier=5 growth=16 hp=20.0->40.0 dmg=3.0->4.5
PHASE3 WILD XP ONCE 1155 SPLITS AND 100000 RANKS PASS
PHASE3 CHAMPIONS PASS
PHASE2 PANTHEON 401 BOSSES 125 CHAPTER PHASES EDGE CLEANUP PASS
PHASE2 FIVE CHAPTERS NBT PASS cases=140
ARENA LOAD PASS rooms=4 simulatedSeats=20 livingFoes=32 setupMs=1636.8 terrainMs=403.9 ticks=400 TPS=20.00 p95Ms=25.54 maxMs=52.77
final3.log
JOB SKILLS FORGE PASS
PHASE3 zombie tier=5 growth=16 hp=20.0->40.0 dmg=3.0->4.5
PHASE3 WILD XP ONCE 1155 SPLITS AND 100000 RANKS PASS
PHASE3 CHAMPIONS PASS
RESTART021 DISK PASS
FULL CHAPTER RESTART PASS 140
PHASE2 FIVE CHAPTERS NBT PASS cases=140
~~~

## Kiểm thử khôi phục

- Workflow phase3-recovery chỉ kiểm thử. Nhánh này không thay đổi gói cập nhật hay Latest.
- Trong lượt Forge có Champions, tìm dòng PHASE3 SLOPE CLAIM RECHECK AND THREE EVENT MOBS PASS. Bài thử tạo nền trên cao và sửa biome trong world QA. Cấp danh sách nhân vật mô phỏng cho hàm sinh, thử vắng người, nhận đất kề sau cảnh báo, rồi kiểm tra ba thực thể mà ServerLevel chấp nhận và thời hạn của chúng.
- PHASE3 XP MODEL mô phỏng lịch hạ một quái cấp 10 mỗi 100 tick cho từng vùng trong 36.000 tick logic. Nhóm chung chia một quỹ, nhóm tách vùng có quỹ riêng. Tham chiếu 31 XP mỗi lượt trước giảm lặp. Đây là kiểm tra công thức, chưa đo XP/giờ thực tế hoặc TPS trong 30 phút.
- Sau khi dựng và chuẩn bị server QA, tải Isekai-0.3.3-Server.zip chính thức vào thư mục riêng. Chạy `bash v2/tests/legacy/check.sh <thư-mục-chứa-zip>`. Bài thử so SHA-256, ghép lớp kiểm tra vào bản sao JAR trong output, tạo world với nhân vật mô phỏng, lưu NBT vào dữ liệu thử, giữ bản gốc rồi khởi động bản sao bằng JAR mới hai lần. Xem seed.log, upgrade.log và restart.log. Không chạy script với world cá nhân.
