# 12. Product Backlog & Sprint Backlog

> Mô hình: **Solo Agile** – một người vừa là Product Owner, Scrum Master và Developer.
> Không tạo vai trò giả định; các nghi thức Scrum được rút gọn cho cá nhân (xem 12.6).

## 12.1. Quy ước ước lượng

| Hạng mục | Quy ước |
|----------|---------|
| Story Point | Dãy Fibonacci: 1, 2, 3, 5, 8. **1 SP ≈ 2 giờ** nỗ lực tập trung |
| Velocity dự kiến | **20–25 SP / Sprint** (5 ngày, 6–8 giờ/ngày) |
| Priority | `Critical` > `High` > `Medium` > `Low` (MoSCoW ánh xạ: Must=Critical/High) |
| Task estimate | Theo **giờ**, tổng mỗi ngày 6–8h |
| Trạng thái | `To Do` → `In Progress` → `In Review` → `Done` |
| Định nghĩa Done | Xem [19-definition-of-done.md](19-definition-of-done.md) |

## 12.2. Epic

| Epic ID | Tên Epic | Mục tiêu kinh doanh | Sprint |
|---------|----------|---------------------|--------|
| EP-01 | Platform & Authentication | Người dùng có tài khoản an toàn, phiên đăng nhập ổn định | S1 |
| EP-02 | Subject & Chapter Management | Tổ chức học liệu theo môn/chương, cách ly theo user | S1 |
| EP-03 | Material Management | Đưa tài liệu PDF/DOCX vào hệ thống và trích xuất tri thức | S2 |
| EP-04 | Question Bank | Quản lý câu hỏi trắc nghiệm có kiểm soát chất lượng | S2 |
| EP-05 | AI Question Generation | Rút ngắn thời gian soạn đề từ tài liệu, có human review | S2 |
| EP-06 | Examination | Luyện thi có thời gian, chấm điểm tự động, lịch sử bất biến | S3 |
| EP-07 | Analytics & Dashboard | Đo lường kết quả, phát hiện chủ đề yếu, theo dõi tiến bộ | S3 |
| EP-08 | AI Explanation | Giải thích đáp án có căn cứ, gợi ý ôn tập | S3 |
| EP-09 | Frontend & UX | Giao diện đủ dùng, phát triển song song từ S1 | S1–S4 |
| EP-10 | DevOps, Testing & Release | Chất lượng, tự động hoá, triển khai thực tế | S1–S4 |

## 12.3. Product Backlog

> Cột **FR** ánh xạ tới yêu cầu chức năng trong [03-functional-requirements.md](03-functional-requirements.md).

