# API doanh nghiệp

Base URL `/api/v1/companies`. Xem mẫu request trong Swagger UI. Danh sách nhận `page` từ 0 và `size` từ 1 đến 100. Dùng múi giờ Asia/Ho_Chi_Minh cho ngày công, gửi thời điểm ISO 8601 kèm offset. Bản này dùng schema V4. Chưa áp dụng phân quyền người dùng. Chỉ triển khai trong môi trường tin cậy.

## Hồ sơ

- POST vào base URL để tạo doanh nghiệp và nhân viên OWNER từ tài khoản có sẵn. GET hoặc PUT `/{companyId}` để xem hoặc sửa. Sửa thông tin sẽ cần xác minh lại.
- POST `/{companyId}/documents` với loại giấy tờ và URL HTTPS của tệp đã lưu. GET `/pending` và GET `/{companyId}/documents` để kiểm tra. PATCH `/{companyId}/verification` duyệt hoặc từ chối tất cả giấy tờ đang chờ. Trang lữ hành hiện có đọc hồ sơ VERIFIED.
- GET hoặc PUT `/{companyId}/settings` để xem hoặc cập nhật phòng ban, chức danh, vai trò sự kiện theo mã. Các đường dẫn bên dưới đều nối sau `/{companyId}` trừ khi ghi rõ.

## Nhân sự và lịch

- GET hoặc POST `/employees`. POST `/employees/import` dạng multipart với trường `file`, XLSX tối đa 1 MiB và 500 nhân viên. Sheet đầu có hàng tiêu đề `code, fullName, phone, email, role`. Định dạng cột phone là Text để giữ số 0 đầu. Role nhận MANAGER, OPERATOR hoặc GUIDE. Toàn bộ lô cùng thành công hoặc cùng rollback.
- Kết quả mời gồm employeeId và token có hạn 7 ngày. Chuyển token cho người nhận qua kênh riêng. POST `/invitations/accept` với token và actorUserId có số điện thoại trùng khớp. Chưa có dịch vụ gửi lời mời.
- GET hoặc PATCH `/employees/{employeeId}`. Xem việc qua GET `/employees/{employeeId}/tasks`.
- GET `/schedules?month=2026-12&employeeId=2` hoặc bỏ employeeId để xem cả công ty. POST `/schedules` nhận EVENT, SHIFT hoặc BUSY. Hai lịch nối đuôi nhau được phép. Khi trùng lịch trả 409. DELETE `/schedules/{id}` chỉ gỡ lịch, giữ thông tin thành viên sự kiện.
- GET và PUT `/policy`. POST `/employees/{employeeId}/clock` với action IN hoặc OUT dùng giờ máy chủ. GET `/attendance/today` và GET `/attendance?month=2026-12` có bộ lọc employeeId. Chỉ trả dòng có dữ liệu. PUT `/employees/{employeeId}/attendance` để điều chỉnh kèm lý do.
- X đủ công, H nửa công, M muộn, T tour, P phép, V vắng hoặc chưa kết ca. Tạm tính V dưới nửa ca, H khi đủ nửa ca nhưng thiếu thời lượng cả ca ngoài dung sai. Khi điểm danh khách PRESENT hoặc LATE, nhân viên checked_by có tên trong đoàn tour được ghi T theo giờ đầu và cuối, không cộng dồn theo số khách.
- POST `/employees/{employeeId}/requests`, GET `/requests`, PATCH `/requests/{id}`. Duyệt LEAVE tạo lịch nghỉ và công P cho ngày làm việc trong khoảng [fromAt, toAt). Các loại khác lưu quyết định, điều chỉnh công riêng.

## Gói và thanh toán

- GET `/api/v1/companies/plans` đọc gói công khai có sẵn trong org_plan. GET `/subscription` xem hạn mức và sử dụng. Khi chưa có gói hiệu lực, các giới hạn để trống. Sự kiện DRAFT, UPCOMING và ONGOING được tính vào hạn mức. Nhân viên chưa LEFT được tính cả lời mời.
- POST `/orders` với method VIETQR hoặc CARD và một trong hai lựa chọn, planId kèm cycle MONTH/YEAR hoặc smsQty. Giá lấy từ DB hoặc ORG_SMS_PRICE theo VND. ORG_VAT_RATE mặc định 10 theo schema. Đơn hết hạn sau 30 phút.
- ORG_VIETQR_URL và ORG_CARD_URL là URL HTTPS bên cung cấp dịch vụ nhận amount và addInfo (mã đơn). Cần cấu hình dịch vụ tương thích trước khi sử dụng. Không thu thập thông tin thẻ.
- Sau đối soát, hệ thống trung gian gọi POST `/orders/{id}/settlement` với transactionId, amount và header X-Settlement-Key khớp ORG_SETTLEMENT_KEY. Không đưa khóa vào frontend. Gửi lại cùng giao dịch không cộng thêm SMS. Đổi gói áp dụng ngay, gia hạn cùng gói nối ngày hết hạn, SMS cấp một lần cho cả kỳ.
- GET `/payments` và GET `/invoices`. Thanh toán thành công tạo hóa đơn nháp. Sau khi nhà cung cấp phát hành, PATCH `/invoices/{id}` với series, number, fileUrl và cùng header đối soát. Chưa tích hợp API cụ thể của ngân hàng, thẻ hay nhà cung cấp hóa đơn điện tử.
