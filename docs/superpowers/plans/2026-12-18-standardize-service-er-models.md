# Standardize Service ER Models Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Produce a consistent, implementation-ready ERD for the multilingual learning platform, aligned with the current microservice boundaries and clearly separated from unresolved product decisions.

**Architecture:** Model one PostgreSQL database per service. Use physical foreign keys only inside a service database; use UUID logical references across services. Keep Auth/User, Course Content, and Learning ERDs separate, then add one system context diagram showing cross-service ownership without implying cross-database constraints.

**Tech Stack:** PostgreSQL, Mermaid ER diagrams, Markdown documentation, Spring Boot/JPA/Flyway conventions already used by the repository.

**Spec:** `docs/PROJECT_SPEC.md`, `docs/BACKEND_MICROSERVICES_BASE.md`, `docs/ENTITY_DESIGN_ALL_SERVICES.md`, `docs/USE_CASES_AND_ERD_MVP.md`, `docs/USER_SERVICE_RBAC_API.md`, plus current User Service entities and Flyway migrations.

## Global Constraints

- Each service owns its tables and migrations; no cross-service JPA relationships or database foreign keys.
- UUID is the identity reference across services; catalog codes may be stable logical references where specified.
- Student-facing content must be published; quiz answers are graded server-side; submitted attempts are immutable.
- Audit actor IDs are logical UUID references; audit history is append-only.
- Treat features described only in product specs as target design, not as implemented functionality.
- Do not change existing application code or migrations in this ERD documentation task.

## Review Focus

- Cross-service IDs must not be drawn as database FKs; verify every Mermaid `FK` stays inside its owning service.
- Reusable lessons/content must not make student progress ambiguous; progress must identify the course occurrence as well as the lesson/content.
- Soft deletion must not conflict with reassignment uniqueness; specify partial unique indexes or immutable assignment history for soft-deleted joins.
- Quiz results must remain stable when quiz content changes; pin attempts and answers to published versions/snapshots.
- Current User Service implementation and target ERD must be distinguishable; explicitly document any migration needed to align their keys.

---

### Task 1: Define domain ownership and resolve ERD inconsistencies

**Files:**
- Modify: `docs/ENTITY_DESIGN_ALL_SERVICES.md`
- Modify: `docs/USE_CASES_AND_ERD_MVP.md`

**Interfaces:**
- Consumes: Product scope and service ownership from `docs/PROJECT_SPEC.md` and `docs/BACKEND_MICROSERVICES_BASE.md`.
- Produces: A service ownership matrix and a concise list of assumptions/open product questions used by all ERDs.

- [x] **Step 1: Record service-owned aggregates and external references**

Define ownership as follows unless existing code contradicts it: Auth owns credentials and refresh-token records; User owns profiles, roles, permissions, student language preferences, teacher language assignments, and user audit logs; Course Content owns language/level catalogs, courses, lessons, course composition, learning content, media metadata, enrollment, and content review/revisions; Learning owns exercises/quizzes, question sets, attempts, answers, lesson/content progress, flashcard reviews, and study streaks.

- [x] **Step 2: Document decisions and open questions**

For each unresolved choice, state a recommended default and a question for the project owner. Include account verification/reset flow, whether a student can select multiple levels per language, enrollment cancellation/reactivation, quiz retakes/time limits/partial scoring, lesson completion rule, content reuse/versioning, media cardinality, and study-streak timezone/day boundary.

- [x] **Step 3: Add system context ERD without cross-service FK markers**

Show only ownership and logical identifiers across service databases; label Auth `user_id` ↔ User `user_id`, Course `course_id` ↔ Learning progress `course_id`, Course lesson/content IDs ↔ Learning activity/progress as logical references.

- [x] **Step 4: Review the ownership matrix against all source docs and current code**

Expected: every aggregate has exactly one owning service, every cross-service relation is explicitly logical, and target features are marked as not yet implemented where appropriate.

### Task 2: Normalize identity and access-control ERDs

