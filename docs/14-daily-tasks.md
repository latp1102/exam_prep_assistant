# 14. Daily Task Breakdown – Ngày 1 đến Ngày 20

> Tài liệu này chia nhỏ toàn bộ 20 ngày thành task có thể kiểm tra được.
> Quy ước ID: `T-D<ngày>-<số>` (ví dụ `T-D07-02` = task số 2 của Ngày 7).
> Story liên kết tới [12-product-backlog.md](12-product-backlog.md); yêu cầu liên kết tới [03-functional-requirements.md](03-functional-requirements.md) và [08-acceptance-criteria.md](08-acceptance-criteria.md).
> Trạng thái khởi tạo: `To Do`. Ưu tiên: `Critical` > `High` > `Medium` > `Low`. Estimate theo giờ, tổng mỗi ngày 6–8h.

## Quy ước chung cho mọi ngày

| Quy ước | Nội dung |
|---------|----------|
| Nhánh Git | `feature/<story-id>-<slug>`, `fix/<slug>`; merge vào `develop` cuối ngày |
| Commit | Conventional Commits: `feat|fix|test|docs|chore|refactor(scope): message` |
| Daily log | Ghi `daily-log.md`: Hôm qua / Hôm nay / Blocker |
| Định nghĩa xong task | Code chạy + test liên quan pass + cập nhật tài liệu/board |
| Kiểm thử | Không dồn cuối dự án; mỗi ngày chạy test liên quan + `./gradlew test` |

---

## Sprint 1 – Foundation & Core Backend (Ngày 1–5)

### Ngày 1 – Phân tích, SRS, Backlog, Repository, Git Flow

**Mục tiêu:** Chốt phạm vi MVP, hoàn thiện bộ tài liệu nền, khởi tạo repository và quy trình Git.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D01-01 | Chốt MVP & scope | Rà yêu cầu, chốt In/Out of scope, MoSCoW | Critical | 1.5 | — | `01-project-overview.md`, `02-srs.md` | MVP có danh sách chức năng rõ, có out-of-scope | To Do |
| T-D01-02 | Hoàn thiện SRS chương 3–8 | Đặc tả FR/NFR/interface/DB/AI/AC | Critical | 2.5 | T-D01-01 | `03`..`08` docs | Mỗi FR có ID + AC kiểm thử được | To Do |
| T-D01-03 | Product Backlog & Sprint Plan | Epic, User Story, SP, sprint backlog | High | 1.5 | T-D01-01 | `12`, `13` docs | 40 US, 82 SP, map 4 sprint | To Do |
| T-D01-04 | Khởi tạo repository & Git Flow | Tạo repo, `.gitignore`, nhánh `main/develop`, README | High | 1 | — | Repo + `.gitignore` | Không track `.env`/build; 2 nhánh tồn tại | To Do |
| T-D01-05 | CI skeleton | Workflow build Gradle (`./gradlew build`) | Medium | 0.5 | T-D01-04 | `.github/workflows/ci.yml` | Workflow chạy trên push/PR | To Do |
| T-D01-06 | Board quản lý task | Tạo cột To Do/In Progress/In Review/Done | Low | 0.5 | T-D01-03 | GitHub Projects/Trello | Import được task ID từ tài liệu | To Do |

**Thứ tự thực hiện:** T-D01-01 → T-D01-02 → T-D01-03 → T-D01-04 → T-D01-05 → T-D01-06.
**Ước lượng:** 7.5h. **Kết quả cần đạt:** Bộ tài liệu nền + repo + board sẵn sàng.

**Checklist nghiệm thu:**
- [ ] SRS chương 1–8 và Use Case còn thiếu đã có hoặc có kế hoạch.
- [ ] 100% FR có ID duy nhất và AC.
- [ ] Repo không chứa secret; nhánh `develop` tạo từ `main`.
- [ ] CI chạy lần đầu (có thể fail do chưa có code – chấp nhận).

**Git commit dự kiến:** `docs: add SRS chapters 1-8 and product backlog`, `chore: init repository and git flow`.
**Rủi ro:** Sa vào viết tài liệu quá mức → giới hạn 1 ngày; scope creep → bám MoSCoW.

---

### Ngày 2 – Kiến trúc, ERD, Database, Spring Boot Skeleton

**Mục tiêu:** Có kiến trúc, ERD, schema DB và ứng dụng Spring Boot khởi động kết nối MySQL.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D02-01 | Kiến trúc hệ thống | Layered architecture, package structure, deployment | High | 1 | T-D01 | `10-system-architecture.md` | Có sơ đồ + trách nhiệm từng module | To Do |
| T-D02-02 | ERD & DB design | 10 bảng, PK/FK/unique/index | Critical | 1.5 | T-D01-02 | `06-database-design.md` | ERD khớp mô tả bảng | To Do |
| T-D02-03 | Flyway migration V1 | Script tạo schema + index | Critical | 1.5 | T-D02-02 | `db/migration/V1__init.sql` | Chạy migration tạo đủ bảng | To Do |
| T-D02-04 | Spring Boot skeleton | Gradle, package nền, `application.yml` mẫu | Critical | 1.5 | T-D02-01 | App chạy được | `/actuator/health` = UP | To Do |
| T-D02-05 | Kết nối MySQL & Docker local | `docker-compose.local.yml` MySQL 8 | High | 1 | T-D02-04 | DB local chạy | App kết nối DB, migration chạy | To Do |

