# Backend (be/) — Quy tắc cho AI coding agent

> Quy tắc chung của monorepo (hợp đồng API FE↔BE, lệnh kiểm tra, ngôn ngữ) nằm ở `../AGENTS.md`. Nếu file đó chưa có trong ngữ cảnh, hãy đọc nó trước.

Java 21 · Spring Boot 3.5 · Maven multi-module · PostgreSQL · Spring Data JPA · Flyway · Lombok · MapStruct · ArchUnit.
Base package: `com.unou`. Feature tham chiếu: `Sample`.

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
- `BaseJpaEntity` (id `UUID`) chỉ còn cho feature mẫu `Sample`; không dùng cho bảng mới.
- JPA entity phải khớp migration, nếu không app sẽ fail khi khởi động (validate).

## Cấu hình

- `application.yml`: cấu hình chung. `application-dev.yml`: local (giá trị mặc định qua `${VAR:default}`). `application-prod.yml`: chỉ đọc biến môi trường, không hard-code secret.
- Không bật `spring.jpa.open-in-view`.

## Test

- `architecture-test`: quy tắc kiến trúc. Thêm rule ArchUnit khi đưa ra quy ước mới.
- Unit test domain/application: JUnit 5 thuần, không Spring context; mock port.out.
- Test cần DB: Testcontainers PostgreSQL (không dùng H2). `mvn clean install` phải chạy được mà không cần DB đang chạy.
