-- Unou · V7 Đăng ký tài khoản, xác minh doanh nghiệp, sale và Quản lý tour (tour riêng, báo giá)
-- Bổ sung trên schema của V3–V6; không sửa migration cũ. Thiết kế: design/erd/erd-dang-ky-va-tour.html
-- Mọi bảng mới có 5 cột chung: description, created_by, created_at, updated_by, updated_at.

-- =====================================================================
-- PHẦN A. ĐĂNG KÝ TÀI KHOẢN VÀ XÁC MINH DOANH NGHIỆP
-- =====================================================================

-- A1. Đơn vị hành chính: 34 tỉnh, thành và phường, xã (dùng cho địa chỉ doanh nghiệp)
CREATE TABLE sys_admin_unit (
  id           bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code         varchar(10) NOT NULL UNIQUE,  -- mã đơn vị hành chính
  name         varchar(120) NOT NULL,
  level        varchar(8) NOT NULL CHECK (level IN ('PROVINCE', 'WARD')),  -- tỉnh/thành, phường/xã
  parent_id    bigint REFERENCES sys_admin_unit(id),  -- phường, xã thuộc tỉnh nào
  sort_order   int NOT NULL DEFAULT 0,
  is_active    boolean NOT NULL DEFAULT true,
  description  text,  -- mô tả, ghi chú nội bộ
  created_by   bigint REFERENCES sys_user(id),  -- người tạo
  created_at   timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by   bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at   timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK ((level = 'PROVINCE' AND parent_id IS NULL) OR (level = 'WARD' AND parent_id IS NOT NULL))
);
CREATE INDEX ix_sys_admin_unit_parent ON sys_admin_unit (parent_id, sort_order);

-- A2. Người dùng: thêm loại tài khoản SALE và ngày xác minh email
ALTER TABLE sys_user DROP CONSTRAINT sys_user_account_type_check;
ALTER TABLE sys_user ADD CONSTRAINT sys_user_account_type_check
  CHECK (account_type IN ('ADMIN', 'BUSINESS', 'SALE', 'PERSONAL'));  -- quản trị, doanh nghiệp, sale, cá nhân
ALTER TABLE sys_user ADD COLUMN email_verified_at timestamptz;

-- A3. Đơn đăng ký chờ xác nhận OTP. Điền hết thông tin rồi mới nhận OTP;
--     chỉ khi OTP đúng mới tạo sys_user (và org_company nếu là doanh nghiệp).
CREATE TABLE sys_signup (
  id                 bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  account_type       varchar(10) NOT NULL CHECK (account_type IN ('BUSINESS', 'SALE')),
  phone              varchar(20) NOT NULL,
  full_name          varchar(120) NOT NULL,
  email              varchar(200),
  company_name       varchar(200),  -- chỉ doanh nghiệp
  company_type       varchar(16) CHECK (company_type IN ('TRAVEL_DOMESTIC', 'TRAVEL_INTL', 'AGENCY', 'EVENT', 'OTHER')),  -- loại hình
  invite_code        varchar(20),  -- sale nhập mã mời của doanh nghiệp (không bắt buộc)
  otp_id             bigint REFERENCES sys_otp(id),  -- OTP mục đích REGISTER gửi cho đơn này
  status             varchar(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'EXPIRED', 'CANCELLED')),
  user_id            bigint REFERENCES sys_user(id),  -- tài khoản tạo ra khi OTP đúng
  company_id         bigint REFERENCES org_company(id),  -- doanh nghiệp tạo ra khi OTP đúng
  terms_accepted_at  timestamptz NOT NULL,  -- đồng ý điều khoản
  ip                 inet,
  user_agent         varchar(500),
  expires_at         timestamptz NOT NULL,  -- thường 30 phút
  completed_at       timestamptz,
  description        text,  -- mô tả, ghi chú nội bộ
  created_by         bigint REFERENCES sys_user(id),  -- người tạo
  created_at         timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by         bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at         timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (account_type = 'SALE' OR (company_name IS NOT NULL AND company_type IS NOT NULL)),
  CHECK (status <> 'COMPLETED' OR user_id IS NOT NULL)
);
CREATE INDEX ix_sys_signup_phone ON sys_signup (phone, created_at DESC);
CREATE UNIQUE INDEX uq_sys_signup_pending_phone ON sys_signup (phone) WHERE status = 'PENDING';