| Epic | Story ID | User Story | Priority | SP | Acceptance Criteria (tóm tắt) | Sprint | FR |
|------|----------|-----------|----------|----|-------------------------------|--------|----|
| EP-01 | US-ENV-01 | As a developer, I want a repository with Git Flow and CI skeleton, so that changes are traceable and build-checked. | Critical | 2 | Repo có `.gitignore`, README, nhánh `main/develop`, workflow build chạy | S1 | DC-09 |
| EP-01 | US-ENV-02 | As a developer, I want a Spring Boot project connected to MySQL with Flyway, so that I can build features on a stable foundation. | Critical | 3 | App start OK; migration tạo đủ bảng; `/actuator/health` = UP | S1 | Ch.6 |
| EP-01 | US-AUTH-01 | As a guest, I want to register an account, so that I can use the study platform. | Critical | 2 | Register 201; email trùng 409; password hash BCrypt | S1 | FR-AUTH-001 |
| EP-01 | US-AUTH-02 | As a user, I want to log in and receive JWT, so that I can access protected features. | Critical | 4 | Login 200 + access/refresh; sai mật khẩu 401; token dùng được | S1 | FR-AUTH-002 |
| EP-01 | US-AUTH-03 | As a user, I want to refresh/logout tokens, so that my session is secure and recoverable. | High | 2 | Refresh rotate token; logout thu hồi; dùng lại token cũ 401 | S1 | FR-AUTH-003/004 |
| EP-01 | US-AUTH-04 | As a user, I want to view/update my profile and password, so that my account stays accurate. | Medium | 1 | Cập nhật tên OK; đổi mật khẩu yêu cầu mật khẩu cũ | S1 | FR-AUTH-005 |
| EP-02 | US-SUB-01 | As a student, I want to CRUD subjects with pagination, so that I can organize my study. | Critical | 3 | CRUD đúng owner; trùng tên 409; list chỉ dữ liệu của mình | S1 | FR-SUB-001/002/003/004 |
| EP-02 | US-SUB-02 | As a student, I want to manage chapters inside a subject, so that materials and questions are classified. | High | 2 | CRUD chương; `order_index`; không truy cập chéo user | S1 | FR-SUB-005..008 |
| EP-09 | US-FE-01 | As a developer, I want a React skeleton calling the auth API early, so that frontend and backend evolve in parallel. | High | 2 | Vite + Router + Tailwind; login gọi API thật; lưu token | S1 | DC-02 |
| EP-03 | US-MAT-01 | As a student, I want to upload PDF/DOCX with validation, so that only safe materials enter the system. | Critical | 2 | PDF/DOCX hợp lệ 201; sai loại 415; >20MB 413; metadata đúng | S2 | FR-MAT-001/002 |
| EP-03 | US-MAT-02 | As a student, I want text extracted from my documents, so that AI can use the content. | Critical | 3 | PDFBox/POI trích text; status READY/FAILED; lỗi không crash | S2 | FR-MAT-003 |
| EP-03 | US-MAT-03 | As a student, I want to list/delete materials and see errors, so that I can manage my library. | Medium | 1 | Danh sách theo subject/chapter; xóa file + metadata; hiện lỗi | S2 | FR-MAT-004/005/006 |
| EP-04 | US-QB-01 | As a student, I want to create/edit/delete questions with exactly one correct answer, so that my bank is valid. | Critical | 4 | ≥2 options, đúng 1 đáp án; sai → 400; owner-only | S2 | FR-QB-001/002/003/005 |
| EP-04 | US-QB-02 | As a student, I want to filter/search questions, so that I can find content quickly. | Medium | 2 | Lọc subject/chapter/difficulty; tìm nội dung; phân trang | S2 | FR-QB-004/006 |
| EP-05 | US-AI-01 | As a developer, I want an AI client with schema and prompt, so that generation is provider-independent. | Critical | 4 | `AiClient` interface; config env; prompt + JSON schema | S2 | FR-AI-001/002 |
| EP-05 | US-AI-02 | As a student, I want AI to generate question previews from a material, so that I save authoring time. | Critical | 3 | Preview đúng schema; **không ghi DB**; câu lỗi bị loại | S2 | FR-AI-001/002 |
| EP-05 | US-AI-03 | As a student, I want to review and approve AI questions, so that only quality questions are stored. | Critical | 2 | Chỉ câu chọn được lưu; batch lỗi rollback; source=AI | S2 | FR-AI-003/004 |
| EP-05 | US-AI-04 | As a user, I want AI failures handled gracefully, so that quota/timeout does not corrupt data. | High | 2 | Timeout/retry 503; rate limit 429; có `ai_call_logs` | S2 | FR-AI-005/006/007 |
| EP-09 | US-FE-02 | As a student, I want UI for materials and question bank, so that I can use Sprint 2 features. | High | 2 | Upload/list materials; CRUD/list/filter questions; gọi API thật | S2 | EP-03/04 |
| EP-06 | US-EXAM-01 | As a student, I want to create a timed exam from my bank, so that I can practice under exam conditions. | Critical | 3 | Đúng số câu/độ khó; không đủ câu 422; không lộ đáp án | S3 | FR-EXAM-001 |
| EP-06 | US-EXAM-02 | As a student, I want to answer, navigate and flag questions, so that I can manage my attempt. | Critical | 3 | Lưu/khôi phục đáp án; flag; chặn khi đã nộp | S3 | FR-EXAM-002/003 |
| EP-06 | US-EXAM-03 | As a student, I want auto-grading and idempotent submission, so that results are correct and unique. | Critical | 4 | Score đúng công thức; submit lặp 1 kết quả; khóa sau nộp | S3 | FR-EXAM-004/005/006/007 |
| EP-06 | US-EXAM-04 | As a student, I want exam history, so that I can review past attempts. | Medium | 2 | Lịch sử phân trang, mới nhất trước, chỉ của user | S3 | FR-EXAM-008 |
| EP-07 | US-ANA-01 | As a student, I want statistics by subject/chapter and weak topics, so that I know what to study. | High | 2 | Số liệu khớp; ngưỡng yếu <60% + đủ mẫu | S3 | FR-ANA-001..004 |
| EP-07 | US-ANA-02 | As a student, I want a progress chart and dashboard cards, so that I can track improvement. | High | 2 | Chuỗi điểm theo thời gian; dữ liệu rỗng không lỗi | S3 | FR-ANA-005, FR-DASH-001..003 |
| EP-08 | US-AIEX-01 | As a student, I want AI to explain correct/wrong answers, so that I learn from mistakes. | High | 2 | Giải thích đúng/sai; grounded flag; không bịa ngoài context | S3 | FR-AI-EXPL-001 |
| EP-08 | US-AIEX-02 | As a student, I want AI study suggestions from my results, so that I know next steps. | Medium | 2 | Gợi ý chỉ tham chiếu chapter tồn tại; nêu căn cứ | S3 | FR-AI-EXPL-002 |
| EP-09 | US-FE-03 | As a student, I want exam/result/history UI, so that I can complete the full study loop. | High | 2 | Làm bài, countdown, nộp, xem điểm, lịch sử | S3 | EP-06 |
| EP-09 | US-FE-04 | As a student, I want dashboard/analytics UI, so that insights are visible. | High | 2 | Cards, chart, weak topics, gợi ý render đúng | S3 | EP-07/08 |
| EP-10 | US-OPS-01 | As a developer, I want Dockerfiles and Compose, so that the system runs consistently. | Critical | 3 | `docker compose up` chạy db+api+web+nginx; volume bền | S4 | AC-DEV-01/02 |
| EP-10 | US-OPS-02 | As a developer, I want CI/CD, so that every change is built and tested automatically. | High | 2 | Workflow build+test pass; image build pass | S4 | AC-DEV-03 |
| EP-10 | US-OPS-03 | As a developer, I want a production deployment, so that the product is accessible for demo. | Critical | 2 | VPS chạy compose; domain/HTTPS; health check OK | S4 | AC-DEV-04 |
| EP-10 | US-QA-01 | As a developer, I want regression tests and bug fixes, so that the demo is stable. | Critical | 2 | Bộ test chính pass; không còn bug Critical/High | S4 | Ch.15 |
| EP-10 | US-DOC-01 | As a reviewer, I want README/API docs/demo script, so that the project is understandable. | High | 2 | README đầy đủ; API docs; ảnh minh chứng | S4 | AC-DEV-05 |
| EP-09 | US-FE-05 | As a student, I want responsive/polished UI, so that the app is comfortable to use. | Low | 1 | Không vỡ layout ≥1280px; trạng thái loading/error rõ | S4 | NFR-USA |

