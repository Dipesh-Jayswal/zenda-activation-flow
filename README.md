# Zenda – Activate Now Flow

Full-stack implementation of the **Zenda – Activate Now Flow** practical assessment, built with **Angular 18 (TypeScript + SCSS)**, **Java 17 + Spring Boot 3.3.5 + Spring Data JPA**, and **MySQL 8.0**.

---

## Overview & Features

- **Figma-Faithful Mobile-First Dashboard**:
  - Coral-peach gradient school header (`SchoolInfoComponent`) with school emblem and dynamic school name.
  - Overlapping student profile card (`StudentProfileComponent`) with avatar, student name, and grade badge.
  - Magenta-to-violet credit-line offer card (`FeeWidgetComponent`) featuring `0%` interest pre-approved credit line copy, Indian-formatted Annual Fee (`₹ 3,40,000`), scalloped seal badge, money-bag watermark, and dynamic `Activate Now` / `ACTIVATED` state.
  - Clean desktop responsiveness centering the mobile card layout without distorting mobile proportions.
- **Interactive Activation Popup Modal (`ActivationModalComponent`)**:
  - Reactive Forms with fields in exact Figma order: **Phone Number**, **PAN Card Number**, **Name as in PAN Card**, and **Email**.
  - Live mint-green checkmarks (`✓`) appear when a field becomes valid and disappear immediately when invalid.
  - Field-level validation errors on blur/input or empty submit.
  - Duplicate-submission guard (`isSubmitting` state) + `Cancel` action that closes the modal without mutating state.
- **Persistent Spring Boot + MySQL Backend**:
  - Clean layered REST architecture (`Controller -> Service -> Repository -> Entity`) with immutable Java `record` DTO boundaries.
  - Identical server-side Jakarta Bean Validation (`@ValidPhone`, `@ValidEmailCom`, `@ValidPan`, `@ValidName`).
  - AES-256-GCM PAN encryption at rest (`PanEncryptionService`) — PAN is never logged or exposed in API responses.
  - Unique database constraint preventing duplicate student activations (`409 Conflict`).
  - Status survives full page reloads and server restarts (`MySQL` as single source of truth).

---

## Technology Stack

| Layer | Technologies |
| --- | --- |
| **Frontend** | Angular 18.2, TypeScript 5.5, Reactive Forms, RxJS, SCSS, Jasmine & Karma |
| **Backend** | Java 17, Spring Boot 3.3.5, Spring Web, Spring Data JPA / Hibernate, Jakarta Validation, Maven 3.9.9 |
| **Database** | MySQL 8.0 (`zenda_activation`), H2 (automated test profile) |

---

## Folder Structure

```text
zenda_pr_v2/
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/zenda/activation/
│       │   ├── config/          # CORS configuration
│       │   ├── controller/      # DashboardController, ActivationController
│       │   ├── dto/             # Request/Response Java records
│       │   ├── entity/          # JPA entities & BaseAuditEntity
│       │   ├── exception/       # GlobalExceptionHandler & domain exceptions
│       │   ├── mapper/          # Entity <-> DTO mappers
│       │   ├── repository/      # Spring Data JPA repositories
│       │   ├── security/        # PanEncryptionService (AES-256-GCM)
│       │   ├── service/         # Service interfaces & transactional impls
│       │   └── validation/      # @ValidPhone, @ValidEmailCom, @ValidPan, @ValidName
│       └── test/java/com/zenda/activation/
├── frontend/
│   ├── angular.json
│   ├── package.json
│   ├── public/assets/images/    # School logo SVG & student avatar PNG
│   └── src/
│       ├── environments/        # environment.ts & environment.development.ts
│       ├── styles/              # _tokens.scss (Figma colors, spacing, shadows)
│       └── app/
│           ├── core/            # Models & HttpErrorInterceptor
│           ├── shared/          # Reusable validators & INR currency pipe
│           └── features/dashboard/
│               ├── components/  # dashboard, school-info, student-profile, fee-widget, activation-modal
│               └── services/    # DashboardService, ActivationService
├── database/
│   ├── migrations/              # V1 baseline, V2 hardening, V3 offer & encrypted PAN
│   ├── schema.sql               # MySQL DDL
│   └── sample-data.sql          # Initial student, school & fee seed records
├── docs/
│   ├── DATABASE_DATA_DICTIONARY.md     # Complete table, column, index, security & lifecycle docs
│   ├── zenda-activation-flow-demo.mp4  # Recorded end-to-end live walkthrough video
│   └── screenshots/                    # Verified live browser screenshots
├── AGENTS.md
├── .env.example
└── README.md
```

