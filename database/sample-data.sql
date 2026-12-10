-- Zenda Activate Now Assessment - Sample Seed Data
USE zenda_activation;

INSERT INTO schools (id, name, code, logo_url, is_active)
VALUES
    (1, 'Beaconhouse International School', 'BIS-DXB-01', 'assets/images/school-logo.svg', 1),
    (2, 'Oakridge Global Academy', 'OGA-BLR-02', 'assets/images/school-logo.svg', 1)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    logo_url = VALUES(logo_url),
    is_active = VALUES(is_active);

INSERT INTO students (id, school_id, full_name, grade, avatar_url)
VALUES
    (1, 1, 'Jessica John Jones', 'FS1 Acacia', 'assets/images/student-avatar.png'),
    (2, 2, 'Aarav Mehta', 'Grade 4 Cedar', 'assets/images/student-avatar.png')
ON DUPLICATE KEY UPDATE
    school_id = VALUES(school_id),
    full_name = VALUES(full_name),
    grade = VALUES(grade),
    avatar_url = VALUES(avatar_url);

INSERT INTO fee_details (id, school_id, student_id, annual_fee, currency, interest_rate, credit_line_label, promo_headline, offer_code, banner_image_url, is_active)
VALUES
    (1, 1, 1, 340000.00, 'INR', 0.00, 'pre-approved credit line', 'Now pay your fee monthly with @', 'ZENDA-0PCT-1', NULL, 1),
    (2, 2, 2, 225000.00, 'INR', 0.00, 'pre-approved credit line', 'Now pay your fee monthly with @', 'ZENDA-0PCT-2', NULL, 1)
ON DUPLICATE KEY UPDATE
    school_id = VALUES(school_id),
    annual_fee = VALUES(annual_fee),
    currency = VALUES(currency),
    interest_rate = VALUES(interest_rate),
    credit_line_label = VALUES(credit_line_label),
    promo_headline = VALUES(promo_headline),
    offer_code = VALUES(offer_code),
    banner_image_url = VALUES(banner_image_url),
    is_active = VALUES(is_active);
