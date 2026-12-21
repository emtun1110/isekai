# ISEKAI 0.1.17 • Kỷ nguyên Tinh Vân

Mở **M → Tháp Vọng Tinh** để xem bảng hạng Solo, Tổ đội và hành trình mùa. [Hướng dẫn Tinh Vân](RELEASE-012.md).

Đến làng Mây Đào rồi mở **M → Tất cả → Mây Đào bốn mùa**. Xem hướng dẫn hải đồ trong ghi chú 0.0.8.

Mở **M → Tất cả → Danh mục tính năng** để chọn nhóm thao tác. Cần cập nhật cả hai bên lên 0.1.17.

Đến làng Mây Đào cũ, gõ `/vuondao`, chọn **Khởi tạo Tân làng** ở hàng cuối. Khi hoàn tất, bấm **Đến Tân làng**.

**Từ 3.8.4 trở về trước, tải lại BAT mới một lần để cập nhật lên 0.1.17.**

Cập nhật đồng thời client và server. Dừng game, dùng `stop` và sao lưu riêng trước khi chạy BAT. Giữ bản đang dùng cùng world trước nâng cấp để có thể quay lại. Không trộn JAR hai phiên bản. Xem [ghi chú phát hành](RELEASE-012.md).

Nếu vừa chơi vừa host trên cùng máy, dùng [CAP-NHAT-BOTH.bat](https://github.com/emtun1110/isekai/releases/latest/download/CAP-NHAT-BOTH.bat). Chỉ chơi thì dùng CLIENT, chỉ host thì dùng SERVER. Cả ba BAT tự kiểm tra bản mới khi mở.

## HUD Aurora

Mở **HUD chung → Nhân vật** để di chuyển và chỉnh cỡ cả cụm. Chọn **Kiểu: Tách** để chỉnh riêng như bên dưới.

## Chỉnh riêng khung Đói/Giáp
Trong **HUD chung**, dùng Né, Tự xếp, Mặc định, Xuất, Nhập hoặc Làm lại. Xem [cách sửa mod và lưu HUD](RELEASE-382.md).


Trong trình chỉnh HUD đơn giản, bấm vào khung **Đói/Giáp** rồi kéo tới vị trí mong muốn. Dùng thanh cỡ 70–150%, nút bật/ẩn và **Đặt lại** để trở về vị trí mặc định. Bấm **Lưu** để áp dụng.

- Khi ẩn khung, Minecraft có thể hiện lại thanh thức ăn gốc. Mở **HUD chung → Đói/Giáp** để chọn lại khung đã ẩn.
- Hai thanh riêng hiển thị thức ăn màu vàng và giáp màu xanh. Giáp trên 20 vẫn hiện đúng số. Bản xem trước dùng chỉ số nhân vật khi có.
- Vị trí tương đối được lưu trên từng máy chơi. Chừa khoảng trống phía dưới cho thanh vật phẩm. Nếu vùng giao diện nhỏ hơn 312 × 200 thì dùng thanh gốc.

Thoát game, dừng máy chủ bằng `stop`, sao lưu world rồi chạy BAT cập nhật server và client. Mỗi người chỉnh HUD theo ý mình.
## Sổ sưu tập B1–B12

- Vào **M → Sổ tinh ấn → Sổ trang bị B1–B12**. Chọn **Ghi nhận tay chính** khi cầm trang bị. Mỗi bậc mới cho 2 mảnh và giữ nguyên món.
- B11 mở thành tựu **Thiên Vương**, B12 mở **Thiên Đế** trong sổ. Khi đăng nhập, máy chủ đồng bộ các bậc đã ghi dở ở 3.7.1. Mảnh đã nhận được giữ nguyên. Nếu bậc chưa được lưu, hãy ghi nhận lại từ món đang có.
- Giữ mốc thưởng riêng B1–B10 kể cả khi đã có B11 hoặc B12. Nếu đủ bộ gốc mà thiếu huy chương hoàn thành, máy chủ cấp huy chương và 2 vé sao một lần.
- Giảm xử lý lặp trên HUD và bỏ dữ liệu đếm trượt khỏi bản tin vòng quay. Giá, tỷ lệ, số vé, đồ chờ nhận và lượt quay đang xử lý giữ nguyên theo 3.7.1.

**Nâng cấp** — [Hướng dẫn tìm thư mục và khôi phục](RELEASE-382.md). Chạy BAT mới 0.0.1 ngay tại Downloads, chọn đúng bản cài và gõ Y. Chọn 0 để dán đường dẫn.

[Ghi chú bản 3.8.2](RELEASE-382.md)
## Tinh Luân • Giá vé và tỷ lệ 3.7.2

Mở **M → VQMM • Rương**. Chọn ×1, ×5 hoặc ×10 rồi xem tỷ lệ và tổng phí trước khi xác nhận. Mỗi lượt quay độc lập. Chuỗi trượt không thay đổi tỷ lệ. Quà tích lũy ở lượt 5, 10, 20 và 30 vẫn giữ nguyên.

| Vòng | Xu mỗi lượt | Vé thay cho xu | Phần thưởng |
|---|---:|---|---|
| Ngẫu nhiên | 300 | 1 thường | Quà hỗn hợp |
| Cao cấp | 500 | 1 cao cấp | Quà cao cấp |
| Vũ khí | 1.000 | 2 cao cấp | B1–B10 |
| Phụ kiện | 1.000 | 2 cao cấp | B1–B10 |
| Kiếm hội ★ | 1.500 | 3 cao cấp | B2–B9 |
| Cung & Trượng ★ | 2.000 | 4 cao cấp | B3–B10 |
| Tinh thạch ★ | 2.500 | 5 cao cấp | B4–B11 |
| Thiên giới | 30.000 | 60 cao cấp | B6–B12 |

- Thiên giới có 13 mẫu. B6 chiếm 60%, B7 34,8%, B8 3%, B9 1,5%, B10 0,5%, B11 0,15% và B12 0,05%. B11 và B12 cộng lần lượt 1 và 2 điểm phần trăm chỉ số trong tháp so với B10.
- Vũ khí có 9 mẫu, phụ kiện có 4 mẫu. Tỷ lệ B1 đến B10 lần lượt là 22%, 19%, 16%, 13%, 10%, 8%, 5,5%, 3,5%, 2% và 1%.
- Mỗi khung 6 giờ theo giờ Việt Nam chọn ngẫu nhiên một sự kiện ★, mở trong 90 phút đầu và kéo dài 4 giờ. Tỷ lệ từ bậc thấp đến cao là 20%, 24%, 20%, 15%, 11%, 6%, 3% và 1%. Máy chủ từ chối xác nhận cũ khi sự kiện đổi.
- Giữ số vé, rương và đồ chờ nhận. Lượt trang bị đã thanh toán trước cập nhật dùng bảng tỷ lệ gốc cũ. Cập nhật cả client và server sau khi đóng game, dừng server và sao lưu world.
- Server trừ phí khi bắt đầu và trao quà sau khoảng 4–5 giây. Hiệu ứng trong M, âm thanh và hạt sáng theo sáu độ hiếm. Quay nhiều lượt sẽ trình diễn món hiếm nhất và gửi toàn bộ kết quả vào chat. Xem 24 lượt gần nhất trong Lịch sử.
- Đóng menu vẫn được quà. Nếu mất kết nối, server tiếp tục xử lý lượt đã lưu khi bạn trở lại. Lượt bắt đầu hợp lệ vẫn hoàn tất sau khi sự kiện đóng. Túi đầy thì dọn chỗ rồi bấm **Nhận đồ** trong VQMM. Kho tạm giữ tối đa 200 món.
- Giữ vé, rương, điểm danh và thưởng tích lũy ở lượt 5, 10, 20 và 30.

## Điểm danh 30 ngày

Mở **M → Điểm danh** để xem lịch, chuỗi hiện tại, kỷ lục, tổng ngày chơi và mở rương. Game tự phát 50 xu, 5 Tinh sa và 1 vé VQMM thường mỗi ngày khi bạn vào chơi hoặc đang online qua 0 giờ Việt Nam. Vé miễn phí đã nhận trong ngày được tính vào phần này. Lịch bắt đầu từ lần chơi đầu sau cập nhật.

| Ngày trong chuỗi | Quà cộng thêm |
|---|---|
| 1 | 100 xu và 2 vé thường |
| 3 | 300 xu và 1 vé cao cấp |
| 7 | 700 xu, 3 vé cao cấp, rương Hiếm và 1 vé bù nếu còn chỗ |
| 15 | 1.500 xu, 5 vé cao cấp và rương Sử thi |
| 30 | 3.000 xu, 10 vé cao cấp, rương Huyền thoại và danh hiệu Tinh Tú Bền Chí |

Sau ngày 30, lịch quay về ô 1 và chuỗi tiếp tục tăng. Mỗi nhân vật bắt đầu với một vé bù và giữ tối đa ba vé. Nếu nghỉ đúng một ngày, game tự dùng một vé để giữ chuỗi và trao quà mốc bị lỡ. Ngày bù không có quà cơ bản và không cộng vào tổng ngày chơi. Nếu hết vé hoặc nghỉ lâu hơn, chuỗi trở về ngày 1, vẫn giữ kỷ lục và tổng ngày chơi.

Mở rương ngoài tháp để nhận vật phẩm qua thư và thêm rương Gỗ, Bạc hoặc Sao tương ứng vào VQMM. Nếu hộp thư đầy, rương vẫn nằm trong lịch.

Danh hiệu vĩnh viễn theo tổng ngày chơi thực tế tự hiển thị ở mốc cao nhất đạt được.

- 60 ngày — Lữ Khách Sao Mai
- 90 ngày — Sứ Giả Bình Minh
- 180 ngày — Hộ Thần Ngân Hà
- 365 ngày — Huyền Thoại Vĩnh Hằng

## Cập nhật

Đóng game, dừng server bằng `stop` và sao lưu world. Chủ máy vừa host vừa chơi cập nhật lần lượt cả hai phía.
## Vạn Bảo

- Bấm M để mở Sổ Dị Giới, vào Mây Đào, chọn Vạn Bảo → Ưu đãi hôm nay. Cửa hàng giữ đủ 8 món từ ít nhất 4 nhóm sau khi làm tròn giá. Mỗi lô rẻ hơn giá thường ít nhất 1 xu. Đổi danh sách lúc 00:00 giờ Việt Nam.

## M → Tháp Vọng Tinh • HUD 5.0

- Trong phòng chuẩn bị, **Xem mốc tháp** hiển thị đợt, pha cá nhân và thời gian tích lũy. Tự tiếp tục từ mốc thấp nhất của đội. Chọn **Bỏ phiếu chơi từ đầu** hoặc gõ `/khue tinh33 17` trước giờ vào trận. Bấm lần nữa để hủy. Phải đủ phiếu của người đang trong phòng. Mốc cao hơn vẫn giữ nếu thua.
- Mốc lưu theo nhân vật, tầng, biến thể và phòng đơn hoặc đội. Mốc 3.3.0 chưa phân biệt đơn và đội nên chuyển sang chế độ đầu tiên dùng tại tầng tương ứng. Thành tích mở tầng vẫn theo nhân vật. Giữ cả thư mục world, đặc biệt `data/isekai_pact6.dat` và `playerdata`.
- Boss 3 pha có mốc P2, 4 pha có P3, 5–8 pha có P3, P5, P7, 9–10 pha có P4, P7, P10 trong giới hạn pha. Boss trở lại đầu pha, không lưu từng điểm máu. HUD hiển thị phần trăm máu, vạch pha, thời gian và cảnh báo 3 giây cuối khi chuẩn bị tung chiêu. Trước khi có boss, thanh này hiển thị tiến độ đợt.
- Phòng chính thức đang đánh giữ chỗ tối đa 300 giây, cả đơn và đội. Vào lại bằng cùng tài khoản khi phòng còn hoạt động. Giữ máu, trạng thái gục, quan sát và đóng góp. Khi tất cả vắng mặt, vòng xử lý phòng tạm dừng. Người gục có tổng cộng 30 giây tạm dừng đếm ngược trong mỗi lần gục khi mất mạng. Hồi cứu 20 giây vẫn trôi. Khởi động lại máy chủ mất phòng tạm, có thể mở phòng mới từ mốc đã ghi xuống đĩa.
- Nếu bạn đã đóng góp trong đợt boss và đội thắng khi máy chủ còn giữ chỗ cho bạn (tối đa 5 phút), đăng nhập lại cùng tài khoản để nhận chiến lợi phẩm, xu, EXP cơ bản và ánh sao. Mở tầng nếu vừa vượt đúng tầng kế tiếp. Người chơi lại hoặc hỗ trợ nhận mức thưởng hỗ trợ. Không cộng thành tích cá nhân, thưởng tốc độ hay hợp đồng cho người vắng mặt.
- Tổng kết boss ghi sát thương, DPS ước tính, sát thương nhận, hồi từ chiêu thú cho đội, hồi nhận, cứu và gục. Kỷ lục cá nhân cộng thời gian ở mốc cũ, đồng hồ giới hạn chỉ tính lượt hiện tại.

### Luyện boss tuần

Cả đội chọn **Bật/tắt thử thách luyện boss** trước khi mở phòng luyện. Mỗi 18 giây, đứng cách tâm tối đa 5 ô khi hết cảnh báo để tránh làm chậm, bóng tối hoặc suy yếu trong 5 giây. Hiệu ứng luân phiên mỗi thứ Hai theo UTC. Người tham gia có đóng góp đợt boss thắng nhận một ngọc bậc II mỗi tuần. Không thay đổi mốc tháp chính. **Kỷ lục tuần** hiển thị thành tích luyện cao nhất theo tầng rồi đến thời gian cho các nhóm đơn, đôi và 3–5. Cũng hiển thị kỷ lục cứu, hồi và số trận không gục của tháp chính.

### Linh thú và trang bị

- **M → Linh thú** cho phép chọn Sức mạnh, Kháng đòn hoặc Hồi phục cho từng thú tiến hóa. Kích hoạt chiêu bằng menu hoặc `/khue tinh33 22`. Hiệu ứng kéo dài 3–5 giây theo bậc, hồi 60 giây. Hồi phục còn hồi 2–6 HP cho đồng đội trong 8 ô khi đang đánh boss tháp.
- **M → Trang bị** lưu ba cặp tay chính và phụ riêng với giáp. Cầm một món ở tay chính khi lưu và đổi. Chỉ đổi những món tìm thấy trong túi hoặc hai tay. Lưu lại bộ giáp với ô trống xóa dấu cũ của ô đó trên đồ mang theo.
- Khi xác nhận rèn hay tiến hóa, nếu đã đổi món hoặc giá, mở lại **Thức tỉnh** để lấy báo giá mới. Qua lệnh chat, làm theo mã xác nhận máy chủ gửi.

- So với 3.2.1, HP boss tăng 4%, 8%, 12% tương ứng nhóm 3, 4, 5 người được tính khi tạo boss. Giảm 10% sát thương trực tiếp từ boss khi đánh một mình và 4% khi đánh đôi. Không áp dụng cho mọi nguồn sát thương môi trường.

## M → Thức tỉnh

Cầm một món có độ bền, ra ngoài trận và đóng giao dịch. Bấm **Xem thông số** hoặc gõ `/khue tinh33 0`. Dùng ★ trong ví sao. Rèn mới nằm riêng với cấp cũ. Khóa món bằng `/khue khoa` và mở khóa trước khi sửa.

- Giám định miễn phí một lần mỗi món. Ngẫu nhiên Cuồng nộ, Hộ mệnh hoặc Sinh lực với chỉ số 1–5. Lần lượt tăng sát thương, giảm sát thương hoặc góp vào hồi máu khi đánh quái.
- Nâng đến +20. Từ cấp L, giá là L+2 sao, cơ hội cơ bản 100−4L phần trăm. Trượt thường giảm 1 cấp. Thêm 5 sao bảo hiểm để giữ cấp. Mỗi lần trượt cộng 10 điểm phần trăm cho lần sau, tối đa 100%. Thành công đặt lại chuỗi. Mỗi cấp tay chính tăng 1% công, mỗi 4 cấp trên mỗi mảnh giáp tăng 1% thủ. Tổng tăng công của hệ mới giới hạn 45%, giảm sát thương 30% trong PvE.
- Mở một ô khảm với 5 sao. Hồng tăng công, Lam tăng thủ, Lục góp hồi máu. Tự khảm bậc cao nhất đang có. Ghép ba viên cùng màu cùng bậc thành một viên bậc kế, tối đa III. Tháo trả nguyên viên vào sổ.
- Tiến hóa riêng cho từng thú đã chọn, cần nghề Hội. Xem trước hình dạng và hiệu ứng. Ba bậc giá 10, 20, 30 sao lần lượt cho Tốc độ, Kháng đòn, Hồi phục khi đánh quái, kéo dài 4 giây, hồi 25 giây. Dùng mẫu thú hiện có. Ẩn thú vẫn giữ hiệu ứng hỗ trợ.
- Kỷ lục tầng 50 và có nghề Khế Ước để chọn nhánh riêng cho nghề hiện tại. Tiên phong tăng 5% công, Hộ vệ tăng 5% thủ, Y sư hồi máu khi đánh quái. Tầng 100 mở nút **Tung chiêu T100** cho Sức mạnh, Kháng đòn hoặc Tái tạo 6 giây, hồi 60 giây. Đổi nhánh ngoài trận.
- Mở **Nhật ký 3.8.2** để đọc hướng dẫn ngắn trong game.

## M → Sổ tinh ấn và Trang bị

Mỗi boss tháp có ấn theo tầng. Dùng **Tìm ấn boss còn thiếu** để xem 10 mốc từ ấn còn thiếu đầu tiên. Người tham chiến khi thắng nhận thêm chiến lợi phẩm theo một trong sáu họ boss và ngọc tương ứng. Đồ này vào sổ riêng, không chiếm ô túi. Ghim mục tiêu theo họ. Chu kỳ 30 tầng có ngoại lệ T500 thuộc họ cuối. Đủ sáu họ mở danh hiệu Tinh Chủ và 3% công PvE vĩnh viễn.

Trang bị có ba nút đổi giáp. Lưu qua **Lưu bộ 1–3**, mang theo các mảnh trong hành trang. Rê chuột lên nút bộ để xem số mảnh, chênh lệch giáp và tổng cấp rèn so với giáp đang mặc. Chỉ đổi các mảnh tìm thấy. Bật **Hút đồ quái 8 ô** để kéo đồ mới rơi từ quái mình hạ đến chân. Nếu túi đầy, đồ vẫn nằm dưới đất. **Tự xếp khi nhặt** giữ nguyên thanh nhanh và vị trí đồ khóa. Hai tùy chọn mặc định tắt.

## Khôi phục

Khi có người chơi, server định kỳ lưu và nén world vào `Backups/Live/<tên world>/` trong thư mục chạy server, giữ năm ZIP đã kiểm tra gần nhất. Nếu dữ liệu thay đổi lúc nén, lượt đó có thể bị hủy. Kiểm tra log Live backup OK. Để thử khôi phục, dừng server, sao chép bộ server ra thư mục độc lập, giải nén ZIP vào đó, kiểm tra thư mục theo level-name chứa level.dat, chạy localhost và đối chiếu dữ liệu trước khi dùng thật. Tránh ghi đè bản gốc.


## Cứu đồng đội trong trận boss 3.2.1

Áp dụng cho đợt cuối của tầng có boss khi đi tổ đội Tháp Vọng Tinh. Solo, luyện tập, các đợt quái trước boss và các chế độ khác giữ luật cũ.

- Khi chịu đòn chí mạng, bạn có 60 giây chờ cứu tại chỗ. Đồng đội đến cột sáng trong bán kính 4 ô, giữ phím cúi người (mặc định Shift) liên tục 3 giây, hoặc 2 giây với nghề hỗ trợ hay nhánh Y sư. Nhả phím, ra xa hoặc đổi người cứu sẽ tính lại thời gian giữ. Một người chỉ cứu được một người cùng lúc.
- Hồi sinh được 35% máu và kháng đòn trong 4 giây. Mỗi lần gục có một cửa sổ cứu mới. Hết thời gian, bạn quan sát trận đấu từ trên cao đến khi đội thắng, thua hoặc hết giờ.
- Muốn được tính vượt tầng và nhận thưởng, hãy gây sát thương, cứu thành công hoặc hồi HP thực cho đồng đội bằng chiêu thú trong đợt boss và ở lại đến lúc kết thúc. Đánh quái phụ trong đợt đó cũng được tính. Người chỉ đứng xem, chỉ tự hồi máu hoặc đã rời phòng sẽ không nhận thưởng.
- Nếu cả đội gục và không còn người có thể chiến đấu đang được giữ chỗ, trận kết thúc. Vào lại đúng tầng và chế độ để tiếp tục từ mốc chung đã lưu. Đội không tự vào lại trận.

## Tháp Vọng Tinh 3.2

| Tầng | Đợt, gồm cả đợt cuối | Pha nếu có boss |
|---|---:|---:|
| 1–25 | 3 | 3 |
| 26–50 | 5 | 4 |
| 51–100 | 7 | 5 |
| 101–200 | 10 | 6 |
| 201–300 | 15 | 7 |
| 301–400 | 20 | 8 |
| 401–499 | 25 | 9 |
| 500 trở lên | 30 | 10 |

Mỗi 5 tầng gặp một boss ở đợt cuối. Sát thương không vượt qua ranh giới pha. Boss đổi vòng chiêu theo pha. Vương miện, cánh và các mảnh tinh thể thay đổi theo ba ngưỡng hình thái, từ lam sang vàng rồi đỏ. Tinh anh có một trong bốn đặc tính ngẫu nhiên. Hút máu từ chủng tộc, nội tại và kỹ năng liên kết dùng chung tối đa 3 HP trong 20 tick.

Giữa hai đợt có 3 giây chuyển đợt. HUD báo số đợt đã xong và thời gian tới đợt kế. Mỗi người tự nhận một phúc lợi: hồi tối đa 6 HP, +3 sát thương cận chiến hoặc giảm 20% sát thương từ quái của phòng. Nếu đầy máu thì không rút Hồi máu. Sức mạnh và Kháng đòn chỉ có tác dụng trong tầng đó; lần chuyển đợt tiếp theo thay hiệu ứng cũ, không cộng dồn. Không tác động thuốc, trang bị hoặc chỉ số gốc. Đợt đầu tính một người. Từ đợt sau, số lượng quái và chỉ số dùng số người còn trong đội đã trực tiếp gây sát thương ở đợt trước, tối thiểu một. Không đổi máu boss giữa trận.

Khi xong một đợt, người đã gây sát thương được lưu mốc cá nhân. Mỗi người giữ mốc riêng theo tầng và chế độ, ngoài chế độ luyện tập. Vào lại đúng tầng và chế độ để đi từ mốc thấp nhất trong đội; tiếp tục từ mốc không phát lại hiệu ứng. Nếu một người chưa có mốc, đội chơi từ đầu. Thời gian chiến đấu trước mốc được cộng khi tính thành tích. Thắng tầng sẽ xóa mốc tương ứng. Nếu thua boss, chơi lại từ pha chung đã lưu.

## Cập nhật bằng một lần nhấp đúp trên mỗi máy

Minecraft Java 1.20.1, Forge 47.4.28, Java 17, Windows PowerShell. Giữ nguyên instance riêng của ISEKAI. Dừng server bằng `stop`, đóng Minecraft, sao lưu world và nhân vật trước khi đổi phiên bản.

| Máy | Đặt tệp ở đâu | Cách chạy |
|---|---|---|
| Người chơi | CAP-NHAT-CLIENT.bat | Chọn instance có mods |
| Chủ server | CAP-NHAT-SERVER.bat | Chọn thư mục có CHAY-SERVER.bat |

Chủ máy vừa host vừa chơi chạy cả hai. Bạn chơi cùng chỉ chạy bản client. Mỗi máy cần báo cùng phiên bản trước khi kết nối. Nếu máy chưa có BAT, tải đúng tệp từ [Releases](https://github.com/emtun1110/isekai/releases/latest). Gói cài mới có sẵn BAT. Nếu launcher bỏ qua tệp BAT khi import thì tải tệp riêng. Không chạy trong thư mục Minecraft dùng chung nhiều modpack.

BAT dùng java.exe trong JAVA_HOME hoặc PATH và PowerShell để mở trình cập nhật. Trình cập nhật đọc bản chính thức mới nhất trên GitHub, kiểm tra SHA-256 và thay cả thư mục mods theo đúng gói của mỗi bên. Mod thêm thủ công sẽ chuyển vào ISEKAI-backup-… trong thư mục được chọn. Cấu hình cá nhân, server.properties, whitelist, world, saves, phím tắt và thư viện Forge giữ nguyên. Nếu đổi phiên bản Minecraft hoặc Forge, cài instance mới. Nên để trống ít nhất 1 GB. Khi cần khôi phục, đóng game và chép lại các mục từ bản sao lưu tương ứng. Khôi phục world từ bản sao riêng nếu đã chơi trên phiên bản mới.

## Sổ, linh thú và cửa hàng

- M mở Sổ Dị Giới. Dùng cuộn chuột để đổi trang, nhập tên không dấu để tìm, Esc để quay lại. Hạng Vọng Tinh theo kỷ lục gồm F, E, D, C, B, A, S, SS, SSS ở các mốc 0, 10, 30, 60, 100, 150, 200, 300, 500. Thanh thức ăn Minecraft được giữ trong sinh tồn. U bật HUD phụ, Alt + H chuyển kiểu bảng gốc.
- M → Linh thú → Ẩn / hiện thú đi theo. Nút này thay đổi hiển thị tinh linh. Chế độ kỹ năng và tự động vẫn chọn riêng.
- M → Cửa hàng. Chọn món, nhập 1–64 gói và xem tổng tiền. Từ 5 gói giảm 5%, từ 20 gói giảm 10%, làm tròn tổng lên một xu. Vé không được giảm. Nhấn xác nhận để trả xu. Hàng vào thư, vé cộng vào ví. Chợ Vạn Bảo vẫn dùng giá và quy tắc riêng. Xưởng sao dùng Tinh sa.
- M → VQMM. Chọn ×1, ×5 hoặc ×10 cho vé thường hoặc cao cấp. Chọn dòng ghi xu để trả từ 300 đến 30.000 xu mỗi lượt, không dùng số vé có sẵn. Xem giá và tỷ lệ trước khi bấm xác nhận. Mỗi lượt có kết quả, lịch sử và quà tích lũy riêng.
- Carry On cho phép bê rương phù hợp bằng cách cúi người và nhấp phải với hai tay trống. Inventory Profiles Next hỗ trợ xếp đồ và hồ sơ túi. TrashSlot thêm ô bỏ đồ. Xem Điều khiển để chỉnh phím nếu trùng. Các thư viện kèm theo gồm Balm, Kotlin for Forge và libIPN.
- Tháp Vọng Tinh tăng 20% máu boss ở tầng 5 đến 400 so với 3.0.0, giữ lượng máu cũ sau 400. Mỗi boss trong 500 tầng có tên riêng.


## Xưởng sao và HUD

Mở M, chọn I Ban Mai, II Lam Triều, III Nhật Thực hoặc IV Thiên Đỉnh. Bấm giữa để ghim đồ hay dùng. Gõ tên không dấu, tên phù phép hoặc mã như `trident` để tìm. Mỗi bậc có kiếm, rìu, cung, nỏ, đinh ba, khiên, bốn mảnh giáp, cuốc và cần câu.

| Bậc | Kỷ lục Vân Mây | Tinh sa |
|---|---:|---:|
| Ban Mai | Mở sẵn | 14–20 |
| Lam Triều | 4 | 36–42 |
| Nhật Thực | 8 | 68–74 |
| Thiên Đỉnh | 16 | 120–126 |

Chọn món để xem phù phép và giá rồi xác nhận. Đầy túi thì xem Hộp thư. Để trống một ô túi chính để nhận. Mục Trang bị hiển thị độ bền hiện tại và thông số gốc của đồ xưởng. Để xem phù phép sau khi tự rèn, di chuột lên món trong túi.

## VQMM và Tháp Vọng Tinh

M → VQMM • Rương. Chọn loại vé hoặc rương để xem tỷ lệ cơ bản. Quay theo gói dùng vé hoặc xu ngay sau khi xác nhận trong Sổ. Mỗi lượt quay độc lập. Xem Lịch sử nếu bỏ qua hiệu ứng.

Tầng 5, 15, 25… có cảnh báo mỗi 15 giây khi boss còn sống. Đỏ là vùng nguy hiểm, xanh là an toàn. Di chuyển trước lúc hết ba giây. Tọa độ dưới đây tính từ tâm phòng.

| Dấu ấn | Cách né |
|---|---|
| Địa Mạch | Cách đường X = 0 ít nhất 3 ô |
| Hải Triều | Cách đường Z = 0 ít nhất 3 ô |
| Hỏa Ấn | Ra cách tâm ít nhất 6 ô |
| Hư Không | Ở trong bán kính 10 ô |
| Cát Xoáy | Tránh dải chéo X = Z |
| Đào Vũ | Tránh dải chéo X = −Z |

## Cài đặt và nội dung cũ


Server cho tối đa 5 người, tắt whitelist mặc định. Ai có tài khoản Minecraft Java hợp lệ, bộ mod tương thích và kết nối được tới server đều có thể tham gia. Giữ thiết lập whitelist hiện tại nếu bạn đang giới hạn nhóm chơi.

- Nếu tất cả mất kết nối, đồng hồ phòng tạm dừng và hầm giữ tải tối đa 60 giây server chạy để cả nhóm vào lại. Sau đó lượt đóng. Chủ động bấm Rời hầm sẽ mất quyền nhận thưởng phòng đang đánh. Nếu cả nhóm chủ động rời thì đóng ngay.
- Trong Hầm Sao, server chặn phá và đặt khối thông thường, hạn chế phá địa hình do nổ và quái. Không cất đồ trong hầm.
- Ở Tháp Vân Mây, gia nhập tổ tháp và đánh trúng thủ vệ mỗi tầng. Khi thủ vệ bị hạ, bạn cần có mặt trong phạm vi 48 khối quanh tâm tháp. Sát thương phản đòn từ Gai không được tính ở cả tháp và hầm.
- Đồ đổi điểm, giáp bộ, phần thưởng nhiệm vụ và tháp được lưu trong hộp thư. Để trống ô túi đồ chính để tự nhận. Xem số phần đang chờ trong menu Kỷ nguyên. Server lên lịch lưu khi có thay đổi thưởng hoặc đấu giá, kiểm tra mỗi 1.200 tick. Vẫn dùng stop và sao lưu world trước khi cập nhật.

Minecraft Java 1.20.1 · Forge 47.4.28 · Java 17. Tải [hai gói cài đặt](https://github.com/emtun1110/isekai/releases/tag/v3.8.2). Chủ máy giải nén Server.zip vào thư mục mới và chạy CHAY-SERVER.bat. Mọi người import Client.mrpack vào instance mới. Chọn Host (localhost) hoặc Online (mtunz.ddns.net). Giữ xác thực online và chuyển tiếp TCP 25565 như 2.0.1.

Khi nâng cấp từ 2.0.1, 2.1.0, 2.1.1, 2.2.0, 2.2.1, R2, 2.2.2, 2.3.0 hoặc 3.0.0, đợi hết phiên đấu giá và ra khỏi hầm, gõ stop, sao lưu cả thư mục rồi chép bản sao world vào server mới trước khi chạy. Giữ ops.json, whitelist.json và các thiết lập riêng nếu có. Để quay lại, dùng bản sao lưu cũ. Không chép JAR 2.0.0 vào gói mới.

## HUD 3.1

Nâng đồng bộ hai gói. Giữ nguyên tài khoản, chế độ xác thực, thư mục world đầy đủ gồm cả data, playerdata, dimensions, level.dat và serverconfig. Đảm bảo level-name đúng thư mục đã sao chép. Không ghi đè trực tiếp lên server cũ.

- M mở Sổ Dị Giới. Gõ tìm không dấu. Nhấn chuột giữa vào nút cố định hoặc nút kỹ năng, raid, sân chơi có mã ổn định để ghim hoặc bỏ ghim. Vạch vàng đánh dấu mục đã ghim. Lịch sử lưu tối đa 24 mẫu lệnh trên máy, không lưu tên hoặc tin nhắn đã nhập. Một số bảng chi tiết vẫn mở trong chat.
- Thanh trên cho biết nghề, cấp, HP, MP, cấp XP Minecraft và điểm kỹ năng. Rời chuột khỏi nút để xem ví và tình trạng phiên đấu giá. Mở Nhân vật để xem hiệu ứng. Thư gồm số phần thưởng và quà đấu giá chờ nhận. Để trống ô để nhận tự động.
- B mở kho. Chọn Rút ô và nhập số từ 1, tay chính phải trống. Rương và túi tối đa 27, thư 9, kho bang 9–54 theo nâng cấp và quyền. Nút gửi đồ riêng vẫn dùng lệnh cũ với số 0. Từ chối nhập 0 khi rút.
- K, P, J, G lần lượt mở kỹ năng, đội, nhiệm vụ và bang. U bật HUD. Tùy chỉnh → Kéo vị trí HUD → Esc lưu vị trí tương đối. Kéo lại một lần để chuyển vị trí cũ sang cách lưu mới. Chế độ Hiệu ứng có vòng hồi chiêu.
- Trong Hầm Sao, thanh trên cùng hiện giây, phòng, số quái gần và tỷ lệ máu của mục tiêu có máu tối đa lớn nhất. Trong Tháp, theo dõi thời gian và cảnh báo tăng tốc hoặc hồi máu tùy loại thủ vệ. Raid Khế Ước có ưu tiên khi hai thanh cùng hoạt động.
- Yêu cầu /trigger i2 được xét mỗi 2 tick, tương đương 100 ms tại 20 TPS, chưa kể ping. Nhịp đếm giờ và thưởng vẫn là 20 tick. Server xác thực giao dịch khi xử lý. Kiểm tra giá trước khi trả thêm.

### Phím và điều hướng

Dùng ← → ↑ ↓ chọn ô, Enter mở mục hoặc xem lại lệnh, Ctrl + Enter xác nhận. Chuột phải hoặc Esc quay lại trang trước. Dấu × đóng menu và nhớ trang trong phiên chơi. Khi khung GUI rộng từ 480 và cao từ 220 có thanh điều hướng bên trái. Từ 600 có thêm hồ sơ với mô hình nhân vật hướng theo chuột. Giảm GUI Scale nếu thiếu chỗ. Trang Trang bị hiển thị giáp đang mặc. Bấm M → Hộp thư để xem từng loại quà. Dòng xanh lục hiển thị thông tin.

### Chiến đấu trong Hầm Sao và tổ Tháp

| Phím mặc định | Tác dụng |
|---|---|
| N | Lướt theo hướng nhìn, tốn 35 thể lực, né 6 tick |
| L | Đỡ trong 9 tick, tốn 25 thể lực, đỡ thành công tăng 30 nộ và gây suy yếu |
| O | Dùng 100 nộ để tăng sức mạnh và kháng sát thương trong 8 giây |
| Y | Tốn 20 MP để hồi tối đa 6 HP cho đồng đội bị thương trong 8 ô, hồi chiêu 6 giây |

Có thể đổi phím trong Controls → Isekai 2.3 hoặc dùng M → Kỹ năng. Né và đỡ áp dụng với đòn của quái hầm và thủ vệ, vẫn cần tránh phép diện rộng. Thể lực hồi 12 mỗi giây. Đánh liên tiếp trong 2,5 giây tăng 4% sát thương mỗi bước, tối đa 16%. Đòn thứ năm làm chậm và suy yếu. Đỡ thành công hoặc thực sự chữa lành cho đồng đội đã góp sức cũng được ghi nhận. Chỉ số chiến đấu tạm thời đặt lại khi đăng xuất.

## Hầm Sao 2.0

1. M → Hầm Sao. Người mở chọn Thường, Khó, Ác mộng, Thần thoại hoặc Vô tận tại Overworld. Mọi người bấm Sẵn sàng, đứng trong 8 ô quanh người mở. Một lượt chung cho 1–5 người. Chọn Normal hoặc Hard.
2. Đi qua 5 phòng trong 30 mẫu, không trùng trong cùng chuỗi. Mỗi phòng có 180 giây để hạ toàn bộ quái. Máu thủ vệ tăng theo số người ở đầu phòng và độ khó. Sau 90 giây, thủ vệ còn sống gọi thêm viện binh.
3. Khi thấy cảnh báo đỏ, chạy cách thủ vệ hơn 5 ô trong 3 giây. Hỏa Long Cổ Đại gây khô héo, Nữ Hoàng Băng Giá làm chậm, Ma Vương Hư Không gây tối và tàng hình, Thần Thủ Hộ được kháng sát thương, Chúa Tể Tận Thế tăng tốc và tăng sát thương. Các thủ vệ dùng thực thể Minecraft hiện có.
4. Sau khi dọn phòng, có 18 giây ở trại. Chọn một trong các phúc lợi hồi máu, sức mạnh, giáp ảo, thương nhân, rương may rủi hoặc giải câu đố chọn ấn. Mua 3 táo vàng giá 5 Tinh sa. Rương có cơ hội cho kim cương. Chọn đúng ấn được 2 Tinh sa. Đọc gợi ý trong chat.
5. Mỗi người đủ điều kiện nhận 3 / 5 / 7 / 9 Tinh sa theo bốn mức đầu và thêm một mảnh giáp ở phòng 5. Vô tận lặp lại sau phòng 5, mỗi chuỗi tăng 1 Tinh sa mỗi phòng đến tối đa 13 và tăng độ khó tới 20 lần. Đóng góp được tính riêng từng phòng. Dùng Rời Hầm Sao để rút về, mất thưởng phòng đang đánh.

## Đấu giá

Mở M → Đấu giá. Màn hình xác nhận ghi phiên và tổng giá đặt. Nếu giá hoặc phiên thay đổi, chọn lại. Lệnh /trigger i2 set 51 chỉ dẫn đến menu. Nhật ký hiển thị tối đa 8 lần đặt gần nhất của phiên hiện hành, đặt lại khi khởi động lại server. Mỗi lượt trả thêm 5 tinh sa. Giá dẫn đầu được tạm giữ, tự tăng giá chỉ trừ phần chênh lệch. Khi bị vượt giá, bạn nhận lại toàn bộ tiền giữ kể cả khi offline. Sau 60 giây server chạy, người thắng nhận 1 khối ngọc lục bảo. Nếu đang offline hoặc đầy túi, phần thưởng đợi đến khi bạn online và có ô trống.

## Giáp bộ, nghề và linh thú

- Giáp bộ (70) đổi một mảnh lấy một món tự chọn. Mặc 2/4 món Hỏa Vũ nhận Kháng lửa/Sức mạnh II. Sương Lam cho Thở nước/Hồi phục II. Mốc 4 giữ cả hai hiệu ứng. Có thể phối 2+2. Đợi tối đa vài giây khi thay đồ.
- Cây tiến hóa (80) đọc nghề gốc đã chọn ở M. Sau 1 phòng, chọn A hoặc B với 8 tinh sa. Sau 3 phòng, nâng bậc II với 18 tinh sa. Đặt lại nhánh mất điểm đã chi. Các nhánh bổ sung cho 18 chuyên môn hiện có.
- Chiến binh chọn sức mạnh hoặc kháng sát thương. Pháp sư chọn kháng lửa hoặc đào nhanh, bậc II thêm kháng sát thương. Sát thủ chọn tàng hình hoặc tốc độ, bậc II thêm nhảy cao. Cung thủ chọn nhìn đêm hoặc nhảy cao, bậc II thêm tốc độ. Hỗ trợ chọn hồi phục hoặc kháng sát thương, bậc II áp dụng cho người chơi trong 10 khối. Triệu hồi sư tăng sức mạnh hoặc hồi phục cho sói đã thuần trong 12 khối, bậc II hồi phục cho chủ.
- Phả hệ linh thú (90) dùng sau khi ấp linh thú. Lập hai dòng A/B với 6 tinh sa. Lai tốn 5, mỗi gen được chọn độc lập từ một trong hai dòng. Con có một gen vận động và một gen sinh tồn, tự cấp hiệu ứng cho nhân vật. Lai lại thay con cũ. Giữ con tốt bằng cách cho thay dòng A trước khi lai tiếp. Đổi dòng B tốn 4. Phả hệ lưu theo nhân vật, không sửa dữ liệu sói Minecraft.

## Build

Dùng Java 17 và ISEKAI_LIBRARIES như hướng dẫn trong v2/README.md. Chạy python3 v2/build.py không tham số, rồi python3 v2/verify.py. Chép JAR từ output/V2 sang v2. Chạy pack21.py từ thư mục chứa hai gói phát hành 2.0.1 để giữ cấu hình host và danh sách server.

Cần rpgleveling-1.3.2.jar trong thư mục mods cạnh libraries. Sau khi build, dùng bash v2/tests/run.sh để kiểm tra GUI. output/probe.jar chỉ dành cho server thử riêng trên bản sao có người chơi mẫu Check222 với 337 Tinh sa. Không phát hành JAR thử.