-- A4. Hồ sơ doanh nghiệp: thêm các trường của trang xác minh 5 bước
ALTER TABLE org_company
  ADD COLUMN company_type      varchar(16) CHECK (company_type IN ('TRAVEL_DOMESTIC', 'TRAVEL_INTL', 'AGENCY', 'EVENT', 'OTHER')),  -- loại hình
  ADD COLUMN short_name        varchar(60),  -- tên viết tắt
  ADD COLUMN founded_year      smallint CHECK (founded_year BETWEEN 1900 AND 2100),
  ADD COLUMN staff_size        varchar(8) CHECK (staff_size IN ('1-10', '11-50', '51-200', '201+')),  -- quy mô nhân sự
  ADD COLUMN address_line      varchar(200),  -- số nhà, đường
  ADD COLUMN ward_id           bigint REFERENCES sys_admin_unit(id),  -- phường, xã
  ADD COLUMN province_id       bigint REFERENCES sys_admin_unit(id),  -- tỉnh, thành
  ADD COLUMN rep_name          varchar(120),  -- người đại diện pháp luật
  ADD COLUMN rep_phone         varchar(20),
  ADD COLUMN fanpage_url       varchar(300),
  ADD COLUMN zalo_oa           varchar(120),  -- Zalo Official Account
  ADD COLUMN working_hours     varchar(120),  -- VD: T2–T7, 8:00–17:30
  ADD COLUMN invoice_name      varchar(250),  -- thông tin xuất hoá đơn
  ADD COLUMN invoice_tax_code  varchar(20),
  ADD COLUMN invoice_address   varchar(300),
  ADD COLUMN invoice_email     varchar(200),
  ADD COLUMN trial_started_at  timestamptz;  -- bấm "Tạm bỏ qua, dùng thử trước"
ALTER TABLE org_company DROP COLUMN verify_note;  -- lý do từ chối chuyển sang org_company_verification
COMMENT ON COLUMN org_company.verify_status IS 'Bản lưu sẵn: trạng thái của lần xác minh mới nhất';
COMMENT ON COLUMN org_company.province IS 'Cũ, thay bằng province_id';

-- A5. Mỗi lần gửi xác minh là một dòng; bị từ chối thì sửa và gửi lần mới
CREATE TABLE org_company_verification (
  id             bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id     bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  round_no       smallint NOT NULL,  -- lần gửi thứ mấy
  status         varchar(10) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'SUBMITTED', 'APPROVED', 'REJECTED')),
  current_step   smallint NOT NULL DEFAULT 1 CHECK (current_step BETWEEN 1 AND 5),  -- pháp lý, liên hệ, giới thiệu, giấy tờ, gửi
  snapshot       jsonb,  -- hồ sơ tại lúc gửi, để quản trị so sánh giữa các lần
  submitted_by   bigint REFERENCES sys_user(id),
  submitted_at   timestamptz,
  reviewed_by    bigint REFERENCES sys_user(id),  -- quản trị Unou
  reviewed_at    timestamptz,
  reject_reason  varchar(500),
  description    text,  -- mô tả, ghi chú nội bộ
  created_by     bigint REFERENCES sys_user(id),  -- người tạo
  created_at     timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by     bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at     timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (company_id, round_no),
  CHECK (status <> 'REJECTED' OR reject_reason IS NOT NULL),
  CHECK (status = 'DRAFT' OR submitted_at IS NOT NULL)
);
CREATE UNIQUE INDEX uq_org_company_verification_open ON org_company_verification (company_id) WHERE status IN ('DRAFT', 'SUBMITTED');
CREATE INDEX ix_org_company_verification_queue ON org_company_verification (status, submitted_at) WHERE status = 'SUBMITTED';

-- A6. Giấy tờ: gắn vào lần xác minh và vào tệp đã tải lên
ALTER TABLE org_company_document
  ADD COLUMN verification_id bigint REFERENCES org_company_verification(id) ON DELETE SET NULL,
  ADD COLUMN file_id bigint REFERENCES sys_file(id);