**Tổng:** 82 SP · 40 User Stories · 4 Sprint.

## 12.4. Sprint Backlog

### Sprint 1 – Foundation & Core Backend (Ngày 1–5)
**Sprint Goal:** *Có nền tảng backend + auth + môn học chạy thật, frontend khởi tạo và gọi được API.*

| Story | Task ID | Công việc | Dependency | Est (h) |
|-------|---------|-----------|------------|---------|
| US-ENV-01 | T-D01-01..03 | SRS/backlog, repo, Git Flow, CI skeleton | — | 6 |
| US-ENV-02 | T-D02-01..05 | ERD, Flyway schema, Spring Boot skeleton, MySQL | T-D01 | 8 |
| US-AUTH-01..04 | T-D03-01..04, T-D04-01..05 | Entity/DTO/exception, register, login, JWT, refresh/logout, profile | T-D02 | 14 |
| US-SUB-01/02 | T-D05-01..04 | Subject + Chapter CRUD, search, ownership | T-D04 | 8 |
| US-FE-01 | T-D04-06, T-D05-05 | React skeleton + login/register gọi API thật | T-D02 | 4 |

**Sprint 1 DoD:** Auth API pass Postman; IDOR test âm tính; React login được; CI build xanh; README API auth.

### Sprint 2 – Learning Management & AI (Ngày 6–10)
**Sprint Goal:** *Từ tài liệu PDF/DOCX tạo được bộ câu hỏi có kiểm duyệt.*

