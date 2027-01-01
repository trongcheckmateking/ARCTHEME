# Arc Studio 4.5 • Kết quả kiểm thử ngày 30/12/2026

Bản dựng Android có tên gói `vn.luuly.arcplus`, versionCode 45, dung lượng 21.991.040 byte. SHA-256 của APK đã phát hành là `036b33810a6b924c39a618d85a52d8d24e1f1941c00f092597a856b000b8333e`. Mã nguồn không kèm khóa ký. Bản tự dựng sẽ có chữ ký khác.

## Phạm vi đã thử

Robolectric 4.18.1, API 37, Android 17, chế độ vẽ native. Chạy bốn nhóm độc lập. Cả 87 phép thử đều đạt, trong đó có một phép thử xuất nội dung web.

| Nhóm kiểm tra | Số phép thử đạt |
|---|---:|
| Theme, Utility, ArcAudit | 23 |
| Web, Collection, Gallery, Favorite, Workspace | 15 |
| Arc, Widget, Export, Phone, Studio, Apply | 26 |
| Color, Group, Privacy, FolderProvider, Showcase, Separate | 23 |

- Mỗi kiểu trong 592 kiểu cho hình khác nhau với cùng logo thử. 127 vị trí ứng dụng được kiểm tra ở 100 bộ mặc định, tổng cộng 12.700 lượt dựng. Thử thêm một app chưa có mẫu trên từng bộ.
- So sánh dữ liệu 4.4 với 4.5 cho thấy 400 kiểu cũ giữ nguyên thuộc tính đã có và mã kiểu. Tám bộ được gỡ nhãn Mới của phiên bản trước.
- Bốn gói xuất thử gồm Lưu Ly, Sen Việt, Men Cảnh Thái và Máy game. Công cụ apksigner xác minh được chữ ký thử và aapt đọc đúng tên gói, nhãn. Các APK thử chỉ dùng trong kiểm tra.
- APK chính có cùng chứng chỉ và danh sách quyền với bản 4.4 được so sánh. Tên, mã định danh và bảng tài nguyên của 100 gói con đã được đọc lại bằng aapt. Gói icon con không yêu cầu quyền riêng.
- Web đã thử lọc 32 bộ mới, tìm 敦煌, chọn Máy game, xem tên gói thứ 100, quay lại danh mục và tải APK ở môi trường xem trước. Đã kiểm tra tính đầy đủ của 829 tài nguyên ảnh và 1.431 mục logo.

## Kiểm tra tiếp trên realme GT 8 Pro

Art+ và bộ nhớ đệm biểu tượng của launcher cần thử trực tiếp trên ROM nội địa. Sau khi cập nhật, mở một kiểu đã lưu từ 4.4, thử cài Men Cảnh Thái và Máy game. Đổi màu của một trong hai bộ, cập nhật rồi xác nhận bộ kia vẫn còn trong Art+. Kiểm tra ảnh, ứng dụng nhân bản và hành vi sau khi khởi động lại. Thử nghiệm tự động không thay thế thao tác trên thiết bị thật.
