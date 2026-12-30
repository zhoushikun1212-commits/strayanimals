-- CCS3402 Group 6 (Naiwa): demo data for development and the live demo.
-- Flyway migration V2. All people and animals are fictional.
-- Every demo account uses the password Demo#2026 (local test data only, never reuse it).
-- Dates are relative to the day the script runs, so one follow-up is always overdue.
-- required / min_age_months in treatments are sample values: confirm them with a vet.

INSERT INTO users (id, full_name, email, password_hash, phone, role, can_adopt, suspend_reason) VALUES
 (1, 'Demo Admin',     'admin@example.com',     '$2a$10$ibt/6V3Pcw77qJa.jynfJOREMdOQGvUOQfBIlyCljo9yJfnbLTGgm', NULL,          'ADMIN',     TRUE,  NULL),
 (2, 'Demo Volunteer', 'volunteer@example.com', '$2a$10$ibt/6V3Pcw77qJa.jynfJOREMdOQGvUOQfBIlyCljo9yJfnbLTGgm', NULL,          'VOLUNTEER', TRUE,  NULL),
 (3, 'Aina',           'aina@example.com',      '$2a$10$ibt/6V3Pcw77qJa.jynfJOREMdOQGvUOQfBIlyCljo9yJfnbLTGgm', NULL,          'ADOPTER',   TRUE,  NULL),
 (4, 'Daniel',         'daniel@example.com',    '$2a$10$ibt/6V3Pcw77qJa.jynfJOREMdOQGvUOQfBIlyCljo9yJfnbLTGgm', NULL,          'ADOPTER',   TRUE,  NULL),
 (5, 'Wei Ming',       'weiming@example.com',   '$2a$10$ibt/6V3Pcw77qJa.jynfJOREMdOQGvUOQfBIlyCljo9yJfnbLTGgm', NULL,          'ADOPTER',   TRUE,  NULL),
 (6, 'Test Suspended', 'suspended@example.com', '$2a$10$ibt/6V3Pcw77qJa.jynfJOREMdOQGvUOQfBIlyCljo9yJfnbLTGgm', NULL,          'ADOPTER',   FALSE, 'Demo: report confirmed by admin');

INSERT INTO rescue_cases (id, reporter_id, volunteer_id, location, description, status, reported_at, rescued_at) VALUES
 (1, 3, 2,    'Hostel block A, car park', 'Small grey cat hiding under a car.',        'RESCUED',  NOW() - INTERVAL 70 DAY, NOW() - INTERVAL 69 DAY),
 (2, 4, 2,    'Cafeteria, back entrance', 'Black and white cat with a limp.',          'RESCUED',  NOW() - INTERVAL 30 DAY, NOW() - INTERVAL 29 DAY),
 (3, 5, 2,    'Sports field',             'Friendly brown dog without a collar.',      'RESCUED',  NOW() - INTERVAL 90 DAY, NOW() - INTERVAL 88 DAY),
 (4, 3, 2,    'Library, bicycle racks',   'Two kittens in a cardboard box.',           'ASSIGNED', NOW() - INTERVAL 2 DAY,  NULL),
 (5, 4, NULL, 'Bus stop near main gate',  'Dog sleeping at the bus stop every night.', 'REPORTED', NOW() - INTERVAL 1 DAY,  NULL);

INSERT INTO animals (id, rescue_case_id, name, species, sex, birth_date, description, status) VALUES
 (1, 1, 'Mimi',  'CAT', 'FEMALE', CURDATE() - INTERVAL 18 MONTH, 'Quiet and gentle.',   'AVAILABLE'),
 (2, 2, 'Oreo',  'CAT', 'MALE',   CURDATE() - INTERVAL 24 MONTH, 'Recovering well.',    'IN_CARE'),
 (3, 3, 'Lucky', 'DOG', 'MALE',   CURDATE() - INTERVAL 30 MONTH, 'Loves long walks.',   'ADOPTED');

INSERT INTO treatments (id, name, required, min_age_months) VALUES
 (1, 'Vaccine',   TRUE,  2),
 (2, 'Neuter',    TRUE,  6),
 (3, 'Deworming', TRUE,  NULL);

INSERT INTO animal_treatments (animal_id, treatment_id, treated_on, clinic) VALUES
 (1, 1, CURDATE() - INTERVAL 60 DAY, 'Demo Vet Clinic'),
 (1, 2, CURDATE() - INTERVAL 50 DAY, 'Demo Vet Clinic'),
 (1, 3, CURDATE() - INTERVAL 60 DAY, 'Demo Vet Clinic'),
 (2, 1, CURDATE() - INTERVAL 20 DAY, 'Demo Vet Clinic'),
 (2, 3, CURDATE() - INTERVAL 20 DAY, 'Demo Vet Clinic'),
 (3, 1, CURDATE() - INTERVAL 80 DAY, 'Demo Vet Clinic'),
 (3, 2, CURDATE() - INTERVAL 75 DAY, 'Demo Vet Clinic'),
 (3, 3, CURDATE() - INTERVAL 80 DAY, 'Demo Vet Clinic');

INSERT INTO traits (id, name) VALUES
 (1, 'Friendly'), (2, 'Quiet'), (3, 'Playful'), (4, 'Good with children');

INSERT INTO animal_traits (animal_id, trait_id) VALUES
 (1, 1), (1, 2), (2, 2), (3, 1), (3, 3), (3, 4);

INSERT INTO adoption_applications
 (id, animal_id, applicant_id, housing_type, has_experience, current_pets, reason, agreed_terms, status, interview_note, reviewer_id, submitted_at, reviewed_at) VALUES
 (1, 3, 5, 'HOUSE',     TRUE,  'One dog', 'We have a garden and time for walks.', TRUE, 'APPROVED', 'Interview passed.', 1, NOW() - INTERVAL 42 DAY, NOW() - INTERVAL 40 DAY),
 (2, 1, 3, 'APARTMENT', TRUE,  NULL,      'I reported Mimi and want to keep her safe.', TRUE, 'PENDING', NULL, NULL, NOW() - INTERVAL 3 DAY, NULL),
 (3, 1, 4, 'HOUSE',     FALSE, NULL,      'My family would like a calm cat.', TRUE, 'PENDING', NULL, NULL, NOW() - INTERVAL 2 DAY, NULL);

INSERT INTO follow_ups (application_id, due_on, submitted_at, condition_note, status, reviewer_id) VALUES
 (1, CURDATE() - INTERVAL 33 DAY, NOW() - INTERVAL 34 DAY, 'Eating well and settled in.', 'PASSED',  1),
 (1, CURDATE() - INTERVAL 10 DAY, NULL, NULL, 'WAITING', NULL),
 (1, CURDATE() + INTERVAL 50 DAY, NULL, NULL, 'WAITING', NULL);