---

## Prerequisites & Setup (Fresh PC / Laptop)

- **Java 17+**
- **Maven 3.9+** *(optional — included Maven Wrapper `./mvnw` / `mvnw.cmd` works without a global Maven install)*
- **Node.js 20+ & npm** (tested with Node v24.14.0 and Angular CLI 18.2.7)
- **MySQL 8.0+**

### 1. Clone & Configure Environment

```bash
git clone https://github.com/Dipesh-Jayswal/zenda-activation-flow.git
cd zenda-activation-flow
cp .env.example .env
```

*(On Windows PowerShell: `copy .env.example .env`)*

Edit `.env` with your local MySQL credentials (Spring Boot automatically imports `.env` via `spring.config.import` in `backend/src/main/resources/application.yml`):

```dotenv
DB_URL=jdbc:mysql://localhost:3306/zenda_activation?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=root
DB_PASSWORD=your_mysql_password
SERVER_PORT=8080
CORS_ALLOWED_ORIGINS=http://localhost:4200
PAN_ENCRYPTION_KEY=your_32_char_aes_secret_key
```

> **Note**: Spring Boot connects directly to **MySQL 8.0** at runtime (`H2` is only used during automated `@ActiveProfiles("test")` test runs).

### 2. Start MySQL & Load Database Schema

Ensure **MySQL 8.0** is running on `127.0.0.1:3306`:

- **macOS (Homebrew)**: `brew services start mysql`
- **macOS (local binary)**: `/Users/mac/.local/mysql/bin/mysqld --basedir=/Users/mac/.local/mysql --datadir=/Users/mac/.local/mysql-data --port=3306 --bind-address=127.0.0.1 --socket=/tmp/mysql.sock`
- **Linux**: `sudo systemctl start mysql`
- **Windows**: Start the `MySQL80` service from Services (`services.msc`)

Then create the database schema and insert the initial sample records:

```bash
mysql -h 127.0.0.1 -P 3306 -u root -p < database/schema.sql
mysql -h 127.0.0.1 -P 3306 -u root -p < database/sample-data.sql
```

*(Omit `-p` if your local MySQL `root` user has no password.)*

Verify MySQL tables & seed data:

```bash
mysql -h 127.0.0.1 -P 3306 -u root -p zenda_activation -e "SELECT * FROM schools; SELECT * FROM students; SELECT * FROM fee_details; SELECT * FROM activations;"
```

### 3. Run the Backend (Spring Boot)

Open a terminal in the project root and start the Spring Boot server on port `8080`:

```bash
cd backend
./mvnw spring-boot:run
```

*(On Windows: `mvnw.cmd spring-boot:run`. You can also use a globally installed `mvn spring-boot:run`.)*

Verify the backend is running:

```bash
curl http://localhost:8080/api/dashboard/1
```

### 4. Run the Frontend (Angular)

Open a **second terminal** in the project root. Both `frontend/src/environments/environment.ts` and `frontend/src/environments/environment.development.ts` default to `http://localhost:8080/api`.

```bash
cd frontend
npm install
npm start
```

Open **`http://localhost:4200`** in your browser (recommended: Chrome DevTools mobile device view `390×844` or desktop responsive view).

### 5. Reset Sample Data to Re-Test Activation

Once a student is activated (`ACTIVATED`), the database enforces one activation per student (`uk_activations_student_id`). To reset student `1` back to `NOT_ACTIVATED`:

```bash
mysql -h 127.0.0.1 -P 3306 -u root -p zenda_activation -e "DELETE FROM activations WHERE student_id = 1;"
mysql -h 127.0.0.1 -P 3306 -u root -p < database/sample-data.sql
```

### Troubleshooting Occupied Ports (`8080` or `4200`)

If `8080` or `4200` is already in use by another process:

```bash
lsof -i :8080 -i :4200
```

Stop the conflicting PID (`kill <PID>`), or change `SERVER_PORT=8081` in `.env` and update `apiBaseUrl` in `frontend/src/environments/environment.development.ts` to `http://localhost:8081/api`.

---

## API Documentation

