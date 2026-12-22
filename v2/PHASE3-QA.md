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

## Còn phải kiểm tra

- Đối chiếu PDF đợt 3 trước khi chốt cân bằng và tích hợp vào gói cài đặt.
- Kiểm tra quái sinh tự nhiên, quái Tháp được gắn nhãn sau thời điểm vào world, phụ tố, các cấu hình có KubeJS và client thật.
- Phân biệt XP nhân vật qua DamageTracker của RPG Leveling với XP Minecraft rơi ra qua LivingExperienceDropEvent của Champions. Chưa có bằng chứng hai nguồn ghi trùng cùng một ví. Chưa thay đổi cách phát XP.
- Giữ các điều kiện kiểm thử thực tế ở cuối PHASE2.md.
