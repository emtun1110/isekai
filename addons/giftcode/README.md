# ISEKAI Giftcode 1.0.0

Mod riêng cho máy chủ Forge 1.20.1, thử trên ISEKAI 0.1.14. Không cần cài phía Client.

1. Dùng `stop`, sao lưu world rồi đặt **Giftcode-1.0.0.jar** vào `Server/mods/`. Giữ nguyên JAR ISEKAI.
2. Khởi động server. Mở **Server/giftcode.txt** cạnh server.properties. Các dòng có dấu # đang tắt.
3. Thêm mã riêng, lưu UTF-8. Ví dụ

```txt
TANTHU=2000xu,2vecaocap
ISEKAI2026=5000xu,5vethuong
```

Người chơi gõ `/giftcode TANTHU`. Lưu file là áp dụng ngay. Xóa dòng hoặc thêm # đầu dòng để tắt. Đổi phần thưởng cùng tên mã không cấp lại cho người đã nhận. Dùng tên mới cho đợt mới.

Mã gồm 1–48 chữ cái A-Z, số, gạch dưới hoặc gạch ngang. Không phân biệt chữ hoa, chữ thường. Mỗi loại quà chỉ ghi một lần, số nguyên dương tối đa 9 chữ số. Giới hạn ví 1.000.000 vé mỗi loại. Nếu vượt giới hạn, người chơi giữ lượt nhận. Mỗi lần nhập cách nhau ít nhất 1 giây.

Lịch sử nằm cùng dữ liệu nhân vật trong world. Phục hồi bản sao cũ cũng đưa lịch sử về mốc sao lưu. Sau khi BAT nâng game, kiểm tra lại mod riêng trong thư mục sao lưu và chỉ cài lại khi tương thích. Không đưa file chứa mã thật lên GitHub.
