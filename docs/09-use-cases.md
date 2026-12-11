# 6.1. Use Case Specification

## 6.1.1. Actors
| Actor | Mô tả | Quyền |
|-------|-------|-------|
| Guest | Người chưa đăng nhập | Đăng ký, đăng nhập |
| Student | Người dùng chính | Toàn bộ dữ liệu học tập của mình |
| Teacher (mở rộng) | Giảng viên | Chia sẻ tài liệu/ngân hàng câu hỏi (ngoài MVP) |
| Admin (tối thiểu) | Quản trị | Quản lý user/giám sát (ngoài MVP) |
| AI Provider | Hệ thống ngoài (Gemini/OpenAI) | Sinh nội dung theo yêu cầu backend |

## 6.1.2. Use Case Diagram
```mermaid
flowchart LR
    Guest[Guest]
    Student[Student]
    Admin[Admin]
    AI[(AI Provider)]

    Guest --> UC1[Đăng ký]
    Guest --> UC2[Đăng nhập]
    Student --> UC2
    Student --> UC3[Quản lý hồ sơ]
    Student --> UC4[Quản lý môn/chương]
    Student --> UC5[Quản lý tài liệu]
    Student --> UC6[Quản lý ngân hàng câu hỏi]
    Student --> UC7[Sinh câu hỏi bằng AI]
    Student --> UC8[Tạo đề thi]
    Student --> UC9[Làm bài & nộp]
    Student --> UC10[Xem kết quả/lịch sử]
    Student --> UC11[Xem phân tích/dashboard]
    Student --> UC12[AI giải thích đáp án]
    UC7 --> AI
    UC12 --> AI
    Admin --> UC13[Quản lý người dùng]
```

## 6.1.3. Danh sách Use Case
| ID | Use Case | Actor | Mức độ |
|----|----------|-------|--------|
| UC-01 | Đăng ký tài khoản | Guest | Must |
| UC-02 | Đăng nhập | Guest/Student | Must |
| UC-03 | Đăng xuất / làm mới token | Student | Must |
| UC-04 | Quản lý hồ sơ | Student | Should |
| UC-05 | Quản lý môn học & chương | Student | Must |
| UC-06 | Upload & trích xuất tài liệu | Student | Must |
| UC-07 | Quản lý ngân hàng câu hỏi | Student | Must |
| UC-08 | Sinh câu hỏi bằng AI & duyệt | Student | Must |
| UC-09 | Tạo đề thi | Student | Must |
| UC-10 | Làm bài & nộp bài | Student | Must |
| UC-11 | Xem kết quả & lịch sử | Student | Must |
| UC-12 | Xem phân tích & dashboard | Student | Should |
| UC-13 | AI giải thích đáp án | Student | Should |
| UC-14 | AI phân tích & gợi ý ôn tập | Student | Could |
| UC-15 | Quản lý người dùng | Admin | Could |

## 6.1.4. Đặc tả chi tiết một số Use Case

### UC-01 – Đăng ký tài khoản
- **Actor chính:** Guest
- **Mục tiêu:** Tạo tài khoản để sử dụng hệ thống.
- **Preconditions:** Chưa đăng nhập.
- **Trigger:** Người dùng mở form đăng ký.
- **Main Flow:**
  1. Hệ thống hiển thị form (email, họ tên, mật khẩu, xác nhận).
  2. Người dùng nhập và gửi.
  3. Hệ thống validate dữ liệu.
  4. Kiểm tra email chưa tồn tại.
  5. Hash mật khẩu, lưu user role STUDENT.
  6. Trả kết quả thành công, chuyển tới đăng nhập.
- **Alternative Flow:**
  - 3a. Dữ liệu hợp lệ nhưng mật khẩu yếu → thông báo quy tắc, quay lại form.
- **Exception Flow:**
  - Email đã tồn tại → 409, hiển thị lỗi.
  - Lỗi hệ thống → 500, thông báo thử lại.
- **Postconditions:** Tài khoản được tạo; mật khẩu hash.
- **Business Rules:** Email duy nhất; mật khẩu ≥ 8 ký tự gồm chữ + số.
- **Liên kết FR:** FR-AUTH-001.

### UC-06 – Upload & trích xuất tài liệu
- **Actor chính:** Student
- **Mục tiêu:** Đưa tài liệu vào hệ thống để dùng sinh câu hỏi.
- **Preconditions:** Đã đăng nhập; có subject thuộc user.
- **Main Flow:**
  1. Chọn file PDF/DOCX + subject + chapter.
  2. Hệ thống kiểm tra loại & dung lượng.
  3. Lưu file (UUID) + metadata.
  4. Trích xuất text (async) → cập nhật status READY/FAILED.
  5. Hiển thị tài liệu trong danh sách kèm trạng thái.
