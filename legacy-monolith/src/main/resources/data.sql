-- FileName: src/main/resources/data.sql
-- Idempotent seed data: safe to run on every startup (spring.sql.init.mode=always).
-- Uses INSERT ... SELECT ... WHERE NOT EXISTS so duplicate rows are never created
-- and the container never fails to boot because of a duplicate-key error.
-- admin is created separately (only one for the whole system).
INSERT INTO roles (name)
SELECT 'PATIENT' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'PATIENT');

INSERT INTO roles (name)
SELECT 'DOCTOR' FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'DOCTOR');