ALTER TABLE org_company_document ALTER COLUMN file_url DROP NOT NULL;  -- thay bằng file_id
ALTER TABLE org_company_document DROP CONSTRAINT org_company_document_kind_check;
UPDATE org_company_document SET kind = 'REP_ID' WHERE kind = 'OWNER_ID';
ALTER TABLE org_company_document ADD CONSTRAINT org_company_document_kind_check
  CHECK (kind IN ('BUSINESS_REG', 'TRAVEL_LICENSE', 'REP_ID', 'OTHER'));  -- ĐKKD, giấy phép lữ hành, CCCD người đại diện, khác
CREATE INDEX ix_org_company_document_verification ON org_company_document (verification_id);

-- A7. Tài khoản ngân hàng nhận tiền cọc, tiền tour
CREATE TABLE org_company_bank (
  id            bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id    bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  bank_code     varchar(20) NOT NULL,  -- mã ngân hàng theo VietQR, VD: VCB
  account_no    varchar(30) NOT NULL,
  account_name  varchar(200) NOT NULL,  -- tên chủ tài khoản, không dấu
  branch        varchar(200),
  is_default    boolean NOT NULL DEFAULT false,
  description   text,  -- mô tả, ghi chú nội bộ
  created_by    bigint REFERENCES sys_user(id),  -- người tạo
  created_at    timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by    bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at    timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (company_id, bank_code, account_no)
);
CREATE UNIQUE INDEX uq_org_company_bank_default ON org_company_bank (company_id) WHERE is_default;

-- A8. Mã mời sale của doanh nghiệp, VD: XANH24
CREATE TABLE org_sale_invite (
  id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id          bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  code                varchar(20) NOT NULL UNIQUE,  -- viết hoa, không dấu
  commission_percent  numeric(5,2) CHECK (commission_percent BETWEEN 0 AND 100),  -- hoa hồng mặc định, nếu có
  max_uses            int CHECK (max_uses > 0),  -- trống: không giới hạn
  used_count          int NOT NULL DEFAULT 0,
  expires_at          timestamptz,
  status              varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'DISABLED')),
  description         text,  -- mô tả, ghi chú nội bộ
  created_by          bigint REFERENCES sys_user(id),  -- người tạo
  created_at          timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by          bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at          timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (max_uses IS NULL OR used_count <= max_uses)
);

-- A9. Sale bán tour cho doanh nghiệp nào. Một sale có thể làm cho nhiều doanh nghiệp.
CREATE TABLE org_sale_agent (
  id                  bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id          bigint NOT NULL REFERENCES org_company(id) ON DELETE CASCADE,
  user_id             bigint NOT NULL REFERENCES sys_user(id),  -- tài khoản loại SALE
  invite_id           bigint REFERENCES org_sale_invite(id),  -- vào bằng mã mời nào
  commission_percent  numeric(5,2) CHECK (commission_percent BETWEEN 0 AND 100),
  status              varchar(10) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'PAUSED', 'ENDED')),
  joined_at           timestamptz NOT NULL DEFAULT now(),
  ended_at            timestamptz,
  description         text,  -- mô tả, ghi chú nội bộ
  created_by          bigint REFERENCES sys_user(id),  -- người tạo
  created_at          timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by          bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at          timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (company_id, user_id)
);
CREATE INDEX ix_org_sale_agent_user ON org_sale_agent (user_id, status);

-- =====================================================================
-- PHẦN B. QUẢN LÝ TOUR
-- =====================================================================

-- B1. Tour: bỏ bước Unou duyệt; thêm mã tour và hình thức bán
ALTER TABLE trv_tour DROP CONSTRAINT trv_tour_status_check;
UPDATE trv_tour SET status = 'DRAFT' WHERE status IN ('PENDING', 'REJECTED');
ALTER TABLE trv_tour ADD CONSTRAINT trv_tour_status_check
  CHECK (status IN ('DRAFT', 'PUBLISHED', 'HIDDEN'));  -- bản nháp, đã phát hành, tạm ẩn
