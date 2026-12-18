-- Complete the shared system schema without rewriting migrations already applied.
ALTER TABLE sys_user
  ADD COLUMN birth_date date,
  ADD COLUMN gender varchar(6),
  ADD COLUMN phone_verified_at timestamptz,
  ADD COLUMN merged_into_id bigint REFERENCES sys_user(id),
  ADD COLUMN locale varchar(5) NOT NULL DEFAULT 'vi';

ALTER TABLE sys_user DROP CONSTRAINT sys_user_status_check;
ALTER TABLE sys_user ADD CONSTRAINT ck_sys_user_status
  CHECK (status IN ('ACTIVE', 'LOCKED', 'MERGED', 'DELETED'));
ALTER TABLE sys_user ADD CONSTRAINT ck_sys_user_gender
  CHECK (gender IS NULL OR gender IN ('MALE', 'FEMALE', 'OTHER'));
ALTER TABLE sys_user ADD CONSTRAINT ck_sys_user_contact
  CHECK (phone IS NOT NULL OR email IS NOT NULL);
CREATE UNIQUE INDEX uq_sys_user_email ON sys_user(email) WHERE email IS NOT NULL;
CREATE INDEX ix_sys_user_merged_into ON sys_user(merged_into_id) WHERE merged_into_id IS NOT NULL;

CREATE TABLE sys_user_identity (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
  provider varchar(10) NOT NULL CHECK (provider IN ('PHONE','GOOGLE','FACEBOOK','ZALO')),
  provider_uid varchar(200) NOT NULL,
  email varchar(200), display_name varchar(200), avatar_url varchar(500), profile jsonb,
  last_used_at timestamptz,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT uq_sys_user_identity_provider UNIQUE(provider, provider_uid)
);
CREATE INDEX ix_sys_user_identity_user ON sys_user_identity(user_id);

CREATE TABLE sys_otp (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  phone varchar(20) NOT NULL,
  purpose varchar(12) NOT NULL CHECK (purpose IN ('LOGIN','REGISTER','VERIFY_PHONE','LINK_PHONE')),
  code_hash varchar(100) NOT NULL, expires_at timestamptz NOT NULL,
  attempts smallint NOT NULL DEFAULT 0, max_attempts smallint NOT NULL DEFAULT 5,
  consumed_at timestamptz, ip inet,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT ck_sys_otp_attempts CHECK (attempts >= 0 AND max_attempts > 0)
);
CREATE INDEX ix_sys_otp_phone ON sys_otp(phone, created_at DESC);
CREATE INDEX ix_sys_otp_ip ON sys_otp(ip, created_at DESC);

