# Mã bản vá Beta 4
Bản nền là Isekai Beta 3, SHA-256 8e3c938860a1372e3c98daa2a107c1b472cdb3cc57ca798a1f1e77a2a560c14c. Bản vá giữ nguyên toàn bộ class cũ trừ hai điểm móc tại ArenaCache.prepare và Keeper.check, thay nhãn hiệu năng trong Fast.class, thêm Warm.class và cập nhật mods.toml. Không đưa mã benchmark vào bản phát hành.

## Dựng lại trên Linux
Giải nén vào một thư mục mới, giữ thư mục v4/. Cần Java 17, Bash và Python 3. Từ thư mục vừa giải nén, đặt Java 17 tại j17/bin/java hoặc liên kết j17 với JAVA_HOME. Đặt JAR Beta 3 ở run/b3.jar. Cài Forge Server 1.20.1-47.4.28 trong run/Server/ để có libraries. Không cần chạy server để build. Đặt ASM 9.7.1 (asm, asm-tree, asm-analysis) và ECJ 3.38.0 từ Maven Central cạnh thư mục v4, đặt tên như v4/hashes. Lấy repo/Pack.jar và repo/tools từ commit 59689835fde0d2059ac599227163c6a13aa0c575 của emtun1110/isekai.

Chạy từ v4/

```bash
sha256sum -c hashes
bash build
```

Kết quả ở ../run/b4.jar. Để đóng gói đầy đủ, đặt hai gói 1.1.1 gốc từ GitHub Releases trong v4 và thực hiện tiếp trong v4/

```bash
ln -s ../ecj.jar ecj.jar
ln -s ../repo repo
mkdir -p ../../output/Beta4
python3 release.py
bash packs.sh
```

Packer kiểm tra SHA-256 hai gói gốc. Nếu đổi bản nền hoặc Forge, cần xem lại tên phương thức SRG và descriptor. Chạy thử trên world bản sao trước khi cập nhật bản chính.
