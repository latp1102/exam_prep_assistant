# SRS – Chương 4. Non-functional Requirements

> Mỗi NFR có **ID**, **mô tả đo lường được**, **cách kiểm thử** và **tiêu chí nghiệm thu**.

## 4.1. Security (NFR-SEC)

| ID | Yêu cầu | Tiêu chí kiểm thử | Acceptance Criteria |
|----|---------|-------------------|---------------------|
| NFR-SEC-001 | Mật khẩu lưu bằng BCrypt (strength ≥ 10), không bao giờ log/trả plaintext | Tạo user, kiểm tra cột `password_hash`; grep log | AC: hash bắt đầu `$2a$10`; không có plaintext trong DB/log/response |
| NFR-SEC-002 | API bảo vệ bằng JWT; mọi endpoint trừ auth yêu cầu token hợp lệ | Gọi API không token | AC: 401 |
| NFR-SEC-003 | Access token hết hạn 15 phút; refresh 7 ngày; refresh rotation | Chờ/giả lập hết hạn | AC: token hết hạn bị từ chối; refresh cũ không tái sử dụng |
| NFR-SEC-004 | Cách ly dữ liệu: mọi query scope theo user hiện tại | Test IDOR (truy cập id user khác) | AC: 100% bị 403/404, không lộ dữ liệu |
| NFR-SEC-005 | Phân quyền theo role ở server (không chỉ ẩn UI) | Gọi API admin bằng token student | AC: 403 |
| NFR-SEC-006 | Secret (DB password, JWT secret, AI key) chỉ qua env var, không commit | Quét repo, kiểm tra `.gitignore` | AC: không có secret trong lịch sử repo |
| NFR-SEC-007 | Bảo vệ file upload: giới hạn loại/dung lượng, tên file UUID, không thực thi file | Upload file độc hại/đổi đuôi | AC: bị chặn; file lưu không có quyền exec |
| NFR-SEC-008 | Chống SQL Injection qua JPA/parameterized; chống XSS bằng validate/escape | Test payload `' OR 1=1`, `<script>` | AC: không bị inject, script không thực thi |
| NFR-SEC-009 | Cấu hình CORS chỉ cho phép origin frontend | Gọi từ origin lạ | AC: bị chặn |
| NFR-SEC-010 | Rate limit endpoint auth & AI | Gửi nhiều request liên tiếp | AC: vượt ngưỡng → 429 |
| NFR-SEC-011 | HTTPS bắt buộc ở production (Nginx redirect/termination) | Truy cập http | AC: redirect 301/308 sang https |
| NFR-SEC-012 | JWT secret đủ mạnh (≥ 256 bit) và không dùng mặc định | Kiểm tra cấu hình | AC: từ chối khởi động nếu secret yếu/thiếu ở prod |

## 4.2. Performance (NFR-PERF)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-PERF-001 | API CRUD thông thường p95 < 500ms (dataset MVP ≤ 10k bản ghi) | Đo bằng test tải; p95 < 500ms |
| NFR-PERF-002 | API lấy danh sách có phân trang, mặc định ≤ 20 item/trang, tối đa 100 | Response tuân thủ; không trả toàn bộ bảng |
| NFR-PERF-003 | Trích xuất text PDF ≤ 30 trang xử lý < 10s; chạy async, không block request upload | Upload trả nhanh; status chuyển READY trong ≤ 10s |
| NFR-PERF-004 | AI generation 10 câu phản hồi mục tiêu < 45s; có timeout 30–60s | Đo; timeout cấu hình |
| NFR-PERF-005 | Trang dashboard tải < 2s với dữ liệu MVP | Đo Lighthouse/Network |
| NFR-PERF-006 | Có index cho các cột truy vấn thường dùng (user_id, subject_id, chapter_id, email, status) | EXPLAIN cho thấy dùng index |

## 4.3. Reliability & Availability (NFR-REL)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-REL-001 | Lỗi AI/ngoại vi không làm mất dữ liệu người dùng | Không có side-effect DB khi AI fail |
| NFR-REL-002 | AI timeout + retry có backoff (tối đa 2 lần), fallback thông báo rõ | Timeout → 503 trong ngưỡng; log đầy đủ |
| NFR-REL-003 | Nộp bài idempotent | Submit lặp → 1 kết quả |
| NFR-REL-004 | Health check endpoint `/actuator/health` | Trả 200 khi system OK |
| NFR-REL-005 | Khởi động lại container không mất dữ liệu (volume MySQL + file) | Restart → dữ liệu còn nguyên |
| NFR-REL-006 | Transaction cho thao tác nhiều bước (save question+options, grade exam) | Rollback toàn bộ khi lỗi giữa chừng |

## 4.4. Scalability (NFR-SCALE)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-SCALE-001 | Stateless API (JWT) cho phép scale ngang | Không lưu session server-side |
| NFR-SCALE-002 | Hỗ trợ ≥ 50 concurrent users ở MVP mà không lỗi 5xx | Test tải cơ bản |
| NFR-SCALE-003 | Kiến trúc cho phép tách storage (S3) sau này | File service trừu tượng `StorageService` |
| NFR-SCALE-004 | Phân trang + index để tăng trưởng dữ liệu an toàn | Không full-table scan ở endpoint list |

