# 15. Testing Strategy & Test Cases

> Kiểm thử liên tục theo từng Sprint, không dồn toàn bộ vào Ngày 20.

## 15.1. Chiến lược kiểm thử đa tầng

| Tầng | Công cụ | Phạm vi | Thời điểm chạy |
|------|---------|---------|----------------|
| **Unit Test** | JUnit 5, Mockito | Service, AI validator, grading formula, security utils | Mỗi khi code / mỗi commit |
| **Integration & API Test** | Spring Boot Test, MockMvc, H2 (MySQL mode) | Controller → Service → Repository → DB transaction | Cuối mỗi ngày / CI |
| **Authorization & IDOR Test** | MockMvc | Truy cập chéo `user_id`, thiếu token, sai role | S1, S2, S3, S4 |
| **File Upload & Extraction Test** | MockMultipartFile, PDFBox/POI | MIME/magic bytes, >20MB, PDF có text, PDF rỗng/scan | S2, S4 |
| **AI Response Validation Test** | Mock `AiClient`, WireMock/Mockito | JSON sai schema, 0/2 đáp án đúng, timeout, quota 429 | S2, S3, S4 |
| **Exam Grading & Concurrency Test** | JUnit + ExecutorService / MockMvc | Công thức điểm, submit lặp (idempotency), sửa sau nộp | S3, S4 |
| **Frontend Test** | TypeScript (`tsc`), Vite build, smoke UI | Type safety, routing guard, form validation, API integration | S1–S4 |
| **Deployment & Smoke Test** | Docker Compose, curl/browser | Container health, Flyway migration, Nginx proxy `/api` | S4 |

## 15.2. Danh sách Test Case trọng tâm (Pass & Fail)

### 15.2.1. Authentication & Authorization (`Auth` + `IDOR`)
| ID | Kịch bản | Input | Kỳ vọng |
|----|----------|-------|---------|
| TC-AUTH-01 | Đăng ký thành công | Email mới, họ tên, mật khẩu ≥ 8 ký tự (chữ + số) | `201 Created`, password lưu dạng BCrypt, không trả password |
| TC-AUTH-02 | Đăng ký trùng email | Email đã tồn tại | `409 Conflict` (`EMAIL_ALREADY_EXISTS`) |
| TC-AUTH-03 | Đăng nhập thành công | Email + mật khẩu đúng | `200 OK`, có `accessToken` và `refreshToken` |
| TC-AUTH-04 | Đăng nhập sai mật khẩu | Email đúng, mật khẩu sai | `401 Unauthorized` (`INVALID_CREDENTIALS`) |
| TC-AUTH-05 | Refresh token rotation | Dùng refresh token hợp lệ, sau đó dùng lại token cũ | Lần 1: `200` + cặp token mới; lần 2 dùng token cũ: `401` |
| TC-AUTH-06 | Logout thu hồi token | Gửi `POST /auth/logout` rồi gọi `/auth/refresh` | Logout `200`; refresh sau đó `401` |
| TC-AUTH-07 | Thiếu token vào endpoint bảo vệ | `GET /api/v1/subjects` không có header | `401 Unauthorized` |
| TC-AUTH-08 | IDOR giữa User A và User B | User A gọi GET/PUT/DELETE subject/material/question/exam của User B | `403 Forbidden` hoặc `404 Not Found`, không lộ dữ liệu |

### 15.2.2. Material Upload & Text Extraction
| ID | Kịch bản | Input | Kỳ vọng |
|----|----------|-------|---------|
| TC-MAT-01 | Upload PDF hợp lệ | File `.pdf` có magic bytes `%PDF-`, ≤ 20MB | `201 Created`, lưu UUID, trích xuất text → `READY` |
| TC-MAT-02 | Upload sai định dạng | File `.exe` hoặc `.txt` đổi đuôi `.pdf` | `415 Unsupported Media Type` (`UNSUPPORTED_FILE_TYPE`) |
| TC-MAT-03 | Upload quá dung lượng | File > 20MB | `413 Payload Too Large` (`FILE_TOO_LARGE`) |
| TC-MAT-04 | PDF rỗng / scan không có text | PDF chỉ chứa ảnh | `status = FAILED`, có `errorMessage` tiếng Việt, server không crash |

