# Đóng góp cho ISEKAI

Bạn có thể gửi báo lỗi và pull request bằng tiếng Việt hoặc tiếng Anh. Hãy dùng bản sao dữ liệu khi thử cập nhật hoặc phục hồi.

## Báo lỗi

[Tìm trong Issues](https://github.com/emtun1110/isekai/issues) trước khi [mở báo cáo mới](https://github.com/emtun1110/isekai/issues/new?template=bug_report.yml). Cho biết phiên bản nguồn và đích, máy chơi hay máy chủ, hệ điều hành, phiên bản Java và các bước tái hiện. Nếu phát hiện mất dữ liệu, hãy dừng máy chủ và giữ bản sao hiện trạng trước khi thử lại.

Chỉ đăng đoạn nhật ký tối thiểu đã che tên tài khoản, đường dẫn cá nhân, địa chỉ máy chủ, mã mời và thông tin đăng nhập. Giữ riêng thế giới đang chơi, bản sao lưu và model cá nhân.

## Quick check

**English** — From the repository root, run the Bash block below with JDK 17 or later. It compiles the launcher and backup sources, uses a temporary home, tests recovery and downloads against local fixtures, and renders eight preview screens. Minecraft and release archives are not required.

Dùng Bash trên Linux, macOS hoặc WSL với JDK 17 trở lên. Chạy cả khối lệnh từ thư mục gốc. Bài kiểm tra tải tiếp dùng máy chủ HTTP tạm trên `127.0.0.1`. Các bài kiểm tra tạo dữ liệu mẫu trong thư mục riêng.

```bash
(
  set -eu
  out="$(mktemp -d)"
  mkdir -p "$out"/{classes,home,tmp,preview}
  javac -encoding UTF-8 -d "$out/classes" \
    v2/{Launcher,LauncherHealth,Sky,Update,Care,Pair}.java \
    v2/launcher102/{Backup,GuardTest,Check101,LauncherHealthCheck,Launcher100Check}.java

  run_check() {
    java -ea -Djava.awt.headless=true -Duser.home="$out/home" \
      -Djava.io.tmpdir="$out/tmp" -cp "$out/classes" "$@"
  }

  run_check GuardTest
  run_check Check101
  run_check LauncherHealthCheck
  export ISEKAI_PREVIEW=1
  for mode in cache restart-prepare restart-check; do
    run_check Launcher100Check "$mode"
  done
  run_check Launcher100Check ui "$out/preview"
  echo "Preview PNGs: $out/preview"
)
```

Khi thành công, bạn sẽ thấy `CACHE RESUME PASS`, `restart-check PASS` và `LAUNCHER RENDER PASS`. Thư mục `preview` chứa ảnh từ `page-0.png` đến `page-7.png`. Bạn có thể xóa thư mục tạm vừa tạo sau khi xem kết quả.

| Bài kiểm tra | Tình huống |
| --- | --- |
| [GuardTest](v2/launcher102/GuardTest.java) | Danh sách mod thay đổi sau khi kiểm tra hoặc bản sao thiếu dấu xác minh |
| [Check101](v2/launcher102/Check101.java) | Đổi thư mục cài, phục hồi thế giới có tên tiếng Việt và phát hiện tệp ZIP hỏng |
| [LauncherHealthCheck](v2/launcher102/LauncherHealthCheck.java) | Quét chỉ đọc, tạo hai bản sao độc lập và dọn bộ đệm có khóa |
| [Launcher100Check](v2/launcher102/Launcher100Check.java) | Tải tiếp, khởi động lại tiến trình và vẽ giao diện ở chế độ xem trước |

Để kiểm tra riêng công cụ sao lưu máy chủ, xem cách [quy trình phát hành](.github/workflows/launcher102-056.yml) chạy [gift-backup.py](v2/tests/gift-backup.py) với gói server. Các bước kiểm tra Windows và Forge trong quy trình đó cần môi trường và gói dữ liệu riêng.

## Gửi thay đổi

1. Tạo nhánh từ `main`. Chọn một lỗi hoặc cải tiến cụ thể. Với lỗi, mô tả cách tái hiện trước khi sửa.
2. Chạy các bài kiểm tra liên quan. Nếu thay đổi việc cập nhật hoặc sao lưu, hãy thử trên dữ liệu mẫu và kiểm tra cả trường hợp thao tác thất bại. Giữ nguyên tiến độ nhân vật khi chuyển chương.
3. Xem lại `git diff --check` và `git status --short`. Loại khỏi thay đổi các bản lưu, model riêng, tệp biên dịch và nhật ký chứa thông tin cá nhân.
4. Mở pull request kèm kết quả mong đợi, kết quả thực tế, môi trường đã thử và phần chưa kiểm tra. Với giao diện, thêm ảnh trước và sau bằng dữ liệu mẫu.

Xem [quy ước dự án](AGENTS.md) và [danh sách tệp áp dụng MIT](LICENSING.md). Chỉ gửi nội dung bạn có quyền chia sẻ và ghi rõ xuất xứ của thành phần bên thứ ba.
