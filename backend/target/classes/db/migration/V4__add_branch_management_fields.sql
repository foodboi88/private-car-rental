ALTER TABLE branches 
    ADD COLUMN IF NOT EXISTS code VARCHAR(50),
    ADD COLUMN IF NOT EXISTS city VARCHAR(100),
    ADD COLUMN IF NOT EXISTS district VARCHAR(100),
    ADD COLUMN IF NOT EXISTS ward VARCHAR(100),
    ADD COLUMN IF NOT EXISTS opening_hours VARCHAR(100),
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN IF NOT EXISTS is_deleted BOOLEAN NOT NULL DEFAULT FALSE;

-- Create Unique Constraint for tenant_id and code
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'uk_branches_tenant_code'
    ) THEN
        ALTER TABLE branches ADD CONSTRAINT uk_branches_tenant_code UNIQUE (tenant_id, code);
    END IF;
END $$;

-- Create Index for status filtering
CREATE INDEX IF NOT EXISTS idx_branches_status ON branches(tenant_id, status);
