# LifeRPG Android (v1 MVP)

Ứng dụng game Android **Life-RPG phát triển nhân vật theo thói quen** (Kotlin + Jetpack Compose + Room DB + Step Counter), xây dựng theo đúng bản thiết kế GDD.

## Tính năng đã có trong v1
- **Tạo nhân vật Nam/Nữ:** Nhập tên, quay chỉ số `STR / CHA / INT` ngẫu nhiên `1–20` (chế độ **Cân bằng** tổng `25–40` tối đa 3 lượt roll, hoặc **Thuần ngẫu nhiên** `3–60`).
- **Bộ đếm bước chân thực tế (`Sensor.TYPE_STEP_COUNTER`):** Tự xin quyền `ACTIVITY_RECOGNITION` (Android 10+), tự động tính số bước trong ngày theo mốc `2.000 / 5.000 / 8.000 / 10.000` (có trần 10.000 bước/ngày). Kèm nút `+1.000 bước (Test)` để thử nhanh trên máy ảo Emulator không có cảm biến.
- **Check-in Ngủ & Ăn đúng giờ:** Đi ngủ trước 23:00, thức dậy đúng giờ (+5 CHA bonus đủ 2 đầu), 3 bữa Sáng/Trưa/Tối (+bonus đủ 3 bữa).
- **Công thức Lên cấp & Stat EXP:** `10 Stat EXP = +1 điểm chỉ số`, lên cấp theo `round(100 * L^1.45)`, nhận `+2 Điểm Tiềm năng` tự do mỗi cấp.
- **Ngoại hình 5 lớp bằng Jetpack Compose Canvas:** Tự động tiến hóa qua 4 giai đoạn (`1–25`, `26–75`, `76–150`, `151+`) cho cả Nam và Nữ, kèm biểu cảm uể oải tạm thời nếu hôm trước bỏ ngủ & ăn.
- **Hệ thống Streak hai tầng & Mốc chốt ngày 04:00 sáng:** Đạt `2/3` nhóm thói quen/ngày để tăng chuỗi, hệ số thưởng `×1.0 → ×1.5`, Thẻ Đóng băng (tối đa 2 thẻ), Soft Reset không trừ chỉ số.
- **Chừa sẵn Module Trí tuệ (Giai đoạn 2):** Có nút demo Focus 25p để test trước phần tiến hóa Trí tuệ.

## Cách mở và chạy trên Android Studio
1. Giải nén `LifeRPG_Android_v1.zip`.
2. Mở **Android Studio** (khuyên dùng Ladybug / Meerkat trở lên) → chọn **Open** → trỏ tới thư mục `LifeRPG_Android_v1`.
3. Chờ Gradle Sync tải thư viện (yêu cầu JDK 17 và kết nối Internet lần đầu).
4. Cắm điện thoại Android (Android 8.0+ / API 26+) hoặc mở Emulator → bấm **Run ▶**.
5. Khi mở app lần đầu trên máy thật, chọn **Cho phép (Allow)** quyền *Hoạt động thể chất (Physical activity)* để bật cảm biến đếm bước chân.
