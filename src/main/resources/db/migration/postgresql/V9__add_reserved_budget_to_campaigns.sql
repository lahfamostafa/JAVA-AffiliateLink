ALTER TABLE campaigns
    ADD COLUMN reserved_budget NUMERIC(12, 2) NOT NULL DEFAULT 0;

ALTER TABLE campaigns
    ADD CONSTRAINT chk_campaign_reserved_budget
    CHECK (reserved_budget >= 0 AND reserved_budget <= budget);