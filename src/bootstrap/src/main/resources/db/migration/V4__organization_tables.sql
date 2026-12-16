-- Unou · Nhóm 3 Doanh nghiệp (org_) bản đầy đủ · PostgreSQL 15+
-- V3 đã tạo bản tối thiểu của org_company, org_event_role, org_employee: ở đây sửa lại bằng ALTER để giữ dữ liệu,
-- rồi tạo các bảng còn lại. Mọi bảng có 5 cột chung: description, created_by, created_at, updated_by, updated_at.

CREATE EXTENSION IF NOT EXISTS btree_gist;  -- chỉ mục tìm trùng lịch

-- ===== 3.1 Hồ sơ doanh nghiệp =====

-- org_company: bổ sung hồ sơ, đổi verification_status -> verify_status, trạng thái LOCKED -> SUSPENDED
ALTER TABLE org_company DROP CONSTRAINT IF EXISTS org_company_verification_status_check;
ALTER TABLE org_company DROP CONSTRAINT IF EXISTS org_company_status_check;
ALTER TABLE org_company RENAME COLUMN verification_status TO verify_status;
ALTER TABLE org_company
  ALTER COLUMN name TYPE varchar(200),
  ALTER COLUMN verify_status TYPE varchar(12),
  ALTER COLUMN verify_status SET DEFAULT 'UNVERIFIED',
  ADD COLUMN legal_name           varchar(250),  -- tên trên giấy phép kinh doanh
  ADD COLUMN travel_license_no    varchar(50),  -- số giấy phép lữ hành
  ADD COLUMN travel_license_type  varchar(12),  -- nội địa, quốc tế
  ADD COLUMN province             varchar(120),
  ADD COLUMN phone                varchar(20),
  ADD COLUMN website              varchar(300),
  ADD COLUMN cover_url            varchar(500),
  ADD COLUMN intro                text,  -- giới thiệu trên trang đơn vị lữ hành
  ADD COLUMN verify_note          varchar(500),  -- lý do từ chối
  ADD COLUMN sms_balance          int NOT NULL DEFAULT 0;  -- cache: số SMS còn, tính từ org_sms_ledger
UPDATE org_company SET status = 'SUSPENDED' WHERE status = 'LOCKED';
ALTER TABLE org_company
  ADD CONSTRAINT org_company_travel_license_type_check CHECK (travel_license_type IN ('DOMESTIC', 'INTERNATIONAL')),
  ADD CONSTRAINT org_company_verify_status_check CHECK (verify_status IN ('UNVERIFIED', 'PENDING', 'VERIFIED', 'REJECTED')),
  ADD CONSTRAINT org_company_status_check CHECK (status IN ('ACTIVE', 'SUSPENDED', 'CLOSED')),
  ADD CONSTRAINT org_company_tax_code_key UNIQUE (tax_code);
CREATE INDEX ix_org_company_verify ON org_company (verify_status, created_at);

