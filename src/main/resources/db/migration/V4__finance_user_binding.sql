ALTER TABLE finance_accounts     ADD COLUMN user_id UUID REFERENCES users(id);
ALTER TABLE finance_issued_loans ADD COLUMN user_id UUID REFERENCES users(id);
ALTER TABLE finance_liquid_assets ADD COLUMN user_id UUID REFERENCES users(id);

UPDATE finance_accounts      SET user_id = (SELECT id FROM users LIMIT 1);
UPDATE finance_issued_loans  SET user_id = (SELECT id FROM users LIMIT 1);
UPDATE finance_liquid_assets SET user_id = (SELECT id FROM users LIMIT 1);

ALTER TABLE finance_accounts      ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE finance_issued_loans  ALTER COLUMN user_id SET NOT NULL;
ALTER TABLE finance_liquid_assets ALTER COLUMN user_id SET NOT NULL;

CREATE INDEX idx_fin_accounts_user      ON finance_accounts      (user_id);
CREATE INDEX idx_fin_loans_user         ON finance_issued_loans  (user_id);
CREATE INDEX idx_fin_assets_user        ON finance_liquid_assets (user_id);
