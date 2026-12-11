# Unou Backend — Clean Architecture skeleton

Spring Boot 3.5 · Java 21 · Maven multi-module · PostgreSQL · Spring Data JPA · Flyway · Lombok · MapStruct · ArchUnit

> Đây là khung dự án với feature `Sample` làm ví dụ CRUD theo Clean Architecture.

## Kiến trúc

```
            ┌──────────────┐        ┌────────────────┐
            │ presentation │        │ infrastructure │
            │ (REST, in)   │        │ (JPA, out)     │
            └──────┬───────┘        └───────┬────────┘
                   │ port.in                │ implements port.out
                   ▼                        ▼
            ┌───────────────────────────────────────┐
            │              application              │
            │  port.in / port.out / usecase / dto   │
            └──────────────────┬────────────────────┘
                               ▼
            ┌───────────────────────────────────────┐
            │          domain (pure Java)           │
            └───────────────────────────────────────┘

   bootstrap = composition root: depends on all modules, wires the beans
```

| Module | Phụ thuộc | Vai trò |
|---|---|---|
| `domain` | (không gì cả) | Entity/aggregate, value object, domain exception, domain service, domain event. Java thuần. |
| `application` | `domain`, `spring-tx` | Use case (`port.in`) + implementation (`usecase`), port ra ngoài (`port.out`), DTO command/query/result, mapper. Không dùng `@Service`. |
| `infrastructure` | `application`, `domain` | JPA entity (tách khỏi domain model), Spring Data repository, adapter implement `port.out`, mapper, external client, messaging, config. |
| `presentation` | `application` | REST controller, request/response, mapper, `GlobalExceptionHandler` (RFC 9457 `ProblemDetail`). |
| `bootstrap` | tất cả | `@SpringBootApplication`, đăng ký use case thành bean (`UseCaseConfig`), `application*.yml`, Flyway migration. |
| `architecture-test` | `bootstrap` (test) | ArchUnit kiểm tra các quy tắc phụ thuộc. |

### Luồng của feature mẫu

```
POST /api/v1/samples
  SampleController ──(SampleRestMapper)──► CreateSampleCommand
      └─► CreateSampleUseCase (port.in)
            └─ CreateSampleService (usecase, bean khai báo trong bootstrap/UseCaseConfig)
                 ├─ Sample.create(...)                    (domain)
                 └─ SampleRepositoryPort.save(...)        (port.out)
                      └─ SamplePersistenceAdapter         (infrastructure)
                           ├─ SamplePersistenceMapper     Sample ⇄ SampleJpaEntity
                           └─ SampleJpaRepository         (Spring Data JPA)
```

### Quy tắc (được ArchUnit kiểm tra — `architecture-test/.../CleanArchitectureTest.java`)

- Phụ thuộc chỉ hướng vào trong: presentation → application → domain; infrastructure → application/domain; không ai phụ thuộc bootstrap.
- `domain` chỉ dùng JDK (không Spring, không JPA).
- `application` chỉ dùng domain + JDK + `spring-tx` + MapStruct.
- `presentation` không phụ thuộc `domain` hay `infrastructure`.
- Controller không gọi `port.out`, `usecase` hay repository; chỉ gọi interface `port.in`.
- Use case không gắn `@Service`/`@Component`.
- `@Entity` chỉ nằm trong `infrastructure.persistence.entity`; Spring Data repository chỉ nằm trong `infrastructure.persistence.repository`.
- Không dùng field injection (chỉ constructor injection, qua `@RequiredArgsConstructor`).

Vì `presentation` không được biết `domain`, use case cần chuyển `DomainException` thành `ApplicationException` trước khi ném ra ngoài.

## Yêu cầu

- JDK 21+ (build với `release 21`)
- Docker (cho PostgreSQL)
- Không cần cài Maven: dùng Maven Wrapper (`mvnw` / `mvnw.cmd`)

## Build

```bash
./mvnw clean install          # Windows: mvnw.cmd clean install
```

Lệnh này build mọi module và chạy test ArchUnit. Không cần database.

## Chạy

```bash
# 1. Khởi động PostgreSQL (db/user/password: unou/unou/unou)
docker compose up -d

# 2a. Chạy từ jar
java -jar bootstrap/target/unou-backend-exec.jar

# 2b. Hoặc dùng Maven
./mvnw -pl bootstrap -am spring-boot:run
```

