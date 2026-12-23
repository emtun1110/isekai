# Kết quả thử nghiệm bản vá Lv

Nguồn: main 0.3.5, 0d7c2b638f1d7d3e679ecd979f90ca1a7f952976.
JAR gốc SHA256 45c64d29f8fc6e90d7751cc6acb49cb020496147fc74f3cdf3d5fccfe4137922, khớp checksum trong ZIP server chính thức.
- Red: Forge 47.4.28, Java 17, server isolated: FAIL missing or incorrect level label: Tên thử.
- Green: MOB LEVEL FORGE PASS; exit 0. Kiểm tra Lv1, Lv10, 5 sao, giữ tỷ lệ HP, lặp join và NBT reload, NPC không sửa, Tháp tầng 2/5/36/80/1001/2500 không đổi HP và không lặp prefix.
- Regression đã ghi các marker: TOWER DIVERSITY FORGE PASS, PHASE3 WILD XP ONCE 1155 SPLITS AND 100000 RANKS PASS, PHASE3 CHAMPIONS PASS, DIRECT SUPPORT AND XP LIMITS PASS, UPGRADE300 PASS và MOB LEVEL FORGE PASS.
- Test shell restart-exit.sh PASS; git diff --check PASS.
- Bài benchmark arena dài chỉ chạy với ISEKAI_TEST_RESTART=write, chưa chạy lại ở lượt kiểm này. Chưa thử client đăng nhập thật và Windows update BAT; chưa đóng gói hay phát hành.
