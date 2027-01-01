# Cách dùng Agency Agents cho Arc Studio 4.3

Tài liệu này ghi lại cách áp dụng sáu hướng dẫn từ [msitarzewski/agency-agents](https://github.com/msitarzewski/agency-agents/tree/fd23acfd643df79c208da537d94a2ba7afc1fe6a) tại bản `fd23acfd643df79c208da537d94a2ba7afc1fe6a` vào chính dự án Android. Các quyết định dưới đây dựa trên yêu cầu của chủ máy và kết quả thử trong dự án. Kho tham khảo cung cấp phương pháp làm việc. APK không tải hay chạy mã từ kho đó.

## Những thay đổi trong bản 4.3

Bộ lọc Mới đưa tám chất liệu và năm widget lên trước. Arc giữ nguyên ID của 352 kiểu cũ. Các nền riêng của 16 loại widget nằm trong thiết lập nội bộ. Nút quay lại hoặc hủy hộp chọn giữ nguyên nền. Mỗi thay đổi riêng chỉ yêu cầu Android cập nhật loại widget đó.

- `ThemeSpec` kiểm tra tổng cộng 400 kiểu của 68 chủ đề. `GallerySpec` kiểm tra ảnh của bộ đầu tiên đã tải và ảnh ngoài vùng nhìn vẫn chờ.
- `UtilitySpec` kiểm tra năm widget mới ở hai tông, số liệu trống và hợp lệ, ngày nhuận, múi giờ và lối tắt tới Cài đặt. `WidgetSpec` bao phủ 11 loại trước đó.
- `WorkspaceSpec.newWidgetPicker` thử lọc Mới, chọn nền cho Đếm ngược, trở về nền chung và lọc Thư.
- `WidgetSheetSpec` dựng bản xem thử từ RemoteViews thật với dữ liệu mẫu. Đây là kết quả Robolectric, chưa kiểm tra launcher gốc trên điện thoại.

## Một lối vào cho mỗi chủ đề

Yêu cầu quan trọng nhất là tách kho chủ đề khỏi công cụ của một chủ đề. Bản 4.1 đưa phần tùy chỉnh bộ đang dùng lên đầu, còn bộ đang thử chỉ có hai lựa chọn. Điều này khiến một người muốn thử bộ khác cho nhóm phải tìm lại đúng kiểu trong trình chỉnh.

Bản 4.2 mở thẳng kho chủ đề. Chọn bộ nào, bộ đó có năm mục theo cùng thứ tự. Tên hiệu ứng và chất liệu thay đổi theo bộ. Thử một kiểu, lưu bản phối, sửa nhóm, đổi kiểu chung, đổi nền widget và xuất gói cài đặt là những thao tác riêng. Nút quay lại từ các công cụ đưa người dùng về đúng bộ đang thử.

## Quyết định và cách kiểm tra

| Hướng dẫn tham khảo | Thay đổi đã làm | Cách kiểm tra trong dự án |
|---|---|---|
| [UX Researcher](https://github.com/msitarzewski/agency-agents/blob/fd23acfd643df79c208da537d94a2ba7afc1fe6a/design/design-ux-researcher.md) | Chuyển nhu cầu “Lưu Ly là một chủ đề” thành đường đi cụ thể. Mở một bộ, chọn kiểu, thử với app trên máy rồi quyết định phạm vi. | `WorkspaceSpec.homeToPersonalStudio` và `groupOnly` kiểm tra hành vi và trạng thái đã lưu. Chưa có nghiên cứu với nhóm người dùng độc lập. |
| [Mobile App Builder](https://github.com/msitarzewski/agency-agents/blob/fd23acfd643df79c208da537d94a2ba7afc1fe6a/engineering/engineering-mobile-app-builder.md) | Giữ màn hình Android gốc, lưu chủ đề đang thử trong trạng thái Activity, lưu bản phối riêng theo ID chủ đề, dùng cùng bộ dựng hình cho widget và icon. | `WorkspaceSpec.featuredAndLocal` tạo lại Activity giữa lúc chỉnh Đèn lồng. `widgetPreviewAndConsent` kiểm tra hủy, xác nhận và mở lại. |
| [Accessibility Auditor](https://github.com/msitarzewski/agency-agents/blob/fd23acfd643df79c208da537d94a2ba7afc1fe6a/testing/testing-accessibility-auditor.md) | Bổ sung nhãn cho nút tim, trạng thái đã chọn, vùng chạm 48 dp và cỡ chữ tự thích nghi ở các thao tác chính. | `FavoriteSpec` kiểm tra khu vực bấm. `StudioSpec.narrowScreen` kiểm tra nhãn trên màn 320 dp và cỡ chữ 125%. Cần máy thật để đánh giá trải nghiệm TalkBack. |
| [Performance Benchmarker](https://github.com/msitarzewski/agency-agents/blob/fd23acfd643df79c208da537d94a2ba7afc1fe6a/testing/testing-performance-benchmarker.md) | Khi bấm tim trong danh sách đầy đủ, chỉ cập nhật chính nút vừa bấm. Khi bỏ thích trong bộ lọc Yêu thích, bỏ thẻ tương ứng khỏi danh sách. | `FavoriteSpec.likeOnce` so sánh theo danh tính đối tượng View trong cây giao diện, cùng môi trường và cùng thao tác. |
| [Evidence Collector](https://github.com/msitarzewski/agency-agents/blob/fd23acfd643df79c208da537d94a2ba7afc1fe6a/testing/testing-evidence-collector.md) | Chụp lại màn hình bằng chính các Android View và bitmap do ứng dụng dựng. | `tests/run.sh` xuất ảnh trong thư mục `checks/`. Xem các tệp bắt đầu bằng `arc42-`, `small-` và `catalog.png`. |
| [Reality Checker](https://github.com/msitarzewski/agency-agents/blob/fd23acfd643df79c208da537d94a2ba7afc1fe6a/testing/testing-reality-checker.md) | Phân biệt kiểm tra mô phỏng, xác minh APK và thử nghiệm trên ROM nội địa. | `bash tests/verify-release.sh /duong-dan/Arc-Studio-4.1.apk` đối chiếu chữ ký, quyền, mã gói và tệp mẫu. Danh sách kiểm tra trên máy thật ở cuối trang. |

Quy trình có thể dùng lại trong [hướng dẫn dành cho dự án](../.agents/skills/arc-studio/SKILL.md). Các bài thử dùng JUnit 4.13.2 và Robolectric 4.18.1, Android API 37, đồ họa native.

## Số liệu và giới hạn

Một lần nhấn tim **Bông gòn** trên trang chủ, cùng cỡ màn hình mô phỏng 411 × 895 dp và cùng 127 mục ứng dụng.

| Phiên bản | View trước | View sau | View mới trong cây sau thao tác |
|---|---:|---:|---:|
| 4.1 | 853 | 853 | 850 |
| 4.2 | 874 | 874 | 0 |
| 4.3 | 982 | 982 | 0 |

Phép đo này chỉ xét danh tính các View đang có trong cây. Nó không đo số khung hình mỗi giây, thời gian vẽ hay toàn bộ bộ nhớ cấp phát. Kiểm tra lại bằng `bash tests/bench/compare-favorites.sh /duong-dan/arc41` sau khi dựng xong cả hai bản.

- Bản 4.2 có 60 bộ và 352 kiểu. `ThemeSpec` kiểm tra từng kiểu bằng cùng một logo, hai tông tùy chỉnh, độ trong ở góc, mã hóa và khôi phục cấu hình.
- Bản công khai dùng 127 mục kiểm thử từ danh mục mẫu của Arc. Kiểu đầu của mỗi bộ được thử trên cả 127 mục, tổng cộng 7.620 lượt trên 4.2 và 8.636 lượt trên 4.3. Có thêm một app lạ cho từng bộ để thử ghép logo tự động. Tên và mã trong môi trường mô phỏng không thể xác nhận chính xác mọi biến thể hệ thống hay app nhân đôi trên ROM riêng.
- Bài kiểm tra nền widget tạo ảnh ngang cao và ảnh vuông cho từng bộ. `WidgetSpec` kiểm tra 11 tiện ích ở hai chế độ sáng tối. `UtilitySpec` làm việc tương tự với năm tiện ích mới. Hộp thư làm việc với thông báo mà app mail cung cấp khi người dùng cho phép.
- Trong quá trình kiểm tra, bản thử trả về trang chủ đề trước khi đọc xong tên bản nháp, gây lỗi khi lưu. Đã sửa cách lấy tên từ chủ đề đang mở và kiểm tra lại. Ở màn hình hẹp, nút Ghim nhóm bị cắt chữ. Đã sửa cỡ chữ tự thích nghi và thêm kiểm tra chống tái phát.

## Thử trên realme GT 8 Pro

1. Cập nhật từ APK 4.1 có cùng chữ ký. Kiểm tra nhóm, mẫu cá nhân và các lối tắt cũ.
2. Chọn Lưu Ly rồi chuyển qua bộ Mới. Chỉnh một nhóm gồm Điện thoại và Danh bạ. Kiểm tra hai logo khác nhau, vị trí logo và hoàn tác.
3. Dùng nền widget sau khi xem trước. Kiểm tra pin, lịch, đồng hồ, quyền thông báo Mail và thao tác thu hồi quyền.
4. Kiểm tra cách launcher duyệt ghim, tự cập nhật Live Icon, việc Art+ nhận gói Cá nhân và trường hợp người dùng hủy cài. Kiểm tra thư viện ảnh sau một lượt chỉnh và xuất.
5. Thử TalkBack, điều hướng bằng cử chỉ, chế độ tiết kiệm pin và cuộn kho chủ đề. Ghi riêng kết quả trên máy thật.

