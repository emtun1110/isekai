# ISEKAI Celestial Hub 6.0 · Preview
- Giao diện gồm 6 menu: Tổng quan, So sánh phiên bản, Cập nhật, Sửa chữa, Lịch sử, Cài đặt.
- So sánh chỉ đọc: phiên bản Client/Server, SHA-256 của mod, tệp thiếu/khác/ngoài danh sách từng tên, BAT đã xác minh của GitHub, tự chọn Smart/Full, dung lượng nếu máy chủ trả Content-Length.
- Quét không cài đặt, không tự sửa mod hoặc ghi dữ liệu game. Khi cập nhật, tính lại gói và sử dụng quy trình khóa/sao lưu/xác minh cũ. Không hạ bản. BAT 6.0 vẫn tương thích Java 17 và giữ /check, /preview, /plain, /reset.
- Mở BAT bình thường cập nhật như 5.0; muốn quét trước hãy tắt “Kiểm tra khi mở” và chọn So sánh phiên bản. /preview chạy dữ liệu minh họa và không cần mạng; khi chạy CI /preview hiển thị console.
- Preview branch only; no publication. Latest is unchanged.
- Test: python v2/build5.py; qa6/live.py runs on Windows CI with exact 0.3.23 and 0.3.24 releases. qa6/Preview.java renders mock screenshots; these are not live install checks.

## BAT 6.1: restart lock handoff regression
- fixes the old self-updater holding its process lock while the new GUI stays open. The new BAT returns to the parent only after validating its SHA-256 and writing the acknowledgement. It then waits for the real process lock before modifying anything.
- Java headless regression: compile Update, Pair, Launcher, Sky and qa6/RestartHandoffCheck.java; run RestartHandoffCheck.
- Windows rehearsal before publication: use verified old source and public asset copies plus ECJ and QA capture JAR. Run `python qa6/repeat_fixture.py BOTH legacy60 6.0` (or CLIENT/SERVER) and then `python qa6/repeat_fixture.py BOTH legacy50 5.0`. Only release transport is redirected; generated fixture BATs must never be published.
- Windows verification after publication: copy original BATs to oldbat/, public 6.1 assets to public/, then `python qa6/migrate_live.py BOTH 6.0 0.3.25` (and CLIENT/SERVER, plus 5.0 where available). Tests click compare/update twice and repair without closing the window, verifying saved bytes and no game downloads.