**Thứ tự:** T-D02-01 → T-D02-02 → T-D02-03 → T-D02-04 → T-D02-05.
**Ước lượng:** 6.5h. **Kết quả:** Nền tảng backend + DB chạy.

**Checklist nghiệm thu:**
- [ ] `docker compose up db` OK; app start không lỗi.
- [ ] Flyway tạo đủ 10 bảng, đúng FK/unique/index.
- [ ] File cấu hình không chứa mật khẩu thật (dùng env).

**Git commit dự kiến:** `docs: add architecture and ERD`, `feat(db): add flyway init migration`, `chore: bootstrap spring boot project`.
**Rủi ro:** Phiên bản dependency lệch (JWT/PDFBox) → chốt version ngay; MySQL timezone → đặt `serverTimezone`.

---

### Ngày 3 – Entity, Repository, DTO, Exception, Đăng ký

**Mục tiêu:** Có tầng persistence + DTO + xử lý lỗi thống nhất và API đăng ký.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D03-01 | Entity JPA | 10 entity + quan hệ + enum | Critical | 2 | T-D02-03 | `entity/*` | Mapping chạy, `ddl-auto=validate` pass | To Do |
| T-D03-02 | Repository | JpaRepository + query cần thiết | Critical | 1.5 | T-D03-01 | `repository/*` | Query compile, có method lọc theo user | To Do |
| T-D03-03 | DTO & validation | Request/Response DTO + Bean Validation | High | 1 | T-D03-01 | `dto/*` | DTO không lộ entity, validate email/password | To Do |
| T-D03-04 | Global Exception Handler & ErrorResponse | Chuẩn lỗi thống nhất | High | 1 | T-D03-03 | `exception/*` | Trả JSON `{status,message,details,timestamp}` | To Do |
| T-D03-05 | API đăng ký | Service + controller register, hash BCrypt | Critical | 1.5 | T-D03-04 | `POST /api/v1/auth/register` | 201; email trùng 409; password hash | To Do |

**Thứ tự:** T-D03-01 → T-D03-02 → T-D03-03 → T-D03-04 → T-D03-05.
**Ước lượng:** 7h. **Kết quả:** Đăng ký hoạt động, lỗi chuẩn hoá.

**Checklist nghiệm thu:**
- [ ] Register trả 201, email trùng 409, mật khẩu yếu 400.
- [ ] Không log mật khẩu; password lưu dạng BCrypt.
- [ ] Unit test register service pass.

**Git commit dự kiến:** `feat(entity): add jpa entities and repositories`, `feat(auth): add register endpoint`.
**Rủi ro:** Quan hệ vòng (circular) khi serialize → dùng DTO, không trả entity trực tiếp.

---

### Ngày 4 – Login/JWT/Security + Khởi tạo React

**Mục tiêu:** Xác thực JWT hoạt động end-to-end; frontend khởi tạo gọi được login.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D04-01 | Security filter chain | Cấu hình stateless, permit auth, JWT filter | Critical | 1.5 | T-D03-05 | `config/SecurityConfig` | Endpoint protected trả 401 khi thiếu token | To Do |
| T-D04-02 | Login + phát JWT | Access token (+ refresh), UserDetailsService | Critical | 2 | T-D04-01 | `POST /auth/login` | 200 + token; sai mật khẩu 401 | To Do |
| T-D04-03 | Refresh & Logout | Rotate refresh token, thu hồi | High | 1 | T-D04-02 | `/auth/refresh`, `/auth/logout` | Token cũ không dùng lại được | To Do |
| T-D04-04 | Hồ sơ cá nhân | Xem/cập nhật profile, đổi mật khẩu | Medium | 1 | T-D04-02 | `/users/me` | Đổi mật khẩu yêu cầu mật khẩu cũ | To Do |
| T-D04-05 | Test auth | Unit + MockMvc auth | High | 0.5 | T-D04-03 | Test auth | Login/refresh/401 pass | To Do |
| T-D04-06 | Khởi tạo React | Vite + TS + Router + Tailwind + Axios | High | 1.5 | T-D02-04 | `frontend/` | App chạy; login gọi API thật, lưu token | To Do |

**Thứ tự:** T-D04-01 → T-D04-02 → T-D04-03 → T-D04-04 → T-D04-05 → T-D04-06.
**Ước lượng:** 7.5h. **Kết quả:** Đăng nhập thật + React gọi được API.

**Checklist nghiệm thu:**
- [ ] Token hết hạn/không hợp lệ bị từ chối.
- [ ] Refresh token rotate, logout thu hồi.
- [ ] React login thành công chuyển dashboard.

**Git commit dự kiến:** `feat(auth): add jwt login/refresh/logout`, `feat(fe): init react app and auth flow`.
**Rủi ro:** Sai secret/expiry; CORS chặn FE → cấu hình CORS đúng.

---

### Ngày 5 – Subject & Chapter CRUD, Test, Sprint Review

