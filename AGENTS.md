# Zenda – Activate Now Flow (`AGENTS.md`)

## Project Overview
Full-stack student fee credit-line activation portal built for the **Zenda Full-Stack Developer Practical Assessment**.
It recreates the Figma mobile dashboard and activation popup flow with live REST APIs and persistent MySQL storage.

## Repository Structure
```text
zenda_pr_v2/
├── backend/                 # Java 17 + Spring Boot 3.3.5 + Spring Data JPA + Maven
├── frontend/                # Angular 18 + TypeScript + Reactive Forms + SCSS
├── database/                # MySQL 8 schema.sql, sample-data.sql & migrations (V1..V3)
├── docs/                    # Data dictionary, walkthrough video & live screenshots
├── AGENTS.md                # Agent development & architecture guide
├── README.md                # Complete setup, API, DB, and testing docs
└── .env.example             # Environment variable template
```

## Frontend Architecture (`frontend/`)
- **Framework**: Angular 18 standalone components, strict TypeScript, RxJS, Reactive Forms, SCSS design tokens.
- **Directory Layout (`src/app/`)**:
  - `core/models/`: Strong TypeScript interfaces (`dashboard.model.ts`, `activation.model.ts`, `api-error.model.ts`)
  - `core/interceptors/`: Global HTTP error normalization (`http-error.interceptor.ts`)
  - `features/dashboard/components/`:
    - `dashboard/` (`DashboardComponent` — orchestrates loading, error, empty, and activated states)
    - `school-info/` (`SchoolInfoComponent` — coral-peach header with school logo & name)
    - `student-profile/` (`StudentProfileComponent` — overlapping student avatar, full name, and grade badge)
    - `fee-widget/` (`FeeWidgetComponent` — magenta-to-violet gradient card, 0% credit-line offer, annual fee, `Activate Now` / `ACTIVATED` state)
    - `activation-modal/` (`ActivationModalComponent` — popup modal with Reactive Forms, live green ticks, validation messages, Cancel/Activate actions)
  - `features/dashboard/services/`: `DashboardService`, `ActivationService`
  - `shared/validators/`: `activation.validators.ts` (phone `+91XXXXXXXXXX`, `.com` email, PAN `ABCDE1234F`, PAN name letters & spaces only, trimmed required)
  - `shared/pipes/`: `inr-currency.pipe.ts` (Indian numbering format `₹ 3,40,000`)

## Backend Architecture (`backend/`)
- **Framework**: Spring Boot 3.3.5, Spring Web, Spring Data JPA, Jakarta Validation, MySQL Connector/J.
- **Layered Structure (`com.zenda.activation`)**:
  - `controller/`: REST endpoints only (`DashboardController`, `ActivationController`) — zero business logic.
  - `service/` & `service/impl/`: Transactional business logic (`DashboardServiceImpl`, `ActivationServiceImpl`).
  - `repository/`: Spring Data JPA repositories (`SchoolRepository`, `StudentRepository`, `FeeDetailRepository`, `ActivationRepository`).
  - `security/`: AES-256-GCM PAN encryption service (`PanEncryptionService`) encrypting PAN before DB persistence.
  - `entity/`: JPA entities with `BaseAuditEntity` timestamps (`School`, `Student`, `FeeDetail`, `Activation`, `ActivationStatus`).
  - `dto/`: Java records for request/response boundaries (entities are never returned directly).
  - `mapper/`: Pure mapping components (`DashboardMapper`, `ActivationMapper`).
  - `validation/`: Custom Jakarta Bean Validation constraints (`@ValidPhone`, `@ValidEmailCom`, `@ValidPan`, `@ValidName`).
  - `exception/`: `GlobalExceptionHandler` returning uniform `ApiErrorResponse` payloads without exposing PII.

## Database Architecture (`database/`)
- **Engine**: MySQL 8.0 (`zenda_activation` database).
- **Tables**: `schools`, `students`, `fee_details`, `activations` (versioned DDL scripts in `database/migrations/V1__...`, `V2__...`, `V3__...`).
- **Constraints**: Foreign keys (`students -> schools`, `fee_details -> schools`, `fee_details -> students`, `activations -> students`, `activations -> fee_details`), unique constraints `uk_activations_student_id` & `uk_activations_student_fee` preventing duplicate activations per student/offer, AES-256-GCM encrypted `activations.pan`, and audit columns `created_at` and `updated_at`.

## Coding Conventions
- Never hardcode student, school, fee, or activation status data in Angular; always fetch from backend APIs.
- Never use `localStorage` as the source of truth for activation status; MySQL is the single source of truth.
- Always encrypt PAN values (`ENC:v1:` AES-256-GCM via `PanEncryptionService`) before persisting, and never log sensitive PAN or phone values or expose encrypted PAN in API responses.
- Keep SCSS variables/tokens centralized in `src/styles/_tokens.scss`.
- Enforce identical validation rules on both Angular Reactive Forms and Spring Boot Jakarta Validation.

## Development Commands
- **Environment**: `cp .env.example .env` (set `DB_USERNAME`, `DB_PASSWORD`, and optional `SERVER_PORT`, `CORS_ALLOWED_ORIGINS`, `PAN_ENCRYPTION_KEY`)
- **MySQL**: `mysql -h 127.0.0.1 -P 3306 -u root -p < database/schema.sql && mysql -h 127.0.0.1 -P 3306 -u root -p < database/sample-data.sql`
- **Backend**: `cd backend && ./mvnw spring-boot:run` (or `mvn spring-boot:run`, runs on `http://localhost:8080`)
- **Frontend**: `cd frontend && npm install && npm start` (runs on `http://localhost:4200`)

## Testing & Build Commands
- **Backend tests**: `cd backend && ./mvnw test`
- **Backend production jar**: `cd backend && ./mvnw clean package`
- **Frontend unit tests**: `cd frontend && npm test -- --watch=false --browsers=ChromeHeadless`
- **Frontend production build**: `cd frontend && npm run build`

## Implementation Guidelines
- Keep components single-purpose and well-typed.
- Prevent duplicate activation submissions on both UI (in-flight `isSubmitting` guard + disabled button) and backend (`existsByStudentIdAndFeeDetailId` / `existsByStudentId` check + DB unique keys `uk_activations_student_id` & `uk_activations_student_fee`).
- Verify all flows visually against the Figma mobile specification before considering work done.
