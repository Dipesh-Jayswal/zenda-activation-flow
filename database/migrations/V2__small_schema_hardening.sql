-- ============================================================================
-- Migration: V2__small_schema_hardening.sql
-- Description: Phase 1 low-risk database hardening (CHECK constraints,
--              non-unique lookup indexes, and RESTRICT delete protection).
-- Target: MySQL 8.0+
-- ============================================================================

USE zenda_activation;

-- 1. Enforce valid non-negative monetary values on fee_details
ALTER TABLE fee_details
    ADD CONSTRAINT chk_fee_details_annual_fee CHECK (annual_fee >= 0.00),
    ADD CONSTRAINT chk_fee_details_interest_rate CHECK (interest_rate >= 0.00);

-- 2. Enforce valid ActivationStatus enum values and add support/audit lookup indexes
ALTER TABLE activations
    ADD CONSTRAINT chk_activations_status CHECK (status IN ('NOT_ACTIVATED', 'ACTIVATED')),
    ADD INDEX idx_activations_pan (pan),
    ADD INDEX idx_activations_email (email);

-- 3. Protect persisted activation audit rows from accidental cascading student deletes
--    (MySQL 8.0 requires DROP FOREIGN KEY and ADD CONSTRAINT with the same name in separate ALTER statements)
ALTER TABLE activations
    DROP FOREIGN KEY fk_activations_student;

ALTER TABLE activations
    ADD CONSTRAINT fk_activations_student
        FOREIGN KEY (student_id) REFERENCES students (id)
        ON DELETE RESTRICT ON UPDATE CASCADE;