| Story | Task ID | Công việc | Dependency | Est (h) |
|-------|---------|-----------|------------|---------|
| US-MAT-01/02 | T-D06-01..04, T-D07-01..04 | Upload, validate, storage, PDFBox/POI extraction | S1 | 14 |
| US-MAT-03 | T-D07-05, T-D08-05 | List/delete/error handling | T-D06 | 3 |
| US-QB-01/02 | T-D08-01..05 | Question + options CRUD, filter/search, soft delete | S1 | 12 |
| US-AI-01/02 | T-D09-01..05 | AiClient, prompt, schema, parse, retry | T-D07 | 12 |
| US-AI-03/04 | T-D10-01..05 | Preview UI, approve, persist transaction, rate limit/log | T-D09 | 10 |
| US-FE-02 | T-D06-05, T-D08-06, T-D10-06 | UI materials + question bank + AI preview | T-D04 | 6 |

**Sprint 2 DoD:** Upload PDF đọc được text; AI preview không ghi DB; approve lưu đúng; lỗi AI không side-effect; UI dùng được.

### Sprint 3 – Examination & Analytics (Ngày 11–15)
**Sprint Goal:** *Hoàn thành vòng lặp thi – chấm – phân tích – giải thích.*

| Story | Task ID | Công việc | Dependency | Est (h) |
|-------|---------|-----------|------------|---------|
| US-EXAM-01 | T-D11-01..04 | Exam schema, chọn câu, tạo exam, ẩn đáp án | S2 | 8 |
| US-EXAM-02 | T-D12-01..04 | Start, get, save answers, flag, state | T-D11 | 8 |
| US-EXAM-03 | T-D13-01..05 | Submit, grade, idempotency, expiry, lock | T-D12 | 12 |
| US-EXAM-04 | T-D14-01..03 | History + detail | T-D13 | 5 |
| US-ANA-01/02 | T-D14-04, T-D15-01..03 | Subject/chapter stats, weak topics, progress, dashboard | T-D13 | 9 |
| US-AIEX-01/02 | T-D15-04..05 | AI explain + suggestions | T-D13 | 6 |
| US-FE-03/04 | T-D12-05, T-D13-06, T-D14-05, T-D15-06 | Exam UI, result, history, dashboard | T-D11 | 9 |

**Sprint 3 DoD:** Thi – nộp – chấm đúng; submit lặp 1 kết quả; sửa sau nộp bị chặn; dashboard/analytics đúng; AI giải thích có căn cứ.

### Sprint 4 – Integration, Hardening & Release (Ngày 16–20)
**Sprint Goal:** *Sản phẩm chạy end-to-end trên môi trường thật, có CI/CD, tài liệu và demo.*

