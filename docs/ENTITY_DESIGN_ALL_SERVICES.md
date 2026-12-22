# ERD chuẩn theo microservice — Website học ngoại ngữ

> **Trạng thái:** mô hình mục tiêu cho MVP. Auth, phần lớn Course Content và Learning chưa có schema triển khai; User Service đã có migration và code ban đầu. Xem mục [Sai khác so với code hiện tại](#11-sai-khác-so-với-code-hiện-tại).

Đây là tài liệu chuẩn cho ownership, entity, khóa, ràng buộc và quan hệ dữ liệu. [Use case và ERD MVP](USE_CASES_AND_ERD_MVP.md) giữ luồng nghiệp vụ và dẫn về các sơ đồ chuẩn trong tài liệu này.

## 1. Nguyên tắc thiết kế

1. Mỗi service sở hữu database và migration của mình. PostgreSQL có thể chạy cùng một instance, nhưng database/user quyền ghi phải tách theo service.
2. Chỉ tạo FK giữa các bảng cùng database. ID của người dùng, khóa, ghi danh, bài học hoặc nội dung do service khác sở hữu là UUID tham chiếu logic; xác minh bằng API/event, không bằng FK/JPA relationship.
3. Dùng UUID cho khóa chính; dùng mã ổn định cho catalog `language_code` và `level_code`. Lưu thời gian UTC (`TIMESTAMPTZ`).
4. Các bản phát hành nội dung/quiz là bất biến. Sửa nội dung tạo revision mới; bài làm trỏ tới đúng revision đã làm.
5. Dữ liệu học của học viên phải có `student_id` và quyền sở hữu được kiểm tra tại Learning Service. Không tin `student_id` do client gửi.
6. Entity mutable dùng `created_at`, `created_by`, `updated_at`, `updated_by`; actor UUID là tham chiếu logic. Soft delete chỉ dùng khi cần khôi phục; không soft delete audit/event lịch sử.
7. Các cặp unique dưới đây là quy tắc dữ liệu mục tiêu. Với bảng soft delete, thao tác gán lại phải khôi phục bản ghi đã xóa thay vì tạo hàng trùng, trừ khi dùng partial unique index và cần lưu nhiều giai đoạn lịch sử.

## 2. Sơ đồ ranh giới hệ thống

```mermaid
flowchart LR
  subgraph AUTH[Auth DB - Auth Service]
    C[user_credentials]
    RT[refresh_tokens - tùy chọn]
  end
  subgraph USER[User DB - User Service]
    P[user_profiles]
    UR[user_roles]
    TL[teacher_languages]
  end
  subgraph COURSE[Course Content DB]
    CR[courses / course_revisions]
    LR[lessons / lesson_revisions]
    LC[content_revisions]
    EN[enrollments]
  end
  subgraph LEARNING[Learning DB]
    AV[activity_versions]
    QA[quiz_attempts / attempt_answers]
    LP[lesson_progress / content_progress]
  end
  C -. "user_id: logical UUID" .-> P
  TL -. "language_code: catalog code" .-> COURSE
  EN -. "student_id: logical UUID" .-> C
  QA -. "student_id: logical UUID" .-> C
  LP -. "course/lesson/content IDs: logical UUID" .-> COURSE
  AV -. "activity_id referenced by course placement" .-> COURSE
```

Các đường nét đứt thể hiện tham chiếu giữa service, không phải FK. Course Content sở hữu danh mục, khóa, bài học, nội dung và ghi danh; Learning sở hữu quiz, lần làm, tiến độ và lịch ôn.

## 3. Auth Service — thông tin xác thực

```mermaid
erDiagram
  USER_CREDENTIALS ||--o{ REFRESH_TOKENS : owns
  REFRESH_TOKENS o|--o| REFRESH_TOKENS : rotates_to
  USER_CREDENTIALS {
    uuid user_id PK
    varchar normalized_email UK
    varchar password_hash
    varchar status
    timestamptz email_verified_at
    timestamptz last_login_at
    timestamptz created_at
    timestamptz updated_at
  }
  REFRESH_TOKENS {
    uuid id PK
    uuid user_id FK
    varchar token_hash UK
    timestamptz expires_at
    timestamptz revoked_at
    uuid replaced_by_token_id FK
    timestamptz created_at
  }
```

- `user_credentials.user_id` là định danh user được phát hành lúc đăng ký; Auth sở hữu credential. User Service dùng cùng UUID logic làm `user_profiles.user_id`, không có FK chéo DB.
- Lưu email đã trim/lowercase trong `normalized_email` và áp dụng unique constraint. Không lưu mật khẩu/token dạng rõ.
- `status`: `PENDING_VERIFICATION`, `ACTIVE`, `DISABLED`, `LOCKED`. Không phát access token cho trạng thái không hoạt động.
- Refresh token là **tùy chọn**. Nếu bật, lưu hash, rotate khi refresh và thu hồi khi logout; `replaced_by_token_id` là FK tự tham chiếu trong Auth DB. Nếu chỉ dùng access JWT stateless, bỏ bảng này.
- Nếu xác minh email/đặt lại mật khẩu được triển khai, thêm `account_action_tokens(id, user_id, token_hash UNIQUE, purpose, expires_at, consumed_at, created_at)`; chỉ lưu hash token. Đây là bảng mục tiêu có điều kiện, chưa chốt MVP.

## 4. User Service — hồ sơ và RBAC

```mermaid
erDiagram
  USER_PROFILES ||--o{ USER_ROLES : assigned
  ROLES ||--o{ USER_ROLES : has
  ROLES ||--o{ ROLE_PERMISSIONS : grants
  PERMISSIONS ||--o{ ROLE_PERMISSIONS : included
  USER_PROFILES ||--o{ TEACHER_LANGUAGES : assigned
  USER_PROFILES ||--o{ USER_LANGUAGES : studies
  USER_PROFILES {
    uuid user_id PK
    varchar display_name
    varchar avatar_url
    varchar interface_language
    varchar status
    timestamptz created_at
    uuid created_by
    timestamptz updated_at
    uuid updated_by
    timestamptz deleted_at
    uuid deleted_by
  }
  ROLES {
    uuid id PK
    varchar code UK
    varchar name
    boolean active
  }
  PERMISSIONS {
    uuid id PK
    varchar resource
    varchar action
    varchar description
  }
  USER_ROLES {
    uuid id PK
    uuid user_id FK
    uuid role_id FK
    timestamptz assigned_at
    timestamptz deleted_at
  }
  ROLE_PERMISSIONS {
    uuid id PK
    uuid role_id FK
    uuid permission_id FK
    timestamptz deleted_at
  }
  TEACHER_LANGUAGES {
    uuid id PK
    uuid teacher_id FK
    varchar language_code
    timestamptz deleted_at
  }
  USER_LANGUAGES {
    uuid id PK
    uuid user_id FK
    varchar language_code
    varchar level_code
    boolean is_current
    timestamptz selected_at
  }
}
```

### Bảng và ràng buộc

- `user_profiles`: `user_id` là PK và cùng UUID logic với Auth. Hồ sơ không lặp email hoặc password.
- `roles`: `code` unique (`STUDENT`, `TEACHER`, `ADMIN`); vô hiệu hóa role thay vì xóa role đang được gán.
- `permissions`: unique `(resource, action)`; ví dụ `('content','APPROVE')`.
- `user_roles`: FK `user_id → user_profiles.user_id` và `role_id → roles.id`, đều nội User DB. `user_profiles.user_id` trùng định danh Auth nhưng không FK sang Auth DB. Unique `(user_id, role_id)`; gán lại role đã thu hồi thì restore hàng đó.
- `role_permissions`: FK tới `roles` và `permissions`; unique `(role_id, permission_id)`.
- `teacher_languages`: FK `teacher_id → user_profiles.user_id`; unique `(teacher_id, language_code)`. `language_code` là catalog code do Course Content sở hữu và không có FK chéo DB.
- `user_languages`: FK `user_id → user_profiles.user_id`; unique `(user_id, language_code)` với giả định mặc định một cấp độ hiện tại cho mỗi ngôn ngữ. `language_code`/`level_code` là catalog code logic, không có FK chéo DB.
- `audit_logs`: append-only, gồm `id`, `actor_id`, `action`, `entity_type`, `entity_id`, `old_value JSONB`, `new_value JSONB`, `request_id`, `source_service`, `created_at`; index `(entity_type, entity_id, created_at)` và `(actor_id, created_at)`. Không lưu secret hoặc dữ liệu xác thực trong JSON audit.

**Cần xác nhận:** nếu học viên được chọn đồng thời nhiều level trong một ngôn ngữ, đổi unique của `user_languages` thành `(user_id, language_code, level_code)` và xác định có nhiều `is_current` hay không. Ghi danh khóa vẫn xác định level cụ thể qua khóa học.

## 5. Course Content Service — catalog, khóa học và nội dung

```mermaid
erDiagram
  LANGUAGES ||--o{ COURSES : classifies
  LANGUAGES ||--o{ LESSONS : classifies
  LANGUAGES ||--o{ CONTENTS : classifies
  LEVELS ||--o{ COURSES : classifies
  COURSES ||--o{ COURSE_REVISIONS : versions
  COURSE_REVISIONS ||--o{ ENROLLMENTS : pinned_by
  COURSE_REVISIONS ||--o{ COURSE_REVISION_LESSONS : orders
  LESSONS ||--o{ LESSON_REVISIONS : versions
  LESSON_REVISIONS ||--o{ COURSE_REVISION_LESSONS : reused
  LESSON_REVISIONS ||--o{ LESSON_REVISION_CONTENTS : contains
  CONTENTS ||--o{ CONTENT_REVISIONS : versions
  CONTENT_REVISIONS ||--o{ LESSON_REVISION_CONTENTS : placed
  CONTENT_REVISIONS ||--o| VOCABULARY_REVISION_DETAILS : typed_as
  CONTENT_REVISIONS ||--o| GRAMMAR_REVISION_DETAILS : typed_as
  GRAMMAR_REVISION_DETAILS ||--o{ GRAMMAR_EXAMPLES : has
  CONTENT_REVISIONS ||--o{ CONTENT_REVISION_MEDIA : attaches
  MEDIA_ASSETS ||--o{ CONTENT_REVISION_MEDIA : reused
  COURSES ||--o{ ENROLLMENTS : has
  LESSON_REVISIONS ||--o{ LESSON_REVISION_ACTIVITIES : includes
  LANGUAGES {
    varchar code PK
    varchar name
    boolean active
  }
  LEVELS {
    varchar code PK
    varchar name
    int sort_order
    boolean active
  }
  COURSES {
    uuid id PK
    varchar language_code FK
    varchar level_code FK
    uuid current_published_revision_id FK
    timestamptz created_at
    uuid created_by
  }
  COURSE_REVISIONS {
    uuid id PK
    uuid course_id FK
    int version
    varchar title
    text description
    varchar status
    timestamptz submitted_at
    uuid submitted_by
    timestamptz reviewed_at
    uuid reviewed_by
    text rejection_reason
    timestamptz published_at
  }
  COURSE_REVISION_LESSONS {
    uuid id PK
    uuid course_revision_id FK
    uuid lesson_revision_id FK
    int sequence_no
  }
  LESSONS {
    uuid id PK
    varchar language_code FK
    timestamptz created_at
    uuid created_by
  }
  LESSON_REVISIONS {
    uuid id PK
    uuid lesson_id FK
    int version
    varchar title
    text objectives
    int estimated_minutes
    varchar status
    timestamptz submitted_at
    timestamptz reviewed_at
    timestamptz published_at
  }
  CONTENTS {
    uuid id PK
    varchar content_type
    varchar language_code FK
    timestamptz created_at
    uuid created_by
  }
  CONTENT_REVISIONS {
    uuid id PK
    uuid content_id FK
    int version
    jsonb payload
    varchar status
    timestamptz submitted_at
    uuid submitted_by
    timestamptz reviewed_at
    uuid reviewed_by
    text rejection_reason
    timestamptz published_at
  }
  VOCABULARY_REVISION_DETAILS {
    uuid content_revision_id PK
    varchar term
    varchar pronunciation
    text meaning
    varchar part_of_speech
    text example_sentence
    text example_translation
  }
  GRAMMAR_REVISION_DETAILS {
    uuid content_revision_id PK
    varchar title
    text explanation
  }
  GRAMMAR_EXAMPLES {
    uuid id PK
    uuid content_revision_id FK
    text source_text
    text translation
    int sequence_no
  }
  LESSON_REVISION_CONTENTS {
    uuid id PK
    uuid lesson_revision_id FK
    uuid content_revision_id FK
    int sequence_no
    boolean required
  }
  LESSON_REVISION_ACTIVITIES {
    uuid id PK
    uuid lesson_revision_id FK
    uuid activity_id
    int sequence_no
    boolean required
  }
  MEDIA_ASSETS {
    uuid id PK
    varchar provider
    varchar provider_asset_id
    varchar url
    varchar media_type
    varchar format
    bigint size_bytes
    uuid uploaded_by
    timestamptz created_at
  }
  CONTENT_REVISION_MEDIA {
    uuid id PK
    uuid content_revision_id FK
    uuid media_asset_id FK
    varchar usage_type
    int sequence_no
  }
  ENROLLMENTS {
    uuid id PK
    uuid student_id
    uuid course_id FK
    uuid course_revision_id FK
    varchar status
    timestamptz enrolled_at
    timestamptz cancelled_at
    timestamptz completed_at
  }
}
```

### Bảng và ràng buộc

- `languages` PK `code` (EN, ZH, JP, KR); `levels` PK `code` (BEGINNER, INTERMEDIATE, ADVANCED).
- `courses` là identity ổn định; `(language_code, level_code)` FK nội service. Tên/mô tả và trạng thái phát hành nằm trong `course_revisions`.
- `course_revisions`: unique `(course_id, version)` và `(course_id, id)`. `status`: `DRAFT`, `PENDING`, `PUBLISHED`, `REJECTED`, `ARCHIVED`. `courses.current_published_revision_id` trỏ tới revision hiện hành; ràng buộc composite `(courses.id, current_published_revision_id) → (course_revisions.course_id, course_revisions.id)` đảm bảo revision thuộc đúng course. Đây là quan hệ cùng DB có vòng tham chiếu nên tạo constraint sau hai bảng và có thể `DEFERRABLE`. Revision published cũ vẫn giữ nguyên để enrollment cũ đọc; phát hành bản mới chỉ đổi pointer. Rollback tạo revision mới từ snapshot cũ.
- `lessons` là identity tái sử dụng; `lesson_revisions` unique `(lesson_id, version)`. Course revision pin lesson revision cụ thể qua `course_revision_lessons` unique `(course_revision_id, sequence_no)`.
- `contents` là identity với `content_type` (ví dụ `VOCABULARY`, `GRAMMAR`, `READING`); `content_revisions` unique `(content_id, version)` và bất biến sau duyệt. MVP dùng subtype tables cho vocabulary/grammar để giữ dữ liệu có cấu trúc; `payload JSONB` dành cho loại nội dung chưa có schema ổn định và phải validate theo `content_type`.
- `vocabulary_revision_details` một-một với `content_revisions` cho `VOCABULARY`, gồm term, pronunciation, meaning và ví dụ; `grammar_revision_details` một-một với revision `GRAMMAR`, ví dụ chuẩn hóa trong `grammar_examples` (unique `(content_revision_id, sequence_no)`). Ràng buộc subtype đúng với `contents.content_type` được kiểm tra trong transaction/service.
- `lesson_revision_contents` unique `(lesson_revision_id, sequence_no)`; chỉ tham chiếu revision được phép xuất bản cùng lesson revision.
- `lesson_revision_activities.activity_id` là UUID logic tới Learning Service; không FK chéo DB. Unique `(lesson_revision_id, sequence_no)`.
- `media_assets`: unique `(provider, provider_asset_id)`. Binary nằm ở Cloudinary; DB chỉ lưu URL và metadata. `content_revision_media` unique `(content_revision_id, media_asset_id, usage_type)`; `usage_type` phân biệt audio, image, thumbnail.
- `enrollments`: sở hữu bởi Course Content vì đăng ký là quan hệ học viên-khóa học. FK `course_id` và `course_revision_id` nội DB; composite FK `(course_id, course_revision_id) → course_revisions(course_id, id)` đảm bảo revision đúng course. `student_id` logic. Enrollment pin revision được chọn lúc đăng ký để nội dung/progress không đổi âm thầm sau khi khóa phát hành bản mới. Unique `(student_id, course_id)`; đề xuất trạng thái `ACTIVE`, `CANCELLED`, `COMPLETED`, restore cùng enrollment để giữ lịch sử/progress. Không có thanh toán trong MVP.
- `created_by`, `submitted_by`, `reviewed_by`, `student_id` là UUID logic tới User/Auth; không FK.
- Chỉ publish course revision nếu mọi lesson/content revision được tham chiếu đã được duyệt/publish. Học viên chỉ đọc course revision hiện hành đã publish.

## 6. Learning Service — quiz, bài làm và tiến độ

```mermaid
erDiagram
  ACTIVITIES ||--o{ ACTIVITY_VERSIONS : versions
  ACTIVITY_VERSIONS ||--o{ QUESTIONS : contains
  QUESTIONS ||--o{ ANSWER_OPTIONS : offers
  ACTIVITY_VERSIONS ||--o{ QUIZ_ATTEMPTS : attempted
  QUIZ_ATTEMPTS ||--o{ ATTEMPT_ANSWERS : records
  QUESTIONS ||--o{ ATTEMPT_ANSWERS : answered
  ACTIVITY_VERSIONS {
    uuid id PK
    uuid activity_id FK
    int version
    varchar status
    int time_limit_seconds
    boolean show_explanations_after_submit
    timestamptz published_at
  }
  ACTIVITIES {
    uuid id PK
    varchar activity_type
    varchar language_code
    timestamptz created_at
    uuid created_by
  }
  QUESTIONS {
    uuid id PK
    uuid activity_version_id FK
    text prompt
    varchar question_type
    numeric points
    int sequence_no
  }
  ANSWER_OPTIONS {
    uuid id PK
    uuid question_id FK
    text content
    boolean is_correct
    text explanation
    int sequence_no
  }
  QUIZ_ATTEMPTS {
    uuid id PK
    uuid activity_version_id FK
    uuid student_id
    uuid enrollment_id
    uuid course_id
    uuid course_revision_id
    uuid course_revision_lesson_id
    varchar status
    numeric score
    numeric max_score
    timestamptz started_at
    timestamptz submitted_at
    varchar idempotency_key
  }
  ATTEMPT_ANSWERS {
    uuid id PK
    uuid attempt_id FK
    uuid question_id FK
    uuid selected_option_id FK
    boolean is_correct
    numeric awarded_points
    jsonb answer_snapshot
  }
  LESSON_PROGRESS {
    uuid id PK
    uuid student_id
    uuid enrollment_id
    uuid course_id
    uuid course_revision_id
    uuid course_revision_lesson_id
    varchar status
    numeric completion_percent
    timestamptz started_at
    timestamptz completed_at
    timestamptz last_accessed_at
  }
  CONTENT_PROGRESS {
    uuid id PK
    uuid lesson_progress_id FK
    uuid lesson_revision_content_id
    varchar status
    timestamptz completed_at
  }
  FLASHCARD_REVIEWS {
    uuid id PK
    uuid student_id
    uuid content_revision_id
    varchar recall_result
    timestamptz reviewed_at
    timestamptz next_review_at
  }
  STUDY_STREAKS {
    uuid student_id PK
    date current_study_date
    int current_streak
    int longest_streak
    varchar timezone_id
    timestamptz updated_at
  }
```

### Bảng và ràng buộc

- `activities` sở hữu identity và loại hoạt động; `activity_versions` unique `(activity_id, version)`. Course Content tham chiếu `activity_id` bằng UUID logic từ `lesson_revision_activities`.
- `questions` unique `(activity_version_id, sequence_no)`; `answer_options` unique `(question_id, sequence_no)`. MVP mặc định là trắc nghiệm một đáp án; bảng giữ khả năng mở rộng nhưng validation phải cấm không có hoặc có nhiều đáp án đúng khi `question_type=SINGLE_CHOICE`.
- `is_correct` và `explanation` không được trả trong API quiz trước khi nộp. Chấm điểm ở server.
- `quiz_attempts`: FK `activity_version_id` trong Learning DB; course/enrollment/lesson IDs là tham chiếu logic. Unique `(student_id, activity_version_id, idempotency_key)` khi key được gửi; `idempotency_key` nullable. Một lần nộp tạo attempt riêng; `SUBMITTED` bất biến.
- `attempt_answers`: unique `(attempt_id, question_id)`; FK tới question/option cùng activity version. Để đảm bảo selected option thuộc đúng question, khai báo unique `(question_id, id)` trên `answer_options` và composite FK `(question_id, selected_option_id)` (selected option nullable). `answer_snapshot` chỉ lưu khi cần giữ nguyên câu trả lời đã nộp; không chứa dữ liệu nhạy cảm. Không update sau submit.
- `lesson_progress`: unique `(student_id, course_revision_lesson_id)`; course/enrollment/revision/placement IDs là logic refs. `course_revision_lesson_id` là ID của hàng `course_revision_lessons` trong Course Content; lưu cả `course_revision_id` để truy vấn rõ ràng. Pin theo placement để việc tái sử dụng lesson không làm tiến độ các khóa đè lên nhau.
- `content_progress`: unique `(lesson_progress_id, lesson_revision_content_id)`. `lesson_revision_content_id` là ID của hàng `lesson_revision_contents` trong Course Content; không unique chỉ theo `content_id` vì cùng content revision có thể được đặt ở nhiều chỗ.
- `flashcard_reviews`: mỗi lần ôn là event riêng; `content_revision_id` là tham chiếu logic tới Course Content. MVP lưu lịch sử và `next_review_at`; chỉ thêm bảng trạng thái lịch ôn tổng hợp nếu cần truy vấn due-card hiệu quả.
- `study_streaks`: một hàng/user. Khuyến nghị `timezone_id` lấy từ hồ sơ người dùng và giữ theo chính sách ổn định; xác nhận cách xử lý khi đổi múi giờ. Lưu sự kiện học theo UTC nếu cần tái tính streak.
- Tất cả actor/student UUIDs tham chiếu User/Auth logic; ownership lấy từ JWT `sub`, không từ request body.

## 7. Cardinality và FK checklist

| Quan hệ | Cardinality | Cách ràng buộc |
|---|---|---|
| Course → CourseRevision | 1:N | FK trong Course Content |
| CourseRevision → LessonRevision | N:M có thứ tự | `course_revision_lessons`, FK nội service |
| LessonRevision → ContentRevision | N:M có thứ tự/yêu cầu | `lesson_revision_contents`, FK nội service |
| LessonRevision → Learning Activity | N:M có thứ tự | `lesson_revision_activities.activity_id` UUID logic |
| Course → Enrollment | 1:N | FK `enrollments.course_id` nội service |
| ActivityVersion → Question → Option | 1:N | FK trong Learning |
| Student → Enrollment/Attempt/Progress | 1:N | UUID logic; ownership check |
| CourseRevisionLesson placement → LessonProgress | 1:N theo học viên | UUID logic; unique cho student + placement |
| User/Auth → UserProfile/Roles | 1:1 hoặc 1:N | UUID logic, không FK xuyên DB |

## 8. Indexes và ràng buộc tối thiểu

- Mọi FK nội service cần index ở phía bảng con, trừ khi đã được index qua unique constraint.
- `courses(language_code, level_code)`; `course_revisions(course_id, version)` unique; index `(status, published_at)` cho truy vấn nội dung publish.
- `course_revision_lessons(course_revision_id, sequence_no)` unique; `lesson_revision_contents(lesson_revision_id, sequence_no)` unique.
- `content_revisions(content_id, version)` unique; `media_assets(provider, provider_asset_id)` unique.
- `enrollments(student_id, course_id)` unique và index `(student_id, status)`.
- `quiz_attempts(student_id, started_at DESC)`; unique `(student_id, activity_version_id, idempotency_key)` với partial predicate `idempotency_key IS NOT NULL`.
- `lesson_progress(student_id, course_revision_lesson_id)` unique; index `(student_id, last_accessed_at DESC)`.
- `flashcard_reviews(student_id, reviewed_at DESC)` và `(student_id, next_review_at)`.
- Các soft-delete filter cần có index/partial index phù hợp. Không thêm unique index riêng với deleted rows nếu quy trình gán lại chưa quy định.

## 9. Audit, xóa và dữ liệu lịch sử

- Mutable business tables dùng `created_at`, `created_by`, `updated_at`, `updated_by`; trường delete (`deleted_at`, `deleted_by`) chỉ khi nghiệp vụ cần restore. Với job hệ thống, dùng system actor ID ổn định.
- `audit_logs` và lịch sử sự kiện (attempt answers đã submit, flashcard reviews, content/course/lesson revisions) append-only; không xóa mềm.
- `user_roles`, `role_permissions`, `teacher_languages` hiện là bảng gán có `deleted_at` trong code. Unique toàn cặp có nghĩa một assignment chỉ có một hàng; thao tác gán sau thu hồi phải restore hàng đó.
- Không audit password hash, access/refresh/reset token, bí mật, hoặc PII không cần thiết. Quy định retention/ẩn danh cần chốt trước production.

## 10. Câu hỏi nghiệp vụ còn mở và đề xuất mặc định

1. **Level preference:** một level hiện tại cho mỗi ngôn ngữ (đề xuất), hay nhiều level đồng thời? Ảnh hưởng unique của `user_languages`.
2. **Enrollment:** miễn phí và có hiệu lực ngay? Khi hủy rồi đăng ký lại, khôi phục cùng enrollment/progress (đề xuất) hay tạo enrollment mới?
3. **Hoàn thành bài:** hoàn tất các mục bắt buộc và đạt ngưỡng quiz (đề xuất configurable), hay nút xác nhận hoàn thành? Cần xác định trước khi triển khai Learning API.
4. **Quiz:** cho làm lại không giới hạn (đề xuất), có time limit, partial credit, nhiều đáp án đúng, hoặc hiển thị giải thích sau khi nộp không?
5. **Revision/reuse:** có cho tái sử dụng bài/content revision đã xuất bản giữa khóa (đề xuất có), và mỗi course revision sẽ pin chính xác revision nào (mô hình hiện tại pin revision)? Enrollment giữ revision đã đăng ký; xác nhận hành vi khi học viên muốn chuyển sang revision mới.
6. **Media:** một content revision có thể có nhiều ảnh/audio (đề xuất có); cần locale riêng cho từng media hay locale theo content?
7. **Study streak:** múi giờ hồ sơ hay UTC? Khuyến nghị ngày học theo timezone IANA của user và quy định cách đổi timezone.
8. **Auth lifecycle:** có bắt buộc xác minh email/đặt lại mật khẩu và refresh-token revocation trong MVP không? Các token hành động phải lưu hash nếu có.
9. **Audit retention:** giữ audit bao lâu, ai xem được và có yêu cầu xóa/ẩn danh dữ liệu cá nhân theo thời hạn không?

## 11. Sai khác so với code hiện tại

- **User Profile key:** migration hiện tại `user_profiles` có `id` UUID sinh riêng làm PK và `user_id UNIQUE`; entity `UserProfile` kế thừa `AuditedEntity` có ID đó. ERD mục tiêu ở đây dùng `user_id` làm PK để biểu diễn đúng quan hệ 1:1 với Auth, giảm một khóa không cần thiết. Đây là đề xuất schema tương lai, cần migration dữ liệu riêng; không được sửa trực tiếp migration đã chạy.
- **Role assignments:** migration hiện có unique toàn cặp `user_roles(user_id, role_id)`, `role_permissions(role_id, permission_id)`, `teacher_languages(teacher_id, language_code)` và các bảng có soft-delete columns. Theo mô hình này cần restore row sau thu hồi, không insert row thứ hai.
- **Student language preferences:** `user_languages` là bảng đề xuất trong ERD; hiện chưa có entity/migration trong User Service.
- **Course Content/Learning:** chưa có migration/schema nghiệp vụ trong repo. Các bảng và quan hệ ở mục 5–6 là thiết kế mục tiêu, không phải tính năng đã chạy.
- **Auth:** service hiện là scaffold; credential, registration, token rotation và account lifecycle chưa được triển khai đầy đủ.

## 12. Trình tự triển khai schema sau khi chốt câu hỏi

1. Chốt các quyết định tại mục 10 và cập nhật ERD/version.
2. Thiết kế migration riêng cho Auth, User, Course Content và Learning; migration của User Profile PK cần kế hoạch chuyển dữ liệu nếu schema đã có dữ liệu thật.
3. Tạo bảng catalog/identity và ràng buộc nội service trước; tạo dữ liệu seed ngôn ngữ, level, role và permissions.
4. Tạo course/lesson/content revision và media/placement; xác nhận publish chỉ tham chiếu revision hợp lệ.
5. Tạo activity version/question/option, attempts, answer snapshots và idempotency constraints.
6. Tạo enrollment, progress, streak/review với unique/index theo truy vấn MVP.
7. Kiểm chứng migration từ database trống, migration cập nhật dữ liệu hiện có, FK boundaries, uniqueness và ownership.
