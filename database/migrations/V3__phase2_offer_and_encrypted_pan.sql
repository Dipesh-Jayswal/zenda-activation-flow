-- ============================================================================
-- Migration: V3__phase2_offer_and_encrypted_pan.sql
-- Description: Phase 2 schema synchronization:
--   1. Add school active status flag
--   2. Link fee_details directly to schools + offer metadata & active flag
--   3. Link activations to selected fee_detail_id + widen pan for AES-GCM ciphertext
-- Target: MySQL 8.0+
-- ============================================================================

USE zenda_activation;

-- 1. schools: soft-active flag
ALTER TABLE schools
    ADD COLUMN is_active TINYINT(1) NOT NULL DEFAULT 1 AFTER logo_url;

-- 2. fee_details: link to schools + promotional offer metadata
ALTER TABLE fee_details
    ADD COLUMN school_id BIGINT NULL AFTER id,
    ADD COLUMN offer_code VARCHAR(50) NULL AFTER promo_headline,
    ADD COLUMN banner_image_url VARCHAR(255) NULL AFTER offer_code,
    ADD COLUMN is_active TINYINT(1) NOT NULL DEFAULT 1 AFTER banner_image_url;

UPDATE fee_details f
INNER JOIN students s ON f.student_id = s.id
SET f.school_id = s.school_id,
    f.offer_code = CONCAT('ZENDA-0PCT-', f.id)
WHERE f.school_id IS NULL;

ALTER TABLE fee_details
    MODIFY COLUMN school_id BIGINT NOT NULL,
    ADD KEY idx_fee_details_school_id (school_id),
    ADD KEY idx_fee_details_school_active (school_id, is_active),
    ADD KEY idx_fee_details_student_active (student_id, is_active),
    ADD CONSTRAINT fk_fee_details_school
        FOREIGN KEY (school_id) REFERENCES schools (id)
        ON DELETE RESTRICT ON UPDATE CASCADE;

-- 3. activations: associate with selected fee_detail + support encrypted PAN ciphertext
ALTER TABLE activations
    ADD COLUMN fee_detail_id BIGINT NULL AFTER student_id;

UPDATE activations a
INNER JOIN fee_details f ON a.student_id = f.student_id
SET a.fee_detail_id = f.id
WHERE a.fee_detail_id IS NULL;

ALTER TABLE activations
    MODIFY COLUMN fee_detail_id BIGINT NOT NULL,
    MODIFY COLUMN pan VARCHAR(255) NOT NULL,
    DROP INDEX idx_activations_pan,
    ADD KEY idx_activations_fee_detail_id (fee_detail_id),
    ADD UNIQUE KEY uk_activations_student_fee (student_id, fee_detail_id),
    ADD CONSTRAINT fk_activations_fee_detail
        FOREIGN KEY (fee_detail_id) REFERENCES fee_details (id)
        ON DELETE RESTRICT ON UPDATE CASCADE;
