# Arc Studio 4.9 · Mew trên màn hình

Phiên bản 49 của `vn.luuly.arcplus` hỗ trợ Android 10 trở lên. APK phát hành nặng 25.413.792 byte. Chữ ký trùng với bản Arc Studio 4.8 đã đối chiếu. SHA-256 của APK là `d9cea5960f09f8c7541e94c8683e25b06e0863ce79a9611d978233a208ba1af1`.

## Kết quả

Trong quá trình dựng 4.9, 115 bài hồi quy và 1 bài kết xuất bảng widget đều đạt với JUnit và Robolectric. Các nhóm chạy theo đợt. Sau khi chỉnh giao diện nút dưới cùng, nhóm 12 bài Mew và các kiểm tra liên quan đã chạy lại với bản đóng gói cuối.

| Phần | Phạm vi đã kiểm tra |
| --- | --- |
| MewSpec, 8 bài | Khởi động mặc định, chỉnh thử trước khi áp dụng, widget không cần quyền nổi, giải mã bốn dải hoạt ảnh và ảnh dự phòng, chọn chế độ theo pin, kết xuất màn hình dọc, hẹp và ngang |
| MewServiceSpec, 4 bài | Thiếu quyền hoặc chỉ dùng widget, nút dừng, chạm, kéo, nhấn giữ, trạng thái pin và khóa máy |
| APK | Chữ ký, căn chỉnh, tên gói và phiên bản, danh sách quyền bổ sung, gói mẫu, tệp ZIP và mã băm |
| Gói biểu tượng | Kiểm tra 164 tên và mã gói riêng cùng bảng tài nguyên. Các gói biểu tượng rời không yêu cầu quyền của Mew. |
| Web | 164 bộ, 976 kiểu, 1.431 logo, mã băm 8 APK. Thử trang Mew trên trình duyệt với thao tác chọn bé, sạc, chọn màu, kéo thẻ và tải lại sau khi lưu. |

Trên thiết bị, trạng thái lấy từ `ACTION_BATTERY_CHANGED`. Chỉ khi người dùng chọn chế độ nổi, cấp quyền và nhấn bật, Arc mới chạy dịch vụ hiển thị. Cửa sổ Mew sử dụng `TYPE_APPLICATION_OVERLAY`. Android vẫn quản lý thanh trạng thái. Dịch vụ không tự khởi động khi bật nguồn. Chế độ Màn hình chính dùng widget và không cần quyền này. Bản 4.9 bổ sung các quyền sau.

- `SYSTEM_ALERT_WINDOW` để vẽ bé trên các ứng dụng cho phép.
- `FOREGROUND_SERVICE` và `FOREGROUND_SERVICE_SPECIAL_USE` để duy trì cửa sổ khi người dùng đã bật.
- `POST_NOTIFICATIONS` để có nút tắt trên thông báo. Có thể bỏ qua và nhấn giữ bé để dừng.

## Chạy lại

Sau khi chuẩn bị SDK và các thư viện kiểm thử theo README, chạy từ thư mục gốc. Dùng bản 4.8 ký bằng cùng khóa để so sánh, hoặc bỏ đối số của dòng kiểm tra chữ ký khi tự ký APK phát triển.

```sh
export SDK=/path/to/tools
bash build.sh
bash tests/run.sh vn.luuly.arcwidgets.MewSpec vn.luuly.arcwidgets.MewServiceSpec
bash tests/regression.sh
bash tests/run.sh vn.luuly.arcwidgets.WidgetSheetSpec
bash tests/verify-release.sh /path/to/Arc-Studio-4.8.apk
python3 tests/verify-packs.py
```

## Phần cần thử trên điện thoại

Chưa có kết quả trực tiếp trên realme GT 8 Pro dùng ROM nội địa 17.0.2.300. Bản web mô phỏng pin và chuyển động. Hành vi AppWidgetHost, cửa sổ nổi, mức tiêu thụ pin và giới hạn chạy nền còn tùy phiên bản hệ thống.

1. Cài cập nhật 4.8 lên 4.9. Kiểm tra nhóm biểu tượng đã lưu, hình nền, launcher và widget cũ.
2. Ghim Mew đi dạo, xem chuyển động và chạm khi chưa cấp quyền cửa sổ nổi.
3. Chọn Tự đổi, cho phép cửa sổ nổi, quay lại và nhấn Bật Mew. Thử chạm, kéo bé, xoay ngang, cắm và rút sạc. Xác nhận vị trí đi dạo và thẻ pin được nhớ độc lập.
4. Khóa máy, mở lại, thử tiết kiệm pin, tắt hoạt ảnh, bật lại hoạt ảnh và thu hồi quyền cửa sổ nổi. Thử dừng bằng thao tác nhấn giữ và nút tắt trong thông báo.
5. Nếu giao diện hệ thống chỉ cho phép ảnh tĩnh trên widget, dùng Đi dạo để xem chuyển động trên các màn hình cho phép.