### 15.2.3. Question Bank & AI Validation
| ID | Kịch bản | Input | Kỳ vọng |
|----|----------|-------|---------|
| TC-QB-01 | Tạo câu hỏi hợp lệ | 4 options, đúng 1 `isCorrect=true` | `201 Created` |
| TC-QB-02 | Thiếu đáp án đúng | 4 options, tất cả `isCorrect=false` | `400 Bad Request` (`VALIDATION_ERROR`) |
| TC-QB-03 | Nhiều hơn 1 đáp án đúng | 4 options, 2 `isCorrect=true` | `400 Bad Request` (`VALIDATION_ERROR`) |
| TC-QB-04 | Soft-delete câu hỏi đã thi | Xóa câu nằm trong `exam` đã `SUBMITTED` | `status = DELETED`, lịch sử thi vẫn nguyên vẹn |
| TC-AI-01 | Preview câu hỏi AI | Tài liệu `READY` | `200 OK`, trả preview, **0 bản ghi** thêm vào bảng `questions` |
| TC-AI-02 | AI trả JSON sai cấu trúc | Mock AI trả text không phải JSON / thiếu field | Loại câu lỗi; nếu toàn bộ lỗi → `502 AI_INVALID_RESPONSE` |
| TC-AI-03 | Approve batch có 1 câu lỗi | Danh sách duyệt có 1 câu thiếu đáp án đúng | `400`, rollback toàn bộ transaction (all-or-nothing) |
| TC-AI-04 | AI timeout / quota | Mock AI ném `SocketTimeoutException` / 429 | `503 AI_UNAVAILABLE`, ghi `ai_call_logs`, không side-effect DB |

### 15.2.4. Examination, Grading & Immutability
| ID | Kịch bản | Input | Kỳ vọng |
|----|----------|-------|---------|
| TC-EXAM-01 | Tạo đề không đủ câu | Yêu cầu 20 câu khi ngân hàng chỉ có 5 câu | `422 Unprocessable Entity` (`NOT_ENOUGH_QUESTIONS`) |
| TC-EXAM-02 | Không lộ đáp án khi đang thi | `GET /api/v1/exams/{id}` khi `IN_PROGRESS` | `isCorrect` luôn bị ẩn/null ở response |
| TC-EXAM-03 | Chấm điểm chính xác | 10 câu, trả lời đúng 7 | `score = 7.00`, `correctCount = 7`, `wrongCount = 3` |
| TC-EXAM-04 | Submit lặp (idempotent) | Gọi `POST /exams/{id}/submit` 2 lần liên tiếp / đồng thời | Chỉ chấm 1 lần, không tạo kết quả trùng |
| TC-EXAM-05 | Sửa đáp án sau khi nộp | `PUT /exams/{id}/answers` khi `SUBMITTED` | `409 Conflict` (`EXAM_ALREADY_SUBMITTED`) |

### 15.2.5. Security & Secrets
| ID | Kịch bản | Cách kiểm | Kỳ vọng |
|----|----------|-----------|---------|
| TC-SEC-01 | Không lộ API key | Kiểm tra response, log, frontend bundle, repo | Không chứa `AI_API_KEY`, `JWT_SECRET`, mật khẩu |
| TC-SEC-02 | SQL Injection | Tìm kiếm với `' OR '1'='1` | Không lỗi SQL, không trả dữ liệu user khác |

## 15.3. Lịch kiểm thử theo Sprint
- **Sprint 1:** Unit + MockMvc Auth, Register/Login/Refresh/Logout, Subject/Chapter CRUD + IDOR.
- **Sprint 2:** Upload validation, PDF/DOCX extraction, Question Bank validation, AI JSON validator + Approve rollback.
- **Sprint 3:** Exam grading formula, idempotent submit, immutability, Analytics accuracy, AI explanation grounding.
- **Sprint 4:** Full regression (`./gradlew test`), `npm run build`, `docker compose up` smoke test.
