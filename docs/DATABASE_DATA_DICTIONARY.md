# Zenda – Activate Now Flow: Database Data Dictionary

## 1. Document Overview

| Attribute | Value |
| --- | --- |
| **Project Name** | Zenda – Activate Now Flow (Full-Stack Assessment) |
| **Database Name** | `zenda_activation` |
| **Database Technology** | MySQL 8.0+ (verified on MySQL 8.0.31; H2 in MySQL compatibility mode used only for automated `@ActiveProfiles("test")` tests) |
| **Storage Engine** | `InnoDB` |
| **Character Set & Collation** | `utf8mb4` / `utf8mb4_unicode_ci` |
| **ORM & Schema Validation** | Spring Data JPA / Hibernate (`spring.jpa.hibernate.ddl-auto=validate`) |
| **Schema Source of Truth** | [schema.sql](file:///Users/mac/Dipesh/zenda_pr_v2/database/schema.sql) and incremental scripts in `database/migrations/` (`V1`, `V2`, `V3`) |
| **Document Purpose** | Single engineering and interview reference documenting all implemented tables, columns, relationships, constraints, indexes, security controls, and end-to-end data flows. |

---

## 2. Database Architecture Overview

The `zenda_activation` database persists master school data, student profiles, promotional credit-line offers, and encrypted customer activation submissions for the Angular + Spring Boot **Activate Now** workflow. MySQL acts as the **single source of truth**—neither Angular state nor `localStorage` is used to determine persisted activation status.

### Table Summary

| # | Table Name | Category | Business Role | JPA Entity |
| --- | --- | --- | --- | --- |
| 1 | `schools` | Master Data | Stores partner schools (name, unique code, logo URL, active flag). | `School` |
| 2 | `students` | Profile Data | Stores enrolled student details (full name, grade, avatar, school link). | `Student` |
| 3 | `fee_details` | Offer / Pricing Data | Stores annual tuition fee and 0% promotional credit-line offer metadata per school/student. | `FeeDetail` |
| 4 | `activations` | Transactional / KYC Data | Stores Activate Now form submissions, AES-256-GCM encrypted PAN, selected offer link, and status. | `Activation` |

### Schema Evolution History (Implemented Migrations)
- **`V1__baseline_schema.sql`**: Created the initial 4 tables (`schools`, `students`, `fee_details`, `activations`), primary keys, and base foreign keys.
- **`V2__small_schema_hardening.sql`**: Added DB-level `CHECK` constraints (`chk_fee_details_annual_fee`, `chk_fee_details_interest_rate`, `chk_activations_status`), `idx_activations_email`, and changed `fk_activations_student` to `ON DELETE RESTRICT`.
- **`V3__phase2_offer_and_encrypted_pan.sql`**: Added `schools.is_active`, linked `fee_details` directly to `schools.id` with offer metadata (`offer_code`, `banner_image_url`, `is_active`), linked `activations` to `fee_details.id` (`fee_detail_id`), added `uk_activations_student_fee`, and widened `activations.pan` to `VARCHAR(255)` for AES-256-GCM ciphertext.

---

## 3. Entity Relationship Diagram (ERD)

```mermaid
erDiagram
    schools ||--o{ students : "enrolls (school_id)"
    schools ||--o{ fee_details : "offers (school_id)"
    students ||--|| fee_details : "assigned (student_id UK)"
    students ||--o| activations : "submits (student_id UK)"
    fee_details ||--o{ activations : "activates (fee_detail_id)"

    schools {
        bigint id PK
        varchar(150) name
        varchar(50) code UK
        varchar(255) logo_url
        tinyint(1) is_active
        timestamp created_at
        timestamp updated_at
    }

    students {
        bigint id PK
        bigint school_id FK
        varchar(150) full_name
        varchar(100) grade
        varchar(255) avatar_url
        timestamp created_at
        timestamp updated_at
    }

    fee_details {
        bigint id PK
        bigint school_id FK
        bigint student_id UK
        decimal(12_2) annual_fee
        varchar(10) currency
        decimal(5_2) interest_rate
        varchar(150) credit_line_label
        varchar(200) promo_headline
        varchar(50) offer_code
        varchar(255) banner_image_url
        tinyint(1) is_active
        timestamp created_at
        timestamp updated_at
    }

    activations {
        bigint id PK
        bigint student_id UK
        bigint fee_detail_id FK
        varchar(150) name_as_per_pan
        varchar(20) phone
        varchar(150) email
        varchar(255) pan
        varchar(30) status
        timestamp activated_at
        timestamp created_at
        timestamp updated_at
    }
```

---

## 4. Detailed Data Dictionary

### 4.1 `schools`

- **Business Purpose**: Stores master institutional metadata for schools onboarded onto Zenda.
- **Why Required**: Allows student profiles and promotional fee offers to reference canonical school branding (`name`, `logo_url`) without duplicating school records across students.
- **Dashboard Usage**: Rendered in `SchoolInfoComponent` (top coral-peach curved header banner displaying `school.logoUrl` and `school.name`) via `GET /api/dashboard/{studentId}`.

| Column Name | MySQL Type | Length / Precision | Nullable | Key / Constraint | Default Value | JPA Field | Description | Illustrative Example |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `BIGINT` | 64-bit integer | `NOT NULL` | `PRIMARY KEY` (`AUTO_INCREMENT`) | — | `School.id` | Surrogate primary key identifying the school. | `1` |
| `name` | `VARCHAR` | `150` | `NOT NULL` | — | — | `School.name` | Official display name of the school shown in the dashboard header. | `Beaconhouse International School` |
| `code` | `VARCHAR` | `50` | `NOT NULL` | `UNIQUE KEY` (`uk_schools_code`) | — | `School.code` | Unique institutional code for master lookup and integrations. | `BIS-DXB-01` |
| `logo_url` | `VARCHAR` | `255` | `NULL` | — | `NULL` | `School.logoUrl` | Relative asset path or HTTPS URL for the school emblem. | `assets/images/school-logo.svg` |
| `is_active` | `TINYINT` | `(1)` | `NOT NULL` | — | `1` | `School.active` | Soft-active flag (`1` = active, `0` = inactive). | `1` |
| `created_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP` | `BaseAuditEntity.createdAt` | UTC record creation timestamp (`updatable = false` in JPA). | `2026-12-10 00:34:34` |
| `updated_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | `BaseAuditEntity.updatedAt` | UTC timestamp updated automatically on row modification. | `2026-12-10 00:34:34` |

---

### 4.2 `students`

- **Business Purpose**: Stores enrolled student profile records tied to a parent school.
- **Why Required**: Identifies the student whose fee credit line is being displayed and activated, and binds the dashboard view (`GET /api/dashboard/{studentId}`) to a single student context.
- **Dashboard Usage**: Rendered in `StudentProfileComponent` (overlapping white profile card displaying `avatarUrl`, `fullName`, and `grade` with trophy badge). Note that in the current implementation (`ActivationServiceImpl.activate`), `full_name` is updated with the verified PAN cardholder name upon successful activation so the card displays that name after refresh.

| Column Name | MySQL Type | Length / Precision | Nullable | Key / Constraint | Default Value | JPA Field | Description | Illustrative Example |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `BIGINT` | 64-bit integer | `NOT NULL` | `PRIMARY KEY` (`AUTO_INCREMENT`) | — | `Student.id` | Surrogate primary key identifying the student. | `1` |
| `school_id` | `BIGINT` | 64-bit integer | `NOT NULL` | `FOREIGN KEY` (`fk_students_school` -> `schools.id`), `INDEX` (`idx_students_school_id`) | — | `Student.school` | References the enrolled school in `schools`. | `1` |
| `full_name` | `VARCHAR` | `150` | `NOT NULL` | — | — | `Student.fullName` | Student full name; updated to `name_as_per_pan` on successful activation. | `Jessica John Jones` |
| `grade` | `VARCHAR` | `100` | `NOT NULL` | — | — | `Student.grade` | Academic grade or class section displayed beneath the student name. | `FS1 Acacia` |
| `avatar_url` | `VARCHAR` | `255` | `NULL` | — | `NULL` | `Student.avatarUrl` | Relative asset path or URL for the student profile photo (falls back to default asset on UI if `NULL`). | `assets/images/student-avatar.png` |
| `created_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP` | `BaseAuditEntity.createdAt` | UTC record creation timestamp. | `2026-12-10 00:34:34` |
| `updated_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | `BaseAuditEntity.updatedAt` | UTC timestamp updated on row modification. | `2026-12-10 00:34:34` |

---

### 4.3 `fee_details`

- **Business Purpose**: Stores annual fee obligations alongside promotional credit-line offer details for a school and student.
- **Why Required**: Keeps promotional pricing, interest rate, headline copy, currency, and offer status dynamic in MySQL rather than hardcoded inside the Angular promotional card.
- **Dashboard Usage**: Rendered in `FeeWidgetComponent` (magenta-to-violet gradient card showing `promoHeadline`, `interestRate` %, `creditLineLabel`, optional `bannerImageUrl`, and Indian-formatted `annualFee` + `currency`). Its `id` is also passed to `ActivationModalComponent` (`feeDetailId`) during submission.

| Column Name | MySQL Type | Length / Precision | Nullable | Key / Constraint | Default Value | JPA Field | Description | Illustrative Example |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `BIGINT` | 64-bit integer | `NOT NULL` | `PRIMARY KEY` (`AUTO_INCREMENT`) | — | `FeeDetail.id` | Surrogate primary key identifying the promotional fee offer. | `1` |
| `school_id` | `BIGINT` | 64-bit integer | `NOT NULL` | `FOREIGN KEY` (`fk_fee_details_school` -> `schools.id`), `INDEX` (`idx_fee_details_school_id`, `idx_fee_details_school_active`) | — | `FeeDetail.school` | Links the promotional finance offer directly to the offering school. | `1` |
| `student_id` | `BIGINT` | 64-bit integer | `NOT NULL` | `UNIQUE KEY` (`uk_fee_details_student_id`), `FOREIGN KEY` (`fk_fee_details_student` -> `students.id`), `INDEX` (`idx_fee_details_student_active`) | — | `FeeDetail.student` | Links the fee offer to the assigned student (1:1 per student currently). | `1` |
| `annual_fee` | `DECIMAL` | `(12, 2)` | `NOT NULL` | `CHECK` (`chk_fee_details_annual_fee`: `annual_fee >= 0.00`) | — | `FeeDetail.annualFee` | Exact annual fee amount formatted using `InrCurrencyPipe` in Angular. | `340000.00` |
| `currency` | `VARCHAR` | `10` | `NOT NULL` | — | `'INR'` | `FeeDetail.currency` | ISO currency code used for display formatting. | `INR` |
| `interest_rate` | `DECIMAL` | `(5, 2)` | `NOT NULL` | `CHECK` (`chk_fee_details_interest_rate`: `interest_rate >= 0.00`) | `0.00` | `FeeDetail.interestRate` | Promotional interest rate percentage displayed on the card (`0%`). | `0.00` |
| `credit_line_label` | `VARCHAR` | `150` | `NOT NULL` | — | — | `FeeDetail.creditLineLabel` | Offer descriptor text rendered beside `Interest`. | `pre-approved credit line` |
| `promo_headline` | `VARCHAR` | `200` | `NOT NULL` | — | — | `FeeDetail.promoHeadline` | Promotional card headline text. | `Now pay your fee monthly with @` |
| `offer_code` | `VARCHAR` | `50` | `NULL` | — | `NULL` | `FeeDetail.offerCode` | Business code identifying the promotional finance campaign. | `ZENDA-0PCT-1` |
| `banner_image_url` | `VARCHAR` | `255` | `NULL` | — | `NULL` | `FeeDetail.bannerImageUrl` | Optional promotional banner image URL rendered when non-null. | `NULL` |
| `is_active` | `TINYINT` | `(1)` | `NOT NULL` | `INDEX` (`idx_fee_details_school_active`, `idx_fee_details_student_active`) | `1` | `FeeDetail.active` | Controls whether the offer is eligible for dashboard display and activation (`1` = active). | `1` |
| `created_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP` | `BaseAuditEntity.createdAt` | UTC record creation timestamp. | `2026-12-10 00:34:34` |
| `updated_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | `BaseAuditEntity.updatedAt` | UTC timestamp updated on row modification. | `2026-12-10 00:34:34` |

---

### 4.4 `activations`

- **Business Purpose**: Records verified **Activate Now** credit-line submissions for a student and selected promotional offer.
- **Why Required**: Persists KYC/applicant contact details (`name_as_per_pan`, `phone`, `email`, encrypted `pan`), enforces one activation per student/offer at the database layer, and serves as the persistent source of truth for the dashboard's `ACTIVATED` state across page reloads.
- **Dashboard & Modal Usage**: Written via `POST /api/activations`; queried via `GET /api/dashboard/{studentId}` and `GET /api/activations/{studentId}/status`. Never returned directly to the client—only non-sensitive summary fields (`activationId`, `studentId`, `feeDetailId`, `status`, `activatedAt`, `name`) are exposed via DTOs.

| Column Name | MySQL Type | Length / Precision | Nullable | Key / Constraint | Default Value | JPA Field | Description | Illustrative Example |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `id` | `BIGINT` | 64-bit integer | `NOT NULL` | `PRIMARY KEY` (`AUTO_INCREMENT`) | — | `Activation.id` | Surrogate primary key identifying the activation transaction. | `1` |
| `student_id` | `BIGINT` | 64-bit integer | `NOT NULL` | `UNIQUE KEY` (`uk_activations_student_id`), `UNIQUE KEY` (`uk_activations_student_fee`), `FOREIGN KEY` (`fk_activations_student` -> `students.id`) | — | `Activation.student` | References the activated student (`ON DELETE RESTRICT`). | `1` |
| `fee_detail_id` | `BIGINT` | 64-bit integer | `NOT NULL` | `UNIQUE KEY` (`uk_activations_student_fee`), `FOREIGN KEY` (`fk_activations_fee_detail` -> `fee_details.id`), `INDEX` (`idx_activations_fee_detail_id`) | — | `Activation.feeDetail` | References the selected promotional fee offer in `fee_details`. | `1` |
| `name_as_per_pan` | `VARCHAR` | `150` | `NOT NULL` | — | — | `Activation.nameAsPerPan` | Trimmed full name as printed on PAN card (alphabetic + spaces only). | `KRISHNA KUMAR SINGH` |
| `phone` | `VARCHAR` | `20` | `NOT NULL` | — | — | `Activation.phone` | Validated Indian mobile number (`+91` + 10 digits). | `+919876543210` |
| `email` | `VARCHAR` | `150` | `NOT NULL` | `INDEX` (`idx_activations_email`) | — | `Activation.email` | Lowercase-normalized applicant email ending in `.com`. | `sample.parent@gmail.com` |
| `pan` | `VARCHAR` | `255` | `NOT NULL` | — | — | `Activation.pan` | AES-256-GCM encrypted PAN ciphertext (`ENC:v1:<Base64(IV + cipher + tag)>`). | `ENC:v1:7xK9m2...==` |
| `status` | `VARCHAR` | `30` | `NOT NULL` | `CHECK` (`chk_activations_status`), `INDEX` (`idx_activations_status`) | `'ACTIVATED'` | `Activation.status` | Lifecycle state (`NOT_ACTIVATED` or `ACTIVATED`). | `ACTIVATED` |
| `activated_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP` | `Activation.activatedAt` | UTC timestamp when activation was persisted. | `2026-12-10 11:09:38` |
| `created_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP` | `BaseAuditEntity.createdAt` | UTC record creation timestamp. | `2026-12-10 11:09:38` |
| `updated_at` | `TIMESTAMP` | — | `NOT NULL` | — | `CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | `BaseAuditEntity.updatedAt` | UTC timestamp updated on row modification. | `2026-12-10 11:09:38` |

---

## 5. Table Relationships

| Relationship | Cardinality | Constraint Name | Foreign Key Column | Referenced Column | Delete / Update Rule | JPA Mapping |
| --- | --- | --- | --- | --- | --- | --- |
| `schools` -> `students` | One-to-Many (`1:N`) | `fk_students_school` | `students.school_id` | `schools.id` | `ON DELETE RESTRICT`, `ON UPDATE CASCADE` | `@ManyToOne` on `Student.school`; `@OneToMany(mappedBy = "school")` on `School.students` |
| `schools` -> `fee_details` | One-to-Many (`1:N`) | `fk_fee_details_school` | `fee_details.school_id` | `schools.id` | `ON DELETE RESTRICT`, `ON UPDATE CASCADE` | `@ManyToOne` on `FeeDetail.school`; `@OneToMany(mappedBy = "school")` on `School.feeDetails` |
| `students` -> `fee_details` | One-to-One (`1:1`) | `fk_fee_details_student` | `fee_details.student_id` (`UNIQUE`) | `students.id` | `ON DELETE CASCADE`, `ON UPDATE CASCADE` | `@OneToOne` on `FeeDetail.student` |
| `students` -> `activations` | Zero-or-One (`1:0..1`) | `fk_activations_student` | `activations.student_id` (`UNIQUE`) | `students.id` | `ON DELETE RESTRICT`, `ON UPDATE CASCADE` | `@OneToOne` on `Activation.student` |
| `fee_details` -> `activations` | One-to-Many (`1:N`) | `fk_activations_fee_detail` | `activations.fee_detail_id` | `fee_details.id` | `ON DELETE RESTRICT`, `ON UPDATE CASCADE` | `@ManyToOne` on `Activation.feeDetail`; `@OneToMany(mappedBy = "feeDetail")` on `FeeDetail.activations` |

### Why `ON DELETE RESTRICT` on `activations`
`fk_activations_student` and `fk_activations_fee_detail` use `ON DELETE RESTRICT` rather than `CASCADE` so deleting a student or offer record cannot silently destroy financial/KYC activation audit records.

---

## 6. Business Logic and Data Flow

```mermaid
sequenceDiagram
    participant UI as Angular Dashboard & Modal
    participant API as Spring Boot Controllers
    participant Svc as Dashboard & Activation Services
    participant Enc as PanEncryptionService
    participant DB as MySQL (zenda_activation)

    UI->>API: 1-3. GET /api/dashboard/{studentId}
    API->>Svc: getDashboardByStudentId(studentId)
    Svc->>DB: SELECT student JOIN school (students, schools)
    Svc->>DB: SELECT active offer (fee_details WHERE student_id & is_active=1)
    Svc->>DB: SELECT activation (activations WHERE student_id & fee_detail_id)
    DB-->>UI: 200 OK DashboardResponse (NOT_ACTIVATED or ACTIVATED)

    Note over UI: 4-7. User clicks Activate Now, enters fields, Reactive Forms validates & shows green ticks

    UI->>API: 8. POST /api/activations (studentId, feeDetailId, name, phone, email, pan)
    API->>API: Jakarta Bean Validation (@ValidPhone, @ValidPan, @ValidName, @ValidEmailCom)
    API->>Svc: activate(request) [@Transactional]
    Svc->>DB: Verify student & active fee_detail belong to same school
    Svc->>DB: Check existsByStudentIdAndFeeDetailId / existsByStudentId (409 if exists)
    Svc->>Enc: encrypt(pan) -> ENC:v1:...
    Svc->>DB: INSERT INTO activations + UPDATE students.full_name
    DB-->>UI: 201 Created ActivationResponse (no PAN returned)
    UI->>API: 10. Refresh GET /api/dashboard/{studentId}
    API-->>UI: Updated student.fullName + ACTIVATED status
```

### Step-by-Step Table Responsibility

| Step | Action | Responsible Component | Responsible Table(s) |
| --- | --- | --- | --- |
| **1** | Dashboard loads school name & logo | `DashboardServiceImpl` (`StudentRepository.findWithSchoolById`) -> `SchoolInfoComponent` | `schools` (joined via `students.school_id`) |
| **2** | Dashboard loads student name, grade & avatar | `DashboardServiceImpl` -> `StudentProfileComponent` | `students` |
| **3** | Dashboard loads active promotional credit-line offer | `DashboardServiceImpl` (`FeeDetailRepository.findFirstByStudentIdAndActiveTrue`, fallback `findFirstBySchoolIdAndActiveTrueOrderByIdAsc`) -> `FeeWidgetComponent` | `fee_details` |
| **4** | User clicks **Activate Now** | `FeeWidgetComponent` emits `(activateClicked)` -> `DashboardComponent.openActivationModal()` | None (reads `dashboard.activationStatus`) |
| **5** | Activation modal opens & locks background scroll | `ActivationModalComponent` receives `studentId` and `feeDetailId` (`dashboard.feeDetails.id`) | None |
| **6** | User enters Phone, PAN, Name as in PAN Card, and Email | `ActivationModalComponent` (`ReactiveFormsModule`) | None |
| **7** | Frontend validates inputs & shows/hides mint-green ticks | `activation.validators.ts` (`PHONE_REGEX`, `PAN_REGEX`, `NAME_AS_PER_PAN_REGEX`, `EMAIL_COM_REGEX`) | None |
| **8** | Backend validates request payload | `ActivationController` (`@Valid` on `ActivationRequest`) + `GlobalExceptionHandler` (`400 Bad Request` + `fieldErrors`) | None |
| **9** | Activation persisted & student display name synced | `ActivationServiceImpl.activate()` -> `PanEncryptionService.encrypt()` -> `ActivationRepository.save()` + `StudentRepository.save()` | `activations` (`INSERT`), `students` (`UPDATE full_name`), `fee_details` (validated), `schools` (validated) |
| **10** | Dashboard closes modal, refreshes from API & shows `ACTIVATED` | `DashboardComponent.handleActivationSubmit()` -> `refreshDashboardFromApi()` (`GET /api/dashboard/{studentId}`) -> `FeeWidgetComponent` | `activations`, `students`, `fee_details`, `schools` |

*(Note: Clicking **Cancel** closes the modal without calling `POST /api/activations` and performs a read-only `GET /api/activations/{studentId}/status` check via `syncPersistedStatus()`, leaving `Activate Now` unchanged unless MySQL already holds an `ACTIVATED` record.)*

---

## 7. Activation Status Lifecycle

### Implemented Statuses (`ActivationStatus.java` & `chk_activations_status`)

Inspecting [ActivationStatus.java](file:///Users/mac/Dipesh/zenda_pr_v2/backend/src/main/java/com/zenda/activation/entity/ActivationStatus.java) and [schema.sql](file:///Users/mac/Dipesh/zenda_pr_v2/database/schema.sql#L84), **only two statuses are supported in the current implementation**:

| Status | Where Stored / Computed | Meaning | UI Representation |
| --- | --- | --- | --- |
| **`NOT_ACTIVATED`** | Computed in `DashboardMapper` / `ActivationMapper` when no matching row exists in `activations` (also permitted by `chk_activations_status`). | Student/offer credit line has not yet been activated. | White pill button labeled **`Activate Now`**. |
| **`ACTIVATED`** | Persisted in `activations.status` (`NOT NULL DEFAULT 'ACTIVATED'`) upon valid submission. | Credit-line activation succeeded and is persisted in MySQL; further submissions for that student/offer return `409 Conflict`. | White status pill with mint checkmark labeled **`ACTIVATED`**. |

> [!NOTE]
> **`PENDING` and `FAILED` Statuses**: `PENDING` and `FAILED` are **not** implemented in `ActivationStatus.java` or `chk_activations_status` (`status IN ('NOT_ACTIVATED', 'ACTIVATED')`). Activation is currently a synchronous single-transaction operation: invalid payloads return HTTP `400 Bad Request` before any row is inserted, duplicate attempts return HTTP `409 Conflict`, and unexpected errors roll back the transaction cleanly. `PENDING` / `FAILED` would only be introduced if an asynchronous external credit-provider integration is added later.

### Status Flow Diagram (Implemented)

```mermaid
flowchart LR
    Start(["Dashboard Loaded (GET /api/dashboard/1)"]) --> CheckDB{"Row in activations?"}
    CheckDB -- "No" --> NotActivated["NOT_ACTIVATED (Show Activate Now)"]
    CheckDB -- "Yes (status = ACTIVATED)" --> Activated["ACTIVATED (Show ACTIVATED badge)"]
    NotActivated -- "Click Activate Now -> Cancel" --> NotActivated
    NotActivated -- "Submit Invalid Form (400) or Server Error" --> NotActivated
    NotActivated -- "Valid POST /api/activations + MySQL Commit" --> Activated
    Activated -- "Browser Refresh / Re-fetch" --> Activated
```

---

## 8. Data Security

### 8.1 PAN Encryption Approach (Verified in `PanEncryptionService.java`)
- **Algorithm**: `AES/GCM/NoPadding` (AES-256-GCM authenticated encryption) implemented in [PanEncryptionService.java](file:///Users/mac/Dipesh/zenda_pr_v2/backend/src/main/java/com/zenda/activation/security/PanEncryptionService.java).
- **Key Derivation**: 256-bit AES key derived via `SHA-256` from `app.security.pan-encryption-key` (`PAN_ENCRYPTION_KEY` environment variable in [application.yml](file:///Users/mac/Dipesh/zenda_pr_v2/backend/src/main/resources/application.yml#L25-L26) and [.env.example](file:///Users/mac/Dipesh/zenda_pr_v2/.env.example#L9)).
- **IV & Format**: Generates a fresh cryptographically random 12-byte IV (`SecureRandom`) per encryption with a 128-bit GCM authentication tag, stored in `activations.pan` (`VARCHAR(255)`) using the format `ENC:v1:<Base64(IV || ciphertext + authTag)>`.
- **Normalization**: Trims and uppercases PAN before encryption so `abcde1234f` and `ABCDE1234F` encrypt to identical plaintext semantics with distinct randomized ciphertexts.

### 8.2 Sensitive Data Handling & API Boundaries
- **API Responses**: Neither `DashboardResponse`, `ActivationResponse`, nor `ActivationStatusResponse` includes `pan`, `phone`, or `email`—encrypted or plaintext PAN is never serialized back to the browser.
- **Logging Hygiene**: `ActivationServiceImpl` logs only `studentId`, `feeDetailId`, and `activationId`; `GlobalExceptionHandler` logs only `request.getRequestURI()` and failing field names (`fieldErrors.keySet()`), never logging PAN, phone numbers, or rejected field values.
- **Entity Isolation**: JPA entities are never returned directly from REST controllers; immutable Java `record` DTOs enforce strict response boundaries.

### 8.3 Validation Responsibilities (Defense in Depth)
| Layer | Enforcement | Details |
| --- | --- | --- |
| **Frontend (Angular)** | `activation.validators.ts` | Reactive Forms validate trimmed required fields, Phone (`^\+91[0-9]{10}$`), PAN (`^[A-Z]{5}[0-9]{4}[A-Z]$`), Name (`^[A-Za-z]+(?:\s+[A-Za-z]+)*$`, 2–150 chars), and Email (`.com` without `..`), disabling duplicate submissions via `isSubmitting`. |
| **Backend (Spring Boot)** | `@Valid` on `ActivationRequest` + `ValidationPatterns` | Custom constraints `@ValidPhone`, `@ValidPan`, `@ValidName`, `@ValidEmailCom` mirror frontend regexes and reject invalid JSON with `400 Bad Request`. |
| **Database (MySQL 8.0)** | Constraints & Unique Keys | `NOT NULL`, `chk_fee_details_annual_fee`, `chk_fee_details_interest_rate`, `chk_activations_status`, `uk_activations_student_id`, and `uk_activations_student_fee` enforce integrity even outside the API. |

### 8.4 Database Access Considerations
- Credentials (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) and `PAN_ENCRYPTION_KEY` are injected via `.env` (`spring.config.import: optional:file:.env[.properties],optional:file:../.env[.properties]`), and `.env` is excluded in `.gitignore`.
- `spring.jpa.open-in-view: false` prevents lazy-loading queries outside transactional service boundaries.
- `spring.jpa.hibernate.ddl-auto: validate` prevents Hibernate from silently mutating production schema.

---

## 9. Indexes and Constraints

| Table | Name | Type | Column(s) | Purpose & Query Optimization Benefit |
| --- | --- | --- | --- | --- |
| `schools` | `PRIMARY` | Primary Key | `id` | Fast clustered lookup by school ID. |
| `schools` | `uk_schools_code` | Unique Index | `code` | Guarantees unique institutional codes and fast lookup by school code. |
| `students` | `PRIMARY` | Primary Key | `id` | Fast clustered lookup for `GET /api/dashboard/{studentId}`. |
| `students` | `idx_students_school_id` | Index | `school_id` | Supports `fk_students_school` joins and filtering students by school. |
| `students` | `fk_students_school` | Foreign Key | `school_id -> schools(id)` | Prevents creating students for non-existent schools (`ON DELETE RESTRICT`). |
| `fee_details` | `PRIMARY` | Primary Key | `id` | Fast clustered lookup when resolving `feeDetailId` during activation. |
| `fee_details` | `uk_fee_details_student_id` | Unique Index | `student_id` | Enforces 1 active fee configuration per student and accelerates `findByStudentId`. |
| `fee_details` | `idx_fee_details_school_id` | Index | `school_id` | Supports `fk_fee_details_school` FK checks and school offer lookups. |
| `fee_details` | `idx_fee_details_school_active` | Composite Index | `(school_id, is_active)` | Optimizes `findFirstBySchoolIdAndActiveTrueOrderByIdAsc`. |
| `fee_details` | `idx_fee_details_student_active` | Composite Index | `(student_id, is_active)` | Optimizes `findFirstByStudentIdAndActiveTrue` on dashboard load. |
| `fee_details` | `chk_fee_details_annual_fee` | Check Constraint | `annual_fee >= 0.00` | Rejects negative fee amounts at DB level. |
| `fee_details` | `chk_fee_details_interest_rate` | Check Constraint | `interest_rate >= 0.00` | Rejects negative interest rates at DB level. |
| `fee_details` | `fk_fee_details_school` | Foreign Key | `school_id -> schools(id)` | Enforces valid offering school (`ON DELETE RESTRICT`). |
| `fee_details` | `fk_fee_details_student` | Foreign Key | `student_id -> students(id)` | Links fee offer to student (`ON DELETE CASCADE`). |
| `activations` | `PRIMARY` | Primary Key | `id` | Fast clustered primary key for persisted activation records. |
| `activations` | `uk_activations_student_id` | Unique Index | `student_id` | Guarantees at most one activation per student (`409 Conflict` race-condition guard). |
| `activations` | `uk_activations_student_fee` | Composite Unique Index | `(student_id, fee_detail_id)` | Prevents duplicate activation of the same student/offer pair and optimizes `findByStudentIdAndFeeDetailId` / `existsByStudentIdAndFeeDetailId`. |
| `activations` | `idx_activations_fee_detail_id` | Index | `fee_detail_id` | Supports `fk_activations_fee_detail` joins and offer-level reporting. |
| `activations` | `idx_activations_status` | Index | `status` | Enables efficient filtering/reporting by activation status (`ACTIVATED`). |
| `activations` | `idx_activations_email` | Index | `email` | Supports customer support lookups by email without scanning encrypted PANs. |
| `activations` | `chk_activations_status` | Check Constraint | `status IN ('NOT_ACTIVATED', 'ACTIVATED')` | Ensures status matches `ActivationStatus` enum values. |
| `activations` | `fk_activations_student` | Foreign Key | `student_id -> students(id)` | Prevents orphaned activations and protects audit trail (`ON DELETE RESTRICT`). |
| `activations` | `fk_activations_fee_detail` | Foreign Key | `fee_detail_id -> fee_details(id)` | Preserves link to the activated promotional offer (`ON DELETE RESTRICT`). |

---

## 10. Sample Data (Illustrative)

> [!NOTE]
> All records below are **synthetic illustrative examples** aligned with [sample-data.sql](file:///Users/mac/Dipesh/zenda_pr_v2/database/sample-data.sql). No real user PII is included.

### `schools`
| `id` | `name` | `code` | `logo_url` | `is_active` |
| --- | --- | --- | --- | --- |
| `1` | `Beaconhouse International School` | `BIS-DXB-01` | `assets/images/school-logo.svg` | `1` |
| `2` | `Oakridge Global Academy` | `OGA-BLR-02` | `assets/images/school-logo.svg` | `1` |

### `students`
| `id` | `school_id` | `full_name` | `grade` | `avatar_url` |
| --- | --- | --- | --- | --- |
| `1` | `1` | `Jessica John Jones` | `FS1 Acacia` | `assets/images/student-avatar.png` |
| `2` | `2` | `Aarav Mehta` | `Grade 4 Cedar` | `assets/images/student-avatar.png` |

### `fee_details`
| `id` | `school_id` | `student_id` | `annual_fee` | `currency` | `interest_rate` | `credit_line_label` | `promo_headline` | `offer_code` | `banner_image_url` | `is_active` |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `1` | `1` | `1` | `340000.00` | `INR` | `0.00` | `pre-approved credit line` | `Now pay your fee monthly with @` | `ZENDA-0PCT-1` | `NULL` | `1` |
| `2` | `2` | `2` | `225000.00` | `INR` | `0.00` | `pre-approved credit line` | `Now pay your fee monthly with @` | `ZENDA-0PCT-2` | `NULL` | `1` |

### `activations` *(Illustrative post-activation record for `student_id = 2`, `fee_detail_id = 2`)*
| `id` | `student_id` | `fee_detail_id` | `name_as_per_pan` | `phone` | `email` | `pan` | `status` | `activated_at` |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `1` | `2` | `2` | `SAMPLE PARENT NAME` | `+919876543210` | `sample.parent@example.com` | `ENC:v1:dGhpcyBpcyBhbiBpbGx1c3RyYXRpdmUgQUVTLUdDTSBjaXBoZXJ0ZXh0...` | `ACTIVATED` | `2026-12-10 12:15:00` |

---

## 11. Database Design Decisions

| Topic | Implemented Decision | Rationale & Distinction from Recommendations |
| --- | --- | --- |
| **Student profile vs. activation submission** | **Implemented**: `students` stores school enrollment/profile while `activations` stores KYC/applicant submission fields (`name_as_per_pan`, `phone`, `email`, `pan`). However, `ActivationServiceImpl` currently updates `students.full_name = name_as_per_pan` on activation per assessment UI behavior. | Separating tables prevents unactivated students from carrying empty KYC columns. **Recommendation**: In multi-user production systems, keep `students.full_name` immutable and return `name_as_per_pan` separately if legal cardholder name differs from student name. |
| **Promotional metadata in `fee_details`** | **Implemented**: `fee_details` stores both `annual_fee` and promotional offer fields (`interest_rate`, `promo_headline`, `credit_line_label`, `offer_code`, `banner_image_url`, `is_active`) tied to both `school_id` and `student_id`. | Keeps dashboard loading simple (single offer lookup per student/school) without overengineering extra join tables, while enabling offer codes and active toggling. |
| **Dual FK references in `activations`** | **Implemented**: `activations` references both `student_id` and `fee_detail_id` with `uk_activations_student_id` and `uk_activations_student_fee`. | Gives full traceability of *which student* activated *which exact promotional offer* and enforces duplicate prevention at the database constraint layer. |
| **Monetary & rate precision (`DECIMAL`)** | **Implemented**: `annual_fee` uses `DECIMAL(12,2)` and `interest_rate` uses `DECIMAL(5,2)` mapped to `BigDecimal`. | Avoids binary floating-point rounding inaccuracies (`FLOAT`/`DOUBLE`) in currency calculations and display. |
| **Phone numbers as `VARCHAR(20)`** | **Implemented**: `phone` is stored as `VARCHAR(20)` rather than numeric types. | Preserves the mandatory `+91` country-code prefix, avoids integer overflow, and supports potential international formatting without stripping leading zeroes or `+`. |
| **PAN encryption at rest** | **Implemented**: `activations.pan` (`VARCHAR(255)`) stores AES-256-GCM ciphertext (`ENC:v1:...`) produced by `PanEncryptionService` before persistence. | Protects government tax identifiers (`PAN`) against unauthorized database table dumps or SQL log exposure while keeping decryption capability inside the backend service when authorized. **Recommendation**: For high-volume search without decrypting rows, add a keyed HMAC-SHA256 `pan_hash` column in a future migration. |

---

## 12. Future Considerations

> [!IMPORTANT]
> The items below are **future architectural possibilities** and are **not implemented** in the current codebase:

1. **Multiple Finance Offers per Student / School**:
   - Currently `uk_fee_details_student_id` limits each student to one `fee_details` row and `uk_activations_student_id` limits each student to one activation. Dropping `uk_fee_details_student_id` (and moving `annual_fee` to a student ledger or billing table while sharing `fee_details` across a `school_id`) would allow schools to offer multiple credit-line plans (e.g., 3-month, 6-month, 12-month EMI).
2. **Activation History & Retry Audit Log**:
   - Currently `activations` stores only the final successful `ACTIVATED` row. Adding an `activation_attempts` or `activation_status_history` table (alongside `PENDING` / `FAILED` enum states) would allow tracking validation rejections, retries, and cancellation timestamps.
3. **Multi-School Tenant Isolation & Admin Portal**:
   - Currently `schools` supports multiple school records (`1`, `2`), and `ActivationServiceImpl` validates school ownership of `feeDetailId`. Adding school-admin RBAC roles and per-school API keys/configuration would support self-service school onboarding.
4. **External Finance-Provider / NBFC Integration**:
   - Currently activation completes synchronously in Spring Boot + MySQL. Integrating an external KYC/PAN verification or NBFC loan origination API would naturally introduce asynchronous `PENDING` -> `ACTIVATED` / `FAILED` webhook state transitions and `provider_reference_id` / `failure_reason` columns.