**Files:**
- Modify: `docs/ENTITY_DESIGN_ALL_SERVICES.md`
- Modify: `docs/USE_CASES_AND_ERD_MVP.md`
- Reference: `user-service/src/main/resources/db/migration/V1__access_control.sql`
- Reference: `user-service/src/main/resources/db/migration/V2__user_profile_audit_and_entity_auditing.sql`

**Interfaces:**
- Consumes: Ownership matrix from Task 1.
- Produces: Auth and User ERDs including exact keys, uniques, indexes, lifecycle fields, and code-to-target differences.

- [x] **Step 1: Model Auth tables**

Define `user_credentials(user_id PK, normalized_email UNIQUE, password_hash, status, email_verified_at, last_login_at, audit timestamps)`; include `refresh_tokens` only as an optional table, with a unique token hash, expiry, revocation, and rotation reference. Keep password reset and verification tokens hashed if those flows are selected.

- [x] **Step 2: Model User tables and assignment semantics**

Define `user_profiles(user_id PK/FK-free logical identity, display_name, avatar_url, interface_language, status, audit columns)`, `roles`, `permissions`, `user_roles`, `role_permissions`, `teacher_languages`, and `user_languages`. Keep user identity references logical; FK only role/permission references inside User DB. State the restore/reassign uniqueness policy for soft-deleted joins.

- [x] **Step 3: Align target identity diagram with current implementation**

Current code gives `user_profiles` a generated `id` primary key and a unique `user_id`; the target model should use `user_id` as primary key unless a documented need for a separate profile identity is found. Mark the key conversion as a future migration and do not alter migrations in this task.

- [x] **Step 4: Specify audit model and validate schema references**

Document audit columns used by mutable entities and append-only `audit_logs`; identify which tables are not soft-deleted. Check that the ERD matches actual `V1`/`V2` fields or visibly labels proposed fields as target-only.

### Task 3: Design the Course Content ERD

**Files:**
- Modify: `docs/ENTITY_DESIGN_ALL_SERVICES.md`
- Modify: `docs/USE_CASES_AND_ERD_MVP.md`

**Interfaces:**
- Consumes: Ownership matrix and product states from Task 1.
- Produces: Course Content ERD and normalized entity definitions for catalog, course composition, content, enrollment, media, and review history.

- [x] **Step 1: Model catalogs and course structure**

Define `languages`, `levels`, `courses`, `lessons`, and `course_lessons`. Use unique `(course_id, sequence_no)`; allow a lesson to appear in multiple courses, with progress later keyed to the course occurrence rather than just `lesson_id`.

- [x] **Step 2: Model content and attachments**

Replace the generic unconstrained content payload as the sole design with a stable content identity plus typed content data. State a deliberate choice between typed tables for vocabulary/grammar and JSONB subtype payloads; recommend JSONB only for genuinely variant payload attributes while keeping searchable/relational attributes in columns. Model content-to-lesson occurrence ordering and media attachments as explicit relations.

- [x] **Step 3: Model publication and revision history**

Define content status, author/reviewer IDs, submitted/reviewed/published timestamps, rejection reason, and immutable revision snapshots. Include unique version per content and prevent a student-facing reference from resolving to a draft/rejected version.

- [x] **Step 4: Model enrollment and confirm ownership**

Place enrollment in Course Content as the recommended owner because it is registration to a course; use logical `student_id`, local FK `course_id`, and a clear unique/reactivation policy. Mark payment/paid enrollment as out of scope unless confirmed.

- [x] **Step 5: Validate all FK markers and uniqueness rules**

Expected: catalog and course structure FKs are local; `created_by`, `reviewed_by`, student IDs, and Learning Service activity references are logical IDs without FK claims.

### Task 4: Design the Learning ERD

**Files:**
- Modify: `docs/ENTITY_DESIGN_ALL_SERVICES.md`
- Modify: `docs/USE_CASES_AND_ERD_MVP.md`

**Interfaces:**
- Consumes: Course Content aggregate IDs and versioning choices from Task 3.
- Produces: Learning ERD for quiz authoring, attempts, progress, and review history.

- [x] **Step 1: Model activities, questions, and options**

