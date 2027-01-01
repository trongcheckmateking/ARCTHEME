# Kiểm tra Arc Studio 4.8 trên Android

Ngày 31/12/2026 · Gói `vn.luuly.arcplus` · Mã phiên bản 48

## Có thể thử ngay

Mở **Widget → Thú cưng → Chuyển động và widget khác**. Đánh dấu các thẻ muốn dùng và nhấn **Lưu**. Ghim widget của Arc. Hai thẻ Pin và Đồng hồ bật mặc định. Bốn lựa chọn còn lại là Hôm nay, Lịch, Đếm ngược và Bộ nhớ máy.

Chạm bé để vuốt ve hoặc đánh thức. Chạm vùng dữ liệu để sử dụng chức năng của widget. Chạm giờ trong thẻ Pin để cập nhật. Hãy giữ bản cài hiện tại nếu đã ở phiên bản 4.8.

## Phạm vi phục hồi

Mã nguồn dựng lại từ bản 4.7 và các tài nguyên cùng hành vi của bản 4.8 đã phát hành. Gói mã nguồn có cả 60 WebP động trong `graphics.arc`, bố cục, bộ lọc, 144 kiểu mới và các bài kiểm tra. Ảnh được giữ trong tệp tài nguyên khi giải nén mã nguồn. Chỉ chạy bước dựng trên máy phát triển. Thiết bị dùng ứng dụng chỉ cần APK.

- Bản phát hành trong Git của trang Arc có commit `6ae6dd03094643f506c4d69a1b03888b9e886896` và đường dẫn `dist/releases/Arc-Studio-4.8.apk`.
- Tệp phát hành có 25.793.823 byte. SHA-256 là `50a8006caf24a30ebbba9726a88a071d5af9a0d7a6ef2150edcb64211c152dd9`.
- Chứng thư ký có SHA-256 là `418f59fcacc7b44d30b6031bb42df4931deedd2001eb43d46b7f16f94866fe86`.
- So sánh nội dung giải nén của APK dựng sạch và APK phát hành cho thấy 3.238 trong 3.239 mục trùng từng byte, gồm manifest và toàn bộ tài nguyên. Riêng `classes.dex` khác 8 byte về kích thước. So sánh độc lập các lệnh của 6.564 thân hàm, các bảng xử lý ngoại lệ, quyền truy cập và 14.602 chuỗi cho kết quả trùng nhau. APK dựng lại có mã băm toàn tệp khác. Không dùng nó thay tệp đã phát hành.
- Khóa ký phát hành không nằm trong mã nguồn. Bản tự dựng bằng khóa phát triển có chữ ký riêng.

## Kết quả trên môi trường mô phỏng

Robolectric ở API 37, chế độ đồ họa native. Chạy bốn nhóm trong tiến trình riêng, tổng cộng **103/103 bài đạt**.

| Nhóm | Số bài đạt | Nội dung chính |
|---|---:|---|
| Hoạt ảnh và trang chủ | 19 | Thử chuyển động, phản ứng, chọn và lưu widget, bộ sưu tập, kết xuất web |
| Chủ đề và riêng tư | 18 | 976 kiểu, 20.828 lượt vẽ cho 127 vị trí ứng dụng trên 164 bộ, 164 trường hợp tự ghép, xuất gói, bảo vệ ảnh |
| Tùy chỉnh và tiện ích | 46 | Đồng hồ, widget, màu, nhóm, yêu thích, bộ chọn logo và màn hình nhỏ |
| Luồng sử dụng | 20 | Thư viện, biểu tượng điện thoại, chỉnh icon, xuất, áp dụng và ghim |

Hai bài kiểm tra hình ảnh riêng cũng đạt. Đã giải mã 1.128 khung hình trong 60 hoạt ảnh của bốn loài, năm trạng thái và ba mức phụ kiện. Thử hiển thị sáu vị trí thú cưng ở ba độ rộng. Kiểm tra thêm 164 mã gói và bảng tài nguyên bằng aapt.

### Những trường hợp dễ gặp

- Cùng một widget Pin nhận dữ liệu mẫu lần lượt là 73% đang sạc, 15% khi rút sạc rồi 16%. Hình chuyển từ hoạt ảnh sang ảnh tĩnh rồi trở lại hoạt ảnh. Kiểm tra riêng trạng thái sạc, pin yếu và ưu tiên phản ứng khi vuốt ve.
- Chọn thỏ, đổi tên, bật Hôm nay, tắt chuyển động, lưu rồi mở lại. Hai lựa chọn vẫn được giữ. Chế độ tiết kiệm pin chặn hoạt ảnh khi vẽ lại.
- Dữ liệu giả lập của nguồn 3.4 chỉ có PNG ở thư mục drawable. Bài thử hỗn hợp riêng dùng thêm 60 WebP mới và yêu cầu Arc bỏ qua toàn bộ thư mục này. Không thay đổi logic quyền riêng tư của ứng dụng để phục vụ bài thử.
- Trang chủ tải ảnh trong vùng nhìn. Bài thử kiểm tra thẻ Mũ phi hành gia ở đầu danh sách 4.8 và thẻ Sticker nằm ngoài vùng nhìn.

## Chạy lại

Sau khi chuẩn bị công cụ như hướng dẫn trong README, đặt biến SDK trỏ đến thư mục công cụ rồi chạy từ thư mục gốc.

```sh
bash build.sh
bash tests/verify-release.sh
python3 tests/verify-packs.py
bash tests/regression.sh
bash tests/demo/render.sh
bash tests/demo/video.sh
```

Hai lệnh cuối dùng tài nguyên Android dựng video dọc. Cần FFmpeg với libx264 và ffprobe. Video dài 16,2 giây gồm sáu cảnh dựng với số liệu mẫu và vòng sáng minh họa thao tác chạm. Có thể đặt biến APK để thử các tài nguyên từ tệp cài đặt 4.8 đã phát hành. Kịch bản giữ lại các khung hình trong `checks/companion/frames`.

## Phần cần kiểm tra trên realme GT 8 Pro

Thử trên launcher gốc của ROM nội địa 17.0.2.300. Ghim Pin và Đồng hồ, chạm vào bé rồi chạm vùng số liệu. Kiểm tra lại sau khi khóa và mở màn hình, cắm sạc, bật tiết kiệm pin và thay đổi kích cỡ widget. Launcher có thể trì hoãn cập nhật hoặc hiển thị ảnh tĩnh. Môi trường thử nghiệm chưa xác nhận được độ mượt, mức tiêu thụ pin hay thời điểm làm mới thực tế trên ROM này.