**Mục tiêu:** CRUD môn học/chương có cách ly dữ liệu; kết thúc Sprint 1.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D05-01 | Subject CRUD | Create/list/get/update/delete + phân trang | Critical | 2 | T-D04-02 | `/subjects` API | Chỉ thấy dữ liệu của mình; trùng tên 409 | To Do |
| T-D05-02 | Chapter CRUD | CRUD trong subject, `order_index` | High | 1.5 | T-D05-01 | `/chapters` API | Thuộc đúng subject của user | To Do |
| T-D05-03 | Search & filter | Tìm subject theo tên; lọc chapter | Medium | 0.5 | T-D05-01 | Query search | Kết quả đúng, có phân trang | To Do |
| T-D05-04 | Test IDOR + API | Test truy cập chéo user | Critical | 1 | T-D05-01 | Test IDOR | Truy cập chéo trả 404/403 | To Do |
| T-D05-05 | UI subject/chapter | Màn hình danh sách + form | High | 1.5 | T-D04-06 | Trang subjects | CRUD qua UI gọi API thật | To Do |
| T-D05-06 | Sprint Review & Retro | Demo, đối chiếu AC, ghi retro | High | 1 | Tất cả S1 | Ghi chú review/retro | Sprint Goal đánh giá rõ | To Do |

**Thứ tự:** T-D05-01 → T-D05-02 → T-D05-03 → T-D05-04 → T-D05-05 → T-D05-06.
**Ước lượng:** 7.5h. **Kết quả:** Mốc M1 – Backend foundation đạt.

**Checklist nghiệm thu:**
- [ ] Auth + Subject/Chapter pass Postman.
- [ ] IDOR âm tính.
- [ ] CI xanh; demo S1 chạy.

**Git commit dự kiến:** `feat(subject): add subject and chapter crud`, `test: add idor tests`.
**Rủi ro:** Quên kiểm tra ownership ở update/delete → dùng chung hàm `assertOwner`.

---

## Sprint 2 – Learning Management & AI (Ngày 6–10)

### Ngày 6 – Upload tài liệu, Validate, Lưu trữ

**Mục tiêu:** Upload PDF/DOCX an toàn, lưu file + metadata.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D06-01 | API upload | Multipart upload, gắn subject/chapter | Critical | 2 | S1 | `POST /materials/upload` | 201 + metadata; gắn đúng subject | To Do |
| T-D06-02 | Validate file | Kiểm tra MIME, đuôi, magic bytes, ≤20MB | Critical | 1.5 | T-D06-01 | Validator | Sai loại 415; quá lớn 413 | To Do |
| T-D06-03 | Lưu trữ an toàn | Tên UUID, thư mục theo user, chống path traversal | Critical | 1 | T-D06-01 | Storage service | Không ghi đè/không thoát thư mục | To Do |
| T-D06-04 | List/Delete material | Danh sách + xoá file & metadata | Medium | 1 | T-D06-01 | `/materials` | Chỉ của user; xoá sạch file | To Do |
| T-D06-05 | UI upload | Form upload + danh sách | High | 1.5 | T-D04-06 | Trang materials | Upload thật, hiện trạng thái | To Do |

**Thứ tự:** T-D06-01 → T-D06-02 → T-D06-03 → T-D06-04 → T-D06-05.
**Ước lượng:** 7h. **Kết quả:** Tài liệu vào hệ thống an toàn.

**Checklist nghiệm thu:**
- [ ] Upload PDF/DOCX hợp lệ 201; file giả mạo đổi đuôi bị chặn.
- [ ] Không lộ đường dẫn thật; không path traversal.
- [ ] Xoá material xoá cả file vật lý.

**Git commit dự kiến:** `feat(material): add secure upload and storage`.
**Rủi ro:** File zip bomb/PDF độc hại → giới hạn dung lượng + xử lý exception.

---

### Ngày 7 – Trích xuất văn bản PDF/DOCX

**Mục tiêu:** Đọc nội dung tài liệu, cập nhật trạng thái READY/FAILED.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D07-01 | Extract PDF | PDFBox đọc text | Critical | 1.5 | T-D06-03 | `PdfExtractor` | PDF text trả nội dung | To Do |
| T-D07-02 | Extract DOCX | POI đọc paragraph/table | High | 1.5 | T-D07-01 | `DocxExtractor` | DOCX trả nội dung | To Do |
| T-D07-03 | Xử lý tài liệu lỗi/rỗng | Scan PDF không text, file hỏng | High | 1 | T-D07-01 | Error handling | Status FAILED + message, không crash | To Do |
| T-D07-04 | Cập nhật status & lưu text | PROCESSING→READY/FAILED | Critical | 1 | T-D07-01 | Cập nhật DB | Text lưu đúng, trạng thái chính xác | To Do |
| T-D07-05 | UI trạng thái & lỗi | Hiển thị PROCESSING/READY/FAILED | Medium | 1 | T-D06-05 | UI material | Người dùng thấy lỗi rõ ràng | To Do |

**Thứ tự:** T-D07-01 → T-D07-02 → T-D07-03 → T-D07-04 → T-D07-05.
**Ước lượng:** 6h. **Kết quả:** Trích xuất text ổn định.

