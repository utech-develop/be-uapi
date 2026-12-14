-- Unou · Tạo bảng ban đầu · PostgreSQL 15+
-- Thứ tự: nhóm 4 Hệ thống (sys_) và nhóm 3 Doanh nghiệp (org_) bản tối thiểu, rồi nhóm 1 Du lịch và sự kiện (trv_).
-- Mọi bảng có 5 cột chung: description, created_by, created_at, updated_by, updated_at.

-- ===== 4.1 Tài khoản =====

CREATE TABLE sys_user (
  id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  phone          varchar(20) UNIQUE,  -- trống khi đăng nhập mạng xã hội, chưa bổ sung số
  email          varchar(200),
  full_name      varchar(120) NOT NULL,
  avatar_url     varchar(500),
  account_type   varchar(10) NOT NULL DEFAULT 'PERSONAL' CHECK (account_type IN ('ADMIN', 'BUSINESS', 'PERSONAL')),  -- ADMIN, BUSINESS, PERSONAL
  status         varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'LOCKED')),  -- ACTIVE, LOCKED
  last_login_at  timestamptz,
  description    text,  -- mô tả, ghi chú nội bộ
  created_by     bigint REFERENCES sys_user(id),  -- người tạo
  created_at     timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by     bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at     timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- ===== 3.1 Hồ sơ doanh nghiệp =====

CREATE TABLE org_company (
  id                   bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  slug                 varchar(80) NOT NULL UNIQUE,
  name                 varchar(250) NOT NULL,
  tax_code             varchar(20),
  hotline              varchar(20),
  email                varchar(200),
  address              varchar(300),
  logo_url             varchar(500),
  owner_user_id        bigint NOT NULL REFERENCES sys_user(id),  -- chủ tài khoản
  verification_status  varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (verification_status IN ('PENDING', 'VERIFIED', 'REJECTED')),  -- PENDING, VERIFIED, REJECTED
  verified_by          bigint REFERENCES sys_user(id),  -- quản trị Unou duyệt
  verified_at          timestamptz,
  status               varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'LOCKED')),  -- ACTIVE, LOCKED
  description          text,  -- mô tả, ghi chú nội bộ
  created_by           bigint REFERENCES sys_user(id),  -- người tạo
  created_at           timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by           bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at           timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_org_company_owner ON org_company (owner_user_id);

-- Vai trò trong sự kiện do doanh nghiệp cấu hình
CREATE TABLE org_event_role (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id   bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  name         varchar(120) NOT NULL,
  sort_order   int NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CONSTRAINT uq_org_event_role_name UNIQUE (company_id, name)
);

-- ===== 3.2 Nhân sự =====

CREATE TABLE org_employee (
  id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id    bigint NOT NULL REFERENCES org_company(id),
  user_id       bigint REFERENCES sys_user(id),  -- trống khi đã mời, chưa nhận lời
  full_name     varchar(120) NOT NULL,
  phone         varchar(20),
  email         varchar(200),
  company_role  varchar(10) NOT NULL DEFAULT 'GUIDE' CHECK (company_role IN ('OWNER', 'MANAGER', 'OPERATOR', 'GUIDE')),  -- OWNER, MANAGER, OPERATOR, GUIDE
  status        varchar(10) NOT NULL DEFAULT 'INVITED' CHECK (status IN ('INVITED', 'ACTIVE', 'ON_LEAVE', 'LOCKED')),  -- INVITED, ACTIVE, ON_LEAVE, LOCKED
  description   text,  -- mô tả, ghi chú nội bộ
  created_by    bigint REFERENCES sys_user(id),  -- người tạo
  created_at    timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by    bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at    timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CONSTRAINT uq_org_employee_user UNIQUE (company_id, user_id)
);
CREATE INDEX ix_org_employee_company ON org_employee (company_id, status);


-- ################ Nhóm 1 Du lịch và sự kiện (trv_) ################


CREATE EXTENSION IF NOT EXISTS unaccent;

-- ===== 1.1 Tin tức, cẩm nang =====

