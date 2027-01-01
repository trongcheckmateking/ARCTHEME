# Arc Studio 4.6 • Kiểm thử ngày 30/12/2026

Bản phát hành Android có mã `vn.luuly.arcplus`, versionCode 46. APK đã ký có dung lượng 22.066.472 byte. SHA-256 là `042d04d3f85da6a645c4bf528e61b3ae525e7c381526c07e4d17e1d06cb06b5e`. Khóa phát hành được giữ ngoài mã nguồn.

## Kết quả

Bốn nhóm trên Robolectric, Android 17 API 37 và chế độ native graphics đã hoàn thành 90 phép thử, tất cả đều đạt. WebSpec là một tác vụ kết xuất. Sau khi tăng chiều cao danh sách logo khi xoay ngang, cả ba bài SamplerSpec đều đạt khi chạy lại trên bản cuối. Ba lượt chạy lại không cộng vào 90.

| Nhóm | Số bài |
|---|---:|
| Theme, Utility, ArcAudit | 23 |
| Sampler, Web, Collection, Gallery, Favorite, Workspace | 18 |
| Arc, Widget, Export, Phone, Studio, Apply | 26 |
| Color, Group, Privacy, FolderProvider, Showcase, Separate | 23 |

- Dựng và so sánh 736 kiểu với cùng một logo. Thử 127 vị trí app mẫu trên 124 chủ đề, tổng cộng 15.748 lượt, cùng 124 lượt tự ghép khi thiếu logo.
- So 592 công thức cũ với dữ liệu 4.5. Mã, thông số và tên kiểu giữ nguyên. 32 bộ thuộc đợt trước đã bỏ nhãn Mới. Các nhóm Trung Hoa và Thế giới được giữ nguyên.
- Xem ba vị trí mẫu tại 411 dp, 320 dp và 790 × 370 dp. Đã thử chọn trùng, hoán đổi, hủy, tìm không dấu, không có kết quả, khôi phục sau khi tạo lại màn hình và đặt lại mặc định. Đã kiểm tra lựa chọn riêng không làm đổi kiểu chung.
- Đọc 124 tên gói, nhãn và bảng tài nguyên bằng aapt. Các gói con không khai báo quyền. Kiểm tra chữ ký thử và tên bảy APK xuất từ Lưu Ly, Sen Việt, Men Cảnh Thái, Máy game, Cún Shiba, Trà sữa và Nấm tiên.
- APK chính bản cuối đã được kiểm tra căn chỉnh, chữ ký và danh sách quyền so với 4.5. APK khớp với tệp trong commit web `2e18254170b52167839705c5a3f88490d0603350`.
- Web đã qua kiểm tra 1.021 ảnh, 1.431 logo, 16 widget, 124 định danh và 736 kiểu. Thử trên trình duyệt với Điện thoại, MoMo, Merlin AI, tải lại trang, hủy thay đổi, khôi phục mặc định, xem mô phỏng APK Cún Shiba và tải APK Arc 4.6. Bản web dùng dữ liệu mẫu.

## Phần cần xác nhận trên thiết bị

Chưa đo tốc độ khung hình hoặc kiểm tra Art+ trên realme GT 8 Pro ROM nội địa. Trên máy thật, thử cài đè bản 4.5, kiểm tra nhóm cũ, cài Cún Shiba và Trà sữa cạnh nhau rồi đổi màu một bộ. Kiểm tra mã gói, ảnh ứng dụng nhân bản, hiển thị sau khi khởi động lại và cập nhật widget. Việc thay biểu tượng mặc định vẫn theo quy trình của launcher.