ALTER TABLE trv_tour DROP COLUMN reviewed_by, DROP COLUMN reviewed_at, DROP COLUMN review_note;
ALTER TABLE trv_tour
  ADD COLUMN code               varchar(20),  -- VD: XT-SP3N, duy nhất trong doanh nghiệp
  ADD COLUMN summary            varchar(200),  -- mô tả ngắn trên thẻ tour
  ADD COLUMN meeting_point      varchar(300),  -- điểm đón
  ADD COLUMN sale_mode          varchar(8) NOT NULL DEFAULT 'JOIN' CHECK (sale_mode IN ('JOIN', 'PRIVATE', 'BOTH')),  -- ghép đoàn, tour riêng, cả hai
  ADD COLUMN private_min_pax    smallint,  -- số khách tối thiểu cho tour riêng
  ADD COLUMN private_ref_price  bigint CHECK (private_ref_price >= 0),  -- giá tham khảo mỗi khách, đồng
  ADD COLUMN hidden_at          timestamptz,
  ADD CONSTRAINT ck_trv_tour_private CHECK (sale_mode = 'JOIN' OR (private_min_pax IS NOT NULL AND private_min_pax BETWEEN 2 AND 500)),
  ADD CONSTRAINT uq_trv_tour_company_code UNIQUE (company_id, code);
COMMENT ON COLUMN trv_tour.price_from IS 'Bản lưu sẵn: giá người lớn thấp nhất của các ngày khởi hành còn mở; tour chỉ PRIVATE thì trống';

-- B2. Ảnh tour: trỏ về tệp đã tải lên; sort_order = 0 là ảnh bìa
ALTER TABLE trv_tour_image ADD COLUMN file_id bigint REFERENCES sys_file(id);

-- B3. Ngày khởi hành: một tour nhiều ngày, mỗi ngày một dòng (đã có UNIQUE (tour_id, depart_date)).
--     Thêm nhiều ngày một lần = chèn nhiều dòng trong một giao dịch.
COMMENT ON TABLE trv_tour_departure IS 'Chỉ dùng cho tour sale_mode JOIN hoặc BOTH';
ALTER TABLE trv_tour_departure ADD COLUMN closed_at timestamptz;  -- đóng bán thủ công

-- B4. Giữ chỗ: ghi nhận sale giới thiệu (nếu có)
ALTER TABLE trv_booking ADD COLUMN sale_agent_id bigint REFERENCES org_sale_agent(id);

-- B5. Yêu cầu báo giá tour riêng: nhóm chọn ngày, không ghép đoàn
CREATE TABLE trv_quote_request (
  id               bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code             varchar(20) NOT NULL UNIQUE,  -- YC-2611
  tour_id          bigint NOT NULL REFERENCES trv_tour(id),  -- tour mẫu
  company_id       bigint NOT NULL REFERENCES org_company(id),  -- lưu sẵn để lọc
  user_id          bigint REFERENCES sys_user(id),  -- trống nếu khách không đăng nhập
  sale_agent_id    bigint REFERENCES org_sale_agent(id),
  contact_name     varchar(120) NOT NULL,
  contact_phone    varchar(20) NOT NULL,
  contact_email    varchar(200),
  group_name       varchar(200),  -- tên công ty, trường, câu lạc bộ…
  need_vat         boolean NOT NULL DEFAULT false,  -- cần hoá đơn VAT
  adults           smallint NOT NULL CHECK (adults > 0),
  children         smallint NOT NULL DEFAULT 0 CHECK (children >= 0),
  desired_date     date NOT NULL,
  flex_days        smallint NOT NULL DEFAULT 0 CHECK (flex_days BETWEEN 0 AND 30),  -- linh hoạt ± ngày
  pickup           varchar(300),  -- nơi đón
  budget_per_pax   bigint CHECK (budget_per_pax >= 0),  -- ngân sách mỗi khách, đồng
  note             text,  -- yêu cầu thêm của nhóm
  status           varchar(10) NOT NULL DEFAULT 'NEW' CHECK (status IN ('NEW', 'QUOTED', 'ACCEPTED', 'DEPOSITED', 'DONE', 'LOST')),
  accepted_at      timestamptz,
  deposit_amount   bigint CHECK (deposit_amount >= 0),
  deposit_at       timestamptz,
  done_at          timestamptz,  -- đã tạo đoàn (trv_event.quote_request_id)
  lost_reason      varchar(200),
  lost_at          timestamptz,
  description      text,  -- mô tả, ghi chú nội bộ
  created_by       bigint REFERENCES sys_user(id),  -- người tạo
  created_at       timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by       bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at       timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  CHECK (status <> 'LOST' OR lost_reason IS NOT NULL)
);
CREATE INDEX ix_trv_quote_request_company_status ON trv_quote_request (company_id, status, created_at DESC);
CREATE INDEX ix_trv_quote_request_tour ON trv_quote_request (tour_id, status);