| Story | Task ID | Công việc | Dependency | Est (h) |
|-------|---------|-----------|------------|---------|
| US-FE-05 | T-D16-01..04 | Hoàn thiện layout, route guard, error/loading, responsive | S3 | 10 |
| US-OPS-01 | T-D19-01..03 | Dockerfile backend/frontend, compose, nginx | S3 | 8 |
| US-OPS-02 | T-D20-02 | GitHub Actions CI/CD | T-D19 | 4 |
| US-OPS-03 | T-D20-01..03 | Deploy VPS, env, health, HTTPS | T-D19 | 6 |
| US-QA-01 | T-D18-01..05, T-D19-04, T-D20-04 | Functional/integration/security regression | S3 | 12 |
| US-DOC-01 | T-D19-05, T-D20-05 | README, API docs, evidence, demo script | — | 6 |

**Sprint 4 DoD:** `docker compose up` từ clone sạch; CI xanh; deploy truy cập được; bộ test pass; demo 10 phút chạy trọn vòng lặp.

## 12.5. Dependency Map (tóm tắt)

```
US-ENV-01 → US-ENV-02 → US-AUTH-02 → US-SUB-01 → US-MAT-01
                                              → US-QB-01 → US-AI-01 → US-AI-02 → US-AI-03
US-AUTH-02 → US-FE-01 → US-FE-02 → US-FE-03 → US-FE-04
US-QB-01 + US-MAT-02 → US-EXAM-01 → US-EXAM-02 → US-EXAM-03 → US-EXAM-04
US-EXAM-03 → US-ANA-01/02 → US-AIEX-02
US-EXAM-03 → US-OPS-01 → US-OPS-03
```

**Nguyên tắc:** không bắt đầu story phụ thuộc khi story nền chưa `Done`; nếu bị chặn, chuyển sang task frontend/tài liệu cùng sprint.

## 12.6. Solo Agile – Nghi thức rút gọn

| Nghi thức | Cách áp dụng cho 1 người | Tần suất |
|-----------|--------------------------|----------|
| Sprint Planning | Chọn story theo velocity, viết task, chốt Sprint Goal | Đầu Sprint (0.5–1h) |
| Daily Stand-up | Tự trả lời 3 câu trong `daily-log.md`: hôm qua / hôm nay / blocker | 10 phút/ngày |
| Backlog Refinement | Rà AC, tách story quá lớn, cập nhật ưu tiên | Giữa Sprint (20 phút) |
| Sprint Review | Demo luồng end-to-end, đối chiếu AC, cập nhật checklist | Cuối Sprint (30 phút) |
| Retrospective | 3 mục: Keep / Problem / Try; ghi hành động cụ thể | Cuối Sprint (20 phút) |
| Burn-down | Theo dõi SP còn lại trên GitHub Projects/Markdown | Hàng ngày |

**Quy tắc Solo:**
1. Không ước lượng theo "cảm giác"; ghi giờ thực tế để hiệu chỉnh velocity.
2. Mỗi ngày chỉ **một** mục tiêu chính (MIT) + tối đa 2 mục phụ.
3. Nếu trễ > 20% kế hoạch ngày → cắt scope `Low`, không dời deadline.
4. Không mở story mới khi còn task `Critical` dở dang.

## 12.7. Sprint Review & Retrospective (mẫu ghi)

### Sprint Review Template
| Nội dung | Kết quả |
|----------|---------|
| Sprint Goal đạt? | Có / Không |
| Story `Done` / tổng | … / … |
| Demo luồng | Link/ảnh |
| AC chưa đạt | ID + lý do |
| Quyết định | Release nội bộ / Carry-over |

### Sprint Retrospective Template
| Keep | Problem | Try (hành động có owner + ngày) |
|------|---------|----------------------------------|
| … | … | … |

### Kế hoạch Retro theo Sprint
| Sprint | Trọng tâm cải tiến dự kiến |
|--------|----------------------------|
| S1 | Hiệu chỉnh estimate; chuẩn hoá response/error; test IDOR sớm |
| S2 | Kiểm soát chi phí AI; tách prompt/validator; test file lỗi |
| S3 | Test concurrency submit; tối ưu query analytics; giữ scope |
| S4 | Runbook deploy; kiểm tra secret; đóng bug trước ngày 20 |