**Checklist nghiệm thu:**
- [ ] PDF/DOCX có text → READY có `extracted_text`.
- [ ] PDF scan → FAILED có thông báo.
- [ ] File hỏng không làm sập request.

**Git commit dự kiến:** `feat(material): add pdf/docx text extraction`.
**Rủi ro:** PDF mã hoá/encoding lỗi → bắt `Exception` riêng, log rõ.

---

### Ngày 8 – Ngân hàng câu hỏi (CRUD, đáp án, lọc)

**Mục tiêu:** Quản lý câu hỏi + phương án, ràng buộc đúng 1 đáp án.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D08-01 | Entity & DTO question | Question + 4 options DTO | Critical | 1 | T-D03-01 | DTO question | Map đúng, validate độ dài | To Do |
| T-D08-02 | CRUD câu hỏi | Create/update/delete (soft delete) | Critical | 2 | T-D08-01 | `/questions` | Owner-only; xoá mềm | To Do |
| T-D08-03 | Ràng buộc đáp án | ≥2 options, đúng 1 correct | Critical | 1 | T-D08-02 | Validator | Sai → 400, không lưu | To Do |
| T-D08-04 | Filter/search | Theo subject/chapter/difficulty/keyword | Medium | 1 | T-D08-02 | Query + phân trang | Lọc/tìm đúng | To Do |
| T-D08-05 | Chi tiết câu hỏi | GET detail kèm options | Medium | 0.5 | T-D08-02 | `/questions/{id}` | Trả đủ options | To Do |
| T-D08-06 | UI ngân hàng câu hỏi | Danh sách + form + lọc | High | 2 | T-D06-05 | Trang questions | CRUD/filter qua UI | To Do |

**Thứ tự:** T-D08-01 → T-D08-02 → T-D08-03 → T-D08-04 → T-D08-05 → T-D08-06.
**Ước lượng:** 7.5h. **Kết quả:** Question Bank dùng được.

**Checklist nghiệm thu:**
- [ ] Không thể tạo câu 0/2 đáp án đúng.
- [ ] Câu hỏi chỉ thuộc user hiện tại.
- [ ] Lọc kết hợp subject+chapter+difficulty đúng.

**Git commit dự kiến:** `feat(question): add question bank crud with answer constraint`.
**Rủi ro:** Cập nhật options gây mất đáp án cũ → dùng transaction replace an toàn.

---

### Ngày 9 – Tích hợp AI: Client, Prompt, JSON Schema, Parse/Retry

**Mục tiêu:** Có AI client độc lập provider, sinh câu hỏi trả JSON hợp lệ.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D09-01 | AiClient abstraction | Interface + impl Gemini (adapter OpenAI) | Critical | 1.5 | T-D07-04 | `integration/ai` | Đổi provider không sửa service | To Do |
| T-D09-02 | Thiết kế prompt | System + user prompt sinh câu hỏi | Critical | 1 | T-D09-01 | Prompt template | Prompt yêu cầu JSON đúng schema | To Do |
| T-D09-03 | JSON Schema & parser | Parse + validate structured output | Critical | 1.5 | T-D09-02 | Validator | JSON sai → lỗi rõ, không lưu | To Do |
| T-D09-04 | Timeout & retry | Timeout, retry có backoff | High | 1 | T-D09-01 | Retry policy | Timeout → 503 có kiểm soát | To Do |
| T-D09-05 | API generate (preview) | Trả preview, **không ghi DB** | Critical | 1.5 | T-D09-03 | `/ai/questions/generate` | Preview đúng schema, DB không đổi | To Do |

**Thứ tự:** T-D09-01 → T-D09-02 → T-D09-03 → T-D09-04 → T-D09-05.
**Ước lượng:** 6.5h. **Kết quả:** Sinh câu hỏi preview được.

**Checklist nghiệm thu:**
- [ ] API key đọc từ env, không hard-code.
- [ ] JSON sai/thiếu trường bị loại kèm lý do.
- [ ] Generate không tạo bản ghi trong `questions`.

**Git commit dự kiến:** `feat(ai): add ai client, prompt and json validation`.
**Rủi ro:** AI trả Markdown bọc JSON → parser trích code block; quota → retry/fallback.

---

### Ngày 10 – Duyệt câu hỏi AI, Persist, Rate Limit, Sprint Review

**Mục tiêu:** Người dùng duyệt câu hỏi trước khi lưu; kết thúc Sprint 2.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D10-01 | API approve | Chỉ lưu câu được chọn (all-or-nothing) | Critical | 1.5 | T-D09-05 | `/ai/questions/approve` | Batch lỗi rollback toàn bộ | To Do |
| T-D10-02 | Persist source=AI | Lưu câu + options, gắn material/chapter | Critical | 1 | T-D10-01 | Lưu DB đúng | Source=AI, đúng material | To Do |
| T-D10-03 | Rate limit & ai_call_logs | Đếm lượt gọi, log trạng thái | High | 1 | T-D09-04 | Log + giới hạn | Vượt hạn 429; log đủ | To Do |
| T-D10-04 | Test AI | Test schema, approve rollback, timeout | High | 1 | T-D10-02 | Test AI | Các case pass | To Do |
| T-D10-05 | UI preview & duyệt | Chọn/bỏ câu, sửa trước khi lưu | High | 2 | T-D08-06 | Trang AI generate | Duyệt đúng số câu đã chọn | To Do |
| T-D10-06 | Sprint Review & Retro | Demo luồng AI, đo chất lượng | High | 1 | Tất cả S2 | Ghi chú review/retro | Mốc M2 đạt | To Do |

