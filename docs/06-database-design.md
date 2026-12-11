# SRS – Chương 6. Database Requirements

**DBMS:** MySQL 8.0 · **Charset:** `utf8mb4` · **Collation:** `utf8mb4_unicode_ci` · **Timezone:** UTC (lưu dạng `DATETIME(6)`)

## 6.1. Danh sách Entity
| Entity | Mô tả | Quan hệ chính |
|--------|-------|---------------|
| `users` | Tài khoản người dùng | 1–N subjects, materials, questions, exams, ai_call_logs |
| `refresh_tokens` | Refresh token (hash) | N–1 users |
| `subjects` | Môn học | N–1 users; 1–N chapters/materials/questions |
| `chapters` | Chương/chủ đề | N–1 subjects; 1–N materials/questions |
| `materials` | Tài liệu học tập | N–1 users/subjects/chapters; 1–N questions |
| `questions` | Câu hỏi | N–1 users/subjects/chapters/materials; 1–N question_options |
| `question_options` | Phương án trả lời | N–1 questions |
| `exams` | Một lượt thi/làm bài | N–1 users/subjects; 1–N exam_questions |
| `exam_questions` | Câu hỏi trong lượt thi + đáp án chọn | N–1 exams/questions/options |
| `ai_call_logs` | Log gọi AI | N–1 users |

## 6.2. Mô tả bảng chi tiết

### 6.2.1. `users`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| email | VARCHAR(255) | NOT NULL, UNIQUE |
| password_hash | VARCHAR(255) | NOT NULL |
| full_name | VARCHAR(150) | NOT NULL |
| role | VARCHAR(20) | NOT NULL DEFAULT 'STUDENT' (STUDENT/TEACHER/ADMIN) |
| status | VARCHAR(20) | NOT NULL DEFAULT 'ACTIVE' (ACTIVE/LOCKED) |
| created_at | DATETIME(6) | NOT NULL |
| updated_at | DATETIME(6) | NOT NULL |

**Index:** `uq_users_email(email)`, `idx_users_role(role)`, `idx_users_status(status)`.

### 6.2.2. `refresh_tokens`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | NOT NULL, FK → users(id) ON DELETE CASCADE |
| token_hash | VARCHAR(255) | NOT NULL, UNIQUE |
| expires_at | DATETIME(6) | NOT NULL |
| revoked | BOOLEAN | NOT NULL DEFAULT FALSE |
| created_at | DATETIME(6) | NOT NULL |

**Index:** `idx_rt_user(user_id)`, `idx_rt_expires(expires_at)`.

### 6.2.3. `subjects`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | NOT NULL, FK → users(id) ON DELETE CASCADE |
| name | VARCHAR(150) | NOT NULL |
| description | TEXT | NULL |
| created_at | DATETIME(6) | NOT NULL |
| updated_at | DATETIME(6) | NOT NULL |

**Unique:** `uq_subject_user_name(user_id, name)`. **Index:** `idx_subject_user(user_id)`.

### 6.2.4. `chapters`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| subject_id | BIGINT | NOT NULL, FK → subjects(id) ON DELETE CASCADE |
| name | VARCHAR(150) | NOT NULL |
| description | TEXT | NULL |
| order_index | INT | NOT NULL DEFAULT 0 |
| created_at | DATETIME(6) | NOT NULL |
| updated_at | DATETIME(6) | NOT NULL |

**Unique:** `uq_chapter_subject_name(subject_id, name)`. **Index:** `idx_chapter_subject(subject_id)`.

### 6.2.5. `materials`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | NOT NULL, FK → users(id) ON DELETE CASCADE |
| subject_id | BIGINT | NOT NULL, FK → subjects(id) ON DELETE CASCADE |
| chapter_id | BIGINT | NULL, FK → chapters(id) ON DELETE SET NULL |
| original_filename | VARCHAR(255) | NOT NULL |
| stored_filename | VARCHAR(255) | NOT NULL, UNIQUE |
| file_type | VARCHAR(100) | NOT NULL (application/pdf, ...docx) |
| file_size | BIGINT | NOT NULL |
| storage_path | VARCHAR(500) | NOT NULL |
| extracted_text | LONGTEXT | NULL |
| status | VARCHAR(20) | NOT NULL DEFAULT 'PROCESSING' (PROCESSING/READY/FAILED) |
| error_message | VARCHAR(500) | NULL |
| created_at | DATETIME(6) | NOT NULL |
| updated_at | DATETIME(6) | NOT NULL |

**Index:** `idx_mat_user(user_id)`, `idx_mat_subject(subject_id)`, `idx_mat_chapter(chapter_id)`, `idx_mat_status(status)`.

