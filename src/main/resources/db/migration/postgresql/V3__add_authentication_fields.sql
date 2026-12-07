ALTER TABLE profiles
    ADD COLUMN password VARCHAR(255) NOT NULL,
    ADD COLUMN role VARCHAR(20) NOT NULL;

ALTER TABLE profiles
    ADD CONSTRAINT chk_profiles_role
    CHECK (role IN ('ADVERTISER', 'PUBLISHER', 'ADMIN'));

CREATE TABLE admins (
    id BIGINT PRIMARY KEY,
    CONSTRAINT fk_admins_profiles
        FOREIGN KEY (id)
        REFERENCES profiles(id)
        ON DELETE CASCADE
);