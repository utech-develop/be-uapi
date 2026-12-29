# Backend (be/) — Quy tắc cho AI coding agent

> Quy tắc chung của monorepo (hợp đồng API FE↔BE, lệnh kiểm tra, ngôn ngữ) nằm ở `../AGENTS.md`. Nếu file đó chưa có trong ngữ cảnh, hãy đọc nó trước.

Java 21 · Spring Boot 3.5 · Maven multi-module · PostgreSQL · Spring Data JPA · Flyway · Lombok · MapStruct · ArchUnit.
Base package: `com.unou`.

## Lệnh

```bash
./mvnw clean install                        # build + ArchUnit (Windows: mvnw.cmd)
docker compose up -d                        # PostgreSQL (unou/unou/unou)
./mvnw -pl bootstrap -am spring-boot:run    # chạy app, profile dev
```

Cổng có thể đổi bằng `DB_PORT`, `SERVER_PORT`. Không dùng `mvn` toàn cục; dùng wrapper.

## Module và phụ thuộc (bắt buộc)

```
presentation ──► application ──► domain
infrastructure ──► application, domain
bootstrap ──► tất cả (composition root; không module nào phụ thuộc bootstrap)
```

| Module | Được dùng | Cấm |
|---|---|---|
| `domain` | JDK (+ Lombok compile-time) | Spring, JPA/Jakarta, MapStruct, mọi module khác |
| `application` | `domain`, `spring-tx` (`@Transactional`), MapStruct | Spring khác (`@Service`, `@Component`, `@Autowired`…), JPA, web |
| `infrastructure` | `application`, `domain`, Spring Data JPA, Flyway | `presentation`, `bootstrap` |
| `presentation` | `application` (port.in + DTO + exception), Spring Web, Validation | `domain`, `infrastructure` |
| `bootstrap` | tất cả | — |

Các quy tắc này được kiểm tra bởi `architecture-test/.../CleanArchitectureTest.java`. **Không sửa test ArchUnit để làm build xanh**; sửa code cho đúng tầng. Không thêm dependency Maven vào sai module (ví dụ JPA vào `application`).

## Thêm một feature

**Trước khi thêm feature mới, đọc `../docs/ai/be-add-feature.md`** (các bước theo từng module, file mẫu, lỗi hay gặp). Tóm tắt bắt buộc:

- Làm từ trong ra ngoài: domain → application → infrastructure → presentation → bootstrap.
- Domain model và JPA entity là 2 class riêng; mapper MapStruct nằm ở infrastructure.
- Use case không có annotation Spring; đăng ký `@Bean` trong `bootstrap/.../config/UseCaseConfig.java`.
- Mỗi package mới có `package-info.java`.

## Quy tắc code

- **Constructor injection** qua `@RequiredArgsConstructor` + field `private final`. Cấm `@Autowired` trên field (ArchUnit chặn).
- Controller không gọi repository, port.out hay class trong `usecase` — chỉ interface port.in.
- Dùng `record` cho DTO, request, response, command, query, result, value object.
- Lỗi HTTP do `presentation/exception/GlobalExceptionHandler` xử lý, trả `ProblemDetail`. Không try/catch rồi tự build response lỗi trong controller. Thêm loại lỗi mới: tạo subclass `ApplicationException` và thêm `@ExceptionHandler` tương ứng.
- Không dùng `Optional` làm field hay tham số; chỉ làm kiểu trả về.
- Không log dữ liệu nhạy cảm. Dùng `@Slf4j`.

## Database

- Schema do **Flyway** sở hữu; `ddl-auto: validate`. Mọi thay đổi bảng = file migration mới.
- **Không bao giờ sửa migration đã tồn tại** (đã có thể chạy ở môi trường khác). Sửa bằng migration mới.
- Tên bảng/cột: `snake_case`, bảng **số ít**, có **tiền tố theo nhóm**: `trv_` (Du lịch và sự kiện), `gam_` (Khám phá), `org_` (Doanh nghiệp), `sys_` (Hệ thống). Ví dụ `trv_tour`, `org_company`, `sys_user`.
- Khóa chính: `id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY`. Khóa ngoại kiểu `bigint`, tên `<bảng>_id` (`tour_id`, `company_id`).
- Mọi bảng có 5 cột chung ở cuối: `description text`, `created_by bigint REFERENCES sys_user(id)`, `created_at timestamptz NOT NULL DEFAULT now()`, `updated_by bigint REFERENCES sys_user(id)`, `updated_at timestamptz NOT NULL DEFAULT now()`.
- Trạng thái/loại: `varchar` + `CHECK (... IN (...))`, giá trị viết HOA; entity map bằng enum `@Enumerated(EnumType.STRING)`.
- Đặt tên index `ix_<bảng>_<mục đích>`, unique index `uq_<bảng>_<mục đích>`.
- JPA entity kế thừa `infrastructure/.../persistence/entity/AuditableJpaEntity` (id `Long` identity + 5 cột chung), đặt trong package theo nhóm: `entity/travel`, `entity/organization`, `entity/system` (enum ở `<nhóm>/enums`). Quan hệ trong cùng nhóm dùng `@ManyToOne(fetch = LAZY)`; tham chiếu sang nhóm khác giữ dạng id `Long`.
- JPA entity phải khớp migration, nếu không app sẽ fail khi khởi động (validate).

