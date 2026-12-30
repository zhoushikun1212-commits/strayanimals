-- CCS3402 Group 6 (Naiwa): Stray Animal Rescue and Adoption System
-- Flyway migration V1. Requires MySQL 8.0.16 or later (CHECK constraints).
-- Create the database once by hand before the first start:
--   CREATE DATABASE stray_animals CHARACTER SET utf8mb4;

CREATE TABLE users (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    full_name      VARCHAR(100)  NOT NULL,
    email          VARCHAR(120)  NOT NULL,
    password_hash  VARCHAR(100)  NOT NULL,
    phone          VARCHAR(20)   NULL,
    role           VARCHAR(20)   NOT NULL DEFAULT 'ADOPTER',
    active         BOOLEAN       NOT NULL DEFAULT TRUE,
    can_adopt      BOOLEAN       NOT NULL DEFAULT TRUE,
    suspend_reason VARCHAR(500)  NULL,
    appeal_note    VARCHAR(500)  NULL,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'VOLUNTEER', 'ADOPTER')),
    CONSTRAINT ck_users_suspend CHECK (can_adopt = TRUE OR suspend_reason IS NOT NULL)
);

CREATE TABLE rescue_cases (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    reporter_id  BIGINT        NOT NULL,
    volunteer_id BIGINT        NULL,
    location     VARCHAR(200)  NOT NULL,
    description  VARCHAR(1000) NOT NULL,
    photo_path   VARCHAR(255)  NULL,
    status       VARCHAR(20)   NOT NULL DEFAULT 'REPORTED',
    reported_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    rescued_at   DATETIME      NULL,
    CONSTRAINT pk_rescue_cases PRIMARY KEY (id),
    CONSTRAINT fk_cases_reporter  FOREIGN KEY (reporter_id)  REFERENCES users (id),
    CONSTRAINT fk_cases_volunteer FOREIGN KEY (volunteer_id) REFERENCES users (id),
    CONSTRAINT ck_cases_status CHECK (status IN ('REPORTED', 'ASSIGNED', 'RESCUED', 'CLOSED')),
    CONSTRAINT ck_cases_assigned CHECK (status NOT IN ('ASSIGNED', 'RESCUED') OR volunteer_id IS NOT NULL)
);

CREATE TABLE animals (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    rescue_case_id BIGINT        NOT NULL,
    name           VARCHAR(60)   NOT NULL,
    species        VARCHAR(10)   NOT NULL,
    sex            VARCHAR(10)   NOT NULL DEFAULT 'UNKNOWN',
    birth_date     DATE          NULL,
    description    VARCHAR(1000) NULL,
    photo_path     VARCHAR(255)  NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'IN_CARE',
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT pk_animals PRIMARY KEY (id),
    CONSTRAINT fk_animals_case FOREIGN KEY (rescue_case_id) REFERENCES rescue_cases (id),
    CONSTRAINT ck_animals_species CHECK (species IN ('CAT', 'DOG', 'OTHER')),
    CONSTRAINT ck_animals_sex CHECK (sex IN ('MALE', 'FEMALE', 'UNKNOWN')),
    CONSTRAINT ck_animals_status CHECK (status IN ('IN_CARE', 'AVAILABLE', 'ADOPTED'))
);
CREATE INDEX ix_animals_status_species ON animals (status, species);

CREATE TABLE treatments (
    id             BIGINT      NOT NULL AUTO_INCREMENT,
    name           VARCHAR(60) NOT NULL,
    required       BOOLEAN     NOT NULL DEFAULT FALSE,
    min_age_months INT         NULL,
    CONSTRAINT pk_treatments PRIMARY KEY (id),
    CONSTRAINT uq_treatments_name UNIQUE (name),
    CONSTRAINT ck_treatments_age CHECK (min_age_months IS NULL OR min_age_months >= 0)
);

CREATE TABLE animal_treatments (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    animal_id    BIGINT       NOT NULL,
    treatment_id BIGINT       NOT NULL,
    treated_on   DATE         NOT NULL,
    clinic       VARCHAR(100) NULL,
    note         VARCHAR(500) NULL,
    CONSTRAINT pk_animal_treatments PRIMARY KEY (id),
    CONSTRAINT uq_animal_treatment_day UNIQUE (animal_id, treatment_id, treated_on),
    CONSTRAINT fk_at_animal    FOREIGN KEY (animal_id)    REFERENCES animals (id) ON DELETE CASCADE,
    CONSTRAINT fk_at_treatment FOREIGN KEY (treatment_id) REFERENCES treatments (id)
);

