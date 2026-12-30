# SRS – Chương 11. API Specification

> **Base path:** `/api/v1` | **Content-Type:** `application/json` (upload: `multipart/form-data`) | **Auth:** `Authorization: Bearer <access_token>`

## 11.1. Chuẩn chung
| Phạm vi | Chi tiết |
|---------|----------|
| **Phân trang** | `page` (0-based), `size` (mặc định 20, max 100), `sort` (field:direction), `search` |
| **Mã lỗi chuẩn** | `{success:false, error:{code,message,details}, timestamp}` |
| **Thông điệp lỗi** | Tiếng Việt; `code` tiếng Anh |
| **Authenticate** | Tất cả endpoint trừ login/register/register cần token JWT |

## 11.2. Authentication APIs

### POST /api/v1/auth/register
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Đăng ký tài khoản mới |
| **Authentication** | Guest (chưa đăng nhập) |
| **Request Body** | ```json { "email": "string", "fullName": "string", "password": "string", "confirmPassword": "string" }``` |
| **Response (201)** | ```json { "success": true, "message": "Đăng ký thành công", "data": { "id": 1, "email": "user@example.com", "fullName": "Nguyễn Văn A", "role": "STUDENT", "status": "ACTIVE" }, "timestamp": "2026-..." }``` |
| **Response (400)** | Validation error: email format, password strength, confirm mismatch |
| **Response (409)** | Email đã tồn tại |

### POST /api/v1/auth/login
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Đăng nhập và cấp JWT |
| **Authentication** | Guest |
| **Request Body** | ```json { "email": "string", "password": "string" }``` |
| **Response (200)** | ```json { "success": true, "message": "Đăng nhập thành công", "data": { "accessToken": "eyJ...", "refreshToken": "eyJ...", "user": { "id": 1, "email": "user@example.com", "fullName": "Nguyễn Văn A", "role": "STUDENT" } } }``` |
| **Response (401)** | Sai email/mật khẩu → `INVALID_CREDENTIALS` |

### POST /api/v1/auth/refresh
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Làm mới access token qua refresh token |
| **Authentication** | Authenticated user (có refresh token) |
| **Request Body** | ```json { "refreshToken": "eyJ..." }``` |
| **Response (200)** | ```json { "success": true, "message": "Làm mới token", "data": { "accessToken": "eyJ...", "refreshToken": "eyJ..." } }``` |
| **Response (401)** | Token sai/hết hạn/thu hồi → `INVALID_REFRESH_TOKEN` |

### POST /api/v1/auth/logout
| Thuộc属性 | Giá trị |
|-----------|---------|
| **Mô tả** | Thu hồi refresh token hiện tại |
| **Authentication** | Authenticated user |
| **Request Body** | ```json { "refreshToken": "eyJ..." }``` |
| **Response (200)** | ```json { "success": true, "message": "Đăng xuất thành công" }``` |

## 11.3. Subject & Chapter APIs

### GET /api/v1/subjects
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Liệt kê môn học của user, có phân trang & tìm kiếm |
| **Authentication** | Access token required |
| **Query Params** | `q` (tìm theo tên), `page` (mặc định 0), `size` (mặc định 20, max 100), `sort` |
| **Response (200)** | ```json { "success": true, "data": { "items": [...], "page": 0, "size": 20, "totalItems": 5, "totalPages": 1 }, "timestamp": "..." }``` |
| **Response (401)** | Không có token |

### POST /api/v1/subjects
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Tạo môn học mới |
| **Authentication** | Access token required (role: STUDENT) |
| **Request Body** | ```json { "name": "string", "description": "string (optional)" }``` |
| **Response (201)** | Môn học được tạo |
| **Response (400)** | Tên rỗng hoặc quá dài |
| **Response (409)** | Trùng tên cùng user |

### GET /api/v1/subjects/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Chi tiết môn học kèm chương |
| **Authentication** | Access token required |
| **Path Variable** | `id` (BIGINT) |
| **Response (200)** | Chi tiết môn học + danh sách chương |

### PUT /api/v1/subjects/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Cập nhật môn học |
| **Authentication** | Access token required (owner) |
| **Path Variable** | `id` |
| **Request Body** | ```json { "name": "string", "description": "string" }``` |

### DELETE /api/v1/subjects/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Xóa môn học |
| **Authentication** | Access token required (owner) |
| **Response (204)** | Xóa thành công |
| **Response (403)** | Non-owner |
| **Response (409)** | Còn dữ liệu phụ thuộc |

### GET /api/v1/chapters
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Liệt kê chương theo subject |
| **Authentication** | Access token required |
| **Query Params** | `subjectId`, `page`, `size`, `sort` |

### POST /api/v1/chapters
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Tạo chương mới |
| **Authentication** | Access token required (owner subject) |
| **Request Body** | ```json { "name": "string", "description": "string", "orderIndex": "int" }``` |

### DELETE /api/v1/chapters/{id}
| Thuộc thuộc tính | Giá trị |
|-------------------|---------|
| **Mô tả** | Xóa chương |
| **Authentication** | Access token required (owner) |

## 11.4. Lesson APIs