Define `activities/quizzes`, `questions`, and `answer_options` with local FKs, stable published versions, ordering, points, and question type. Keep correctness fields server-only. Add constraints that encode valid single-choice options for the MVP; identify multiple-answer questions as an extension if not confirmed.

- [x] **Step 2: Model immutable quiz attempts and submitted answers**

Define an attempt with logical course/course-lesson/activity IDs, `student_id`, pinned quiz version, status, score, timestamps, and unique `(student_id, idempotency_key)` when a key exists. Store answer snapshots or immutable option/version references so later edits cannot alter historical results. Define one answer row per question per attempt.

- [x] **Step 3: Model enrollment-aware lesson and content progress**

Use logical enrollment/course/lesson/content IDs, with local Learning FKs between progress records. Key lesson progress by `(student_id, course_id, course_lesson_id)` so reused lessons do not collide. Key content progress to a course-lesson-content occurrence rather than globally by content ID.

- [x] **Step 4: Model flashcard review and study streak**

Keep each review event as an append-only row. Store the current scheduling state separately only if required for efficient due-card queries. Define streak timezone and date boundary as an open product decision and ensure the design can represent the chosen policy.

- [x] **Step 5: Validate Learning ERD against MVP use cases**

Expected: attempt history is append-only, score is server-calculated, learner ownership is explicit, and Course Content references are logical UUIDs with no cross-service FK.

### Task 5: Consolidate and verify the ERD documentation

**Files:**
- Modify: `docs/ENTITY_DESIGN_ALL_SERVICES.md`
- Modify: `docs/USE_CASES_AND_ERD_MVP.md`
- Modify: `README.md` (documentation links only if needed)

**Interfaces:**
- Consumes: Final per-service models from Tasks 1–4.
- Produces: One canonical, internally consistent ERD set with implementation status and unresolved questions.

- [x] **Step 1: Remove duplicated or contradictory entity definitions**

Make `ENTITY_DESIGN_ALL_SERVICES.md` the canonical field/constraint reference; make `USE_CASES_AND_ERD_MVP.md` link to it and retain only use-case diagrams plus concise domain ERDs or remove duplicate diagrams that can drift.

- [x] **Step 2: Check Mermaid diagram syntax and table coverage**

Verify each Mermaid block parses in a Markdown renderer and each documented entity/table has an owner, primary key, and all relevant relationships/cardinalities.

- [x] **Step 3: Run a cross-reference and implementation-status review**

Check all referenced docs/files exist, all current-vs-target differences are labeled, and open questions are grouped so the project owner can answer them in one pass.

- [x] **Step 4: Summarize decisions and follow-up migrations**

Expected: docs contain no claim that the full design is already implemented, and conclude with a migration backlog limited to changes needed when each owning service schema is built.

## Open Product Questions to Resolve During the Plan

The ERD author should provide a recommended default for each and leave it visibly marked as pending if the project owner has not answered:

1. Can a student select multiple proficiency levels within one language, or exactly one current level?
2. Is enrollment free and immediate, and can a cancelled enrollment be reactivated without losing progress?
3. What exactly marks a lesson complete: required content viewed, quiz threshold, or explicit learner action?
4. Can quizzes be retaken without limit, timed, partially graded, or support multiple correct answers in MVP?
5. Can course lessons reuse the same mutable lesson/content, or must edits create a new immutable version?
6. Can one learning content item have multiple images/audio files and localized variants?
7. Which timezone determines study streak dates, especially for users traveling?
8. Does registration require email verification/password reset, and are refresh tokens required for logout/revocation?

## Verification Strategy

- Review every relationship against the owner service; only local database relationships receive FK notation.
- Compare Auth/User proposed schema against current Flyway migrations and mark differences explicitly.
- Check uniqueness and deletion semantics for every many-to-many/assignment relation.
- Confirm course-reused lesson/content progress is uniquely addressable.
- Confirm quiz version pinning and attempt immutability preserve historical grading.
- Parse all Mermaid blocks in a renderer; no application build/test is required for this documentation-only plan.