Flyway sẽ tự chạy các migration trong `db/migration` khi khởi động. Profile mặc định là `dev`.

### Chạy bằng Docker

```bash
copy .env.example .env       # PowerShell; Linux/macOS: cp .env.example .env
docker compose up --build -d
docker compose logs -f app
```

API chạy tại `http://localhost:${SERVER_PORT:-8080}`. Compose khởi động PostgreSQL trước,
đợi database healthy rồi mới chạy app. Dừng bằng `docker compose down`; dữ liệu database
được giữ trong volume. Xóa cả dữ liệu local bằng `docker compose down -v`.

Có thể build image riêng bằng `docker build -t unou-backend:local .`. Image chạy bằng user
không đặc quyền `10001`, lắng nghe cổng `8080`, và dùng Java container-aware memory settings.
Compose dùng profile `prod` cùng biến môi trường DB; `.env` chỉ dành cho local development.
Khi deploy, cung cấp `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` và `DB_POOL_SIZE` từ Secret/config
của môi trường, không đưa file `.env` vào image.

Actuator chỉ expose health endpoint. Kubernetes có thể dùng `/livez` làm liveness probe và
`/readyz` làm readiness probe; readiness kiểm tra cả PostgreSQL. Container chạy UID `10001`
và hỗ trợ graceful shutdown với thời gian chờ 20 giây.

Các endpoint CRUD mẫu:

```bash
curl -i -X POST http://localhost:8080/api/v1/samples \
     -H "Content-Type: application/json" -d '{"name":"demo"}'
```

`GET /api/v1/samples`, `GET /api/v1/samples/{id}`, `PUT /api/v1/samples/{id}` và
`DELETE /api/v1/samples/{id}` hoàn thiện bộ CRUD mẫu. Persistence dùng `BaseJpaEntity`
(UUID, `createdAt`, `updatedAt`) và `BaseJpaRepository`; feature mới có thể kế thừa hai
base class này, còn port/use case vẫn khai báo theo nghiệp vụ của từng feature.

### Validation và request middleware

- DTO request dùng Jakarta Bean Validation (`@NotBlank`, `@Size`, ...) cùng `@Valid` ở controller.
- `BaseRequestValidator` cho phép chạy cùng bộ constraint khi cần validate request bên ngoài luồng binding MVC.
- `GlobalExceptionHandler` chuẩn hóa lỗi thành `ProblemDetail` với HTTP 400 và danh sách field lỗi.
- `RequestIdFilter` nhận hoặc tạo `X-Request-Id`, trả ID trong response header và đưa ID vào MDC/log để tra cứu request.

### Biến môi trường

| Biến | Mặc định | Dùng cho |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `dev` | `dev` hoặc `prod` |
| `SERVER_PORT` | `8080` | cổng HTTP |
| `DB_HOST`, `DB_PORT`, `DB_NAME` | `localhost`, `5432`, `unou` | profile dev (`DB_PORT` cũng là cổng host trong docker-compose) |
| `DB_USERNAME`, `DB_PASSWORD` | `unou` / `unou` | profile dev; **bắt buộc** với prod |
| `DB_URL` | — | profile prod (bắt buộc) |
| `DB_POOL_SIZE` | `10` | profile prod |

Nếu cổng 5432/8080 đã bị chiếm:

```bash
DB_PORT=55432 docker compose up -d
DB_PORT=55432 SERVER_PORT=18080 java -jar bootstrap/target/unou-backend-exec.jar
```

## Thêm một feature mới

1. `domain`: model + value object (+ exception/event nếu cần).
2. `application`: interface `port.in`, `port.out`, DTO, implementation trong `usecase` (không annotation Spring).
3. `infrastructure`: JPA entity, Spring Data repository, mapper, adapter implement `port.out` (`@Component`).
4. `presentation`: request/response, mapper, controller gọi `port.in`.
5. `bootstrap`: khai báo `@Bean` cho use case trong `UseCaseConfig`; thêm migration `V{n}__*.sql`.
6. `./mvnw clean install`: ArchUnit sẽ báo nếu vi phạm quy tắc phụ thuộc.
