# ISEKAI 1.1.2 Beta 6.3 • Nhịp chiến trận

Minecraft 1.20.1, Forge 47.4.28, Java 17. [Tải bản thử nghiệm](https://github.com/emtun1110/isekai/releases/tag/v1.1.2-beta.6.3).

## Chơi ngay

Mở **K** và di chuột lên kỹ năng. Đọc kỹ tầm chiêu, nguyên tố, gợi ý phối hợp và hiệu ứng kết chuỗi. Biểu tượng bột quỷ lửa ở hàng trên nhắc lại luật. Z, X, C, V và R là các phím mặc định.

- **Liên chiêu cá nhân** dùng thành công ba ô khác nhau trong Z X C V, mỗi lần cách nhau tối đa 80 tick (4 giây ở 20 TPS). Dùng lại một ô đã có trong chuỗi sẽ bắt đầu chuỗi mới từ ô đó. HUD tạm thay tên nghề bằng tiến độ. Hiệu ứng phụ thuộc nhánh của chiêu thứ ba. Ví dụ Kiếm sĩ kết bằng chiêu nhánh Kiếm sĩ có thể quét 5 mục tiêu. Kết bằng nhánh Kỵ sĩ cho đồng đội gần kháng sát thương 4 giây. Đòn phối hợp nguyên tố vốn có thể đánh 8 mục tiêu.
- **Tuyệt kỹ R** yêu cầu chuyên môn, cấp 100, 45 MP. Tụ lực 20 tick trong bán kính 2 ô. Di chuyển ra ngoài, đổi chiều không gian, rời phòng hoặc dùng `/khue ngat` để hủy. Khi tung chiêu, hệ thống kiểm tra lại điều kiện và mục tiêu rồi mới trừ mana và tính hồi chiêu. R không tích chuỗi.
- **Phối hợp tổ đội** dùng hai nguyên tố tương thích liên tiếp trên cùng mục tiêu trong 3 giây, đứng trong 32 ô cùng phòng. Hồi 12 giây cho từng cặp. Mới có Nhật thực (sáng + tối, hồi 4 HP), Sốc nhiệt (băng + lửa, nhân lực 1,45), Phong nhận (gió + dao, suy yếu II 4 giây) và Dây ngân (nhạc + cung, hồi 6 MP). Các hiệu ứng hồi áp dụng cho đồng đội gần, kể cả người thi triển.
- **Hoạt ảnh** dùng động tác cận chiến Better Combat và quỹ đạo hạt theo sáu nhóm nghề. Khi kết chuỗi có thêm vệt sáng. Dùng `/khue fps` để giảm hiệu ứng. Cảnh báo boss vẫn hiện.

### Hiệu ứng kết chuỗi theo nhánh

| Nghề gốc | Nhánh 1 | Nhánh 2 | Nhánh 3 |
|---|---|---|---|
| Chiến binh | Kiếm sĩ quét 5 | Cuồng chiến hồi 4 HP khi gây mất máu | Kỵ sĩ kháng cho đội 4 giây |
| Pháp sư | Hỏa thiêu 9 giây | Băng gây suy yếu 5 giây | Không gian hất lên |
| Sát thủ | Ảnh vệ thêm 40% lực | Độc sư làm chậm 5 giây | Song đao thêm 35% lực |
| Cung thủ | Xạ thủ thêm 50% lực từ 10 ô | Thợ săn đánh dấu 8 giây | Ma cung hồi 12 MP |
| Hỗ trợ | Mục sư thêm 5 HP | Nhạc sĩ thêm 8 MP | Kết giới sư cho hấp thụ 6 giây |
| Triệu hồi sư | Tử linh gây suy yếu II 6 giây | Khế ước hồi 5 HP khi gây mất máu | Tinh linh làm chậm 3 giây |

## Đọc đòn boss

Xem gợi ý ở menu Raid. Vùng có lửa là vùng nguy hiểm. Theo dõi dòng NÉ NGAY hoặc AN TOÀN và đồng hồ đếm ngược. Vị trí tính theo X/Z khi đòn nổ, nhảy lên tại chỗ vẫn trúng. Boss báo trước 3 giây, theo nhịp 16 giây, dưới 35% HP chuyển sang nhịp 8 giây. Đòn mới gây sát thương cơ bản 4/6/8/10 theo độ khó.

| Raid | Cách né |
|---|---|
| 1 Lôi Thần | Rời hai trục giữa, chạy chéo về góc |
| 2 Huyết Nguyệt | Đứng sát tâm hoặc ngoài vành 5,5 ô. Boss hút máu nếu trúng |
| 3 Hỏa Long | Đổi X khỏi dải lửa đã đánh dấu |
| 4 Rừng Linh Hồn | Rời vòng rễ bán kính 3 ô |
| 5 Dưới biển | Né dải nước ở giữa theo Z |
| 6 Thời Gian | Đổi phía khỏi đường chéo đang sáng |
| 7 Thiên Giới | Tụ về tâm trong 3,5 ô |
| 8 Ma Vương | Ra ngoài tâm hơn 4 ô. Đòn này tạm dừng khi giữ cổng bóng tối |
| 9 Thủ Mây Đào | Giữ cơ chế thủ cổng 5 đợt |
| 10 Phân thân | Né cả vị trí đánh dấu và điểm đối xứng qua tâm |
| 11 Thủ lĩnh bang | Đổi nửa sân theo X, tránh đứng ngay trục giữa |

Cuối trận, xem chat để biết thời gian, người dẫn đầu và bảng thống kê của những người còn trong phòng. ST tính sát thương trực tiếp lên quái trong phòng qua sự kiện Forge, DPS chia theo thời gian trận. Hồi máu tính lượng HP thực hồi từ kỹ năng trực tiếp, gồm tự hồi. Chịu đòn tính sát thương nhận. Né tính các lần đứng ngoài vùng khi đòn nổ. Combo tính lượt thi triển kết chuỗi hoặc phối hợp. Số liệu không thay công thức thưởng.

## Cài đặt và nâng world

1. Tất cả rời Tháp, Raid, minigame và hoàn tất giao dịch. Chạy `save-all flush` rồi `stop`. Đợi lưu xong, sao lưu toàn bộ server và hồ sơ client 6.2.
2. Giải nén ZIP **cùng chế độ cũ** vào thư mục mới. Local chỉ cho máy host. Team dành cho nhóm Tailscale tin cậy. Không mở công khai hai chế độ tắt xác thực này. Online yêu cầu xác thực Minecraft.
3. Chép **bản sao** nguyên thư mục world, gồm playerdata, data, dimensions, serverconfig và level.dat. Giữ level-name, chế độ xác thực, tài khoản, tên và UUID. Chuyển cấu hình, whitelist, ops, danh sách cấm và friends.properties nếu dùng. Giữ mods, SHA256.txt và CHAY-SERVER.bat của gói 6.3.
4. Nhập Client.mrpack vào hồ sơ Prism mới. Nếu chơi đơn, sao chép world trong saves. Không cài hai JAR Isekai. Chỉ chấp nhận EULA khi bạn đồng ý. Chờ Done và WARM total.
5. Kiểm tra vị trí, đồ, tiền, Sao, nghề, kỹ năng, bang, kho và hợp đồng trước khi chuyển hẳn. Nếu cần quay lại, dùng trọn bản sao cũ với 6.2. Không mở world đã nâng bằng JAR cũ.

Giữ khóa lưu pact6 và isekai_pact6. Các chuỗi đang đánh, tụ lực, vùng cảnh báo và bảng điểm chỉ tồn tại trong bộ nhớ. Giữ quy tắc lưu của các bản trước. [Hướng dẫn 6.2](CHOI-BETA62.md) · [Hướng dẫn 6.1](CHOI-BETA61.md).
