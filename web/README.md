# Arc Studio 5.1 trên web

[Tải ZIP đã đóng gói](https://github.com/trongcheckmateking/ARCTHEME/releases/download/v5.1/Arc-Studio-5.1-Web-r2.zip) và giải nén. Từ thư mục có `index.html`, chạy `python3 -m http.server 8080 --bind 127.0.0.1`. Mở [12 chủ đề mới](http://127.0.0.1:8080/#moi) hoặc [Mew](http://127.0.0.1:8080/#mew) trên cùng máy.

## Dựng từ kho mã

Dùng Bash, sha256sum, unzip và Node.js 22 trở lên. Chạy từ thư mục gốc của dự án.

```sh
cd web
bash prepare.sh
python3 -m http.server 8080 --bind 127.0.0.1 --directory dist
```

- `prepare.sh` kiểm tra mã SHA-256 rồi giải nén phông, logo, nền, hình mẫu và hoạt ảnh từ `assets` vào `dist`. Tên mỗi gói styles chỉ khoảng mã phối màu trong đó.
- `verify-release.mjs` kiểm tra 176 chủ đề, 1.048 kiểu, 1.431 logo, 17 widget, cách giữ bản chỉnh và các trạng thái pin.
- `dist/arc.js` xử lý tìm kiếm, chỉnh nhóm, so sánh và lưu bản phối. `dist/gauge.js` vẽ pin, `mew.js` xử lý chuyển động, `pet.js` và `widgets.js` dựng các widget.
- Để cập nhật ảnh từ Android, sau khi dựng APK chạy `bash tests/run.sh vn.luuly.arcplus.WebSpec` từ gốc. Dữ liệu mới ở `checks/web`. Đặt `ARC_WEB=all` khi cần dựng lại tất cả phối màu. Giữ mã và thứ tự các chủ đề đã phát hành.

## Cách thử

Chọn Sắc Việt, Bông mềm hoặc Kính màu. Mở một bộ, chạm **So sánh** rồi kéo trên icon. Khi chỉnh nhóm, chọn hai app và thử chuyển qua lại. Trong **Mew**, thay đổi mức pin và trạng thái sạc để xem hiệu ứng.

Web lưu lựa chọn trong trình duyệt. Pin và các dữ liệu widget được mô phỏng. Tạo gói cá nhân, dùng dữ liệu máy, ghim icon và vận hành Mew trên màn hình điện thoại cần bản Android. Nút tải APK dẫn tới GitHub Releases. Tài nguyên đi kèm có thông tin bản quyền trong thư mục dist.

## Bản web r2

Bản web r2 thêm cả 12 chủ đề mới vào danh sách nền của widget Thú cưng và đọc số bộ từ kho chủ đề. Widget Hộp thư dùng cùng số lượng khi hiện thư mẫu. Tải ZIP có tên kết thúc bằng `-Web-r2.zip` để chạy bản này. Bản Android vẫn là 5.1.