**Thứ tự:** T-D10-01 → T-D10-02 → T-D10-03 → T-D10-04 → T-D10-05 → T-D10-06.
**Ước lượng:** 7.5h. **Kết quả:** Mốc M2 – AI loop hoàn chỉnh.

**Checklist nghiệm thu:**
- [ ] Preview không ghi DB; approve mới ghi.
- [ ] Bỏ 1 câu → DB đúng số còn lại.
- [ ] Vượt rate limit trả 429, có log.

**Git commit dự kiến:** `feat(ai): add human review and approve flow`, `test: add ai validation tests`.
**Rủi ro:** Duyệt trùng khi submit lặp → idempotency key; prompt injection → giới hạn context.

---

## Sprint 3 – Examination & Analytics (Ngày 11–15)

### Ngày 11 – Exam Schema, Tạo đề, Ẩn đáp án

**Mục tiêu:** Tạo bài thi từ ngân hàng câu hỏi, không lộ đáp án.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D11-01 | Entity Exam/ExamQuestion | Schema bài thi + câu trong đề | Critical | 1 | S2 | `Exam`, `ExamQuestion` | Mapping đúng, FK hợp lệ | To Do |
| T-D11-02 | Chọn câu theo cấu hình | Lọc theo subject/chapter/difficulty | Critical | 1.5 | T-D11-01 | Generator | Chọn đúng số lượng/độ khó | To Do |
| T-D11-03 | API tạo exam | Tạo đề, giới hạn thời gian | Critical | 1.5 | T-D11-02 | `POST /exams` | Trả exam không kèm đáp án | To Do |
| T-D11-04 | Không đủ câu | Xử lý khi thiếu câu | High | 0.5 | T-D11-02 | Lỗi 422 | Không tạo đề rỗng/sai | To Do |
| T-D11-05 | Test tạo đề | Test số câu, ẩn đáp án | High | 1 | T-D11-03 | Test exam | Response không chứa `isCorrect` | To Do |

**Thứ tự:** T-D11-01 → T-D11-02 → T-D11-03 → T-D11-04 → T-D11-05.
**Ước lượng:** 5.5h (+buffer). **Kết quả:** Tạo đề đúng, an toàn.

**Checklist nghiệm thu:**
- [ ] Response tạo đề không lộ đáp án.
- [ ] Không đủ câu trả 422.
- [ ] Câu trong đề thuộc user hiện tại.

**Git commit dự kiến:** `feat(exam): add exam creation with answer hiding`.
**Rủi ro:** Lộ đáp án qua DTO → dùng DTO riêng cho thi.

---

### Ngày 12 – Làm bài: Lấy câu, Lưu đáp án, Đánh dấu

**Mục tiêu:** Người dùng làm bài, lưu/khôi phục trạng thái, đánh dấu câu.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D12-01 | API lấy câu thi | Trả câu + options, ẩn đáp án | Critical | 1 | T-D11-03 | `GET /exams/{id}` | Không lộ `isCorrect` | To Do |
| T-D12-02 | Lưu câu trả lời | Lưu/khôi phục đáp án đã chọn | Critical | 1.5 | T-D12-01 | `PUT /exams/{id}/answers` | Lưu đúng, khôi phục khi reload | To Do |
| T-D12-03 | Đánh dấu câu | Flag câu cần xem lại | Medium | 0.5 | T-D12-01 | Flag state | Flag lưu/đọc đúng | To Do |
| T-D12-04 | Kiểm soát trạng thái | Chặn sửa khi đã nộp/hết hạn | Critical | 1 | T-D12-02 | State machine | Sau nộp trả 409 | To Do |
| T-D12-05 | UI làm bài | Chuyển câu, đồng hồ, flag | High | 2 | T-D12-02 | Trang exam | Điều hướng + lưu đáp án qua UI | To Do |

**Thứ tự:** T-D12-01 → T-D12-02 → T-D12-03 → T-D12-04 → T-D12-05.
**Ước lượng:** 6h. **Kết quả:** Làm bài + khôi phục trạng thái.

**Checklist nghiệm thu:**
- [ ] Reload giữ đáp án đã chọn.
- [ ] Cờ đánh dấu đúng.
- [ ] Không sửa được bài đã nộp.

**Git commit dự kiến:** `feat(exam): add answering and flagging state`.
**Rủi ro:** Mất đáp án khi mạng lỗi → lưu tạm client + retry.

---

### Ngày 13 – Nộp bài, Chấm điểm, Idempotency