### GET /api/v1/lessons?chapterId={id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Liệt kê bài học trong chương theo thứ tự |
| **Authentication** | Access token required (owner chapter) |
| **Response (200)** | Danh sách gồm `id`, `chapterId`, `name`, `learningObjective`, `videoUrl`, `content`, `orderIndex` |
| **Response (404)** | Chương không tồn tại hoặc không thuộc user hiện tại |

### POST /api/v1/lessons
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Tạo bài học trong chương thuộc user hiện tại |
| **Authentication** | Access token required (owner chapter) |
| **Request Body** | ```json { "chapterId": 1, "name": "Bài 1", "learningObjective": "Mục tiêu", "videoUrl": "https://...", "content": "Nội dung", "orderIndex": 1 }``` |
| **Response (201)** | Bài học vừa tạo |
| **Response (400)** | Dữ liệu không hợp lệ |
| **Response (404)** | Chương không tồn tại hoặc không thuộc user hiện tại |
| **Response (409)** | Tên bài học đã tồn tại trong chương |

### PUT /api/v1/lessons/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Cập nhật bài học; có thể chuyển sang chương khác thuộc cùng user |
| **Authentication** | Access token required (owner bài học và chương đích) |
| **Request Body** | Cùng cấu trúc với `POST /api/v1/lessons` |
| **Response (200)** | Bài học sau cập nhật |
| **Response (404)** | Bài học/chương không tồn tại hoặc không thuộc user hiện tại |
| **Response (409)** | Tên bài học đã tồn tại trong chương đích |

### DELETE /api/v1/lessons/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Xóa bài học |
| **Authentication** | Access token required (owner lesson) |
| **Response (204)** | Xóa thành công |
| **Response (404)** | Bài học không tồn tại hoặc không thuộc user hiện tại |

## 11.5. Material APIs

### POST /api/v1/materials/upload
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Upload tài liệu PDF/DOCX |
| **Authentication** | Access token required |
| **Multipart Form Data** | `file` (file), `subjectId` (BIGINT), `chapterId` (BIGINT, optional) |
| **Response (201)** | File đang xử lý, metadata |
| **Response (400)** | Sai định dạng → `UNSUPPORTED_FILE_TYPE` |
| **Response (413)** | Quá 20MB → `FILE_TOO_LARGE` |

### GET /api/v1/materials
| Thuộc thuộc tính | Giá trị |
|-------------------|---------|
| **Mô tả** | Liệt kê tài liệu theo subject/chapter |
| **Authentication** | Access token required |
| **Query Params** | `subjectId`, `chapterId`, `status` (PROCESSING/READY/FAILED), `q` |

### GET /api/v1/materials/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Chi tiết tài liệu |
| **Authentication** | Access token required |

### DELETE /api/v1/materials/{id}
| Thuộc thuộc tính | Giá trị |
|-------------------|---------|
| **Mô tả** | Xóa tài liệu |
| **Authentication** | Access token required (owner) |

## 11.6. Question Bank APIs

### GET /api/v1/questions
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Liệt kê câu hỏi, lọc tìm kiếm |
| **Authentication** | Access token required |
| **Query Params** | `subjectId`, `chapterId`, `difficulty` (EASY/MEDIUM/HARD), `q` (tìm nội dung), `page`, `size` |

### POST /api/v1/questions
| Thuộc thuộc tính | Giá trị |
|-------------------|---------|
| **Mô tả** | Tạo câu hỏi thủ công |
| **Authentication** | Access token required (role: STUDENT) |
| **Request Body** | ```json { "content": "string", "subjectId": "BIGINT", "chapterId": "BIGINT", "difficulty": "EASY|MEDIUM|HARD", "materialId": "BIGINT (optional)", "options": [ { "content": "string", "isCorrect": "boolean" }, ... ], "explanation": "string (optional)" }``` |
| **Response (201)** | Câu hỏi được tạo |
| **Response (400)** | Thiếu đáp án đúng, ít hơn 2 phương án, format sai |

### GET /api/v1/questions/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Chi tiết câu hỏi kèm options |
| **Authentication** | Access token required (owner hoặc public cho exam) |

### PUT /api/v1/questions/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Cập nhật câu hỏi |
| **Authentication** | Access token required (owner) |

### DELETE /api/v1/questions/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Xóa câu hỏi |
| **Authentication** | Access token required (owner) |

## 11.7. AI Question Generation APIs

### POST /api/v1/ai/questions/generate
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Sinh câu hỏi từ tài liệu (preview, chưa lưu DB) |
| **Authentication** | Access token required |
| **Request Body** | ```json { "subjectId": "BIGINT", "materialId": "BIGINT", "chapterId": "BIGINT (optional)", "questionCount": "int (1-20)", "difficulty": "EASY|MEDIUM|HARD|MIXED" }``` |
| **Response (200)** | ```json { "success": true, "data": { "preview": [ { "content": "Nội dung câu?", "options": [{"content":"A","isCorrect":false},...], "difficulty": "MEDIUM", "explanation": "Giải thích..." } ], "totalPresented": 5, "note": "Chưa lưu vào DB, cần duyệt" }, "timestamp": "..." }``` |
| **Response (400)** | Số lượng câu không hợp lệ |
| **Response (409)** | Material chưa READY hoặc không thuộc user |
| **Response (503)** | AI timeout/quota |