### 6.2.6. `questions`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | NOT NULL, FK → users(id) ON DELETE CASCADE |
| subject_id | BIGINT | NOT NULL, FK → subjects(id) ON DELETE CASCADE |
| chapter_id | BIGINT | NULL, FK → chapters(id) ON DELETE SET NULL |
| material_id | BIGINT | NULL, FK → materials(id) ON DELETE SET NULL |
| content | TEXT | NOT NULL |
| explanation | TEXT | NULL |
| difficulty | VARCHAR(10) | NOT NULL (EASY/MEDIUM/HARD) |
| source | VARCHAR(10) | NOT NULL (MANUAL/AI) |
| status | VARCHAR(20) | NOT NULL DEFAULT 'ACTIVE' (ACTIVE/DELETED) |
| created_at | DATETIME(6) | NOT NULL |
| updated_at | DATETIME(6) | NOT NULL |

**Index:** `idx_q_user(user_id)`, `idx_q_subject(subject_id)`, `idx_q_chapter(chapter_id)`, `idx_q_difficulty(difficulty)`, `idx_q_status(status)`.
**Rule:** soft-delete bằng `status=DELETED` để bảo toàn lịch sử thi.

### 6.2.7. `question_options`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| question_id | BIGINT | NOT NULL, FK → questions(id) ON DELETE CASCADE |
| content | TEXT | NOT NULL |
| is_correct | BOOLEAN | NOT NULL DEFAULT FALSE |
| option_order | INT | NOT NULL |

**Index:** `idx_qo_question(question_id)`.
**Rule nghiệp vụ:** mỗi question có ≥ 2 option và **đúng 1** option `is_correct = TRUE` (enforce ở service; có thể bổ sung trigger/kiểm tra).

### 6.2.8. `exams`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | NOT NULL, FK → users(id) ON DELETE CASCADE |
| subject_id | BIGINT | NOT NULL, FK → subjects(id) ON DELETE CASCADE |
| title | VARCHAR(200) | NOT NULL |
| difficulty | VARCHAR(10) | NULL (NULL = trộn) |
| total_questions | INT | NOT NULL |
| duration_minutes | INT | NOT NULL |
| status | VARCHAR(20) | NOT NULL DEFAULT 'IN_PROGRESS' (IN_PROGRESS/SUBMITTED/EXPIRED) |
| score | DECIMAL(4,2) | NULL, CHECK (score BETWEEN 0 AND 10) |
| correct_count | INT | NOT NULL DEFAULT 0 |
| wrong_count | INT | NOT NULL DEFAULT 0 |
| started_at | DATETIME(6) | NOT NULL |
| submitted_at | DATETIME(6) | NULL |
| created_at | DATETIME(6) | NOT NULL |

**Index:** `idx_exam_user(user_id)`, `idx_exam_status(status)`, `idx_exam_subject(subject_id)`, `idx_exam_started(started_at)`.
**Rule:** một exam = một lượt làm bài; hỗ trợ lịch sử do mỗi lượt tạo exam mới.

### 6.2.9. `exam_questions`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| exam_id | BIGINT | NOT NULL, FK → exams(id) ON DELETE CASCADE |
| question_id | BIGINT | NOT NULL, FK → questions(id) ON DELETE RESTRICT |
| question_order | INT | NOT NULL |
| selected_option_id | BIGINT | NULL, FK → question_options(id) ON DELETE SET NULL |
| is_flagged | BOOLEAN | NOT NULL DEFAULT FALSE |
| is_correct | BOOLEAN | NULL |

**Unique:** `uq_exam_question(exam_id, question_id)`. **Index:** `idx_eq_exam(exam_id)`, `idx_eq_question(question_id)`.

### 6.2.10. `ai_call_logs`
| Cột | Kiểu | Ràng buộc |
|-----|------|-----------|
| id | BIGINT | PK, AUTO_INCREMENT |
| user_id | BIGINT | NOT NULL, FK → users(id) ON DELETE CASCADE |
| type | VARCHAR(30) | NOT NULL (GENERATE_QUESTIONS/EXPLAIN_ANSWER/ANALYZE_RESULT) |
| model | VARCHAR(50) | NULL |
| status | VARCHAR(20) | NOT NULL (SUCCESS/ERROR/TIMEOUT/QUOTA_EXCEEDED) |
| latency_ms | INT | NULL |
| prompt_tokens | INT | NULL |
| completion_tokens | INT | NULL |
| error_message | VARCHAR(500) | NULL |
| created_at | DATETIME(6) | NOT NULL |

**Index:** `idx_ai_user(user_id)`, `idx_ai_type(type)`, `idx_ai_created(created_at)`.

