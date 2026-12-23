# Thiết kế (nguồn sự thật cho BE)

| File | Nội dung |
|---|---|
| `mockup-admin.html` | Trang quản trị doanh nghiệp, sale: đăng ký, xác minh doanh nghiệp, tổng quan, quản lý tour, ngày khởi hành, giữ chỗ, yêu cầu báo giá tour riêng, sự kiện, nhân sự. Mở bằng trình duyệt; mỗi màn là một route `#<tên>` (VD `#dang-ky`, `#tour`, `#tour/moi`, `#bao-gia`). |
| `mockup-cong-khach.html` | Cổng khách Unou Du lịch: tìm tour, chi tiết tour, giữ chỗ, đăng nhập. |
| `erd/erd-dang-ky-va-tour.html` | ERD phần Đăng ký tài khoản và Quản lý tour: sơ đồ, danh sách bảng, luồng dữ liệu, quy tắc backend, SQL. |
| `erd/*.mmd` | Mã Mermaid của 2 sơ đồ. |

Schema thật nằm ở `bootstrap/src/main/resources/db/migration`: V3–V6 là schema gốc, V7 bổ sung phần đăng ký, xác minh, sale, tour riêng và báo giá theo ERD.

Bản mới nhất trên claude.ai (khi thiết kế đổi, tải lại về đây):
- Mockup admin: https://claude.ai/artifact/CiBnGQ2bzqmonnS8MMBiFj
- ERD đăng ký và tour: https://claude.ai/artifact/H2BQvzofEVQtGRFFrBsNm1

Dữ liệu trong mockup là giả. OTP `123456` và các nút "Mô phỏng…" chỉ để demo, không đưa vào code thật.