-- Điểm đến (Hạ Long, Sa Pa…); cũng là địa điểm mở khoá của nhóm Khám phá
CREATE TABLE trv_destination (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  slug         varchar(80) NOT NULL UNIQUE,  -- halong, sapa…
  name         varchar(120) NOT NULL,
  region       varchar(8) NOT NULL CHECK (region IN ('BAC', 'TRUNG', 'NAM')),  -- BAC, TRUNG, NAM
  province     varchar(120),
  intro        text,  -- giới thiệu hiển thị trên cổng
  cover_url    varchar(500),
  sort_order   int NOT NULL DEFAULT 0,
  status       varchar(12) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'HIDDEN')),  -- DRAFT, PUBLISHED, HIDDEN
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- Chủ đề cẩm nang: Mùa đẹp, Ẩm thực, Kinh nghiệm…
CREATE TABLE trv_post_category (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  slug         varchar(80) NOT NULL UNIQUE,
  name         varchar(120) NOT NULL,
  sort_order   int NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- ===== 1.2 Quản lý tour =====

-- Loại tour: Nghỉ dưỡng, Khám phá, Văn hoá, Biển đảo
CREATE TABLE trv_tour_category (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  slug         varchar(80) NOT NULL UNIQUE,
  name         varchar(120) NOT NULL,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- Tour do doanh nghiệp đăng, quản trị duyệt trước khi lên cổng
CREATE TABLE trv_tour (
  id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id       bigint NOT NULL REFERENCES org_company(id),
  category_id      bigint REFERENCES trv_tour_category(id),
  slug             varchar(160) NOT NULL UNIQUE,
  title            varchar(250) NOT NULL,
  duration_days    smallint NOT NULL CHECK (duration_days > 0),
  duration_nights  smallint NOT NULL DEFAULT 0,
  depart_from      varchar(120) NOT NULL,  -- Hà Nội, TP. HCM…
  transport        varchar(200),
  cancel_policy    text,
  price_from       bigint,  -- cache: giá thấp nhất còn bán
  next_departure   date,  -- cache: ngày đi gần nhất còn chỗ
  search_tsv       tsvector,  -- tìm từ khoá, bỏ dấu
  status           varchar(12) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PENDING', 'PUBLISHED', 'REJECTED', 'HIDDEN')),  -- DRAFT, PENDING, PUBLISHED, REJECTED, HIDDEN
  reviewed_by      bigint REFERENCES sys_user(id),  -- quản trị duyệt
  reviewed_at      timestamptz,
  review_note      varchar(500),  -- lý do từ chối
  published_at     timestamptz,
  description      text,  -- mô tả, ghi chú nội bộ
  created_by       bigint REFERENCES sys_user(id),  -- người tạo
  created_at       timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by       bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at       timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_tour_status_price ON trv_tour (status, price_from);
CREATE INDEX ix_trv_tour_status_next_dep ON trv_tour (status, next_departure);
CREATE INDEX ix_trv_tour_company ON trv_tour (company_id);
CREATE INDEX ix_trv_tour_search ON trv_tour USING gin (search_tsv);

-- ===== 1.1 Tin tức, cẩm nang =====

-- Bài cẩm nang; người viết là created_by
CREATE TABLE trv_post (
  id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  category_id      bigint NOT NULL REFERENCES trv_post_category(id),
  destination_id   bigint REFERENCES trv_destination(id),  -- điểm đến bài nói tới
  slug             varchar(160) NOT NULL UNIQUE,
  title            varchar(250) NOT NULL,
  summary          varchar(500),  -- đoạn mở đầu
  content          text NOT NULL,  -- nội dung bài
  cover_url        varchar(500),
  reading_minutes  smallint,
  status           varchar(12) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED', 'HIDDEN')),  -- DRAFT, PUBLISHED, HIDDEN
  published_at     timestamptz,
  description      text,  -- mô tả, ghi chú nội bộ
  created_by       bigint REFERENCES sys_user(id),  -- người tạo
  created_at       timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by       bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at       timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_post_list ON trv_post (status, published_at DESC);

-- Tour gợi ý cuối bài
CREATE TABLE trv_post_tour (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  post_id      bigint NOT NULL REFERENCES trv_post(id) ON DELETE CASCADE,
  tour_id      bigint NOT NULL REFERENCES trv_tour(id) ON DELETE CASCADE,
  sort_order   smallint NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (post_id, tour_id)
);

-- ===== 1.2 Quản lý tour =====

-- Tour đi qua những điểm đến nào; đúng một điểm chính
CREATE TABLE trv_tour_destination (
  id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tour_id         bigint NOT NULL REFERENCES trv_tour(id) ON DELETE CASCADE,
  destination_id  bigint NOT NULL REFERENCES trv_destination(id),
  is_primary      boolean NOT NULL DEFAULT false,
  description     text,  -- mô tả, ghi chú nội bộ
  created_by      bigint REFERENCES sys_user(id),  -- người tạo
  created_at      timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by      bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at      timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (tour_id, destination_id)
);
CREATE INDEX ix_trv_tour_destination_dest ON trv_tour_destination (destination_id, tour_id);
CREATE UNIQUE INDEX uq_trv_tour_destination_primary ON trv_tour_destination (tour_id) WHERE is_primary;

-- Ảnh tour
CREATE TABLE trv_tour_image (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tour_id      bigint NOT NULL REFERENCES trv_tour(id) ON DELETE CASCADE,
  url          varchar(500) NOT NULL,
  alt          varchar(250),
  sort_order   smallint NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_tour_image_tour ON trv_tour_image (tour_id, sort_order);

-- Lịch trình theo ngày
CREATE TABLE trv_tour_day (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tour_id      bigint NOT NULL REFERENCES trv_tour(id) ON DELETE CASCADE,
  day_no       smallint NOT NULL,
  title        varchar(200) NOT NULL,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (tour_id, day_no)
);

-- Điểm dừng theo giờ trong một ngày
CREATE TABLE trv_tour_stop (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tour_day_id  bigint NOT NULL REFERENCES trv_tour_day(id) ON DELETE CASCADE,
  at_time      time,
  title        varchar(250) NOT NULL,
  sort_order   smallint NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_tour_stop_day ON trv_tour_stop (tour_day_id, sort_order);

-- Bao gồm / không bao gồm
CREATE TABLE trv_tour_inclusion (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tour_id      bigint NOT NULL REFERENCES trv_tour(id) ON DELETE CASCADE,
  kind         varchar(10) NOT NULL CHECK (kind IN ('INCLUDED', 'EXCLUDED')),  -- INCLUDED, EXCLUDED
  content      varchar(300) NOT NULL,
  sort_order   smallint NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_tour_inclusion_tour ON trv_tour_inclusion (tour_id, kind, sort_order);

-- Lịch khởi hành: giá và số chỗ theo từng ngày đi
CREATE TABLE trv_tour_departure (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  tour_id      bigint NOT NULL REFERENCES trv_tour(id) ON DELETE CASCADE,
  depart_date  date NOT NULL,
  adult_price  bigint NOT NULL CHECK (adult_price >= 0),  -- đồng
  child_price  bigint CHECK (child_price >= 0),  -- đồng
  capacity     smallint NOT NULL CHECK (capacity > 0),
  seats_held   smallint NOT NULL DEFAULT 0,  -- tăng khi giữ chỗ
  status       varchar(10) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'CLOSED', 'CANCELLED')),  -- OPEN, CLOSED, CANCELLED
  version      int NOT NULL DEFAULT 0,  -- khoá lạc quan
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (tour_id, depart_date),
  CHECK (seats_held BETWEEN 0 AND capacity)
);
CREATE INDEX ix_trv_tour_departure_open ON trv_tour_departure (depart_date) WHERE status = 'OPEN';

-- ===== 1.4 Quản lý sự kiện =====

-- Sự kiện hoặc đoàn tour; của công ty hoặc của tài khoản cá nhân
CREATE TABLE trv_event (
  id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id     bigint REFERENCES org_company(id),  -- trống nếu là tài khoản cá nhân
  owner_user_id  bigint NOT NULL REFERENCES sys_user(id),  -- chủ sự kiện
  code           varchar(20) NOT NULL UNIQUE,  -- mã ngắn, dùng trong đường dẫn
  name           varchar(250) NOT NULL,
  kind           varchar(10) NOT NULL DEFAULT 'TOUR' CHECK (kind IN ('TOUR', 'EVENT', 'OTHER')),  -- TOUR, EVENT, OTHER
  departure_id   bigint REFERENCES trv_tour_departure(id),  -- nếu tạo từ lịch khởi hành
  start_at       timestamptz NOT NULL,
  end_at         timestamptz NOT NULL,
  meeting_point  varchar(300),  -- nơi tập trung
  contact_name   varchar(120),
  contact_phone  varchar(20),
  status         varchar(12) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'UPCOMING', 'ONGOING', 'DONE', 'CANCELLED')),  -- DRAFT, UPCOMING, ONGOING, DONE, CANCELLED
  description    text,  -- mô tả, ghi chú nội bộ
  created_by     bigint REFERENCES sys_user(id),  -- người tạo
  created_at     timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by     bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at     timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (end_at >= start_at)
);
CREATE INDEX ix_trv_event_company_start ON trv_event (company_id, start_at);
CREATE INDEX ix_trv_event_owner ON trv_event (owner_user_id, start_at);

-- ===== 1.3 Booking tour =====

-- Yêu cầu giữ chỗ; giá chốt tại lúc gửi
CREATE TABLE trv_booking (
  id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code             varchar(20) NOT NULL UNIQUE,  -- UNU-261205-0417
  departure_id     bigint NOT NULL REFERENCES trv_tour_departure(id),
  tour_id          bigint NOT NULL REFERENCES trv_tour(id),  -- lưu sẵn để lọc
  company_id       bigint NOT NULL REFERENCES org_company(id),  -- lưu sẵn để lọc
  user_id          bigint REFERENCES sys_user(id),  -- trống nếu khách không đăng nhập
  contact_name     varchar(120) NOT NULL,
  contact_phone    varchar(20) NOT NULL,
  contact_email    varchar(200),
  adults           smallint NOT NULL CHECK (adults > 0),
  children         smallint NOT NULL DEFAULT 0 CHECK (children >= 0),
  adult_price      bigint NOT NULL,  -- giá chốt
  child_price      bigint NOT NULL DEFAULT 0,  -- giá chốt
  total_amount     bigint NOT NULL,  -- tạm tính
  status           varchar(12) NOT NULL DEFAULT 'REQUESTED' CHECK (status IN ('REQUESTED', 'CONFIRMED', 'PAID', 'TICKETED', 'CANCELLED', 'EXPIRED')),  -- REQUESTED, CONFIRMED, PAID, TICKETED, CANCELLED, EXPIRED
  hold_expires_at  timestamptz,  -- giữ chỗ 24 giờ sau khi xác nhận
  confirmed_by     bigint REFERENCES sys_user(id),  -- nhân viên công ty
  confirmed_at     timestamptz,
  paid_at          timestamptz,
  cancelled_at     timestamptz,
  cancel_reason    varchar(500),
  event_id         bigint REFERENCES trv_event(id),  -- đoàn khách được xếp vào
  description      text,  -- mô tả, ghi chú nội bộ
  created_by       bigint REFERENCES sys_user(id),  -- người tạo
  created_at       timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by       bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at       timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_booking_company_status ON trv_booking (company_id, status, created_at DESC);
CREATE INDEX ix_trv_booking_user ON trv_booking (user_id, created_at DESC);
CREATE INDEX ix_trv_booking_lookup ON trv_booking (code, contact_phone);

-- Lịch sử đổi trạng thái; vẽ tiến trình 4 bước trên vé
CREATE TABLE trv_booking_status_log (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  booking_id   bigint NOT NULL REFERENCES trv_booking(id) ON DELETE CASCADE,
  from_status  varchar(12),
  to_status    varchar(12) NOT NULL,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_booking_status_log_booking ON trv_booking_status_log (booking_id, created_at);

-- ===== 1.4 Quản lý sự kiện =====

-- Điểm dừng trong lịch trình sự kiện; nơi điểm danh
CREATE TABLE trv_event_stop (
  id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id          bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,
  sort_order        smallint NOT NULL,
  name              varchar(200) NOT NULL,
  address           varchar(300),
  lat               numeric(9,6),
  lng               numeric(9,6),
  gather_at         timestamptz,  -- giờ tập trung
  start_at          timestamptz,
  end_at            timestamptz,
  requires_checkin  boolean NOT NULL DEFAULT true,  -- có điểm danh ở điểm này
  description       text,  -- mô tả, ghi chú nội bộ
  created_by        bigint REFERENCES sys_user(id),  -- người tạo
  created_at        timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by        bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at        timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (event_id, sort_order) DEFERRABLE INITIALLY DEFERRED
);

-- Người trong ban tổ chức: hướng dẫn viên, điều hành…
CREATE TABLE trv_event_member (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id     bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,
  user_id      bigint NOT NULL REFERENCES sys_user(id),
  employee_id  bigint REFERENCES org_employee(id),  -- trống nếu sự kiện cá nhân
  role_id      bigint REFERENCES org_event_role(id),  -- vai trò trong sự kiện
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (event_id, user_id)
);

-- Giai đoạn chuẩn bị (doanh nghiệp)
CREATE TABLE trv_event_phase (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id     bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,
  name         varchar(200) NOT NULL,
  sort_order   smallint NOT NULL DEFAULT 0,
  start_date   date,
  end_date     date,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- Hạng mục việc, giao cho một nhân viên
CREATE TABLE trv_event_task (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id     bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,
  phase_id     bigint REFERENCES trv_event_phase(id),
  title        varchar(250) NOT NULL,
  assignee_id  bigint REFERENCES org_employee(id),  -- người phụ trách
  due_at       timestamptz,
  status       varchar(10) NOT NULL DEFAULT 'TODO' CHECK (status IN ('TODO', 'DOING', 'DONE')),  -- TODO, DOING, DONE
  done_at      timestamptz,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_event_task_assignee ON trv_event_task (assignee_id, status, due_at);

-- Người tham gia và vé QR
CREATE TABLE trv_event_participant (
  id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id        bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,
  booking_id      bigint REFERENCES trv_booking(id),  -- nếu đến từ giữ chỗ
  full_name       varchar(120) NOT NULL,
  phone           varchar(20),
  email           varchar(200),
  id_number       varchar(20),  -- CCCD
  birth_date      date,
  gender          varchar(6) CHECK (gender IN ('MALE','FEMALE','OTHER')),
  ticket_code     varchar(40) NOT NULL UNIQUE,  -- nội dung mã QR
  ticket_status   varchar(10) NOT NULL DEFAULT 'NOT_SENT' CHECK (ticket_status IN ('NOT_SENT', 'SENT', 'RECEIVED')),  -- NOT_SENT, SENT, RECEIVED
  ticket_sent_at  timestamptz,
  description     text,  -- mô tả, ghi chú nội bộ
  created_by      bigint REFERENCES sys_user(id),  -- người tạo
  created_at      timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by      bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at      timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_event_participant_event ON trv_event_participant (event_id, full_name);
CREATE INDEX ix_trv_event_participant_phone ON trv_event_participant (phone);

-- ===== 1.5 Điểm danh =====

-- Điểm danh một người ở một điểm dừng
CREATE TABLE trv_event_attendance (
  id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id        bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,  -- lưu sẵn để thống kê
  stop_id         bigint NOT NULL REFERENCES trv_event_stop(id) ON DELETE CASCADE,
  participant_id  bigint NOT NULL REFERENCES trv_event_participant(id) ON DELETE CASCADE,
  status          varchar(8) NOT NULL CHECK (status IN ('PRESENT', 'LATE', 'ABSENT', 'EXCUSED')),  -- PRESENT, LATE, ABSENT, EXCUSED
  method          varchar(8) NOT NULL CHECK (method IN ('QR', 'MANUAL')),  -- QR, MANUAL
  checked_at      timestamptz NOT NULL DEFAULT now(),
  checked_by      bigint NOT NULL REFERENCES sys_user(id),  -- người điểm danh
  description     text,  -- mô tả, ghi chú nội bộ
  created_by      bigint REFERENCES sys_user(id),  -- người tạo
  created_at      timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by      bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at      timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (stop_id, participant_id)
);
CREATE INDEX ix_trv_event_attendance_event ON trv_event_attendance (event_id, stop_id);

-- Lịch nhắc tự động; khi đến giờ đẩy vào hàng đợi sys_notification
CREATE TABLE trv_event_reminder (
  id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  event_id        bigint NOT NULL REFERENCES trv_event(id) ON DELETE CASCADE,
  stop_id         bigint REFERENCES trv_event_stop(id) ON DELETE CASCADE,  -- trống = cả sự kiện
  target          varchar(12) NOT NULL DEFAULT 'ALL' CHECK (target IN ('ALL', 'NOT_CHECKED')),  -- ALL, NOT_CHECKED
  channel         varchar(6) NOT NULL DEFAULT 'SMS' CHECK (channel IN ('SMS', 'APP')),  -- SMS, APP
  offset_minutes  int,  -- trước giờ tập trung
  scheduled_at    timestamptz NOT NULL,
  message         varchar(640) NOT NULL,  -- nội dung tin
  status          varchar(10) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'SENT', 'CANCELLED')),  -- SCHEDULED, SENT, CANCELLED
  sent_at         timestamptz,
  description     text,  -- mô tả, ghi chú nội bộ
  created_by      bigint REFERENCES sys_user(id),  -- người tạo
  created_at      timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by      bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at      timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_trv_event_reminder_due ON trv_event_reminder (scheduled_at) WHERE status = 'SCHEDULED';

-- Giữ chỗ an toàn (trong cùng giao dịch tạo trv_booking):
-- UPDATE trv_tour_departure
--    SET seats_held = seats_held + :guests, version = version + 1, updated_by = :uid, updated_at = now()
--  WHERE id = :id AND status = 'OPEN' AND seats_held + :guests <= capacity;
-- 0 dòng bị đổi = hết chỗ.