**Mục tiêu:** Chấm điểm chính xác, nộp lặp chỉ tạo 1 kết quả, khoá sau nộp.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D13-01 | API submit | Nộp bài, tính điểm | Critical | 1.5 | T-D12-02 | `POST /exams/{id}/submit` | Điểm đúng công thức | To Do |
| T-D13-02 | Công thức chấm | `round(correct/total*100, 2)` | Critical | 1 | T-D13-01 | Grading | Khớp test case | To Do |
| T-D13-03 | Idempotency | Chống nộp lặp | Critical | 1 | T-D13-01 | Idempotency key/lock | 2 request → 1 kết quả | To Do |
| T-D13-04 | Khoá sau nộp | Bất biến kết quả | Critical | 0.5 | T-D13-01 | Immutability | Sửa sau nộp trả 409 | To Do |
| T-D13-05 | Hết hạn & test | Tự khoá khi hết giờ | High | 1 | T-D13-01 | Expiry logic | Hết giờ không nộp được | To Do |
| T-D13-06 | UI nộp & kết quả | Nộp, hiển thị điểm | High | 1.5 | T-D12-05 | Trang result | Hiện điểm + đúng sai | To Do |

**Thứ tự:** T-D13-01 → T-D13-02 → T-D13-03 → T-D13-04 → T-D13-05 → T-D13-06.
**Ước lượng:** 6.5h. **Kết quả:** Chấm điểm tin cậy.

**Checklist nghiệm thu:**
- [ ] Điểm đúng cho các bộ đáp án mẫu.
- [ ] Submit 2 lần đồng thời → 1 kết quả.
- [ ] Không sửa/gửi lại sau nộp.

**Git commit dự kiến:** `feat(exam): add idempotent submission and grading`.
**Rủi ro:** Race condition → unique constraint + transaction + pessimistic/optimistic lock.

---

### Ngày 14 – Lịch sử thi & Thống kê theo môn/chương

**Mục tiêu:** Xem lịch sử và thống kê kết quả.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D14-01 | Lịch sử thi | Danh sách bài đã làm, phân trang | High | 1 | T-D13-01 | `/exams/history` | Mới nhất trước, chỉ của user | To Do |
| T-D14-02 | Chi tiết lần thi | Xem điểm, đáp án, thời gian | Medium | 1 | T-D14-01 | `/exams/{id}/result` | Trả chi tiết đúng | To Do |
| T-D14-03 | Thống kê môn/chương | Tỷ lệ đúng/sai theo subject/chapter | High | 1.5 | T-D13-01 | `/analytics/*` | Số liệu khớp dữ liệu | To Do |
| T-D14-04 | Tối ưu query | Tránh N+1 | Medium | 0.5 | T-D14-03 | Query tối ưu | Số query hợp lý | To Do |
| T-D14-05 | UI lịch sử | Bảng lịch sử + chi tiết | High | 1.5 | T-D13-06 | Trang history | Hiển thị đúng | To Do |

**Thứ tự:** T-D14-01 → T-D14-02 → T-D14-03 → T-D14-04 → T-D14-05.
**Ước lượng:** 5.5h. **Kết quả:** Lịch sử + thống kê.

**Checklist nghiệm thu:**
- [ ] Lịch sử chỉ của user hiện tại.
- [ ] Tỷ lệ đúng/sai khớp tính tay.
- [ ] Phân trang hoạt động.

**Git commit dự kiến:** `feat(analytics): add exam history and subject statistics`.
**Rủi ro:** Số liệu lệch do câu bị xoá mềm → tính theo snapshot trong exam_questions.

---

### Ngày 15 – Tiến bộ, Chủ đề yếu, AI giải thích, Sprint Review

**Mục tiêu:** Dashboard insight + AI giải thích có căn cứ; kết thúc Sprint 3.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D15-01 | Tiến bộ theo thời gian | Chuỗi điểm theo ngày | High | 1 | T-D14-03 | Chart data | Chuỗi đúng, rỗng không lỗi | To Do |
| T-D15-02 | Chủ đề yếu | Ngưỡng <60% + đủ mẫu | High | 1 | T-D14-03 | Weak topics | Chỉ báo chủ đề đủ dữ liệu | To Do |
| T-D15-03 | Dashboard tổng hợp | Cards + chart + gợi ý | High | 1.5 | T-D15-01 | `/analytics/dashboard` | Đủ chỉ số, rỗng không crash | To Do |
| T-D15-04 | AI giải thích đáp án | Giải thích đúng/sai, grounded | High | 1.5 | T-D13-01 | `/ai/explain` | Không bịa ngoài context | To Do |
| T-D15-05 | AI gợi ý ôn tập | Đề xuất chủ đề/câu luyện | Medium | 1 | T-D15-02 | `/ai/analyze` | Chỉ tham chiếu chapter tồn tại | To Do |
| T-D15-06 | UI dashboard + explain | Render dashboard, nút giải thích | High | 1.5 | T-D14-05 | Trang dashboard | Hiển thị đúng | To Do |
| T-D15-07 | Regression + Review | Test toàn nghiệp vụ, retro | Critical | 1 | Tất cả S3 | Test report S3 | Mốc M3 đạt | To Do |

**Thứ tự:** T-D15-01 → T-D15-02 → T-D15-03 → T-D15-04 → T-D15-05 → T-D15-06 → T-D15-07.
**Ước lượng:** 8h. **Kết quả:** Mốc M3 – Core business complete.

