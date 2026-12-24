-- Rename the system account role while preserving existing accounts and signups.
ALTER TABLE sys_user DROP CONSTRAINT IF EXISTS sys_user_account_type_check;
ALTER TABLE sys_signup DROP CONSTRAINT IF EXISTS sys_signup_account_type_check;

UPDATE sys_user SET account_type = 'INDIVIDUAL' WHERE account_type = 'SALE';
UPDATE sys_signup SET account_type = 'INDIVIDUAL' WHERE account_type = 'SALE';
UPDATE sys_role
SET code = 'INDIVIDUAL', name = 'Individual', scope = 'SYSTEM', sort_order = 30
WHERE code = 'SALE';

ALTER TABLE sys_user ADD CONSTRAINT sys_user_account_type_check
  CHECK (account_type IN ('SUPER_ADMIN', 'BUSINESS_OWNER', 'INDIVIDUAL', 'CUSTOMER'));
ALTER TABLE sys_signup ADD CONSTRAINT sys_signup_account_type_check
  CHECK (account_type IN ('BUSINESS_OWNER', 'INDIVIDUAL'));