-- Giấy tờ xác minh: đăng ký kinh doanh, giấy phép lữ hành…
CREATE TABLE org_company_document (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id   bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  kind         varchar(16) NOT NULL CHECK (kind IN ('BUSINESS_REG', 'TRAVEL_LICENSE', 'OWNER_ID', 'OTHER')),
  doc_no       varchar(50),  -- số giấy tờ
  issued_date  date,
  expiry_date  date,
  file_url     varchar(500) NOT NULL,
  file_name    varchar(250),
  status       varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
  reviewed_by  bigint REFERENCES sys_user(id),
  reviewed_at  timestamptz,
  review_note  varchar(500),
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_org_company_document_company ON org_company_document (company_id, kind);

-- Phòng ban, có thể lồng nhau
CREATE TABLE org_department (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id   bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  parent_id    bigint REFERENCES org_department(id),  -- phòng ban cha
  code         varchar(30) NOT NULL,
  name         varchar(200) NOT NULL,
  manager_id   bigint,  -- trưởng phòng; khoá ngoại thêm sau org_employee
  sort_order   int NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CONSTRAINT uq_org_department_code UNIQUE (company_id, code)
);

-- Chức danh: Giám đốc, Điều hành tour, Hướng dẫn viên…
CREATE TABLE org_position (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id   bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  code         varchar(30) NOT NULL,
  name         varchar(200) NOT NULL,
  sort_order   int NOT NULL DEFAULT 0,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CONSTRAINT uq_org_position_code UNIQUE (company_id, code)
);

-- org_event_role: thêm code (duy nhất trong doanh nghiệp) và color; dòng cũ được mã ROLE<id>
ALTER TABLE org_event_role
  ADD COLUMN code   varchar(30),
  ADD COLUMN color  varchar(7);  -- mã màu hiển thị, dạng #RRGGBB
UPDATE org_event_role SET code = 'ROLE' || id WHERE code IS NULL;
ALTER TABLE org_event_role ALTER COLUMN code SET NOT NULL;
ALTER TABLE org_event_role DROP CONSTRAINT IF EXISTS uq_org_event_role_name;
ALTER TABLE org_event_role ADD CONSTRAINT uq_org_event_role_code UNIQUE (company_id, code);

-- ===== 3.2 Nhân sự, chấm công =====

-- org_employee: thêm hồ sơ nhân sự, đổi company_role -> access_role; dòng cũ được mã NV<id>
ALTER TABLE org_employee DROP CONSTRAINT IF EXISTS org_employee_company_role_check;
ALTER TABLE org_employee DROP CONSTRAINT IF EXISTS org_employee_status_check;
ALTER TABLE org_employee DROP CONSTRAINT IF EXISTS org_employee_company_id_fkey;
ALTER TABLE org_employee RENAME COLUMN company_role TO access_role;
ALTER TABLE org_employee
  ADD COLUMN code           varchar(30),  -- mã nhân viên
  ADD COLUMN birth_date     date,
  ADD COLUMN gender         varchar(6),
  ADD COLUMN id_number      varchar(20),  -- CCCD
  ADD COLUMN avatar_url     varchar(500),
  ADD COLUMN department_id  bigint REFERENCES org_department(id),
  ADD COLUMN position_id    bigint REFERENCES org_position(id),
  ADD COLUMN joined_date    date,
  ADD COLUMN left_date      date;
UPDATE org_employee SET code = 'NV' || lpad(id::text, 4, '0') WHERE code IS NULL;
ALTER TABLE org_employee
  ALTER COLUMN code SET NOT NULL,
  ADD CONSTRAINT org_employee_company_id_fkey FOREIGN KEY (company_id) REFERENCES org_company(id) ON DELETE CASCADE,
  ADD CONSTRAINT org_employee_gender_check CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),
  ADD CONSTRAINT org_employee_access_role_check CHECK (access_role IN ('OWNER', 'MANAGER', 'OPERATOR', 'GUIDE')),
  ADD CONSTRAINT org_employee_status_check CHECK (status IN ('INVITED', 'ACTIVE', 'ON_LEAVE', 'LOCKED', 'LEFT')),
  ADD CONSTRAINT uq_org_employee_code UNIQUE (company_id, code);
ALTER INDEX ix_org_employee_company RENAME TO ix_org_employee_company_status;
CREATE INDEX ix_org_employee_phone ON org_employee (phone);

-- Khoá ngoại tạo sau vì hai bảng trỏ qua lại
ALTER TABLE org_department ADD CONSTRAINT fk_org_department_manager_id FOREIGN KEY (manager_id) REFERENCES org_employee(id);

-- Lời mời vào doanh nghiệp qua link hoặc SMS
CREATE TABLE org_employee_invite (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id   bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  employee_id  bigint NOT NULL REFERENCES org_employee(id) ON DELETE CASCADE,  -- hồ sơ tạo sẵn khi mời
  phone        varchar(20),
  email        varchar(200),
  token        varchar(64) NOT NULL UNIQUE,  -- mã trong link mời
  expires_at   timestamptz NOT NULL,
  status       varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'EXPIRED', 'REVOKED')),
  accepted_at  timestamptz,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (phone IS NOT NULL OR email IS NOT NULL)
);