## 6.3. Quan hệ giữa các bảng
| Từ | Đến | Kiểu | On Delete |
|----|-----|------|-----------|
| users | subjects | 1–N | CASCADE |
| users | refresh_tokens | 1–N | CASCADE |
| subject | chapters | 1–N | CASCADE |
| subjects | materials | 1–N | CASCADE |
| chapters | materials | 1–N | SET NULL |
| subjects | questions | 1–N | CASCADE |
| chapters | questions | 1–N | SET NULL |
| materials | questions | 1–N | SET NULL |
| questions | question_options | 1–N | CASCADE |
| users | exams | 1–N | CASCADE |
| subjects | exams | 1–N | CASCADE |
| exams | exam_questions | 1–N | CASCADE |
| questions | exam_questions | 1–N | RESTRICT |
| question_options | exam_questions.selected_option_id | 1–N | SET NULL |
| users | ai_call_logs | 1–N | CASCADE |

## 6.4. ERD

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : has
    USERS ||--o{ SUBJECTS : owns
    USERS ||--o{ MATERIALS : owns
    USERS ||--o{ QUESTIONS : owns
    USERS ||--o{ EXAMS : takes
    USERS ||--o{ AI_CALL_LOGS : generates

    SUBJECTS ||--o{ CHAPTERS : contains
    SUBJECTS ||--o{ MATERIALS : groups
    SUBJECTS ||--o{ QUESTIONS : groups
    SUBJECTS ||--o{ EXAMS : for

    CHAPTERS ||--o{ MATERIALS : classifies
    CHAPTERS ||--o{ QUESTIONS : classifies

    MATERIALS ||--o{ QUESTIONS : sources

    QUESTIONS ||--o{ QUESTION_OPTIONS : has
    QUESTIONS ||--o{ EXAM_QUESTIONS : included_in

    EXAMS ||--o{ EXAM_QUESTIONS : contains
    QUESTION_OPTIONS ||--o{ EXAM_QUESTIONS : selected_as

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar role
        varchar status
    }
    SUBJECTS {
        bigint id PK
        bigint user_id FK
        varchar name
        text description
    }
    CHAPTERS {
        bigint id PK
        bigint subject_id FK
        varchar name
        int order_index
    }
    MATERIALS {
        bigint id PK
        bigint user_id FK
        bigint subject_id FK
        bigint chapter_id FK
        varchar original_filename
        varchar stored_filename UK
        longtext extracted_text
        varchar status
    }
    QUESTIONS {
        bigint id PK
        bigint user_id FK
        bigint subject_id FK
        bigint chapter_id FK
        bigint material_id FK
        text content
        varchar difficulty
        varchar source
        varchar status
    }
    QUESTION_OPTIONS {
        bigint id PK
        bigint question_id FK
        text content
        boolean is_correct
        int option_order
    }
    EXAMS {
        bigint id PK
        bigint user_id FK
        bigint subject_id FK
        varchar title
        varchar status
        decimal score
        int correct_count
        int wrong_count
    }
    EXAM_QUESTIONS {
        bigint id PK
        bigint exam_id FK
        bigint question_id FK
        bigint selected_option_id FK
        boolean is_flagged
        boolean is_correct
    }
    AI_CALL_LOGS {
        bigint id PK
        bigint user_id FK
        varchar type
        varchar status
        int latency_ms
    }
    REFRESH_TOKENS {
        bigint id PK
        bigint user_id FK
        varchar token_hash UK
        datetime expires_at
        boolean revoked
    }
```

## 6.5. Quy tắc toàn vẹn dữ liệu
1. `score` NULL khi `IN_PROGRESS`; có giá trị khi `SUBMITTED`/`EXPIRED`, trong [0,10].
2. `selected_option_id` (nếu có) phải thuộc đúng `question_id` của dòng `exam_questions` — validate ở service trước khi lưu.
3. Không chấm/không sửa khi exam đã `SUBMITTED` (dùng update có điều kiện `status='IN_PROGRESS'`).
4. Câu hỏi AI chỉ được persist sau khi qua validate + duyệt.
5. Soft-delete câu hỏi khi đã tham gia exam đã nộp; `exam_questions` tham chiếu RESTRICT để không mất lịch sử.
6. `extracted_text` có thể lớn; cân nhắc `LONGTEXT` và không select trong endpoint list (chỉ lấy khi cần AI).

## 6.6. Migration & Indexing
- Khuyến nghị dùng **Flyway**: `V1__init_schema.sql`, `V2__seed_admin.sql`.
- Ở dev có thể dùng `spring.jpa.hibernate.ddl-auto=update`; **production dùng `validate` + Flyway**.
- Index bắt buộc cho các cột lọc/phân trang. Xem xét composite index `(subject_id, difficulty, status)` cho truy vấn chọn câu tạo đề.
