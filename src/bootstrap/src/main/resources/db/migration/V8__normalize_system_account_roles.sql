-- Chuẩn hoá loại tài khoản cấp hệ thống theo thiết kế hiện tại.
-- OWNER/MANAGER/OPERATOR/GUIDE vẫn là access_role của org_employee,
-- không còn là role trong sys_role.

ALTER TABLE sys_user DROP CONSTRAINT IF EXISTS sys_user_account_type_check;
ALTER TABLE sys_user ALTER COLUMN account_type TYPE varchar(20);
UPDATE sys_user SET account_type = CASE account_type
  WHEN 'ADMIN' THEN 'SUPER_ADMIN'
  WHEN 'BUSINESS' THEN 'BUSINESS_OWNER'
  WHEN 'PERSONAL' THEN 'CUSTOMER'
  ELSE account_type
END;
ALTER TABLE sys_user ALTER COLUMN account_type SET DEFAULT 'CUSTOMER';
ALTER TABLE sys_user ADD CONSTRAINT sys_user_account_type_check
  CHECK (account_type IN ('SUPER_ADMIN', 'BUSINESS_OWNER', 'SALE', 'CUSTOMER'));

ALTER TABLE sys_signup DROP CONSTRAINT IF EXISTS sys_signup_account_type_check;
ALTER TABLE sys_signup ALTER COLUMN account_type TYPE varchar(20);
UPDATE sys_signup SET account_type = 'BUSINESS_OWNER' WHERE account_type = 'BUSINESS';
ALTER TABLE sys_signup ADD CONSTRAINT sys_signup_account_type_check
  CHECK (account_type IN ('BUSINESS_OWNER', 'SALE'));

UPDATE sys_role
SET code = 'BUSINESS_OWNER', name = 'Chủ tài khoản doanh nghiệp', scope = 'SYSTEM', sort_order = 20
WHERE code = 'OWNER';
UPDATE sys_role
SET name = 'Quản trị Unou', scope = 'SYSTEM', sort_order = 10
WHERE code = 'SUPER_ADMIN';

DELETE FROM sys_role_permission
WHERE role_id IN (SELECT id FROM sys_role WHERE code IN ('MANAGER', 'OPERATOR', 'GUIDE'));
DELETE FROM sys_user_role
WHERE role_id IN (SELECT id FROM sys_role WHERE code IN ('MANAGER', 'OPERATOR', 'GUIDE'));
DELETE FROM sys_role WHERE code IN ('MANAGER', 'OPERATOR', 'GUIDE');

INSERT INTO sys_role(code, name, scope, sort_order) VALUES
  ('SALE', 'Sale', 'SYSTEM', 30),
  ('CUSTOMER', 'Khách hàng', 'SYSTEM', 40)
ON CONFLICT (code) DO UPDATE
SET name = EXCLUDED.name, scope = EXCLUDED.scope, sort_order = EXCLUDED.sort_order;

INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id
FROM sys_user u JOIN sys_role r ON r.code = u.account_type
ON CONFLICT (user_id, role_id) DO NOTHING;