-- Quy định chấm công, mỗi doanh nghiệp một bộ
CREATE TABLE org_attendance_policy (
  id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id          bigint NOT NULL UNIQUE REFERENCES org_company(id) ON DELETE CASCADE,
  work_start          time NOT NULL DEFAULT '08:00',  -- giờ vào
  work_end            time NOT NULL DEFAULT '17:30',  -- giờ ra
  break_minutes       smallint NOT NULL DEFAULT 90,  -- nghỉ trưa
  late_grace_minutes  smallint NOT NULL DEFAULT 10,  -- đi muộn trong mức này vẫn tính đủ công
  workdays            varchar(20) NOT NULL DEFAULT '1,2,3,4,5,6',  -- thứ làm việc, 1 = thứ Hai
  tour_day_units      numeric(3,1) NOT NULL DEFAULT 1.0,  -- số công cho một ngày đi tour
  checkin_method      varchar(10) NOT NULL DEFAULT 'APP_GPS' CHECK (checkin_method IN ('APP_GPS', 'WIFI', 'MANUAL')),
  office_lat          numeric(9,6),
  office_lng          numeric(9,6),
  office_radius_m     int DEFAULT 200,  -- bán kính chấm công bằng GPS
  annual_leave_days   numeric(4,1) NOT NULL DEFAULT 12,  -- phép năm
  description         text,  -- mô tả, ghi chú nội bộ
  created_by          bigint REFERENCES sys_user(id),  -- người tạo
  created_at          timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by          bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at          timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- Đơn từ: nghỉ phép, đi muộn, về sớm, làm thêm, sửa công
CREATE TABLE org_leave_request (
  id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id    bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  employee_id   bigint NOT NULL REFERENCES org_employee(id) ON DELETE CASCADE,
  kind          varchar(12) NOT NULL CHECK (kind IN ('LEAVE', 'LATE', 'EARLY', 'OVERTIME', 'REMOTE', 'CORRECTION')),
  from_at       timestamptz NOT NULL,
  to_at         timestamptz NOT NULL,
  days          numeric(4,1),  -- số ngày phép trừ
  reason        varchar(500) NOT NULL,
  status        varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
  approved_by   bigint REFERENCES org_employee(id),  -- người duyệt
  approved_at   timestamptz,
  approve_note  varchar(500),
  description   text,  -- mô tả, ghi chú nội bộ
  created_by    bigint REFERENCES sys_user(id),  -- người tạo
  created_at    timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by    bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at    timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (to_at >= from_at)
);
CREATE INDEX ix_org_leave_request_pending ON org_leave_request (company_id, status, from_at);
CREATE INDEX ix_org_leave_request_employee ON org_leave_request (employee_id, from_at);

-- Bảng công: một dòng cho một nhân viên một ngày
CREATE TABLE org_timesheet (
  id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id        bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,  -- lưu sẵn để lọc
  employee_id       bigint NOT NULL REFERENCES org_employee(id) ON DELETE CASCADE,
  work_date         date NOT NULL,
  check_in_at       timestamptz,
  check_out_at      timestamptz,
  mark              char(1) NOT NULL CHECK (mark IN ('X','H','M','T','P','V')),  -- X đủ công, H nửa công, M đi muộn, T đi tour, P nghỉ phép, V vắng
  work_units        numeric(3,1) NOT NULL DEFAULT 0,  -- số công tính được
  source            varchar(16) NOT NULL DEFAULT 'APP' CHECK (source IN ('APP', 'TOUR_ATTENDANCE', 'LEAVE_REQUEST', 'MANUAL')),  -- nguồn dữ liệu
  event_id          bigint REFERENCES trv_event(id),  -- ngày đi tour
  leave_request_id  bigint REFERENCES org_leave_request(id),  -- đơn từ đã duyệt
  locked            boolean NOT NULL DEFAULT false,  -- đã chốt công tháng
  description       text,  -- mô tả, ghi chú nội bộ
  created_by        bigint REFERENCES sys_user(id),  -- người tạo
  created_at        timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by        bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at        timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CONSTRAINT uq_org_timesheet_employee_date UNIQUE (employee_id, work_date),
  CHECK (check_out_at IS NULL OR check_out_at >= check_in_at)
);
CREATE INDEX ix_org_timesheet_company_date ON org_timesheet (company_id, work_date);

-- ===== 3.3 Lịch làm việc, phân công =====

-- Lịch bận của nhân viên: đi sự kiện, ca trực, việc riêng
CREATE TABLE org_work_schedule (
  id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id        bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  employee_id       bigint NOT NULL REFERENCES org_employee(id) ON DELETE CASCADE,
  kind              varchar(8) NOT NULL CHECK (kind IN ('EVENT', 'SHIFT', 'BUSY', 'LEAVE')),  -- sự kiện, ca trực, bận, nghỉ
  title             varchar(200) NOT NULL,
  start_at          timestamptz NOT NULL,
  end_at            timestamptz NOT NULL,
  period            tstzrange GENERATED ALWAYS AS (tstzrange(start_at, end_at)) STORED,  -- để tìm trùng lịch
  event_id          bigint REFERENCES trv_event(id) ON DELETE CASCADE,
  leave_request_id  bigint REFERENCES org_leave_request(id) ON DELETE CASCADE,
  description       text,  -- mô tả, ghi chú nội bộ
  created_by        bigint REFERENCES sys_user(id),  -- người tạo
  created_at        timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by        bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at        timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (end_at > start_at)
);
CREATE INDEX ix_org_work_schedule_period ON org_work_schedule USING gist (employee_id, period);
CREATE INDEX ix_org_work_schedule_company ON org_work_schedule (company_id, start_at);

-- ===== 3.4 Gói dịch vụ và thanh toán =====

-- Gói dịch vụ do quản trị Unou định nghĩa
CREATE TABLE org_plan (
  id                          bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code                        varchar(30) NOT NULL UNIQUE,  -- FREE, BASIC, PRO…
  name                        varchar(120) NOT NULL,
  price_month                 bigint NOT NULL DEFAULT 0,  -- đồng, chưa VAT
  price_year                  bigint NOT NULL DEFAULT 0,  -- đồng, chưa VAT
  max_employees               int,  -- trống = không giới hạn
  max_active_events           int,
  max_participants_per_event  int,
  sms_per_month               int NOT NULL DEFAULT 0,  -- SMS tặng mỗi tháng
  features                    jsonb NOT NULL DEFAULT '{}',  -- cờ tính năng: hr, stats, booking…
  is_public                   boolean NOT NULL DEFAULT true,  -- hiện trên bảng giá
  sort_order                  int NOT NULL DEFAULT 0,
  description                 text,  -- mô tả, ghi chú nội bộ
  created_by                  bigint REFERENCES sys_user(id),  -- người tạo
  created_at                  timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by                  bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at                  timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);

-- Đơn hàng: mua gói, gia hạn, mua thêm SMS
CREATE TABLE org_order (
  id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id    bigint NOT NULL REFERENCES org_company(id),
  code          varchar(20) NOT NULL UNIQUE,  -- nội dung chuyển khoản
  kind          varchar(12) NOT NULL CHECK (kind IN ('SUBSCRIPTION', 'RENEWAL', 'UPGRADE', 'SMS_PACK')),
  plan_id       bigint REFERENCES org_plan(id),
  cycle         varchar(6) CHECK (cycle IN ('MONTH','YEAR')),
  sms_qty       int,  -- số SMS mua thêm
  amount        bigint NOT NULL,  -- đồng, chưa VAT
  vat_rate      numeric(4,2) NOT NULL DEFAULT 10,  -- %
  vat_amount    bigint NOT NULL,
  total_amount  bigint NOT NULL,
  status        varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PAID', 'CANCELLED', 'EXPIRED', 'REFUNDED')),
  expires_at    timestamptz,  -- hết hạn thanh toán
  paid_at       timestamptz,
  description   text,  -- mô tả, ghi chú nội bộ
  created_by    bigint REFERENCES sys_user(id),  -- người tạo
  created_at    timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by    bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at    timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (total_amount = amount + vat_amount)
);
CREATE INDEX ix_org_order_company ON org_order (company_id, created_at DESC);

-- Gói doanh nghiệp đang dùng và lịch sử đổi gói
CREATE TABLE org_subscription (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id   bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  plan_id      bigint NOT NULL REFERENCES org_plan(id),
  cycle        varchar(6) NOT NULL CHECK (cycle IN ('MONTH', 'YEAR')),
  start_date   date NOT NULL,
  end_date     date NOT NULL,
  status       varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('TRIAL', 'ACTIVE', 'PAST_DUE', 'CANCELLED', 'EXPIRED')),
  auto_renew   boolean NOT NULL DEFAULT true,
  order_id     bigint REFERENCES org_order(id),  -- đơn hàng đã trả
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (end_date >= start_date)
);
CREATE UNIQUE INDEX uq_org_subscription_current ON org_subscription (company_id) WHERE status IN ('TRIAL','ACTIVE','PAST_DUE');

