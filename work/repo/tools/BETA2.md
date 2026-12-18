# Dựng Pack.jar Beta 2

Dùng JDK 17, bộ thư viện từ máy chủ Forge 47.4.28 sau khi cài vào Server và JAR nền Beta 1. Chạy từ thư mục gốc của repo trên Linux, trong thư mục build sạch.

```bash
cp=$(find Server/libraries -name '*.jar' | paste -sd:)
javac -proc:none -encoding UTF-8 -cp "Isekai-1.1.2-beta.1.jar:$cp" -d classes tools/{Pack,Backup,Friends}.java
jar --create --file Pack.jar --main-class Pack -C classes .
java -jar Pack.jar --team
python tools/verify.py TEAM-ISEKAI-1.1.2-beta.2-*/
```

Dùng đúng một thư mục TEAM khi kiểm tra. Phiên bản thử được biên dịch bằng ECJ 3.38.0 với -17. Không thêm Probe vào gói phân phối.
