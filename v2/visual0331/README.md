# ISEKAI 0.3.31 — ứng viên thử nghiệm chiến đấu (nền chính xác 0.3.30)
Đây là bản dựng nội bộ, chưa phải bản phát hành hoặc BAT. Cả client/server phải cài cùng JAR; Minecraft Java 1.20.1, Forge 47.4.28, Java 17. Không thay file trên máy chủ đang chạy; dùng bản sao world và giữ nguyên bộ client/server cũ. Không có chuyển sinh.

- 17 nhóm G với thân phận, chiêu theo vũ khí và hiệu ứng động riêng; giữ nguyên cấu trúc ID trang bị, tiến độ và affix. Cơ chế được rà lại theo bảng GEAR-IDENTITY-0331.md.
- Trượng: 5 họ phép, LMB/RMB khác nhau, hồi phục chung chặn spam xen kẽ, phép phụ tiêu mana; G độc lập, loại bỏ chém thường khi cầm trượng. Xem STAFF-SPELL-0331.md.
- 36 âm thanh chiến đấu + 15 âm bật cung, các tệp gốc tự tạo. Âm phản hồi nghề và bóng tối chỉ phát cho người thi triển, giữ âm mặc định cho chủ đề nhạc và cảnh báo boss.
- Giáp/cánh: 232 texture chỉnh màu, đường viền, ánh sáng và hình lớp lông; giữ alpha mask/UV. Model chuyển động thêm.
- Boss: phát hiện kẹt, báo trước điểm thoát, xác nhận lại mặt sàn, va chạm và khoảng cách, không gây sát thương chuyển vị trí. Đòn có báo tăng nhẹ ở tầng về sau, không đổi giới hạn đòn thường. Hoạt ảnh bổ sung ở client.
- Cây: 400 nút, bốn nhánh riêng, 30 glyph, 28 số liệu Khởi Nguyên có điều kiện.
- Giới hạn mesh 540/240/0 trên mỗi khung theo cấu hình, không đổi ngân sách packet/hạt. Kiểm tra CPU riêng không tương đương FPS thực tế.

## Dựng lại từ nguồn
`python v2/visual0331/build.py <official-0.3.30.jar> <server-dir> <client-dir> <ecj.jar> <new-output-dir> <external-deps-dir>`
Base sha256: 4856e5a7a82703c82737b380d8896476767579ed393a002eccc1bf70878d3e18. Dùng bộ Forge client/server 47.4.28 đã cài, JDK17 và deps chính thức theo `v2/gear0328/dependencies.json`. Script chỉ thay các lớp trong sources.txt, tài nguyên đã xác minh và hai mixin. Không chạy updater hay phát hành.

## QA
Kiểm tra độc lập: CinematicIdentity0331Check, CombatVisualBudget0331Check, StaffSpellCheck, GearIdentity0331Check, GearBalance0331Check, BossRecovery0331Check, BossPose0331Check, SkillTreeSummaryLayoutCheck, PlayerCombatAudio0331Check, GearArmorDetailsCheck và CelestialWingFitCheck.
`python v2/tests/combat-audio.py <base.jar> <candidate.jar>`; `python v2/tests/wearable-visual-0331.py <base.jar> <candidate.jar>`.
`qa.py` tạo JAR riêng có fixture; tuyệt đối không phát hành JAR đó. Chạy fixture trên máy chủ loopback disposable (không yêu cầu server thật).
Kiểm tra đồ họa Minecraft thật, nghe trực tiếp ở client, chơi nhiều người và đo FPS thực tế chưa được chứng minh; không đánh đồng với kiểm thử logic/mesh/PCM.