-- Giao dịch thanh toán của một đơn hàng
CREATE TABLE org_payment (
  id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  order_id         bigint NOT NULL REFERENCES org_order(id),
  company_id       bigint NOT NULL REFERENCES org_company(id),  -- lưu sẵn để lọc
  method           varchar(8) NOT NULL CHECK (method IN ('VIETQR', 'CARD')),
  provider         varchar(30),  -- cổng thanh toán, ngân hàng
  provider_txn_id  varchar(100) UNIQUE,  -- mã giao dịch phía cổng
  amount           bigint NOT NULL,
  status           varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED')),
  paid_at          timestamptz,
  confirmed_by     bigint REFERENCES sys_user(id),  -- người đối soát tay, nếu có
  raw              jsonb,  -- dữ liệu gốc cổng gửi về
  description      text,  -- mô tả, ghi chú nội bộ
  created_by       bigint REFERENCES sys_user(id),  -- người tạo
  created_at       timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by       bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at       timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_org_payment_order ON org_payment (order_id);

-- Hoá đơn VAT điện tử
CREATE TABLE org_invoice (
  id              bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id      bigint NOT NULL REFERENCES org_company(id),
  order_id        bigint NOT NULL UNIQUE REFERENCES org_order(id),  -- một đơn hàng một hoá đơn
  invoice_series  varchar(20),  -- ký hiệu
  invoice_no      varchar(20),  -- số hoá đơn
  issued_at       timestamptz,
  buyer_name      varchar(250) NOT NULL,
  buyer_tax_code  varchar(20),
  buyer_address   varchar(300),
  buyer_email     varchar(200),  -- nhận hoá đơn
  amount          bigint NOT NULL,
  vat_amount      bigint NOT NULL,
  total_amount    bigint NOT NULL,
  status          varchar(10) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'ISSUED', 'CANCELLED')),
  provider_ref    varchar(100),  -- mã tra cứu bên nhà cung cấp hoá đơn
  file_url        varchar(500),  -- PDF hoá đơn
  description     text,  -- mô tả, ghi chú nội bộ
  created_by      bigint REFERENCES sys_user(id),  -- người tạo
  created_at      timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by      bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at      timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CONSTRAINT uq_org_invoice_series_no UNIQUE (invoice_series, invoice_no)
);

-- Sổ SMS: cộng khi tặng hoặc mua, trừ khi gửi
CREATE TABLE org_sms_ledger (
  id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id     bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  change         int NOT NULL CHECK (change <> 0),  -- dương là cộng, âm là trừ
  reason         varchar(12) NOT NULL CHECK (reason IN ('PLAN_GRANT', 'PURCHASE', 'SEND', 'REFUND', 'ADJUST')),
  order_id       bigint REFERENCES org_order(id),
  ref_id         bigint,  -- id tin nhắn ở sys_notification khi gửi
  balance_after  int NOT NULL,  -- số dư sau dòng này
  description    text,  -- mô tả, ghi chú nội bộ
  created_by     bigint REFERENCES sys_user(id),  -- người tạo
  created_at     timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by     bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at     timestamptz NOT NULL DEFAULT now()  -- ngày cập nhật
);
CREATE INDEX ix_org_sms_ledger_company ON org_sms_ledger (company_id, created_at DESC);

-- Tìm trùng lịch khi giao việc (cảnh báo, không chặn):
-- SELECT * FROM org_work_schedule
--  WHERE employee_id = :emp AND period && tstzrange(:start, :end);
