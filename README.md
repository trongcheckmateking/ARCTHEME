# ARCTHEME

**Arc Studio 5.1** · Tùy biến icon, widget và thú cưng trên Android 10 trở lên. Dùng chung với launcher và hình nền hiện tại.

[Tải APK 5.1](https://github.com/trongcheckmateking/ARCTHEME/releases/download/v5.1/Arc-Studio-5.1.apk) · [Hướng dẫn đầy đủ](GUIDE.md) · [Video 8 mẫu pin của 5.0](docs/media/Arc-5.0-Pin.mp4) · [Kiểm thử](docs/QA-5.1.md)

### Mới trong 5.1

Chọn **Khám phá → Mới** để xem 12 chủ đề. Mở **Tùy chỉnh → So sánh** để kéo vạch phân cách trên một icon. Dùng mũi tên để đổi ứng dụng mà vẫn giữ vị trí vạch chia. Trong **Mew**, thử Dấu chân, Trà sữa, Hoa sen hoặc Mặt trăng.

<img src="docs/media/Arc-5.1.png" width="660" alt="Ảnh từ bộ vẽ Android gồm 12 chủ đề Sắc Việt, Bông mềm và Kính màu">

[Tải bản web chạy riêng](https://github.com/trongcheckmateking/ARCTHEME/releases/download/v5.1/Arc-Studio-5.1-Web-r2.zip) · [Mã web và hướng dẫn](web/README.md)

<table>
<tr>
<td width="32%"><img src="docs/media/Arc-5.0-Mew.png" alt="Màn hình chỉnh Mew và pin động trong Arc Studio 5.0" width="255"></td>
<td valign="top">

### Dùng thử

1. Tải **Arc-Studio-5.1.apk**. Nếu đang dùng bản phát hành 5.0, chọn **Cập nhật** để giữ dữ liệu.
2. Vào **Khám phá** để chọn trong 176 chủ đề với 1.048 kiểu. Mở **Studio** để tùy chỉnh từng icon hoặc chọn theo nhóm.
3. Chọn **Mew → Thử pin động**. Thử kéo mức pin, chọn màu, đổi trạng thái sạc và chạm vào bé.
4. Bật **Tự đổi** để hiện thẻ khi sạc hoặc pin yếu. Khi đủ pin và đã rút sạc, bé đi dạo.
5. Vào **Cá nhân** để lưu ba bản phối và đổi lại bất cứ lúc nào.

**Muốn dùng trên màn hình chính?** Chọn widget Mew 4 × 1. Chế độ này hoạt động khi chưa cấp quyền hiển thị nổi.

</td>
</tr>
</table>

### Tùy chỉnh trên điện thoại

- Chọn **Đi dạo** để thêm bạn đồng hành, hẹn giờ ngủ, chọn tính cách, đường đi và phụ kiện. Chạm bốn lần liên tiếp để thử phản ứng dỗi, rồi vuốt qua lại để dỗ.
- Với chế độ nổi, chọn **Mở quyền hiển thị nổi**, cấp quyền, quay lại Arc rồi chọn **Bật Mew**. Nhấn giữ bé để tắt.
- Biểu tượng pin hệ thống vẫn giữ nguyên. Thẻ nổi dùng mức pin thật. Widget Pin hiển thị ảnh theo lần cập nhật gần nhất.
- Dùng **Studio → Áp dụng** để tạo gói icon hoặc dùng Live Icon. Khả năng nhận gói và ghim lối tắt phụ thuộc launcher. Arc mặc định giữ ảnh icon trong bộ nhớ riêng.

### Dành cho người phát triển

| Thư mục hoặc tệp | Nội dung |
| --- | --- |
| [arcplus](src/main/java/vn/luuly/arcplus) | Studio, kho chủ đề, bộ vẽ icon, xuất gói và Live Icon |
| [arcwidgets](src/main/java/vn/luuly/arcwidgets) | Widget, Mew, hiệu ứng pin, tương tác và lịch ngủ |
| [app](app) và [template](template) | Ứng dụng Android và mẫu gói icon |
| [web](web) | Mã nguồn bản xem thử, ảnh mẫu, phông chữ, hoạt ảnh và kiểm tra trên Node.js |
| [tests](tests) | Bài kiểm thử JUnit, Robolectric và kiểm tra APK |
| [docs](docs) | Lịch sử kiểm thử, ghi chú dự án và hình xem trước |

Dùng JDK 21, Python 3, Bash, zip, OpenSSL, Android SDK Platform 36 và Build Tools 36. Đặt biến `SDK` trỏ đến thư mục có `android-36/android.jar` và thư mục `android-16/` chứa Build Tools theo cấu trúc trong [hướng dẫn](GUIDE.md).

```sh
export SDK=/path/to/tools
bash build.sh
bash tests/verify-release.sh
python3 tests/verify-packs.py
```

Khi dựng cục bộ, script tạo khóa phát triển riêng trong thư mục build. Muốn cập nhật bản chính thức đã cài, dùng APK phát hành cùng chữ ký. Kho không chứa khóa phát hành. Chạy `bash tests/regression.sh` sau khi chuẩn bị thư viện kiểm thử theo hướng dẫn. Dữ liệu thử công khai lấy từ danh mục ứng dụng mẫu.

### Xác minh bản phát hành

Bản Android có mã gói `vn.luuly.arcplus`, mã phiên bản 51 và kích thước 25.463.943 byte. Tải [SHA256SUMS](SHA256SUMS) vào cùng thư mục với APK rồi chạy `sha256sum -c SHA256SUMS`. Xem [ghi chú 5.1](CHANGELOG.md) để biết phạm vi đã kiểm thử. Chưa kiểm tra trực tiếp trên realme GT 8 Pro ROM nội địa.

Thông tin giấy phép tài nguyên có trong [Simple Icons](app/assets/SimpleIcons.txt) và [Lucide](app/assets/Lucide.txt). Tên và logo thuộc các chủ thể tương ứng.
