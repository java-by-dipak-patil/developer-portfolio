-- Phase 8: the portfolio owner's profile shown on the Home/About page.
-- Exactly one row ever exists (id is always 1).
CREATE TABLE profile
(
    id           BIGINT        PRIMARY KEY,
    full_name    VARCHAR(100)  NOT NULL,
    headline     VARCHAR(150)  NOT NULL,
    bio          VARCHAR(4000),
    location     VARCHAR(100),
    email        VARCHAR(254),
    photo_url    VARCHAR(500),
    resume_url   VARCHAR(500),
    github_url   VARCHAR(500),
    linkedin_url VARCHAR(500),
    website_url  VARCHAR(500),
    created_at   TIMESTAMP(6)  NOT NULL,
    updated_at   TIMESTAMP(6),

    CONSTRAINT chk_profile_single_row CHECK (id = 1)
);