CREATE TABLE sys_session (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
  refresh_token_hash varchar(100) NOT NULL UNIQUE,
  platform varchar(8) NOT NULL CHECK (platform IN ('WEB','ANDROID','IOS')),
  device_name varchar(200), ip inet, user_agent varchar(500),
  active_company_id bigint REFERENCES org_company(id),
  expires_at timestamptz NOT NULL, last_seen_at timestamptz, revoked_at timestamptz,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_sys_session_user ON sys_session(user_id) WHERE revoked_at IS NULL;

CREATE TABLE sys_role (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code varchar(30) NOT NULL UNIQUE, name varchar(120) NOT NULL,
  scope varchar(8) NOT NULL CHECK (scope IN ('SYSTEM','COMPANY')),
  is_builtin boolean NOT NULL DEFAULT true, sort_order int NOT NULL DEFAULT 0,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE sys_permission (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code varchar(80) NOT NULL UNIQUE, name varchar(200) NOT NULL,
  module varchar(3) NOT NULL CHECK (module IN ('trv','gam','org','sys')),
  sort_order int NOT NULL DEFAULT 0,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE sys_role_permission (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  role_id bigint NOT NULL REFERENCES sys_role(id) ON DELETE CASCADE,
  permission_id bigint NOT NULL REFERENCES sys_permission(id) ON DELETE CASCADE,
  own_only boolean NOT NULL DEFAULT false,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT uq_sys_role_permission UNIQUE(role_id, permission_id)
);

CREATE TABLE sys_user_role (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
  role_id bigint NOT NULL REFERENCES sys_role(id),
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT uq_sys_user_role UNIQUE(user_id, role_id)
);

CREATE TABLE sys_notification_template (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code varchar(60) NOT NULL, channel varchar(6) NOT NULL CHECK (channel IN ('APP','PUSH','SMS','EMAIL')),
  title varchar(200), body text NOT NULL, is_active boolean NOT NULL DEFAULT true,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT uq_sys_notification_template UNIQUE(code, channel)
);

CREATE TABLE sys_sms_provider (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  code varchar(30) NOT NULL UNIQUE, name varchar(120) NOT NULL,
  brandname varchar(11), api_url varchar(300), secret_ref varchar(200),
  cost_per_sms int, priority smallint NOT NULL DEFAULT 0, is_active boolean NOT NULL DEFAULT true,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE sys_notification (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint REFERENCES sys_user(id) ON DELETE CASCADE, phone varchar(20), email varchar(200),
  company_id bigint REFERENCES org_company(id),
  channel varchar(6) NOT NULL CHECK (channel IN ('APP','PUSH','SMS','EMAIL')),
  category varchar(10) NOT NULL CHECK (category IN ('BOOKING','EVENT','REMINDER','HR','BILLING','SYSTEM')),
  template_id bigint REFERENCES sys_notification_template(id),
  title varchar(200), body text NOT NULL, link_url varchar(500), ref_type varchar(40), ref_id bigint,
  status varchar(10) NOT NULL DEFAULT 'QUEUED' CHECK (status IN ('QUEUED','SENDING','SENT','DELIVERED','FAILED','CANCELLED')),
  scheduled_at timestamptz NOT NULL DEFAULT now(), sent_at timestamptz, read_at timestamptz,
  attempts smallint NOT NULL DEFAULT 0, error varchar(500), provider_id bigint REFERENCES sys_sms_provider(id),
  provider_msg_id varchar(100), sms_segments smallint,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT ck_sys_notification_recipient CHECK (user_id IS NOT NULL OR phone IS NOT NULL OR email IS NOT NULL)
);
CREATE INDEX ix_sys_notification_queue ON sys_notification(scheduled_at) WHERE status = 'QUEUED';
CREATE INDEX ix_sys_notification_bell ON sys_notification(user_id, created_at DESC) WHERE channel = 'APP';
CREATE INDEX ix_sys_notification_unread ON sys_notification(user_id) WHERE channel = 'APP' AND read_at IS NULL;
CREATE INDEX ix_sys_notification_ref ON sys_notification(ref_type, ref_id);

CREATE TABLE sys_device_token (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  user_id bigint NOT NULL REFERENCES sys_user(id) ON DELETE CASCADE,
  platform varchar(8) NOT NULL CHECK (platform IN ('ANDROID','IOS','WEB')),
  token varchar(500) NOT NULL UNIQUE, last_seen_at timestamptz, revoked_at timestamptz,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_sys_device_token_user ON sys_device_token(user_id) WHERE revoked_at IS NULL;

CREATE TABLE sys_setting (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  key varchar(100) NOT NULL UNIQUE, value jsonb NOT NULL,
  setting_group varchar(12) NOT NULL CHECK (setting_group IN ('GENERAL','QUOTA','SMS','BOOKING','EXPLORE')),
  is_public boolean NOT NULL DEFAULT false,
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE sys_file (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  company_id bigint REFERENCES org_company(id), storage varchar(10) NOT NULL DEFAULT 'S3',
  bucket varchar(100) NOT NULL, object_key varchar(500) NOT NULL, file_name varchar(250) NOT NULL,
  mime_type varchar(100) NOT NULL, size_bytes bigint NOT NULL CHECK (size_bytes >= 0), checksum varchar(64),
  purpose varchar(12) NOT NULL CHECK (purpose IN ('AVATAR','LOGO','DOCUMENT','TOUR_IMAGE','POST_IMAGE','IMPORT','EXPORT','INVOICE','OTHER')),
  visibility varchar(8) NOT NULL DEFAULT 'PRIVATE' CHECK (visibility IN ('PUBLIC','PRIVATE')),
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT uq_sys_file_object UNIQUE(bucket, object_key)
);
CREATE INDEX ix_sys_file_company ON sys_file(company_id, created_at DESC);

CREATE TABLE sys_audit_log (
  id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  actor_user_id bigint REFERENCES sys_user(id), company_id bigint REFERENCES org_company(id),
  action varchar(20) NOT NULL, entity_type varchar(60), entity_id bigint,
  before_data jsonb, after_data jsonb, ip inet, user_agent varchar(500),
  description text, created_by bigint REFERENCES sys_user(id),
  created_at timestamptz NOT NULL DEFAULT now(), updated_by bigint REFERENCES sys_user(id),
  updated_at timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ix_sys_audit_log_entity ON sys_audit_log(entity_type, entity_id, created_at DESC);
CREATE INDEX ix_sys_audit_log_company ON sys_audit_log(company_id, created_at DESC);
CREATE INDEX ix_sys_audit_log_actor ON sys_audit_log(actor_user_id, created_at DESC);

INSERT INTO sys_role(code, name, scope, sort_order) VALUES
  ('OWNER','Chủ tài khoản','COMPANY',1), ('MANAGER','Quản lý','COMPANY',2),
  ('OPERATOR','Điều hành','COMPANY',3), ('GUIDE','Hướng dẫn viên','COMPANY',4),
  ('SUPER_ADMIN','Quản trị Unou','SYSTEM',10);
