# SRS – Chương 5. External Interface Requirements

## 5.1. User Interface Requirements

### 5.1.1. Tổng quan
- **Loại:** Single Page Application (React + Vite + Tailwind).
- **Ngôn ngữ:** Tiếng Việt (nhãn, thông báo); thuật ngữ kỹ thuật giữ tiếng Anh khi cần.
- **Responsive:** Desktop-first; hỗ trợ 3 breakpoint: mobile (≥360px), tablet (≥768px), desktop (≥1280px).
- **Theme:** Sáng/mặc định; color palette thống nhất (primary, success, danger, warning, neutral).
- **Accessibility cơ bản:** focus state rõ, label cho input, contrast đạt AA cho text chính.

### 5.1.2. Danh sách màn hình
| Mã | Màn hình | Route | Mô tả |
|----|----------|-------|-------|
| UI-AUTH-01 | Đăng nhập | `/login` | Email, mật khẩu, link đăng ký |
| UI-AUTH-02 | Đăng ký | `/register` | Email, họ tên, mật khẩu, xác nhận |
| UI-AUTH-03 | Hồ sơ | `/profile` | Xem/sửa tên, đổi mật khẩu |
| UI-DASH-01 | Dashboard | `/dashboard` | Thẻ tổng hợp, biểu đồ, chủ đề yếu, gợi ý |
| UI-SUB-01 | Danh sách môn | `/subjects` | Tìm kiếm, phân trang, tạo/sửa/xóa |
| UI-SUB-02 | Chi tiết môn | `/subjects/:id` | Chương, tài liệu, câu hỏi của môn |
| UI-MAT-01 | Tài liệu | `/materials` | Upload, danh sách, trạng thái xử lý |
| UI-QB-01 | Ngân hàng câu hỏi | `/questions` | Lọc theo môn/chương/độ khó, CRUD |
| UI-QB-02 | Form câu hỏi | `/questions/new`, `/questions/:id/edit` | 4 đáp án, chọn đáp án đúng |
| UI-AI-01 | AI tạo câu hỏi | `/ai/generate` | Chọn môn/tài liệu/chương/số câu/độ khó → preview |
| UI-AI-02 | Preview & duyệt | (trong UI-AI-01) | Tick chọn câu, sửa, lưu |
| UI-EXAM-01 | Tạo đề | `/exams/new` | Chọn môn, số câu, độ khó, thời gian |
| UI-EXAM-02 | Phòng thi | `/exams/:id` | Câu hỏi, điều hướng, đánh dấu, countdown |
| UI-EXAM-03 | Kết quả | `/exams/:id/result` | Điểm, đúng/sai, giải thích AI |
| UI-EXAM-04 | Lịch sử | `/exams/history` | Danh sách bài đã làm |
| UI-ANA-01 | Phân tích | `/analytics` | Theo môn/chương, chủ đề yếu, tiến bộ |

### 5.1.3. Nguyên tắc UX
- Mọi thao tác phá hủy (xóa, nộp bài) phải có **confirm**.
- Tác vụ AI hiển thị **progress/loading** và cho phép hủy/thử lại khi timeout.
- Lỗi hiển thị dạng toast/inline, không lộ stack trace.
- Trạng thái rỗng (empty state) có hướng dẫn hành động.

## 5.2. Software Interface Requirements

| Hệ thống ngoài | Giao thức | Mục đích | Dữ liệu trao đổi |
|----------------|-----------|----------|------------------|
| Google Gemini API | HTTPS REST | Sinh câu hỏi, giải thích, phân tích | Prompt text + JSON response |
| OpenAI API (adapter dự phòng) | HTTPS REST | Cùng mục đích, thay thế Gemini | Chat Completions JSON |
| MySQL 8 | JDBC | Lưu trữ dữ liệu | Entity/query |
| File System (volume) | OS | Lưu tài liệu upload | Binary file |
| GitHub Actions | CI/CD | Build/test/deploy | Workflow YAML |
| Nginx | Reverse proxy | Serve frontend + proxy API + TLS | HTTP/HTTPS |

### 5.2.1. AI Provider Interface (tóm tắt)
- **Request:** nội dung tài liệu (đã cắt theo token budget) + tham số sinh câu hỏi.
- **Response mong đợi:** JSON array câu hỏi theo schema (xem Chương 7).
- **Xử lý:** timeout, retry, validate, fallback. API key nằm ở backend.

### 5.2.2. Database Interface
- Kết nối qua connection pool (HikariCP).
- Charset `utf8mb4`, timezone UTC.
- Migration quản lý bằng Flyway (khuyến nghị) hoặc `ddl-auto=validate` + script SQL.

## 5.3. Hardware Interface Requirements
- Không có phần cứng chuyên dụng.
- **Client:** thiết bị có trình duyệt hiện đại, RAM ≥ 4GB (khuyến nghị).
- **Server:** VPS ≥ 2 vCPU / 2–4GB RAM / ≥ 20GB SSD.
- **Storage:** volume cho file upload + MySQL data.

## 5.4. API Interface Requirements

### 5.4.1. Chuẩn chung
- **Base path:** `/api/v1`
- **Content-Type:** `application/json` (upload: `multipart/form-data`).
- **Auth:** `Authorization: Bearer <access_token>` cho endpoint bảo vệ.
- **Phân trang:** `page` (0-based), `size` (mặc định 20, max 100), `sort`.
- **Ngôn ngữ lỗi:** message tiếng Việt; `code` tiếng Anh.

### 5.4.2. Response thành công
```json
{
  "success": true,
  "message": "Thành công",
  "data": { },
  "timestamp": "2026-01-01T10:00:00Z"
}
```

### 5.4.3. Response lỗi
```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Dữ liệu không hợp lệ",
    "details": [{ "field": "email", "message": "Email sai định dạng" }]
  },
  "timestamp": "2026-01-01T10:00:00Z"
}
```

### 5.4.4. Phân trang
```json
{
  "success": true,
  "data": {
    "items": [],
    "page": 0,
    "size": 20,
    "totalItems": 0,
    "totalPages": 0
  },
  "timestamp": "..."
}
```

### 5.4.5. Mã lỗi chuẩn
| HTTP | Code | Khi nào |
|------|------|---------|
| 400 | `VALIDATION_ERROR` | Dữ liệu đầu vào sai |
| 401 | `UNAUTHORIZED` / `INVALID_CREDENTIALS` / `INVALID_REFRESH_TOKEN` | Chưa/không xác thực |
| 403 | `FORBIDDEN` / `ACCOUNT_LOCKED` | Không đủ quyền |
| 404 | `NOT_FOUND` | Không tồn tại/không sở hữu |
| 409 | `EMAIL_ALREADY_EXISTS` / `EXAM_ALREADY_SUBMITTED` / `RESOURCE_CONFLICT` | Xung đột trạng thái |
| 413 | `FILE_TOO_LARGE` | File quá lớn |
| 415 | `UNSUPPORTED_FILE_TYPE` | Sai định dạng file |
| 422 | `NOT_ENOUGH_QUESTIONS` | Không đủ câu tạo đề |
| 429 | `RATE_LIMIT_EXCEEDED` | Vượt giới hạn |
| 500 | `INTERNAL_ERROR` | Lỗi hệ thống |
| 502 | `AI_INVALID_RESPONSE` | AI trả sai schema |
| 503 | `AI_UNAVAILABLE` | AI timeout/quota/mất kết nối |

> Danh sách endpoint chi tiết xem [11-api-specification.md](11-api-specification.md) và OpenAPI tại `/swagger-ui`.
