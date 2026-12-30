# Hướng dẫn ghép API cho FE

Base URL local mặc định: `http://localhost:8080`. JSON dùng `camelCase`; ngày dùng `YYYY-MM-DD`, giờ dùng `HH:mm:ss`.

## Luồng gọi API theo tính năng FE

Phần này là thứ tự gọi API để ghép màn hình. Chi tiết payload nằm ở các mục bên dưới.
Trong sơ đồ, route được rút gọn; mọi route đều có prefix `/api/v1`. Gửi Bearer cho API cần đăng nhập; các flow đăng ký và tạo quote guest được đánh dấu public.

### A. Màn đăng ký doanh nghiệp / sale

```mermaid
sequenceDiagram
    actor User as Người đăng ký
    participant FE
    participant API
    FE->>API: POST /api/v1/signups
    API-->>FE: signupId, OTP expiry, developmentCode (dev only)
    FE->>User: Hiện màn nhập OTP
    FE->>API: POST /api/v1/signups/{signupId}/confirm
    API-->>FE: userId, companyId?, accountType
    FE->>API: POST /api/v1/auth/admin/otp
    API-->>FE: OTP expiry
    FE->>API: POST /api/v1/auth/admin/verify
    API-->>FE: accessToken, refreshToken, account
```

Sau khi confirm, BUSINESS_OWNER đi tiếp luồng xác minh ở B; INDIVIDUAL kết thúc đăng ký rồi vào cổng admin. Tài khoản SUPER_ADMIN do hệ thống quản lý, không đi qua form này.

### B. Màn xác minh doanh nghiệp

```mermaid
sequenceDiagram
    actor Owner as BUSINESS_OWNER
    participant FE
    participant API
    loop Với mỗi giấy tờ
        FE->>API: POST /companies/{companyId}/verification/documents (multipart file)
        API-->>FE: fileId
    end
    opt Lưu tiến độ form
        FE->>API: PUT /companies/{companyId}/verification/draft
        API-->>FE: round/status/currentStep/snapshotJson
    end
    FE->>API: POST /companies/{companyId}/verification/submit (snapshot + fileIds + confirmed)
    API-->>FE: status SUBMITTED
    FE->>API: GET /companies/{companyId}/verification
    API-->>FE: trạng thái hiện tại
```

Admin mở hồ sơ bằng `GET /companies/{companyId}/verification` và `GET /companies/{companyId}/verification/documents`, tải tệp theo `downloadUrl` hoặc route download, rồi gọi `PATCH /companies/{companyId}/verification/review` với `approved`, `note`, `actorUserId`. FE chủ doanh nghiệp refresh GET verification để lấy kết quả.

### C. Màn đăng ký / đăng nhập khách hàng

```mermaid
sequenceDiagram
    actor Customer as CUSTOMER
    participant FE
    participant API
    FE->>API: POST /api/v1/auth/customer/otp (phone, purpose)
    API-->>FE: expiresInSeconds
    FE->>Customer: Hiện nhập OTP
    FE->>API: POST /api/v1/auth/customer/verify (phone, purpose, code, platform, fullName?)
    API-->>FE: accessToken, refreshToken, account
```

Dùng `purpose=REGISTER` cho tài khoản mới (kèm `fullName`), `LOGIN` cho đăng nhập tài khoản đã có.

### D. Màn tạo và phát hành tour

```mermaid
sequenceDiagram
    actor Owner as BUSINESS_OWNER / INDIVIDUAL
    participant FE
    participant API
    FE->>API: POST /tours/companies/{companyId}
    API-->>FE: tourId, status DRAFT
    loop Upload ít nhất 3 ảnh
        FE->>API: POST /companies/{companyId}/tour-images (multipart file)
        API-->>FE: fileId
    end
    FE->>API: PUT /tours/{tourId}/content (destinations, fileIds, days, inclusions)
    API-->>FE: 204
    opt saleMode JOIN hoặc BOTH
        FE->>API: POST /tours/{tourId}/departures (lịch và giá)
        API-->>FE: departureId
    end
    FE->>API: POST /tours/{tourId}/publish?actorUserId=…
    API-->>FE: status PUBLISHED
```