### POST /api/v1/ai/questions/approve
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Lưu câu hỏi đã duyệt vào ngân hàng |
| **Authentication** | Access token required |
| **Request Body** | ```json { "selectedQuestionIds": [1, 3, 5], "notes": "string (optional)" }``` |
| **Response (200)** | ```json { "success": true, "message": "Đã lưu {n} câu hỏi", "data": { "savedCount": 3, "questionIds": [1, 3, 5] }, "timestamp": "..." }``` |
| **Response (400)** | Có câu không hợp lệ → lỗi chi tiết |
| **Response (422)** | Không đủ câu hợp lệ |

## 11.8. Examination APIs

### POST /api/v1/exams
| Thuộc thuộc tính | Giá trị |
|-------------------|---------|
| **Mô tả** | Tạo bài thi mới |
| **Authentication** | Access token required |
| **Request Body** | ```json { "subjectId": "BIGINT", "chapterId": "BIGINT (optional)", "questionCount": "int", "difficulty": "EASY|MEDIUM|HARD|null(trộn)", "durationMinutes": "int" }``` |
| **Response (201)** | ```json { "success": true, "data": { "examId": 1, "title": "Thi thử môn Toán", "status": "IN_PROGRESS", "questions": [ { "questionId": 1, "content": "...", "options": [{"content":"A"},{"content":"B"},{"content":"C"},{"content":"D"}], "isCorrectVisible": false } ], "startCountdown": 1800 } }``` |
| **Response (422)** | Không đủ câu theo điều kiện |

### GET /api/v1/exams/{id}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Lấy câu hỏi đang thi |
| **Authentication** | Access token required (owner) |
| **Response** | Câu hỏi + options (đáp án bị ẩn) + trạng thái đã chọn |

### PUT /api/v1/exams/{id}/answers
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Lưu/cập nhật đáp án của người dùng |
| **Authentication** | Access token required (owner exam) |
| **Request Body** | ```json { "questionId": "BIGINT", "selectedOptionId": "BIGINT", "flagged": "boolean" }``` |
| **Response (200)** | Cập nhật thành công |

### POST /api/v1/exams/{id}/submit
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Nộp bài thi |
| **Authentication** | Access token required (owner) |
| **Response (200)** | ```json { "success": true, "data": { "examId": 1, "score": 8.5, "correctCount": 13, "wrongCount": 7, "status": "SUBMITTED", "submittedAt": "2026-..." }, "timestamp": "..." }``` |
| **Response (409)** | Đã nộp trước đó (idempotent) |

## 11.9. Analytics & Dashboard APIs

### GET /api/v1/analytics/dashboard
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Thống kê dashboard tổng hợp |
| **Authentication** | Access token required |

### GET /api/v1/analytics/subject/{subjectId}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Thống kê theo môn học |

### GET /api/v1/analytics/chapter/{chapterId}
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | Thống kê theo chương |

## 11.10. AI Explanation APIs

### POST /api/v1/ai/explain
| Thuộc tính | Giá trị |
|------------|---------|
| **Mô tả** | AI giải thích đáp án |
| **Authentication** | Access token required |
| **Request Body** | ```json { "questionContent": "string", "correctAnswer": "string", "selectedAnswer": "string (optional)", "context": "string (optional)" }``` |
| **Response (200)** | ```json { "success": true, "data": { "correctExplanation": "Vì sao đúng...", "wrongExplanations": [{"option": "A","reason":"Sai vì..."}], "keyPoints": ["Điểm 1","Điểm 2"], "grounded": true }, "timestamp": "..." }``` |
| **Response (403)** | `grounded=false` khi thiếu contexte |

## 11.11. Error Response Standards

| HTTP | Code | Mô tả |
|------|------|-------|
| 400 | `VALIDATION_ERROR` | Dữ liệu đầu vào sai |
| 401 | `UNAUTHORIZED` / `INVALID_CREDENTIALS` | Chưa xác thực |
| 403 | `FORBIDDEN` / `ACCOUNT_LOCKED` | Không đủ quyền |
| 404 | `NOT_FOUND` | Không tồn tại |
| 409 | `RESOURCE_CONFLICT` | Xung đột trạng thái (đã submit, email trùng...) |
| 413 | `FILE_TOO_LARGE` | File quá lớn |
| 415 | `UNSUPPORTED_FILE_TYPE` | Sai định dạng file |
| 422 | `NOT_ENOUGH_QUESTIONS` | Không đủ câu tạo đề |
| 429 | `RATE_LIMIT_EXCEEDED` | Vượt giới hạn |
| 500 | `INTERNAL_ERROR` | Lỗi hệ thống |
| 502 | `AI_INVALID_RESPONSE` | AI trả sai schema |
| 503 | `AI_UNAVAILABLE` | AI timeout/quota/mất kết nối |

---
*Mã lỗi và response format thống nhất theo Ch.5 SRS.*
