-- V7 tạo CHECK không đặt tên: account_type = 'SALE' OR (company_name/company_type NOT NULL).
-- V9 đổi SALE -> INDIVIDUAL nhưng không sửa CHECK này, nên đăng ký INDIVIDUAL không có
-- thông tin công ty bị từ chối. Tên do Postgres tự sinh nên tìm theo nội dung để xoá.
DO $$
DECLARE c text;
BEGIN
  FOR c IN SELECT conname FROM pg_constraint
           WHERE conrelid = 'sys_signup'::regclass
             AND contype = 'c'
             AND pg_get_constraintdef(oid) LIKE '%company_name IS NOT NULL%'
  LOOP
    EXECUTE format('ALTER TABLE sys_signup DROP CONSTRAINT %I', c);
  END LOOP;
END $$;

ALTER TABLE sys_signup ADD CONSTRAINT ck_sys_signup_company_required
  CHECK (account_type = 'INDIVIDUAL' OR (company_name IS NOT NULL AND company_type IS NOT NULL));