Khi sửa tour, gọi `PUT /tours/{tourId}/companies/{companyId}`, sau đó gọi lại content nếu thay điểm đến/ảnh/lịch trình/dịch vụ. Ẩn và hiện tour bằng `/hide` và `/show`. Chỉ công ty active + verified mới publish được.

### E. Màn catalog khách hàng

1. FE gọi `GET /api/v1/tours` với từ khóa/bộ lọc/phân trang.
2. Khi mở thẻ, gọi `GET /api/v1/tours/{slug}`.
3. Dùng `images[].url` để hiển thị ảnh; lấy lịch còn chỗ từ `departures[]`.
4. Với saleMode `PRIVATE` hoặc `BOTH`, hiện CTA yêu cầu báo giá. Với `JOIN` hoặc `BOTH`, hiện lịch khởi hành.

### F. Màn yêu cầu và xử lý báo giá tour riêng

```mermaid
sequenceDiagram
    actor Customer as Khách
    actor Sale as Doanh nghiệp / Sale
    participant FE
    participant API
    Customer->>FE: Điền form tour riêng
    FE->>API: POST /tours/{tourId}/quote-requests (public)
    API-->>FE: requestId, code, status NEW
    Sale->>FE: Mở danh sách báo giá
    FE->>API: GET /companies/{companyId}/quote-requests
    Sale->>FE: Mở một yêu cầu
    FE->>API: GET /quote-requests/{requestId} + /quotations
    Sale->>FE: Gửi báo giá
    FE->>API: POST /quote-requests/{requestId}/quotations
    API-->>FE: quotation version, status SENT
    Customer->>FE: Đồng ý báo giá
    FE->>API: POST /quote-requests/{requestId}/status?status=ACCEPTED
    Sale->>FE: Xác nhận tiền cọc
    FE->>API: POST /quote-requests/{requestId}/status?status=DEPOSITED&depositAmount=…
    Sale->>FE: Tạo đoàn
    FE->>API: POST /quote-requests/{requestId}/event
    API-->>FE: event draft, request status DONE
```

Gửi lại báo giá tạo version mới. Nếu không thành, gửi `status=LOST` và `reason`. Các API quote hiện dùng actorUserId trong body/query như mục 5.

## Quy ước

- API cần đăng nhập: `Authorization: Bearer <accessToken>`.
- Lấy `actorUserId` từ `account.id` trong response auth; một số API quản trị yêu cầu gửi trường này trong body/query.
- Role hệ thống: `SUPER_ADMIN`, `BUSINESS_OWNER`, `INDIVIDUAL`, `CUSTOMER`. `SUPER_ADMIN` không đăng ký qua form doanh nghiệp.
- Lỗi validation thường là `400 ProblemDetail` kèm `errors`; lỗi nghiệp vụ `422`; không tìm thấy `404`; dữ liệu trùng `409`; token sai `401`.

## 1. Đăng ký và đăng nhập

### BUSINESS_OWNER / INDIVIDUAL

1. `POST /api/v1/signups` (public):

```json
{
  "accountType": "BUSINESS_OWNER",
  "fullName": "Nguyễn Minh An",
  "phone": "0912345678",
  "email": "an@example.com",
  "companyName": "Công ty Du lịch An",
  "companyType": "TRAVEL_DOMESTIC",
  "inviteCode": null,
  "termsAccepted": true
}
```

`accountType`: `BUSINESS_OWNER` hoặc `INDIVIDUAL`. Chủ doanh nghiệp cần `companyName`, `companyType`; giá trị loại hình: `TRAVEL_DOMESTIC`, `TRAVEL_INTL`, `AGENCY`, `EVENT`, `OTHER`. INDIVIDUAL gửi `inviteCode` nếu được mời bởi doanh nghiệp.