-- B6. Báo giá: mỗi lần gửi là một phiên bản, giữ lại các bản cũ
CREATE TABLE trv_quotation (
  id                bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  quote_request_id  bigint NOT NULL REFERENCES trv_quote_request(id) ON DELETE CASCADE,
  version_no        smallint NOT NULL,  -- lần 1, 2, 3…
  price_mode        varchar(8) NOT NULL CHECK (price_mode IN ('PER_PAX', 'TOTAL')),  -- theo khách, trọn gói
  adult_price       bigint CHECK (adult_price >= 0),
  child_price       bigint CHECK (child_price >= 0),
  total_amount      bigint NOT NULL CHECK (total_amount >= 0),  -- luôn lưu tổng, kể cả khi tính theo khách
  deposit_percent   smallint NOT NULL DEFAULT 30 CHECK (deposit_percent BETWEEN 0 AND 100),
  depart_date       date NOT NULL,  -- ngày đi chốt
  valid_until       date NOT NULL,  -- hạn hiệu lực
  adjustments       text,  -- điều chỉnh so với tour mẫu
  status            varchar(10) NOT NULL DEFAULT 'SENT' CHECK (status IN ('SENT', 'ACCEPTED', 'SUPERSEDED', 'EXPIRED')),
  sent_at           timestamptz NOT NULL DEFAULT now(),
  sent_by           bigint REFERENCES sys_user(id),
  description       text,  -- mô tả, ghi chú nội bộ
  created_by        bigint REFERENCES sys_user(id),  -- người tạo
  created_at        timestamptz NOT NULL DEFAULT now(),  -- ngày tạo
  updated_by        bigint REFERENCES sys_user(id),  -- người sửa gần nhất
  updated_at        timestamptz NOT NULL DEFAULT now(),  -- ngày cập nhật
  UNIQUE (quote_request_id, version_no),
  CHECK (price_mode = 'TOTAL' OR adult_price IS NOT NULL),
  CHECK (valid_until <= depart_date)
);
CREATE UNIQUE INDEX uq_trv_quotation_accepted ON trv_quotation (quote_request_id) WHERE status = 'ACCEPTED';

-- B7. Đoàn (sự kiện): tạo từ ngày khởi hành HOẶC từ yêu cầu báo giá, không cả hai
ALTER TABLE trv_event
  ADD COLUMN quote_request_id bigint UNIQUE REFERENCES trv_quote_request(id),
  ADD CONSTRAINT ck_trv_event_source CHECK (departure_id IS NULL OR quote_request_id IS NULL);

-- B8. Quyền mới cho phân hệ tour
INSERT INTO sys_permission (code, name, module, sort_order) VALUES
  ('trv.tour.manage',      'Tạo, sửa, phát hành tour',        'trv', 20),
  ('trv.departure.manage', 'Quản lý ngày khởi hành và giá',   'trv', 21),
  ('trv.booking.manage',   'Xác nhận, huỷ giữ chỗ',           'trv', 22),
  ('trv.quote.manage',     'Báo giá tour riêng, tạo đoàn',    'trv', 23),
  ('org.verify.submit',    'Gửi hồ sơ xác minh doanh nghiệp', 'org', 30),
  ('org.verify.review',    'Duyệt hồ sơ xác minh (Unou)',     'org', 31)
ON CONFLICT (code) DO NOTHING;
