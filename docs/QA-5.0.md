# Arc Studio 5.0 · Mew 2.0 và pin động

Ứng dụng Android có mã gói `vn.luuly.arcplus`, versionCode 50, minSdk 29 và targetSdk 36. APK nặng 25.434.419 byte. Chữ ký khớp với bản 4.9, danh sách quyền không đổi.

- APK có SHA-256 `30c5ea8af4ab29b2797a9250be120c06e7b728624a824a426474d86da1936742`.
- Dữ liệu thử trong kho công khai gồm 127 mục mẫu lấy từ danh mục icon. Dữ liệu dùng để thử được tách khỏi ứng dụng phát hành.

## Kiểm tra tự động

Đã chạy 129 bài JUnit và Robolectric theo năm nhóm độc lập trên cùng APK. Nhóm Mew chạy lại sau khi sửa kịch bản kiểm tra thao tác quay về từ màn hình quyền và thời điểm kiểm tra khi lưu. Kết quả cuối của năm nhóm đều đạt.

| Nhóm | Số bài | Phạm vi |
| --- | ---: | --- |
| Quyền riêng tư, thư mục và gói icon | 18 | 20.828 lần vẽ với thư viện icon theo ứng dụng và 164 biến thể dự phòng |
| Widget, màu, nhóm và mẫu | 46 | Dữ liệu widget giả lập, cấu hình, vai trò từng vùng chạm, lưu nhóm |
| Arc, xuất bản, điện thoại và Studio | 20 | Xuất gói và điều hướng, luồng áp dụng, phân biệt Gọi điện và Danh bạ |
| Chuyển động, bộ sưu tập và thú cưng | 20 | Dữ liệu chuyển động, trạng thái thú cưng và bảng widget |
| Mew, dịch vụ và điều hướng mới | 25 | Tám mẫu pin, trạng thái sạc, ngưỡng pin, lịch qua đêm, đi sát mép, rơi và nảy, vuốt dỗ, phụ kiện, bạn đồng hành, khôi phục thiết lập, ảnh widget và giao diện nhiều kích thước |

Kiểm tra bổ sung gồm xác minh chữ ký, zipalign, tệp đóng gói, 164 mã gói độc lập và 976 biến thể. Trang web đã kiểm tra 1.431 logo, 9 tệp APK, 17 loại widget, 96 tổ hợp chế độ pin và bốn khoảng giờ ngủ. Đã thử đổi mẫu, đổi màu, thêm ba bạn, lưu và tải lại trên Chrome. Bản web lưu riêng trên trình duyệt.

## Chạy lại

Chuẩn bị JDK, Android SDK và các thư viện theo README. Dùng cùng khóa phát hành nếu đối chiếu với tệp 4.9. Khi ký thử bằng khóa phát triển riêng, bỏ đối số APK cũ của bước xác minh.

```sh
export SDK=/path/to/tools
bash build.sh
bash tests/regression.sh
bash tests/verify-release.sh /path/to/Arc-Studio-4.9.apk
python3 tests/verify-packs.py
```

Có thể dựng bảng minh họa tám thẻ chạy cùng mức pin bằng một lệnh kiểm tra riêng. Đây là bản dựng từ lớp vẽ Android với đồng hồ và pin mô phỏng. Video gồm 144 khung hình chạy ở 24 khung hình mỗi giây, độc lập với 129 bài ở trên.

```sh
bash tests/run.sh vn.luuly.arcwidgets.MeterBoardSpec
ffmpeg -framerate 24 -i checks/board/f%d.png -pix_fmt yuv420p -c:v libx264 -crf 17 -movflags +faststart Arc-5.0-Pin.mp4
```

## Những điểm cần xác nhận trên realme GT 8 Pro

Chưa chạy trên máy thật dùng ROM nội địa 17.0.2.300. Hệ thống có thể giới hạn ứng dụng nền và cửa sổ nổi. Chưa đo độ hao pin hay tốc độ khung hình thực tế.

1. Cài đè bản phát hành 4.9. Kiểm tra nhóm đã lưu, icon đã tùy chỉnh, launcher và hình nền hiện tại.
2. Khi chưa cấp quyền hiển thị nổi, thử chế độ Màn hình chính và ghim widget 4 × 1. Thử chạm khi máy bật tiết kiệm pin.
3. Bật Tự đổi với ngưỡng 15%. Khi pin trên 15%, cắm sạc rồi rút sạc. Quan sát thẻ nổi chuyển sang đi dạo. Tăng ngưỡng cao hơn mức pin hiện tại nếu máy còn dưới 50% để thử cảnh báo.
4. Thêm bạn, xoay ngang dọc, chạm nhanh bốn lần rồi vuốt qua lại. Kiểm tra khóa và mở khóa máy, sau đó nhấn giữ để dừng.
5. Kiểm tra widget Pin sau khi bật đồng bộ. Widget dùng ảnh tại mỗi lần cập nhật, còn cửa sổ nổi có hoạt ảnh. Thử khôi phục một ô đã lưu trong Cá nhân rồi kiểm tra Mew trước khi bật lại.

