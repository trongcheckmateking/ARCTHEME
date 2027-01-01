# Arc Studio 4.7 • Kiểm thử ngày 30/12/2026

APK Android có mã `vn.luuly.arcplus`, versionCode 47, dung lượng 22.125.091 byte và SHA-256 `974b1b3935ba77d3941b8777aa6939c2b76faedec0377f3ff81925a5acd5576e`. Chứng thư ký và danh sách quyền trùng bản 4.6. Đã kiểm tra chữ ký, căn chỉnh, tính toàn vẹn ZIP và sự trùng khớp với APK trong commit `5913fc64d49be92fd11bdc14593ed26d57ef7f5e` trên main. Kho Git giữ nguyên phạm vi riêng tư của trang Arc.

## Kết quả Android

Robolectric chạy Android API 37 với đồ họa native. Cả 96 phép thử JUnit trên bản đóng gói đã đạt, gồm cả bước kết xuất tài nguyên WebSpec.

| Nhóm | Số bài đạt |
|---|---:|
| Theme, Utility, ArcAudit | 23 |
| Pet, Web, Collection, Gallery, Favorite, Workspace, Sampler | 23 |
| Arc, Widget, Export, Phone, Studio, Apply | 26 |
| Color, Group, Privacy, FolderProvider, Showcase, Separate | 23 |
| PetFlow | 1 |

- Đã dựng 17.780 icon từ 127 mục mô phỏng trên 140 bộ và thêm 140 lần tự ghép icon. Đối chiếu 832 kiểu hình ảnh của logo mẫu, khả năng đổi màu, độ trong ở góc và việc đọc lại thiết lập lưu từ trước.
- aapt đã đọc lại 140 mã gói riêng, tên và bảng tài nguyên. Không gói icon riêng nào yêu cầu quyền. Thử xuất APK đã ký cho đại diện cả bốn nhóm mới, gồm Thành 8-bit, Sứa phát sáng, Robot tí hon và Đông tuyết. Khóa ký dùng cho thử nghiệm chỉ ở môi trường kiểm tra.
- Đã thử thẻ Thú cưng trong chủ đề Sứa phát sáng. Chọn thỏ, đặt tên Mochi, vuốt ve, cho ăn, chơi, đạt cấp 2, chuyển trạng thái ngủ và dậy, hủy đổi sang gấu trúc. Kiểu icon chung được giữ nguyên. Các bài khác kiểm tra dữ liệu của từng bé, tiền thưởng một lần mỗi ngày, thời gian đi lùi, giấc ngủ dài, trạng thái thiếu năng lượng và hiển thị widget trên nền sáng, nền tối và khung hẹp.
- Khi thêm bài PetFlow vào danh sách mặc định lúc ba tiến trình đang chạy, Bash đọc thêm phần đuôi tệp đã sửa sau khi JUnit báo đạt và trả lỗi lệnh. Đã chuyển lệnh cuối thành `exec java` để Bash kết thúc tại lần gọi JUnit. Chạy lại PetSpec, PetFlowSpec và CollectionSpec bằng tập lệnh cuối đã đạt 8/8 bài và trả mã thoát 0. Các ảnh của 96 trạng thái thú cưng trùng từng byte giữa hai lần chạy. Tập lệnh này chỉ dùng trong môi trường kiểm thử. Robolectric cũng ghi cảnh báo vòng đời Surface của ViewRootImpl mô phỏng. Cần kiểm tra bộ nhớ khi xoay và mở lại trên thiết bị.

## Web

Trình kiểm tra Node đã đối chiếu 1.245 ảnh gồm 96 hình thú cưng, 1.431 logo, 17 widget và tổng kiểm của sáu APK trong kho. Đối chiếu với bản trước cho thấy 124 mã bộ và 736 kiểu cũ vẫn khớp. Các bài thử cục bộ gồm trạng thái ngủ, thưởng, đổi ngày, tên hiển thị, đường dẫn APK và ID chủ đề. Trên Chrome ở bản chạy thử đã thực hiện ba thao tác chăm sóc, ngủ, đánh thức, chọn gấu trúc rồi đổi lại mèo, đổi nền sứa, chuyển trang, lọc Bốn mùa và tải được APK.

## Giới hạn và bước xác nhận trên máy

Chưa có phiên đo FPS, pin hoặc thử cài trực tiếp trên realme GT 8 Pro ROM nội địa 17.0.2.300. Bản web không điều khiển Art+, không đọc thông báo thật và không đồng bộ trạng thái với APK.

1. Cập nhật từ 4.6, kiểm tra nhóm đã lưu, cài thử hai gói mới riêng rồi đổi lại bộ cũ trên Art+.
2. Ghim hai bản Thú cưng 4 × 3. Chạm từng nút ở một bản và kiểm tra bản còn lại. Đổi tên trong Arc, thu nhỏ widget, chuyển nền sáng và tối rồi khóa màn hình.
3. Sau nửa giờ cho ngủ, kiểm tra hồi sức và đánh thức bé. Xem lại khi bật tiết kiệm pin và sau khi khởi động lại. Điện thoại có thể trì hoãn lịch làm mới.
4. Kiểm tra ứng dụng Ảnh sau khi chỉnh và xuất gói. Luồng thông thường không lưu icon hay hình thú cưng vào album.