CREATE TABLE traits (
    id   BIGINT      NOT NULL AUTO_INCREMENT,
    name VARCHAR(40) NOT NULL,
    CONSTRAINT pk_traits PRIMARY KEY (id),
    CONSTRAINT uq_traits_name UNIQUE (name)
);

CREATE TABLE animal_traits (
    animal_id BIGINT NOT NULL,
    trait_id  BIGINT NOT NULL,
    CONSTRAINT pk_animal_traits PRIMARY KEY (animal_id, trait_id),
    CONSTRAINT fk_atr_animal FOREIGN KEY (animal_id) REFERENCES animals (id) ON DELETE CASCADE,
    CONSTRAINT fk_atr_trait  FOREIGN KEY (trait_id)  REFERENCES traits (id)
);

CREATE TABLE adoption_applications (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    animal_id      BIGINT        NOT NULL,
    applicant_id   BIGINT        NOT NULL,
    housing_type   VARCHAR(20)   NOT NULL,
    has_experience BOOLEAN       NOT NULL,
    current_pets   VARCHAR(200)  NULL,
    reason         VARCHAR(1000) NOT NULL,
    agreed_terms   BOOLEAN       NOT NULL,
    neuter_due_on  DATE          NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    interview_note VARCHAR(1000) NULL,
    reviewer_id    BIGINT        NULL,
    submitted_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at    DATETIME      NULL,
    CONSTRAINT pk_applications PRIMARY KEY (id),
    CONSTRAINT fk_app_animal    FOREIGN KEY (animal_id)    REFERENCES animals (id),
    CONSTRAINT fk_app_applicant FOREIGN KEY (applicant_id) REFERENCES users (id),
    CONSTRAINT fk_app_reviewer  FOREIGN KEY (reviewer_id)  REFERENCES users (id),
    CONSTRAINT ck_app_housing CHECK (housing_type IN ('HOUSE', 'APARTMENT', 'OTHER')),
    CONSTRAINT ck_app_terms CHECK (agreed_terms = TRUE),
    CONSTRAINT ck_app_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'RETURNED')),
    CONSTRAINT ck_app_review CHECK (status = 'PENDING' OR (reviewer_id IS NOT NULL AND reviewed_at IS NOT NULL))
);
CREATE INDEX ix_app_animal_status ON adoption_applications (animal_id, status);

CREATE TABLE follow_ups (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    application_id BIGINT        NOT NULL,
    due_on         DATE          NOT NULL,
    submitted_at   DATETIME      NULL,
    condition_note VARCHAR(1000) NULL,
    photo_path     VARCHAR(255)  NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'WAITING',
    reviewer_id    BIGINT        NULL,
    CONSTRAINT pk_follow_ups PRIMARY KEY (id),
    CONSTRAINT uq_follow_up_due UNIQUE (application_id, due_on),
    CONSTRAINT fk_fu_application FOREIGN KEY (application_id) REFERENCES adoption_applications (id) ON DELETE CASCADE,
    CONSTRAINT fk_fu_reviewer    FOREIGN KEY (reviewer_id)    REFERENCES users (id),
    CONSTRAINT ck_fu_status CHECK (status IN ('WAITING', 'SUBMITTED', 'PASSED', 'PROBLEM')),
    CONSTRAINT ck_fu_submitted CHECK (status NOT IN ('SUBMITTED', 'PASSED') OR submitted_at IS NOT NULL)
);
CREATE INDEX ix_fu_status_due ON follow_ups (status, due_on);

CREATE TABLE reports (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    application_id BIGINT        NOT NULL,
    reporter_id    BIGINT        NOT NULL,
    description    VARCHAR(1000) NOT NULL,
    photo_path     VARCHAR(255)  NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'OPEN',
    admin_note     VARCHAR(1000) NULL,
    handler_id     BIGINT        NULL,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handled_at     DATETIME      NULL,
    CONSTRAINT pk_reports PRIMARY KEY (id),
    CONSTRAINT fk_rep_application FOREIGN KEY (application_id) REFERENCES adoption_applications (id),
    CONSTRAINT fk_rep_reporter    FOREIGN KEY (reporter_id)    REFERENCES users (id),
    CONSTRAINT fk_rep_handler     FOREIGN KEY (handler_id)     REFERENCES users (id),
    CONSTRAINT ck_rep_status CHECK (status IN ('OPEN', 'CONFIRMED', 'DISMISSED')),
    CONSTRAINT ck_rep_handled CHECK (status = 'OPEN' OR (handler_id IS NOT NULL AND handled_at IS NOT NULL))
);