Response: `{ "signupId": 123, "otpExpiresInSeconds": 300, "otpChannels": ["EMAIL"], "developmentCode": "123456" }`. `otpChannels` cho biết mã đã gửi tới đâu (`SMS` = số điện thoại, `EMAIL` = email trong form; do cấu hình server quyết định) để FE hiện câu "Mã đã gửi tới email …". `developmentCode` chỉ dùng ở dev khi bật cấu hình expose OTP.

2. `POST /api/v1/signups/{signupId}/confirm`:

```json
{ "code": "123456" }
```

Response: `{ "userId": 45, "companyId": 12, "accountType": "BUSINESS_OWNER" }`; `companyId` có thể null với INDIVIDUAL.

3. Đăng nhập cổng admin: `POST /api/v1/auth/admin/otp` body `{ "phone": "0912345678" }` (nhận SMS) **hoặc** `{ "email": "an@congty.vn" }` (nhận email), tiếp theo `POST /api/v1/auth/admin/verify` với đúng phone/email đã dùng:

```json
{ "phone": "0912345678", "code": "123456", "platform": "WEB", "deviceName": "Chrome desktop" }
{ "email": "an@congty.vn", "code": "123456", "platform": "WEB", "deviceName": "Chrome desktop" }
```

Response xin mã: `{ "expiresInSeconds": 300, "channel": "EMAIL", "developmentCode": null }`.

`platform`: `WEB`, `ANDROID`, `IOS`. Response auth:

```json
{
  "accessToken": "…", "refreshToken": "…", "tokenType": "Bearer", "expiresIn": 900,
  "account": { "id": 45, "phone": "0912345678", "email": "an@congty.vn", "fullName": "Nguyễn Minh An", "accountType": "BUSINESS_OWNER" }
}
```

**OTP qua SMS hoặc email** (áp dụng cho cổng admin và CUSTOMER):

- Gửi **đúng một** trong `phone` hoặc `email`. Gửi cả hai hoặc không gửi trả 422 `"Nhập số điện thoại hoặc email"`; email sai định dạng trả 400.
- Kênh nào được bật do server cấu hình. Kênh đang tắt trả 422 `"Chưa hỗ trợ nhận mã xác thực qua email"` (hoặc `"... qua số điện thoại"`).
- Response có `channel` (`SMS` | `EMAIL`) để FE hiện đúng câu thông báo. `account.email` có thể null; `account.phone` null với tài khoản tạo bằng email.

### CUSTOMER

1. `POST /api/v1/auth/customer/otp`: `{ "phone": "0987654321", "purpose": "REGISTER" }` hoặc `{ "email": "mai@example.com", "purpose": "REGISTER" }`. `purpose`: `REGISTER` hoặc `LOGIN`. Đăng ký bằng email tạo tài khoản CUSTOMER không có số điện thoại.
2. `POST /api/v1/auth/customer/verify`:

```json
{ "phone": "0987654321", "purpose": "REGISTER", "code": "123456", "fullName": "Trần Mai", "platform": "WEB", "deviceName": "Chrome desktop" }
```

Khi `purpose=REGISTER`, gửi `fullName`. Xác minh bằng email thì thay `phone` bằng `email`. Response dùng cùng cấu trúc AuthResult ở trên.

### Đăng nhập Google / Facebook

FE/app tự lấy token bằng SDK của nhà cung cấp rồi gửi lên backend. Backend xác minh token và trả AuthResult như đăng nhập OTP.

| Provider | Token gửi lên | SDK |
|---|---|---|
| `GOOGLE` | **ID token** (JWT, `credential` của Google Identity Services / `idToken` của Google Sign-In) | Web: Google Identity Services. Android/iOS: Google Sign-In |
| `FACEBOOK` | **User access token** | Facebook Login SDK, xin quyền `public_profile`, `email` |