### 1. Get Student Dashboard
- **Endpoint**: `GET /api/dashboard/{studentId}`
- **200 OK**:
```json
{
  "student": {
    "id": 1,
    "fullName": "Jessica John Jones",
    "grade": "FS1 Acacia",
    "avatarUrl": "assets/images/student-avatar.png"
  },
  "school": {
    "id": 1,
    "name": "Beaconhouse International School",
    "code": "BIS-DXB-01",
    "logoUrl": "assets/images/school-logo.svg"
  },
  "feeDetails": {
    "id": 1,
    "schoolId": 1,
    "annualFee": 340000.00,
    "currency": "INR",
    "interestRate": 0.00,
    "creditLineLabel": "pre-approved credit line",
    "promoHeadline": "Now pay your fee monthly with @",
    "offerCode": "ZENDA-0PCT-1",
    "bannerImageUrl": null,
    "active": true
  },
  "activationStatus": "NOT_ACTIVATED",
  "activatedAt": null
}
```
- **404 Not Found**: When student or active fee offer does not exist.

### 2. Activate Credit Line
- **Endpoint**: `POST /api/activations`
- **Request**:
```json
{
  "studentId": 1,
  "feeDetailId": 1,
  "name": "KRISHNA KUMAR SINGH",
  "phone": "+918329230391",
  "email": "xyz@gmail.com",
  "pan": "EEAPS6789R"
}
```
*(If `feeDetailId` is omitted by legacy callers, the backend resolves the student/school's active fee offer automatically. PAN is encrypted using AES-256-GCM before storage and is never returned in API responses.)*
- **201 Created**:
```json
{
  "activationId": 1,
  "studentId": 1,
  "feeDetailId": 1,
  "status": "ACTIVATED",
  "activatedAt": "2026-12-09T19:12:34Z",
  "name": "KRISHNA KUMAR SINGH",
  "message": "Credit line activated successfully"
}
```
- **400 Bad Request**: Validation error with `fieldErrors` map (`phone`, `email`, `pan`, `name`, `studentId`, `feeDetailId`).
- **409 Conflict**: Student is already activated.

### 3. Get Activation Status
- **Endpoint**: `GET /api/activations/{studentId}/status`
- **200 OK**:
```json
{
  "studentId": 1,
  "feeDetailId": 1,
  "activated": true,
  "status": "ACTIVATED",
  "activatedAt": "2026-12-09T19:12:34Z"
}
```

---

## Database Schema, ER Diagram & Data Dictionary

Defined in `database/schema.sql` with incremental scripts under `database/migrations/` (`V1__baseline_schema.sql`, `V2__small_schema_hardening.sql`, `V3__phase2_offer_and_encrypted_pan.sql`) and full reference documentation in [DATABASE_DATA_DICTIONARY.md](docs/DATABASE_DATA_DICTIONARY.md):

### ER Diagram

```mermaid
erDiagram
    schools ||--o{ students : "enrolls"
    schools ||--o{ fee_details : "offers"
    students ||--|| fee_details : "assigned"
    students ||--o| activations : "submits"
    fee_details ||--o{ activations : "activates"

    schools {
        bigint id PK
        varchar name
        varchar code UK
        varchar logo_url
        tinyint is_active
        timestamp created_at
        timestamp updated_at
    }
    students {
        bigint id PK
        bigint school_id FK
        varchar full_name
        varchar grade
        varchar avatar_url
        timestamp created_at
        timestamp updated_at
    }
    fee_details {
        bigint id PK
        bigint school_id FK
        bigint student_id UK
        decimal annual_fee
        varchar currency
        decimal interest_rate
        varchar credit_line_label
        varchar promo_headline
        varchar offer_code
        varchar banner_image_url
        tinyint is_active
        timestamp created_at
        timestamp updated_at
    }
    activations {
        bigint id PK
        bigint student_id UK
        bigint fee_detail_id FK
        varchar name_as_per_pan
        varchar phone
        varchar email
        varchar pan
        varchar status
        timestamp activated_at
        timestamp created_at
        timestamp updated_at
    }
```

### Data Dictionary

| Table | Column | Type | Constraints / Indexes | Purpose |
| --- | --- | --- | --- | --- |
| `schools` | `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | School surrogate ID |
| `schools` | `name` | `VARCHAR(150)` | `NOT NULL` | Display school name |
| `schools` | `code` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE (uk_schools_code)` | Unique school code |
| `schools` | `logo_url` | `VARCHAR(255)` | `NULL` | School emblem path/URL |
| `schools` | `is_active` | `TINYINT(1)` | `NOT NULL DEFAULT 1` | Active school flag |
| `students` | `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Student surrogate ID |
| `students` | `school_id` | `BIGINT` | `NOT NULL`, `FK -> schools.id (RESTRICT)`, `IDX (idx_students_school_id)` | Enrolled school |
| `students` | `full_name` | `VARCHAR(150)` | `NOT NULL` | Student/cardholder display name |
| `students` | `grade` | `VARCHAR(100)` | `NOT NULL` | Student class/grade |
| `students` | `avatar_url` | `VARCHAR(255)` | `NULL` | Student profile image URL |
| `fee_details` | `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Offer surrogate ID |
| `fee_details` | `school_id` | `BIGINT` | `NOT NULL`, `FK -> schools.id (RESTRICT)`, `IDX (idx_fee_details_school_active)` | Offering school |
| `fee_details` | `student_id` | `BIGINT` | `NOT NULL`, `UNIQUE (uk_fee_details_student_id)`, `FK -> students.id (CASCADE)` | Assigned student |
| `fee_details` | `annual_fee` | `DECIMAL(12,2)` | `NOT NULL`, `CHECK (annual_fee >= 0)` | Annual tuition fee |
| `fee_details` | `currency` | `VARCHAR(10)` | `NOT NULL DEFAULT 'INR'` | Currency code |
| `fee_details` | `interest_rate` | `DECIMAL(5,2)` | `NOT NULL DEFAULT 0.00`, `CHECK (interest_rate >= 0)` | Credit line interest % |
| `fee_details` | `credit_line_label` | `VARCHAR(150)` | `NOT NULL` | Offer subtitle text |
| `fee_details` | `promo_headline` | `VARCHAR(200)` | `NOT NULL` | Offer headline text |
| `fee_details` | `offer_code` | `VARCHAR(50)` | `NULL` | Promotional offer identifier |
| `fee_details` | `banner_image_url` | `VARCHAR(255)` | `NULL` | Optional promotional banner image |
| `fee_details` | `is_active` | `TINYINT(1)` | `NOT NULL DEFAULT 1` | Active/inactive offer flag |
| `activations` | `id` | `BIGINT` | `PK`, `AUTO_INCREMENT` | Activation surrogate ID |
| `activations` | `student_id` | `BIGINT` | `NOT NULL`, `UNIQUE (uk_activations_student_id)`, `FK -> students.id (RESTRICT)` | Activated student |
| `activations` | `fee_detail_id` | `BIGINT` | `NOT NULL`, `FK -> fee_details.id (RESTRICT)`, `UNIQUE (student_id, fee_detail_id)` | Selected fee offer |
| `activations` | `name_as_per_pan` | `VARCHAR(150)` | `NOT NULL` | Verified PAN cardholder name |
| `activations` | `phone` | `VARCHAR(20)` | `NOT NULL` | Applicant mobile (`+91XXXXXXXXXX`) |
| `activations` | `email` | `VARCHAR(150)` | `NOT NULL`, `IDX (idx_activations_email)` | Applicant `.com` email |
| `activations` | `pan` | `VARCHAR(255)` | `NOT NULL` | AES-256-GCM encrypted PAN (`ENC:v1:...`) |
| `activations` | `status` | `VARCHAR(30)` | `NOT NULL DEFAULT 'ACTIVATED'`, `CHECK`, `IDX (idx_activations_status)` | `NOT_ACTIVATED` / `ACTIVATED` |
| `activations` | `activated_at` | `TIMESTAMP` | `NOT NULL DEFAULT CURRENT_TIMESTAMP` | Activation UTC timestamp |

*(All four tables include `created_at` and `updated_at` `TIMESTAMP` audit columns and use `utf8mb4` / `utf8mb4_unicode_ci`.)*

---

## Validation Rules (Frontend & Backend)

| Field | Rule | Valid Example | Invalid Examples |
| --- | --- | --- | --- |
| **Phone Number** | Required; `^\+91[0-9]{10}$` | `+919876543210` | `9876543210`, `+9198765`, `+9198765abcde` |
| **PAN Card Number** | Required; `^[A-Z]{5}[0-9]{4}[A-Z]$` | `EEAPS6789R` | `eeaps6789r`, `ABCD1234F`, `12345ABCDE` |
| **Name as in PAN Card** | Required; letters & spaces only (2–150 chars, no special characters/digits) | `KRISHNA KUMAR SINGH` | `KRISHNA@SINGH`, `John_123`, `""` |
| **Email** | Required; valid email ending in `.com` | `xyz@gmail.com` | `user@gmail`, `user@example.in`, `invalid-email` |

---

## Testing & Build Verification

### Backend (`backend/`)
```bash
cd backend
./mvnw test
./mvnw clean package
```
Covers unit tests (`PanEncryptionServiceTest`, `ValidationTest`, `DashboardServiceImplTest`, `ActivationServiceImplTest`), controller slice tests (`ActivationControllerTest`), and full Spring Boot persistence integration tests (`ActivationPersistenceIntegrationTest`).

### Frontend (`frontend/`)
```bash
cd frontend
npm test -- --watch=false --browsers=ChromeHeadless
npm run build
```
Covers validator unit specs, modal component interaction/validation/tick specs, HTTP service specs, and dashboard lifecycle/persistence specs.

---

## Screenshots & Demo Video

Captured from the live running Angular + Spring Boot + MySQL application in Google Chrome:

- **End-to-End Walkthrough Video (MP4, 24.4s)**: [zenda-activation-flow-demo.mp4](docs/zenda-activation-flow-demo.mp4) *(dashboard -> validation errors -> Cancel -> valid green ticks -> Activate Now -> MySQL persistence across browser refresh, with animated pointer arrows & caption guide)*
- **Initial Mobile Dashboard**: [01-dashboard-initial-mobile.png](docs/screenshots/01-dashboard-initial-mobile.png)
- **Modal Validation Errors**: [02-modal-validation-errors.png](docs/screenshots/02-modal-validation-errors.png)
- **Modal Valid Inputs & Green Ticks**: [03-modal-valid-ticks.png](docs/screenshots/03-modal-valid-ticks.png)
- **Activated Mobile Dashboard**: [04-dashboard-activated-mobile.png](docs/screenshots/04-dashboard-activated-mobile.png)
- **Activated Desktop Responsive View**: [05-dashboard-activated-desktop.png](docs/screenshots/05-dashboard-activated-desktop.png)

---

## How I Used Agentic Development Tools

Google Antigravity was used systematically across every phase of the assessment:

1. **Figma Analysis**: When direct Figma MCP access to the shared view-only assessment file was denied due to permission limits, Antigravity analyzed the uploaded Figma canvas and layer-tree screenshots pixel-by-pixel to extract exact hex color tokens, gradients, card overlap spacing, watermark graphics, typography hierarchy, and modal layout order.
2. **Architecture Planning**: Planned the normalized 4-table MySQL schema, layered Spring Boot package structure (`controller`, `service`, `repository`, `entity`, `dto`, `mapper`, `validation`, `exception`), and modular Angular 18 standalone component tree before coding.
3. **Code Generation**: Scaffolded the Angular 18 workspace, SCSS design tokens, Reactive Forms modal, custom validators, INR pipe, and Spring Boot backend entities, DTO records, mappers, and services with consistent conventions documented in `AGENTS.md`.
4. **API & Database Implementation**: Configured MySQL 8.0.31 (`zenda_activation`), loaded `schema.sql` and `sample-data.sql`, verified Hibernate `ddl-auto: validate` alignment, and enforced unique activation constraints and PII-safe logging.
5. **Debugging & Environment Resolution**: Diagnosed macOS 12 Homebrew bottle constraints and an existing process occupying port `8080`, installed local Apache Maven 3.9.9 and MySQL 8.0.31 cleanly, and tuned Angular component style budgets so production builds finish without warnings.
6. **Testing & Live Verification**: Executed all 51 JUnit 5 / Mockito / Spring Boot tests (including AES-256-GCM PAN encryption and persistence checks), all 25 Jasmine / Karma frontend tests, production builds (`mvn clean package`, `npm run build`), and an automated headless Google Chrome CDP end-to-end verification run covering initial load, empty submit errors, Cancel flow, invalid/valid green-tick states, background scroll-lock, `student.fullName` update + encrypted MySQL persistence across browser refresh, `409 Conflict` duplicate rejection, and live screenshot capture.