- **Alternative Flow:** DOCX nếu thư viện POI khả dụng; nếu không hỗ trợ → thông báo.
- **Exception Flow:** Sai loại → 415; quá 20MB → 413; file lỗi → FAILED.
- **Postconditions:** Tài liệu lưu; text trích xuất (nếu được).
- **Liên kết FR:** FR-MAT-001..006.

### UC-08 – Sinh câu hỏi bằng AI & duyệt
- **Actor chính:** Student
- **Actor phụ:** AI Provider
- **Mục tiêu:** Tạo nhanh câu hỏi trắc nghiệm từ tài liệu.
- **Preconditions:** Material READY thuộc user; còn quota AI.
- **Main Flow:**
  1. Chọn subject/material/chapter/số câu/độ khó.
  2. Backend lấy text, gọi AI với prompt + schema.
  3. AI trả JSON.
  4. Backend validate schema + nghiệp vụ, loại câu lỗi/trùng.
  5. Trả preview cho người dùng.
  6. Người dùng chọn/sửa câu, xác nhận lưu.
  7. Backend re-validate và lưu (transaction) với source=AI.
- **Alternative Flow:**
  - 4a. AI trả ít hơn yêu cầu → preview kèm cảnh báo.
  - 6a. Người dùng hủy → không lưu gì.
- **Exception Flow:**
  - Timeout/quota → 503; không lưu.
  - JSON sai toàn bộ → 502.
  - Batch duyệt có câu lỗi → rollback, thông báo.
- **Postconditions:** Chỉ câu đã duyệt được lưu.
- **Business Rules:** AI không tự ghi DB; đúng 1 đáp án đúng/câu.
- **Liên kết FR:** FR-AI-001..007.

### UC-10 – Làm bài & nộp bài
- **Actor chính:** Student
- **Mục tiêu:** Luyện thi và nhận điểm.
- **Preconditions:** Có exam IN_PROGRESS thuộc user.
- **Main Flow:**
  1. Hệ thống hiển thị câu hỏi + countdown (không hiện đáp án đúng).
  2. Người dùng chọn đáp án, đánh dấu câu cần xem lại, chuyển câu.
  3. Hệ thống lưu đáp án liên tục.
  4. Người dùng nộp bài (có xác nhận).
  5. Hệ thống khóa exam, chấm điểm, lưu kết quả.
  6. Hiển thị điểm + đúng/sai.
- **Alternative Flow:**
  - 4a. Hết thời gian → hệ thống auto-submit.
- **Exception Flow:**
  - Nộp lần 2 → trả kết quả hiện có (idempotent) / 409.
  - Sửa sau nộp → 409.
- **Postconditions:** Exam SUBMITTED; kết quả bất biến.
- **Business Rules:** score ∈ [0,10]; không sửa sau nộp.
- **Liên kết FR:** FR-EXAM-001..008.

### UC-12 – Xem phân tích & Dashboard
- **Actor chính:** Student
- **Mục tiêu:** Hiểu tiến bộ và chủ đề yếu.
- **Preconditions:** Đã đăng nhập (có thể chưa có bài thi).
- **Main Flow:**
  1. Hệ thống tổng hợp dữ liệu exam đã nộp.
  2. Trả thẻ tổng hợp + biểu đồ tiến bộ + chủ đề yếu.
  3. Người dùng xem chi tiết theo môn/chương.
- **Exception Flow:** Chưa có dữ liệu → hiển thị empty state + hướng dẫn.
- **Postconditions:** Không thay đổi dữ liệu.
- **Liên kết FR:** FR-ANA-001..005, FR-DASH-001..003.

### UC-13 – AI giải thích đáp án
- **Actor chính:** Student
- **Actor phụ:** AI Provider
- **Preconditions:** Exam đã nộp hoặc có câu hỏi cụ thể.
- **Main Flow:** Gửi câu hỏi + đáp án đúng + đáp án đã chọn + ngữ cảnh → AI trả giải thích → hiển thị.
- **Exception Flow:** AI lỗi → thông báo, cho thử lại; không chặn xem điểm.
- **Postconditions:** Không thay đổi dữ liệu làm bài.
- **Liên kết FR:** FR-AI-EXPL-001.