Body chung:

```json
{ "provider": "GOOGLE", "token": "eyJhbGciOiJSUzI1NiIs…", "platform": "WEB", "deviceName": "Chrome desktop" }
```

- `POST /api/v1/auth/customer/social`: đăng nhập khách. Chưa có tài khoản thì tự tạo `CUSTOMER` (tài khoản mới có thể chưa có số điện thoại: `account.phone` = `null`).
- `POST /api/v1/auth/admin/social`: đăng nhập cổng admin. **Chỉ dùng được sau khi đã liên kết** Google/Facebook với tài khoản quản trị (xem dưới); không tự tạo tài khoản.

Lỗi FE cần xử lý (đều là ProblemDetail, hiển thị `detail`):

| HTTP | Khi nào |
|---|---|
| `401` | Token sai/hết hạn; tài khoản chưa liên kết (cổng admin); dùng tài khoản admin để vào cổng khách hoặc ngược lại; tài khoản bị khoá |
| `409` | Email của Google/Facebook đã thuộc một tài khoản khác. Hướng người dùng đăng nhập bằng số điện thoại rồi liên kết trong cài đặt |
| `422` | Facebook không trả email nên không tạo được tài khoản; hoặc server chưa cấu hình provider |

Backend **không tự gộp** tài khoản theo email: email trong hệ thống chưa được xác minh, gộp tự động sẽ cho phép chiếm tài khoản.

### Liên kết Google / Facebook (màn cài đặt tài khoản)

Cần Bearer. Thay `{portal}` bằng `customer` hoặc `admin` theo cổng đang đăng nhập.

- `GET /api/v1/auth/{portal}/identities`: danh sách đã liên kết `[{ "provider": "GOOGLE", "email": "…", "displayName": "…", "linkedAt": "…", "lastUsedAt": "…" }]`.
- `POST /api/v1/auth/{portal}/identities` body `{ "provider": "GOOGLE", "token": "…" }`: liên kết, trả danh sách mới. `409` nếu tài khoản Google đó đã gắn với user khác, hoặc user đã liên kết một tài khoản Google khác.
- `DELETE /api/v1/auth/{portal}/identities/GOOGLE`: huỷ liên kết, trả `204`. `422` nếu đó là cách đăng nhập duy nhất (tài khoản không có số điện thoại).

### Phiên đăng nhập

- `GET /api/v1/auth/admin/me` hoặc `/api/v1/auth/customer/me` (Bearer). T?i kho?n doanh nghi?p tr? companyId trong account ?? FE m? ??ng khu v?c c?ng ty.
- `POST /api/v1/auth/admin/session/refresh` hoặc `/customer/session/refresh`: body `{ "refreshToken": "…" }`, trả AuthResult mới.
- `POST /api/v1/auth/admin/session/logout` hoặc `/customer/session/logout`: cùng body, trả `204`.

## 2. Xác minh doanh nghiệp

### Upload giấy tờ

`POST /api/v1/companies/{companyId}/verification/documents`, `multipart/form-data`, field `file`. PDF/JPG/PNG, tối đa 15 MB. Response chứa `id`; dùng ID đó làm `fileId` khi nộp hồ sơ. Tệp lưu trên R2, DB giữ metadata/object key.

```json
{ "id": 501, "companyId": 12, "fileName": "business-registration.pdf", "mimeType": "application/pdf", "sizeBytes": 240123, "purpose": "DOCUMENT" }
```

### Lưu nháp và nộp

`PUT /api/v1/companies/{companyId}/verification/draft`:

```json
{ "currentStep": 2, "snapshot": { "companyName": "Công ty Du lịch An", "address": "Hà Nội" } }
```

`currentStep` từ 1 đến 5; `snapshot` là JSON theo cấu trúc form FE.

`POST /api/v1/companies/{companyId}/verification/submit`:

```json
{
  "snapshot": { "companyName": "Công ty Du lịch An" },
  "confirmed": true,
  "documents": [
    { "kind": "BUSINESS_REG", "fileId": 501, "docNo": "0101234567" },
    { "kind": "TRAVEL_LICENSE", "fileId": 502, "docNo": "GP-LH-001" }
  ]
}
```

`kind`: `BUSINESS_REG`, `TRAVEL_LICENSE`, `REP_ID`, `OTHER`. `BUSINESS_REG` bắt buộc; loại hình `TRAVEL_*` cần thêm `TRAVEL_LICENSE`; `confirmed` phải là true và hồ sơ ở bước 5.

### Theo dõi và admin review

- `GET /api/v1/companies/{companyId}/verification`: trạng thái vòng mới nhất, currentStep, snapshot.
- `GET /api/v1/companies/{companyId}/verification/documents`: danh sách `fileId`, `fileName`, `kind`, `docNo`, `status`, `downloadUrl`.
- Tải giấy tờ: `GET /api/v1/companies/{companyId}/verification/documents/{fileId}` (Bearer).
- Admin review: `PATCH /api/v1/companies/{companyId}/verification/review` body `{ "approved": false, "note": "Ảnh giấy phép chưa rõ", "actorUserId": 1 }`. Nếu từ chối, gửi note để FE hiện lý do.

## 3. Quản lý tour

### Catalog

- `GET /api/v1/tours`: query tùy chọn `keyword`, `destinationId`, `categoryId`, `minDays`, `maxDays`, `minPrice`, `maxPrice`, `month`, `page` (0), `size` (20), `sort` (`nextDeparture`).
- `GET /api/v1/tours/{slug}`: detail gồm điểm đến, ảnh, lịch trình, bao gồm/không bao gồm, ngày khởi hành còn chỗ.
- Theo middleware hiện tại, catalog cần Bearer; endpoint đọc ảnh tour là public.

### Tạo/cập nhật thông tin cơ bản

Tạo `POST /api/v1/tours/companies/{companyId}`; sửa `PUT /api/v1/tours/{tourId}/companies/{companyId}`:

```json
{
  "categoryId": 3, "slug": "ha-long-2n1d", "title": "Hạ Long 2 ngày 1 đêm",
  "durationDays": 2, "durationNights": 1, "departFrom": "Hà Nội",
  "transport": "Xe du lịch", "cancelPolicy": "Báo trước 7 ngày để được hoàn tiền",
  "description": "Tour khám phá vịnh Hạ Long", "actorUserId": 45,
  "code": "HL-2N1D", "summary": "Ngắm vịnh và nghỉ đêm trên du thuyền",
  "meetingPoint": "18 Lý Thái Tổ, Hà Nội", "saleMode": "BOTH",
  "privateMinPax": 10, "privateRefPrice": 2500000
}
```

`saleMode`: `JOIN`, `PRIVATE`, `BOTH`. Với PRIVATE/BOTH, `privateMinPax` từ 2 đến 500. Tên tour 10–120 ký tự; durationDays 1–30; durationNights không vượt durationDays. Chỉ công ty active và verified mới phát hành được.

Response create `201`, update `200`: `id`, `slug`, `title`, `durationDays`, `durationNights`, `departFrom`, `priceFrom`, `nextDeparture`, `categoryName`, `companyId`, `status`.

### Ảnh R2 và nội dung tour

Upload từng ảnh qua `POST /api/v1/companies/{companyId}/tour-images`, multipart field `file`. Chỉ JPG/PNG, tối đa 10 MB. Dùng response `id` làm `fileId` khi lưu content. URL ảnh public: `GET /api/v1/companies/{companyId}/tour-images/{fileId}`.

`PUT /api/v1/tours/{tourId}/content`:

```json
{
  "destinations": [{ "destinationId": 21, "primary": true }],
  "images": [
    { "fileId": 601, "alt": "Vịnh Hạ Long", "sortOrder": 0 },
    { "fileId": 602, "alt": "Du thuyền", "sortOrder": 1 },
    { "fileId": 603, "alt": "Hang Sửng Sốt", "sortOrder": 2 }
  ],
  "days": [{ "dayNo": 1, "title": "Hà Nội – Hạ Long", "stops": [
    { "atTime": "07:00:00", "title": "Đón khách", "sortOrder": 0 }
  ] }],
  "inclusions": [
    { "kind": "INCLUDED", "content": "Xe đưa đón khứ hồi", "sortOrder": 0 },
    { "kind": "EXCLUDED", "content": "Chi phí cá nhân", "sortOrder": 0 }
  ],
  "actorUserId": 45
}
```

Yêu cầu: tối thiểu một destination, 3 ảnh R2, số day bằng `durationDays`, mỗi day có title và stop, ít nhất một inclusion `INCLUDED`. Thành công `204`.

### Publish và departure

- `POST /api/v1/tours/{tourId}/publish?actorUserId=45`: DRAFT → PUBLISHED.
- `POST /api/v1/tours/{tourId}/hide?actorUserId=45`: PUBLISHED → HIDDEN.
- `POST /api/v1/tours/{tourId}/show?actorUserId=45`: HIDDEN → PUBLISHED.
- Lịch: `GET/POST /api/v1/tours/{tourId}/departures`; sửa `PUT /api/v1/tours/{tourId}/departures/{departureId}`; status `PATCH /api/v1/tours/{tourId}/departures/{departureId}/status`.

Body create/update departure: `{ "departDate": "2027-01-15", "adultPrice": 2500000, "childPrice": 1800000, "capacity": 30, "description": "Cuối tuần", "actorUserId": 45 }`. Status body `{ "status": "CLOSED", "actorUserId": 45 }`; status `OPEN`, `CLOSED`, `CANCELLED`. PRIVATE không có departures; departDate phải tương lai.

## 4. Yêu cầu báo giá tour riêng

### Khách tạo yêu cầu

`POST /api/v1/tours/{tourId}/quote-requests` (guest/public):

```json
{
  "contactName": "Lê Hoàng Nam", "contactPhone": "0988765120", "contactEmail": "nam@example.com",
  "groupName": "Câu lạc bộ K45", "needVat": true, "adults": 24, "children": 0,
  "desiredDate": "2027-01-15", "flexDays": 3, "pickup": "Hà Nội",
  "budgetPerPax": 4000000, "note": "Cần phòng họp nhỏ buổi tối ngày đầu"
}
```

Tour phải PUBLISHED, mode PRIVATE/BOTH, tổng khách đạt `privateMinPax`. Status khởi tạo `NEW`.

### Doanh nghiệp xử lý

- List: `GET /api/v1/companies/{companyId}/quote-requests?tourId=12&status=NEW` (query tùy chọn).
- Detail: `GET /api/v1/quote-requests/{requestId}`.
- Danh sách version: `GET /api/v1/quote-requests/{requestId}/quotations`.
- Gửi/sửa báo giá: `POST /api/v1/quote-requests/{requestId}/quotations`:

```json
{
  "priceMode": "PER_PAX", "adultPrice": 3800000, "childPrice": 2500000,
  "totalAmount": 91200000, "depositPercent": 30,
  "departDate": "2027-01-15", "validUntil": "2027-01-05",
  "adjustments": "Bao gồm phòng họp", "actorUserId": 45, "description": "Báo giá lần đầu"
}
```

`priceMode`: `PER_PAX` hoặc `TOTAL`; validUntil không sau departDate. Gửi lại tạo version mới, version `SENT` trước thành `SUPERSEDED`; request thành `QUOTED`.

### Đồng ý, cọc, tạo đoàn

`POST /api/v1/quote-requests/{requestId}/status` query:

- Khách đồng ý: `status=ACCEPTED&actorUserId={id}`.
- Đã nhận cọc: `status=DEPOSITED&actorUserId={id}&depositAmount=20000000`.
- Không thành: `status=LOST&actorUserId={id}&reason=Khách%20đổi%20kế%20hoạch`.
- Khi đã nhận cọc, tạo đoàn nháp: `POST /api/v1/quote-requests/{requestId}/event?actorUserId={id}`.

Luồng: `NEW → QUOTED → ACCEPTED → DEPOSITED → DONE`; `LOST` là nhánh đóng. Tạo đoàn chỉ chạy từ DEPOSITED và cần quotation được khách đồng ý.

## 5. Thông báo realtime (SignalR)

Thông báo trong app (chuông) lưu ở `sys_notification` (channel `APP`). Backend đẩy realtime qua SignalR hub `/hubs/notifications`. Dùng thư viện `@microsoft/signalr` như khi backend là ASP.NET Core.

| Việc | API |
|---|---|
| Danh sách (mới nhất trước) | `GET /api/v1/system/notifications?page=0&size=20` |
| Số chưa đọc | `GET /api/v1/system/notifications/unread-count` → `{ "unread": 3 }` |
| Đánh dấu 1 cái đã đọc | `PATCH /api/v1/system/notifications/{id}/read` → `true/false` |
| Đánh dấu tất cả đã đọc | `POST /api/v1/system/notifications/read-all` → `{ "updated": 3 }` |
| SUPER_ADMIN gửi thông báo | `POST /api/v1/system/admin/notifications` `{ userId, category, title?, body, linkUrl?, refType?, refId?, companyId? }` → 201 |

`category`: `BOOKING`, `EVENT`, `REMINDER`, `HR`, `BILLING`, `SYSTEM`.

Sự kiện server gửi tới client:

| Tên | Tham số |
|---|---|
| `ReceiveNotification` | object giống một phần tử của danh sách: `{ id, channel, category, title, body, linkUrl, createdAt, readAt }` |
| `UnreadCountChanged` | `{ unread }`. Gửi khi có thông báo mới và khi đánh dấu đã đọc, kể cả từ tab hoặc thiết bị khác |

```ts
import { HubConnectionBuilder, HttpTransportType, LogLevel } from "@microsoft/signalr";

const connection = new HubConnectionBuilder()
  .withUrl(`${API_BASE}/hubs/notifications`, {
    accessTokenFactory: () => getAccessToken(),   // luôn trả token còn hạn (đã refresh)
    transport: HttpTransportType.WebSockets,      // server chỉ hỗ trợ WebSockets
  })
  .withAutomaticReconnect()
  .configureLogging(LogLevel.Warning)
  .build();

connection.on("ReceiveNotification", (n) => prependToBell(n));
connection.on("UnreadCountChanged", ({ unread }) => setBadge(unread));
connection.onreconnected(() => refetchNotificationsAndCount()); // tin lúc mất kết nối không được gửi lại

await connection.start();
await refetchNotificationsAndCount();
```

Lưu ý:
- Hub không có phương thức gọi từ client. `connection.invoke(...)` sẽ báo lỗi; đọc và đánh dấu đã đọc dùng REST.
- Token chỉ được kiểm tra lúc kết nối. Khi logout hoặc đổi tài khoản, gọi `connection.stop()`.
- Không nhận long polling hay Server-Sent Events. Nếu dùng `skipNegotiation: true` thì phải chỉ định `transport: WebSockets`.

## 6. Những điểm FE cần biết

- Detail tour hiện chưa trả `summary`, `meetingPoint`, `saleMode`, `privateMinPax`, `privateRefPrice`, dù API save đã nhận/lưu các trường này.
- Quote request public hiện không gắn với userId đăng nhập.
- Chưa có tích hợp gửi SMS/email khi doanh nghiệp gửi báo giá.
- Kiểm tra quyền theo thành viên company chưa chặt trên mọi API quản trị; không dựa vào ẩn nút FE làm cơ chế bảo mật.

