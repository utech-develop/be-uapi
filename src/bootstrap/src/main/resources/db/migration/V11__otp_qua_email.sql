-- OTP qua email: sys_otp nhận mã theo số điện thoại (SMS) hoặc email; tài khoản đăng nhập bằng email;
-- mẫu email OTP trong sys_notification_template.

-- 1. sys_otp: thêm kênh + email, phone không còn bắt buộc
ALTER TABLE sys_otp ALTER COLUMN phone DROP NOT NULL;
ALTER TABLE sys_otp ADD COLUMN email varchar(200);
ALTER TABLE sys_otp ADD COLUMN channel varchar(6) NOT NULL DEFAULT 'SMS';
ALTER TABLE sys_otp ADD CONSTRAINT ck_sys_otp_channel CHECK (channel IN ('SMS','EMAIL'));
ALTER TABLE sys_otp ADD CONSTRAINT ck_sys_otp_target CHECK (
  (channel = 'SMS' AND phone IS NOT NULL) OR (channel = 'EMAIL' AND email IS NOT NULL));
CREATE INDEX ix_sys_otp_email ON sys_otp(email, created_at DESC) WHERE email IS NOT NULL;

-- 2. sys_user_identity: thêm provider EMAIL (CHECK cũ khai báo inline nên tên do PostgreSQL tự đặt)
DO $$
DECLARE c record;
BEGIN
  FOR c IN SELECT conname FROM pg_constraint
           WHERE conrelid = 'sys_user_identity'::regclass AND contype = 'c'
             AND pg_get_constraintdef(oid) ILIKE '%provider%'
  LOOP
    EXECUTE format('ALTER TABLE sys_user_identity DROP CONSTRAINT %I', c.conname);
  END LOOP;
END $$;
ALTER TABLE sys_user_identity ADD CONSTRAINT ck_sys_user_identity_provider
  CHECK (provider IN ('PHONE','EMAIL','GOOGLE','FACEBOOK','ZALO'));

-- 3. Tra cứu tài khoản theo email không phân biệt hoa thường
CREATE INDEX ix_sys_user_email_lower ON sys_user(lower(email)) WHERE email IS NOT NULL;

-- 4. Mẫu email OTP. Biến: {{code}}, {{minutes}}; OTP_BUSINESS_SIGNUP có thêm {{fullName}}.
INSERT INTO sys_notification_template (code, channel, title, body, description) VALUES
('OTP_LOGIN', 'EMAIL', 'Mã đăng nhập Unou: {{code}}',
 '<div style="font-family:Arial,sans-serif;font-size:15px;color:#1f2937;max-width:480px">
<p>Xin chào,</p>
<p>Mã đăng nhập Unou của bạn là:</p>
<p style="font-size:28px;font-weight:bold;letter-spacing:6px;margin:16px 0">{{code}}</p>
<p>Mã có hiệu lực trong {{minutes}} phút. Không chia sẻ mã này với bất kỳ ai.</p>
<p style="color:#6b7280;font-size:13px">Nếu bạn không yêu cầu mã, hãy bỏ qua email này.</p>
</div>', 'OTP đăng nhập (khách hàng, cổng admin)'),
('OTP_REGISTER', 'EMAIL', 'Mã xác thực đăng ký Unou: {{code}}',
 '<div style="font-family:Arial,sans-serif;font-size:15px;color:#1f2937;max-width:480px">
<p>Xin chào,</p>
<p>Mã xác thực để tạo tài khoản Unou của bạn là:</p>
<p style="font-size:28px;font-weight:bold;letter-spacing:6px;margin:16px 0">{{code}}</p>
<p>Mã có hiệu lực trong {{minutes}} phút. Không chia sẻ mã này với bất kỳ ai.</p>
<p style="color:#6b7280;font-size:13px">Nếu bạn không yêu cầu mã, hãy bỏ qua email này.</p>
</div>', 'OTP đăng ký tài khoản khách hàng'),
('OTP_BUSINESS_SIGNUP', 'EMAIL', 'Mã xác thực đăng ký Unou: {{code}}',
 '<div style="font-family:Arial,sans-serif;font-size:15px;color:#1f2937;max-width:480px">
<p>Xin chào {{fullName}},</p>
<p>Mã xác thực để hoàn tất đăng ký tài khoản Unou của bạn là:</p>
<p style="font-size:28px;font-weight:bold;letter-spacing:6px;margin:16px 0">{{code}}</p>
<p>Mã có hiệu lực trong {{minutes}} phút. Không chia sẻ mã này với bất kỳ ai.</p>
<p style="color:#6b7280;font-size:13px">Nếu bạn không yêu cầu mã, hãy bỏ qua email này.</p>
</div>', 'OTP đăng ký doanh nghiệp / cá nhân')
ON CONFLICT (code, channel) DO NOTHING;
