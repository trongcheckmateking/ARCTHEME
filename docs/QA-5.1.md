# Kiểm thử Arc Studio 5.1

Ngày 01/01/2027. Bản Android dùng mã gói `vn.luuly.arcplus`, versionCode 51, minSdk 29 và targetSdk 36. APK phát hành có 25.463.943 byte. Chứng thư ký và danh sách quyền khớp APK 5.0. Đã kiểm tra zipalign, apksigner, nội dung ZIP và gói mẫu nhúng.

**SHA-256 của APK**

```text
a0049b9766f58204eb72d9bfd407e2c1c78330ee97f628f8118579c50e58e160
```

## Android

133 bài JUnit và Robolectric đạt sau khi cập nhật dữ liệu kiểm thử tìm kiếm bản sao ứng dụng, thứ tự thẻ và bộ lọc Mới. Các nhóm được chạy trong thư mục riêng để tránh ghi đè kết quả.

| Nhóm | Số bài đạt |
| --- | ---: |
| Mew, dịch vụ nổi, đồng hành và điều hướng | 25 |
| Chuyển động, bộ sưu tập, xuất dữ liệu web và thú cưng | 20 |
| Quyền riêng tư, tệp, kết xuất chủ đề và gói riêng | 18 |
| Widget, màu, nhóm, yêu thích, bố cục và logo mẫu | 46 |
| Xuất gói, tìm app, Điện thoại, Studio và Live Icon | 20 |
| So sánh, nút cập nhật và ảnh 5.1 | 4 |

- Kiểm tra 1.048 kiểu riêng biệt với cùng một logo và khả năng lưu, đọc lại cấu hình. 127 mục ứng dụng mô phỏng × 176 chủ đề cho 22.352 lượt dựng icon. Thêm 176 lượt dựng cho ứng dụng ngoài thư viện.
- Kiểm tra định danh, nhãn, bảng tài nguyên và manifest của 176 gói bằng aapt. Các mã chủ đề cũ được giữ nguyên.
- So sánh hai nửa ảnh tại 0%, 50% và 100%, thử kéo tới 33%, đổi nền, chuyển qua đầu và cuối nhóm, đóng mà vẫn giữ bản chỉnh. Kiểm tra nút cập nhật chỉ gửi yêu cầu mở trang phát hành sau khi chạm.
- Kiểm tra hình và chuyển động của 12 mẫu pin cùng ngưỡng pin, giờ ngủ và việc khôi phục cấu hình. Widget Pin nhận ảnh theo lần cập nhật. Không thay đổi thanh trạng thái của hệ thống.

[Ảnh 12 chủ đề dựng từ Android](media/Arc-5.1.png)

## Web

Dựng lại gói web từ mã và tài nguyên. Đối chiếu các tệp với bản thử, trừ kho APK cũ. Kiểm tra 1.593 ảnh WebP, 1.128 khung hoạt ảnh, 17 widget, 144 tổ hợp hình pin, 96 điều kiện chuyển chế độ và 4 lịch ngủ. Thử trên Chrome với Phố Hội, nhóm Zalo và Gmail, đổi nền, chuyển icon, chọn pin Hoa sen. Vạch so sánh giữ 18% sau khi chuyển icon và đổi nền.

## Chạy lại

Dựng theo [hướng dẫn](../GUIDE.md). Với khóa phát triển riêng, dùng lệnh kiểm tra APK không kèm đối số. Chỉ truyền đường dẫn bản cũ nếu kiểm tra hai bản được ký cùng khóa.

```sh
bash tests/verify-release.sh
python3 tests/verify-packs.py
bash tests/regression.sh
bash web/prepare.sh
```

## Cần thử trên điện thoại

Chưa cài trực tiếp trên realme GT 8 Pro bản nội địa 17.0.2.300. Các bài chạy trên máy phát triển chưa xác định độ mượt, mức tiêu thụ pin, hành vi Art+ hay thời gian duy trì dịch vụ nổi trên ROM này.

1. Cập nhật từ 5.0, kiểm tra nhóm đã lưu, logo tự chọn và các gói cũ.
2. Chọn Điện thoại và Danh bạ, so sánh hai kiểu, đổi nền và xác nhận từng vị trí logo vẫn được giữ.
3. Dùng chế độ Tự đổi khi cắm và rút sạc. Kiểm tra chế độ tiết kiệm pin, tắt màn hình, giờ ngủ và quyền nổi.
4. Thử một gói cũ và một gói mới trong launcher. Kiểm tra album sau khi xem trước và sau khi xuất gói.