**Checklist nghiệm thu:**
- [ ] Thi → chấm → analytics → explain chạy trọn.
- [ ] AI giải thích nêu căn cứ, có cờ grounded.
- [ ] Dashboard dữ liệu rỗng không lỗi.

**Git commit dự kiến:** `feat(analytics): add progress and weak topics`, `feat(ai): add grounded answer explanation`.
**Rủi ro:** AI giải thích sai → ép trả `grounded=false` khi thiếu context; query nặng → cache nhẹ.

---

## Sprint 4 – Integration, Hardening & Release (Ngày 16–20)

### Ngày 16 – Hoàn thiện Frontend

**Mục tiêu:** UI đồng bộ toàn hệ thống, route guard, trạng thái loading/error.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D16-01 | Layout & route guard | Bảo vệ route theo đăng nhập | High | 1.5 | S3 | Layout + guard | Chưa đăng nhập bị chuyển login | To Do |
| T-D16-02 | Error/loading states | Xử lý lỗi & trạng thái tải | High | 1.5 | T-D16-01 | Component chung | Mọi trang có loading/error | To Do |
| T-D16-03 | Responsive & UX | Điều chỉnh layout | Low | 1.5 | T-D16-01 | Responsive | Không vỡ layout ≥1280px | To Do |
| T-D16-04 | Đồng bộ Axios/interceptor | Gắn token, xử lý 401 | High | 1 | T-D16-01 | API layer | 401 tự logout/refresh | To Do |

**Thứ tự:** T-D16-01 → T-D16-04 → T-D16-02 → T-D16-03.
**Ước lượng:** 5.5h. **Kết quả:** FE hoàn thiện.

**Checklist nghiệm thu:**
- [ ] Route bảo vệ đúng.
- [ ] Token hết hạn xử lý mượt.
- [ ] Không lỗi console nghiêm trọng.

**Git commit dự kiến:** `feat(fe): finalize layout, guards and error states`.
**Rủi ro:** Gọi API sai endpoint → đối chiếu `11-api-specification.md`.

---

### Ngày 17 – Kiểm thử chức năng, API, Auth/Authorization

**Mục tiêu:** Bộ test chức năng + bảo mật, sửa lỗi phát hiện.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D17-01 | Functional test | Kiểm thử toàn bộ luồng chính | Critical | 2 | S3 | Test report v1 | Luồng chính pass | To Do |
| T-D17-02 | API test | Postman/Newman collection | High | 1.5 | T-D17-01 | Collection | Collection chạy pass | To Do |
| T-D17-03 | Auth/Authorization test | IDOR, thiếu quyền, token sai | Critical | 1.5 | T-D17-01 | Test bảo mật | Không truy cập chéo dữ liệu | To Do |
| T-D17-04 | Sửa lỗi phát hiện | Fix bug Critical/High | Critical | 2 | T-D17-01..03 | Bug fixed | Không còn bug Critical | To Do |

**Thứ tự:** T-D17-01 → T-D17-02 → T-D17-03 → T-D17-04.
**Ước lượng:** 7h. **Kết quả:** Test report v1, bug Critical = 0.

**Checklist nghiệm thu:**
- [ ] Postman collection pass 100% case chính.
- [ ] IDOR âm tính trên mọi resource.
- [ ] Bug Critical/High đã đóng.

**Git commit dự kiến:** `test: add api and authorization test suites`, `fix: resolve critical bugs from testing`.
**Rủi ro:** Phát hiện lỗi kiến trúc muộn → chỉ sửa trong scope, ghi nợ kỹ thuật.

---

### Ngày 18 – Integration/E2E, Upload, AI Validation, Grading

**Mục tiêu:** Test tích hợp/E2E các luồng rủi ro cao.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D18-01 | E2E luồng học | Register→subject→material→AI→exam→result | Critical | 2 | T-D17-04 | E2E test | Luồng chạy trọn | To Do |
| T-D18-02 | File upload test | Sai loại, quá lớn, hỏng | High | 1 | T-D17-01 | Test upload | Phản hồi đúng mã lỗi | To Do |
| T-D18-03 | AI validation test | JSON sai/thiếu, timeout, quota | High | 1.5 | T-D17-01 | Test AI | Không lưu dữ liệu sai | To Do |
| T-D18-04 | Grading test | Công thức, submit lặp | Critical | 1.5 | T-D17-01 | Test grading | Điểm đúng, 1 kết quả | To Do |
| T-D18-05 | Sửa lỗi & test report v2 | Fix bug, tổng hợp report | High | 1.5 | T-D18-01..04 | Test report v2 | Bug Critical = 0 | To Do |

**Thứ tự:** T-D18-01 → T-D18-02 → T-D18-03 → T-D18-04 → T-D18-05.
**Ước lượng:** 7.5h. **Kết quả:** Test report v2.

**Checklist nghiệm thu:**
- [ ] E2E trọn vòng lặp ở môi trường local.
- [ ] Câu AI sai cấu trúc không vào DB.
- [ ] Submit lặp chỉ 1 kết quả.