## 4.5. Maintainability (NFR-MAINT)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-MAINT-001 | Layered architecture: controller/service/repository/entity/dto/mapper/security/config/exception/integration.ai/util | Cấu trúc package đúng quy ước |
| NFR-MAINT-002 | Không business logic trong controller; DTO tách entity | Review code |
| NFR-MAINT-003 | Global exception handler trả format lỗi thống nhất | Mọi lỗi đúng schema |
| NFR-MAINT-004 | Config qua `application.yml` + env, không hardcode | Grep code |
| NFR-MAINT-005 | Có README, API docs (Swagger/OpenAPI) | Truy cập `/swagger-ui` |
| NFR-MAINT-006 | Code format nhất quán (Spotless/Checkstyle hoặc convention) | Build không cảnh báo nghiêm trọng |
| NFR-MAINT-007 | Logging có cấu trúc, có correlation id | Log chứa requestId |

## 4.6. Usability (NFR-USE)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-USE-001 | UI responsive cơ bản (desktop-first, hoạt động ≥ 1280px, dùng được ở 360px) | Kiểm tra 3 breakpoint |
| NFR-USE-002 | Thông báo lỗi thân thiện, tiếng Việt, không lộ stack trace | Không có stack trace ở response |
| NFR-USE-003 | Loading state & feedback cho tác vụ AI (có tiến trình) | Có spinner/disable nút |
| NFR-USE-004 | Điều hướng rõ ràng, có breadcrumb/active menu | Review UI |
| NFR-USE-005 | Xác nhận trước thao tác xóa | Có confirm dialog |

## 4.7. Data Integrity (NFR-DATA)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-DATA-001 | Mọi bảng có PK; FK có ràng buộc; unique đúng chỗ | Kiểm tra schema |
| NFR-DATA-002 | Charset utf8mb4, hỗ trợ tiếng Việt | Lưu/đọc tiếng Việt đúng |
| NFR-DATA-003 | Câu hỏi luôn có đúng 1 đáp án đúng ở tầng service + DB constraint hỗ trợ | Test case âm |
| NFR-DATA-004 | Điểm thi trong [0,10], không âm, tối đa 2 chữ số thập phân | Test biên |
| NFR-DATA-005 | Kết quả thi bất biến sau nộp | Không API sửa score |
| NFR-DATA-006 | Xóa có kiểm soát phụ thuộc (FK on delete policy rõ ràng) | Test xóa môn/chương có dữ liệu con |
| NFR-DATA-007 | Soft-delete cho câu hỏi đã dùng trong exam đã nộp (bảo toàn lịch sử) | Lịch sử vẫn xem được sau khi xóa |

## 4.8. AI-specific NFR (NFR-AI)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-AI-001 | AI trả structured JSON theo schema; backend validate 100% trước khi dùng | Câu sai schema không được lưu |
| NFR-AI-002 | Không để AI ghi DB trực tiếp; human-in-the-loop | Không có endpoint AI nào tự persist |
| NFR-AI-003 | API key AI chỉ ở backend, không lộ ra client | Không có key trong bundle JS/response |
| NFR-AI-004 | Timeout + retry + fallback khi quota/mất kết nối | Test giả lập lỗi |
| NFR-AI-005 | Giới hạn nội dung gửi AI theo token budget (cắt/chunk tài liệu dài) | Tài liệu lớn vẫn xử lý an toàn |
| NFR-AI-006 | Log usage AI (token, latency, status) để giám sát chi phí | Có bảng/log |
| NFR-AI-007 | Nội dung AI không chứa dữ liệu user khác | Kiểm tra payload |

## 4.9. Error Handling (NFR-ERR)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-ERR-001 | Response lỗi thống nhất: `{success:false, error:{code,message,details}, timestamp}` | Mọi lỗi đúng schema |
| NFR-ERR-002 | Dùng HTTP status đúng nghĩa (400/401/403/404/409/413/422/429/500/502/503) | Kiểm thử từng loại |
| NFR-ERR-003 | Validation hiển thị theo field | `details` có field + message |
| NFR-ERR-004 | Không lộ stack trace/chi tiết nội bộ | Response lỗi 500 generic |

## 4.10. Logging & Observability (NFR-LOG)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-LOG-001 | Log request quan trọng (login, upload, AI call, submit) | Có log tương ứng |
| NFR-LOG-002 | Không log mật khẩu/token/API key/PII nhạy cảm | Grep log |
| NFR-LOG-003 | Log có level hợp lý (INFO/WARN/ERROR) | Review |
| NFR-LOG-004 | Log AI call kèm duration & status (không kèm nội dung nhạy cảm) | Có bản ghi |

## 4.11. Compliance / Privacy (NFR-PRIV)

| ID | Yêu cầu | Acceptance Criteria |
|----|---------|---------------------|
| NFR-PRIV-001 | Chỉ thu dữ liệu tối thiểu (email, tên, dữ liệu học tập) | Review schema |
| NFR-PRIV-002 | Không chia sẻ nội dung tài liệu cho bên thứ ba ngoài AI provider cần thiết | Chỉ gửi khi user chủ động gọi AI |
| NFR-PRIV-003 | Cho phép user xóa dữ liệu của mình (môn/tài liệu/câu hỏi) | API delete hoạt động |
