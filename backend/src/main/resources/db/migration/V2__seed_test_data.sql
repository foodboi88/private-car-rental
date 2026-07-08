-- Seed Tenants
INSERT INTO tenants (id, name, domain, plan_tier, logo_url, contact_email, contact_phone, settings, is_active)
VALUES ('f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', 'RentCar VN', 'rentcar.vn', 'PRO', 'http://logo.url/rentcar', 'info@rentcar.vn', '0243123456', '{}', true);

-- Seed Users
-- Passwords:
-- superadmin@saas-carrental.com -> SuperAdmin123! -> $2a$12$KkQZ8eG9pU4jCjY5l4n.WOHB4sX.1u3w2.wFvS87d3e6LzD6Hk.u2
-- admin@rentcar.com -> TenantAdmin123! -> $2a$12$RptDkE.9.FkK/W7fS5P5Lu8sL1m4M.O3w5.wFvS87d3e6LzD6Hk.u2
-- manager@rentcar.com -> BranchManager123! -> $2a$12$DqtFkE.9.AkK/W7fS5P5Lu8sL1m4M.O3w5.wFvS87d3e6LzD6Hk.u2
-- staff@rentcar.com -> Staff123! -> $2a$12$SptFkE.9.BkK/W7fS5P5Lu8sL1m4M.O3w5.wFvS87d3e6LzD6Hk.u2
INSERT INTO users (id, email, password_hash, full_name, phone, avatar_url, is_active, is_super_admin)
VALUES 
('5c4db3e0-05ea-4c4f-9e79-50c99aef5cb9', 'superadmin@saas-carrental.com', '$2a$12$KkQZ8eG9pU4jCjY5l4n.WOHB4sX.1u3w2.wFvS87d3e6LzD6Hk.u2', 'Super Administrator', '0901111111', NULL, true, true),
('1a4db3e1-15ea-4c4f-9e79-50c99aef5cb9', 'admin@rentcar.com', '$2a$12$RptDkE.9.FkK/W7fS5P5Lu8sL1m4M.O3w5.wFvS87d3e6LzD6Hk.u2', 'RentCar Admin', '0902222222', NULL, true, false),
('2b4db3e2-25ea-4c4f-9e79-50c99aef5cb9', 'manager@rentcar.com', '$2a$12$DqtFkE.9.AkK/W7fS5P5Lu8sL1m4M.O3w5.wFvS87d3e6LzD6Hk.u2', 'Hanoi Branch Manager', '0903333333', NULL, true, false),
('3c4db3e3-35ea-4c4f-9e79-50c99aef5cb9', 'staff@rentcar.com', '$2a$12$SptFkE.9.BkK/W7fS5P5Lu8sL1m4M.O3w5.wFvS87d3e6LzD6Hk.u2', 'Hanoi Branch Staff', '0904444444', NULL, true, false);

-- Seed User-Tenant Memberships
INSERT INTO user_tenants (user_id, tenant_id, role)
VALUES 
('1a4db3e1-15ea-4c4f-9e79-50c99aef5cb9', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', 'TENANT_ADMIN'),
('2b4db3e2-25ea-4c4f-9e79-50c99aef5cb9', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', 'BRANCH_MANAGER'),
('3c4db3e3-35ea-4c4f-9e79-50c99aef5cb9', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', 'STAFF');

-- Seed Branches
INSERT INTO branches (id, tenant_id, name, address, phone, email, is_central, is_active)
VALUES 
('1b1388b1-12c8-47bc-ad7b-60782ec45cb9', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', 'Hanoi Central Branch', '1 Hoan Kiem, Hanoi', '0243999999', 'hanoi@rentcar.vn', true, true),
('2c2388c2-23d9-48cd-be8c-70783fd46dc0', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', 'HCMC Satellite Branch', '2 Nguyen Hue, HCMC', '0283999999', 'hcmc@rentcar.vn', false, true);

-- Seed User-Branch assignments
INSERT INTO user_branches (user_id, tenant_id, branch_id)
VALUES 
('2b4db3e2-25ea-4c4f-9e79-50c99aef5cb9', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', '1b1388b1-12c8-47bc-ad7b-60782ec45cb9'),
('3c4db3e3-35ea-4c4f-9e79-50c99aef5cb9', 'f8c3be3d-157d-4171-9bb4-b78f8cb0cdb9', '1b1388b1-12c8-47bc-ad7b-60782ec45cb9');