## Thiết kế: làm theo `design/`

Thư mục `design/` là nguồn sự thật (xem `design/README.md`): mockup admin, mockup cổng khách, ERD.

Khi được yêu cầu làm API cho một màn hoặc một tính năng:

1. Mở màn tương ứng trong `design/mockup-admin.html` (route `#<tên>`) hoặc `design/mockup-cong-khach.html`. Đọc ô nhập, nút, trạng thái, câu báo lỗi và trạng thái trống của màn đó.
2. Đọc phần liên quan trong `design/erd/erd-dang-ky-va-tour.html`: bảng, luồng dữ liệu, quy tắc backend.
3. Dùng bảng có sẵn trong migration. Chỉ tạo migration mới khi màn cần thứ ERD chưa có, và nói rõ trong mô tả PR.
4. API: tiền tố `/api/v1`, danh từ số nhiều, tài nguyên của doanh nghiệp nằm dưới `/api/v1/companies/{companyId}/…`, thao tác đổi trạng thái là `POST …/{id}/<động từ>` (VD `/tours/{id}/publish`). Trường JSON `camelCase`. Lỗi validate trả `ProblemDetail` kèm danh sách trường lỗi, câu báo lỗi lấy đúng chữ trong mockup.
5. Chỗ mockup và ERD chưa rõ hoặc mâu thuẫn: hỏi lại, đừng tự đoán.

## Gửi email và OTP

- **Email**: use case gọi `EmailUseCase` (port.in), không gọi SMTP trực tiếp. Email nào cũng lưu vào `sys_notification` (channel `EMAIL`), lỗi thì tự thử lại (`email.dispatch.*`).
  - `queueTemplate(...)`: xếp hàng, bộ quét gửi sau vài giây. Dùng cho thông báo không gấp (booking, nhắc lịch…).
  - `sendTemplateNow(...)`: gửi ngay trong request. Dùng cho OTP hoặc email người dùng đang chờ.
  - `queue` / `sendNow`: nội dung tự soạn. Ưu tiên dùng mẫu.
- **Mẫu email** nằm ở `sys_notification_template` (code + channel `EMAIL`), biến viết `{{ten}}` và được escape HTML khi chèn vào body. Thêm mẫu mới: thêm hằng vào `application/.../dto/command/EmailTemplateCode`, seed bằng migration mới, ghi rõ biến trong javadoc. Thiếu biến thì báo lỗi, email không được gửi.
- **OTP**: dùng `OtpDispatcher` (sinh mã, kiểm tra kênh được bật, gửi SMS hoặc email). Luồng OTP mới: thêm hằng vào `OtpFlow` (khóa `auth.otp.channels.<khóa>`), thêm dòng cấu hình vào `application.yml`, mẫu email riêng nếu cần. Nơi nhận dùng `OtpTarget.of(phone, email)`; lưu mã qua `AuthPort.createOtp(target, …)`.
- Cấu hình SMTP xem `../DEPLOYMENT.md`. Profile dev không có SMTP chỉ ghi log và trả `developmentCode`.

## Cấu hình

- `application.yml`: cấu hình chung. `application-dev.yml`: local (giá trị mặc định qua `${VAR:default}`). `application-prod.yml`: chỉ đọc biến môi trường, không hard-code secret.
- Không bật `spring.jpa.open-in-view`.

## Test

- `architecture-test`: quy tắc kiến trúc. Thêm rule ArchUnit khi đưa ra quy ước mới.
- Unit test domain/application: JUnit 5 thuần, không Spring context; mock port.out.
- Test cần DB: Testcontainers PostgreSQL (không dùng H2). `mvn clean install` phải chạy được mà không cần DB đang chạy.