**Git commit dự kiến:** `test: add e2e and integration suites`, `fix: resolve integration defects`.
**Rủi ro:** E2E flaky do thời gian/AI chậm → mock AI trong test, timeout hợp lý.

---

### Ngày 19 – Docker, Compose, Nginx

**Mục tiêu:** Hệ thống chạy bằng Docker Compose, có Nginx reverse proxy.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D19-01 | Backend Dockerfile | Multi-stage build Java 17 | Critical | 1 | S3 | `Dockerfile` | Image build & chạy | To Do |
| T-D19-02 | Frontend Dockerfile | Build Vite + serve static | Critical | 1 | T-D16 | `frontend/Dockerfile` | Image build & serve | To Do |
| T-D19-03 | docker-compose + Nginx | db + api + web + nginx, volume | Critical | 2 | T-D19-01/02 | `docker-compose.yml`, `nginx.conf` | `docker compose up` chạy full | To Do |
| T-D19-04 | Container smoke test | Health check, kết nối, migration | High | 1 | T-D19-03 | Smoke test | Tất cả service healthy | To Do |
| T-D19-05 | README & API docs | Hướng dẫn chạy, biến môi trường | High | 1.5 | T-D19-03 | `README.md` | Người khác chạy được từ clone | To Do |

**Thứ tự:** T-D19-01 → T-D19-02 → T-D19-03 → T-D19-04 → T-D19-05.
**Ước lượng:** 6.5h. **Kết quả:** Mốc M4 – Release candidate.

**Checklist nghiệm thu:**
- [ ] Clone sạch + copy `.env.example` → `docker compose up` OK.
- [ ] Nginx route đúng `/api` và static.
- [ ] Volume DB bền, migration tự chạy.

**Git commit dự kiến:** `chore(docker): add dockerfiles, compose and nginx`, `docs: add run guide`.
**Rủi ro:** CORS/route Nginx sai → test qua Nginx; quyền volume → cấu hình user phù hợp.

---

### Ngày 20 – CI/CD, Deploy VPS, Smoke Test, Demo

**Mục tiêu:** Triển khai production, nghiệm thu và chuẩn bị demo.

| Task ID | Task Name | Description | Priority | Est (h) | Dependency | Expected Output | Acceptance Criteria | Status |
|---------|-----------|-------------|----------|---------|------------|-----------------|---------------------|--------|
| T-D20-01 | Deploy VPS | Cài Docker, clone, `.env` production | Critical | 1.5 | T-D19-03 | Hệ thống trên VPS | Truy cập qua domain/IP OK | To Do |
| T-D20-02 | GitHub Actions CI/CD | Build + test + (option) deploy | High | 1 | T-D19-03 | Workflow | Pipeline xanh trên `main` | To Do |
| T-D20-03 | HTTPS & bảo mật | Nginx + TLS, header an toàn | High | 1 | T-D20-01 | HTTPS | Không lộ secret, HTTPS OK | To Do |
| T-D20-04 | Post-deploy smoke test | Test luồng chính trên production | Critical | 1.5 | T-D20-03 | Smoke report | Luồng demo chạy trên production | To Do |
| T-D20-05 | README, evidence, demo script | Ảnh minh chứng, kịch bản demo | High | 2 | T-D20-04 | Báo cáo + demo | Demo 10 phút trọn vòng lặp | To Do |
| T-D20-06 | Final Acceptance | Đối chiếu checklist nghiệm thu | Critical | 1 | Tất cả | Checklist ký | Mốc M5 đạt | To Do |

**Thứ tự:** T-D20-01 → T-D20-02 → T-D20-03 → T-D20-04 → T-D20-05 → T-D20-06.
**Ước lượng:** 8h. **Kết quả:** Mốc M5 – Production demo.

**Checklist nghiệm thu:**
- [ ] Deploy thành công, health UP, HTTPS OK.
- [ ] Không có API key trong repo/log.
- [ ] Chạy trọn kịch bản demo trên môi trường thật.
- [ ] [20-final-acceptance-checklist.md](20-final-acceptance-checklist.md) hoàn tất.

**Git commit dự kiến:** `ci: add build and deploy workflow`, `docs: finalize readme, evidence and demo script`.
**Rủi ro:** DNS/HTTPS trễ → dùng IP tạm; quota AI cạn → chuẩn bị dữ liệu demo sẵn.

---

## Tổng hợp tiến độ

| Sprint | Ngày | Task | Kết quả |
|--------|------|------|---------|
| S1 | 1–5 | T-D01..T-D05 | Backend foundation + Auth + Subject/Chapter + React skeleton |
| S2 | 6–10 | T-D06..T-D10 | Material + Question Bank + AI generate/duyệt |
| S3 | 11–15 | T-D11..T-D15 | Exam + Grading + Analytics + AI explain |
| S4 | 16–20 | T-D16..T-D20 | FE hardening + Test + Docker + CI/CD + Deploy + Demo |

> Nguyên tắc: mỗi task `Done` phải thỏa [19-definition-of-done.md](19-definition-of-done.md). Khi trễ, áp dụng quy tắc cắt scope trong [13-sprint-plan.md](13-sprint-plan.md) mục 13.7.
