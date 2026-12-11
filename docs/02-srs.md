# SOFTWARE REQUIREMENTS SPECIFICATION (SRS)
## AI Study Assistant – Trợ lý ôn thi thông minh

**Phiên bản:** 1.0  
**Ngày:** 2026  
**Chuẩn tham chiếu:** IEEE 29148-2018  
**Tác giả:** Solo Developer (BA / Architect / Developer / PM)  
**Trạng thái:** Baseline cho MVP 20 ngày

---

# Chương 1. Introduction

## 1.1. Purpose
Tài liệu này đặc tả đầy đủ yêu cầu chức năng và phi chức năng cho hệ thống **AI Study Assistant**, làm cơ sở để:
- Thiết kế kiến trúc, database và API.
- Lập Product Backlog / Sprint Backlog và kế hoạch 20 ngày.
- Kiểm thử và nghiệm thu (acceptance).
- Bàn giao, bảo trì và mở rộng.

Tài liệu hướng tới 3 nhóm đọc: (1) người phát triển (chính), (2) người kiểm thử/nghiệm thu, (3) giảng viên/mentor đánh giá dự án.

## 1.2. Project Scope
Hệ thống là một web application full-stack cho phép một người dùng:
1. Quản lý môn học, chương và tài liệu học tập (PDF/DOCX).
2. Sinh câu hỏi trắc nghiệm từ tài liệu bằng AI, có bước duyệt của con người.
3. Thi thử có giới hạn thời gian, chấm điểm tự động, lưu lịch sử bất biến.
4. Phân tích kết quả, xác định chủ đề yếu, xem gợi ý ôn tập.
5. Nhận giải thích đáp án do AI sinh, dựa trên ngữ cảnh câu hỏi/tài liệu.

Chi tiết in/out scope xem [01-project-overview.md](01-project-overview.md).

## 1.3. Definitions and Acronyms
| Thuật ngữ | Định nghĩa |
|-----------|-----------|
| **SRS** | Software Requirements Specification |
| **MVP** | Minimum Viable Product – phiên bản tối thiểu chạy thực tế |
| **JWT** | JSON Web Token – chuẩn xác thực không trạng thái |
| **Access Token** | Token ngắn hạn dùng gọi API |
| **Refresh Token** | Token dài hạn dùng cấp lại access token |
| **User** | Tài khoản người dùng (Student) |
| **Subject** | Môn học |
| **Chapter** | Chương/chủ đề thuộc môn học |
| **Material** | Tài liệu học tập (PDF/DOCX) |
| **Question Bank** | Ngân hàng câu hỏi |
| **Exam** | Một lượt thi/làm bài (attempt) |
| **Attempt** | Phiên làm bài gắn với Exam |
| **LLM** | Large Language Model |
| **AI Generation** | Quá trình AI sinh câu hỏi từ tài liệu |
| **Human Review** | Bước người dùng duyệt câu hỏi AI trước khi lưu |
| **Structured Output** | Đầu ra JSON có schema cố định từ LLM |
| **Data Isolation** | Cách ly dữ liệu giữa các user |
| **Idempotency** | Tính lũy đẳng – gửi lặp không tạo hiệu ứng lặp |

## 1.4. References
1. IEEE 29148-2018 – Systems and software engineering — Life cycle processes — Requirements engineering.
2. ISO/IEC 25010:2011 – Systems and software Quality Requirements and Evaluation (SQuaRE).
3. OWASP ASVS 4.0 – Application Security Verification Standard.
4. Spring Boot 3.x Reference Documentation.
5. Google Gemini API Documentation (Structured Output / JSON mode).
6. Apache PDFBox 2.x Documentation.
7. React 18 / React Router v6 Documentation.
8. MySQL 8.0 Reference Manual.
9. Scrum Guide 2020.
10. Tài liệu dự án: `docs/01-project-overview.md`.

## 1.5. Document Overview
| Chương | Nội dung |
|--------|----------|
| Ch.1 | Giới thiệu, thuật ngữ, tài liệu tham chiếu |
| Ch.2 | Mô tả tổng quan sản phẩm |
| Ch.3 | Yêu cầu chức năng (FR) |
| Ch.4 | Yêu cầu phi chức năng (NFR) |
| Ch.5 | Yêu cầu giao diện ngoài (UI / Software / API) |
| Ch.6 | Yêu cầu database và ERD |
| Ch.7 | Yêu cầu AI |
| Ch.8 | Tiêu chí nghiệm thu |

---

# Chương 2. Overall Description

## 2.1. Product Perspective
AI Study Assistant là một ứng dụng web **monolithic, 3 lớp**, tự chứa (self-contained), triển khai bằng Docker. Hệ thống giao tiếp với các dịch vụ ngoài:

```
[Browser: React SPA]
        | HTTPS / REST JSON
        v
[Nginx] --reverse proxy--> [Spring Boot API] --JDBC--> [MySQL 8]
                                   |
                                   +--HTTPS--> [Gemini / OpenAI API]
                                   |
                                   +--> [Local File Storage / Docker volume]
```

- **Không** dùng microservices (ràng buộc phạm vi).
- AI chỉ là **outbound integration**; backend giữ toàn quyền nghiệp vụ và ghi DB.
- File tài liệu lưu local volume, metadata lưu MySQL.

## 2.2. Product Functions (tổng hợp)
| Nhóm | Chức năng chính |
|------|-----------------|
| Authentication | Đăng ký, đăng nhập, refresh, logout, hồ sơ |
| Authorization | Phân quyền role; cách ly dữ liệu theo user |
| Subject Management | CRUD môn học & chương, tìm kiếm |
| Material Management | Upload, kiểm tra, trích xuất text, quản lý |
| Question Bank | CRUD câu hỏi & đáp án, phân loại, lọc |
| AI Generation | Sinh câu hỏi, validate, preview, duyệt |
| Examination | Tạo đề, làm bài, nộp, chấm điểm, chống trùng |
| Analytics | Thống kê điểm, chương yếu, tiến bộ |
| AI Explanation | Giải thích đáp án, phân tích kết quả |
| Dashboard | Tổng hợp số liệu & gợi ý |
| Admin (tối thiểu) | Quản lý user/cấu hình (mở rộng) |

## 2.3. User Classes and Characteristics
| Class | Trình độ | Tần suất | Quyền |
|-------|----------|----------|-------|
| Student | Cơ bản | Hàng ngày | Toàn bộ dữ liệu của chính mình |
| Teacher (mở rộng) | Trung bình | Thường xuyên | Tạo/chia sẻ học liệu, ngân hàng câu hỏi |
| Admin (tối thiểu) | Cao | Ít | Quản lý user, giám sát, cấu hình |

**Đặc điểm chung:** dùng desktop/laptop, trình duyệt hiện đại; cần UI rõ ràng, phản hồi nhanh, thông báo lỗi dễ hiểu.

## 2.4. Operating Environment
| Thành phần | Yêu cầu |
|------------|---------|
| Client | Chrome/Edge/Firefox/Safari phiên bản mới; màn hình ≥ 1280px (responsive cơ bản) |
| Server (production) | Ubuntu 22.04 VPS, ≥ 2 vCPU / 2–4 GB RAM, Docker Engine + Compose |
| Runtime | JRE 17, Node 18 (build-time) |
| Database | MySQL 8.0, utf8mb4 |
| Network | HTTPS bắt buộc ở production; outbound tới AI API |
| Storage | Volume cho file upload (khuyến nghị ≥ 10 GB) |

## 2.5. Design Constraints
1. **DC-01**: Bắt buộc Java 17 + Spring Boot + Spring Security + JWT.
2. **DC-02**: Bắt buộc ReactJS + React Router + Axios + Tailwind CSS.
3. **DC-03**: Bắt buộc MySQL 8, mô hình quan hệ, có PK/FK/unique/index.
4. **DC-04**: Build bằng Gradle; API RESTful.
5. **DC-05**: Triển khai bằng Docker + Docker Compose + Nginx.
6. **DC-06**: Không microservices, không công nghệ vượt nhu cầu.
7. **DC-07**: AI không ghi DB trực tiếp; phải qua validate + human review.
8. **DC-08**: Toàn bộ secret qua environment variables, không commit `.env`.
9. **DC-09**: Tổng thời gian phát triển ≤ 20 ngày, một người.
10. **DC-10**: Ưu tiên MVP chạy thực tế.

## 2.6. Assumptions and Dependencies
**Assumptions**
- A-01: Người dùng có tài liệu PDF/DOCX hợp lệ, có thể trích xuất text.
- A-02: AI API khả dụng phần lớn thời gian nhưng **có thể timeout/hết quota**.
- A-03: Người dùng chấp nhận duyệt câu hỏi AI thủ công.
- A-04: Lưu lượng MVP nhỏ (dưới vài trăm user, đồng thời thấp).
- A-05: VPS có kết nối outbound tới AI provider.

**Dependencies**
- D-01: Google Gemini API (hoặc OpenAI) + API key hợp lệ.
- D-02: MySQL 8 instance.
- D-03: Dịch vụ lưu trữ file (local volume trong MVP).
- D-04: GitHub (repo, Actions) và VPS cho deployment.
- D-05: Thư viện PDFBox/POI cho trích xuất văn bản.

## 2.7. User Roles and Permissions
| Vai trò | Quyền trong MVP |
|---------|-----------------|
| `STUDENT` | Quản lý dữ liệu học tập của chính mình; sử dụng AI, tạo và làm bài thi; xem thống kê của mình |
| `TEACHER` | Được định nghĩa để mở rộng; chưa có workflow chia sẻ/lớp học trong MVP |
| `ADMIN` | Quyền vận hành tối thiểu; không mặc định được đọc nội dung học tập riêng tư của người dùng |

Mọi kiểm tra quyền sở hữu phải được thực hiện ở backend trên từng request. Ẩn nút hoặc ID khó đoán ở giao diện không thay thế kiểm tra phân quyền.

## 2.8. Product States and Business Definitions
- Material có trạng thái `PROCESSING`, `READY` hoặc `FAILED`; chỉ `READY` mới được dùng để sinh câu hỏi.
- Exam có trạng thái `IN_PROGRESS`, `SUBMITTED` hoặc `EXPIRED`; kết quả sau khi nộp/ hết giờ là bất biến.
- Question có nguồn `MANUAL` hoặc `AI`; nguồn tài liệu AI (nếu có) được lưu để truy xuất.
- Độ khó câu hỏi: `EASY`, `MEDIUM`, `HARD`; yêu cầu tạo đề có thể chọn một mức hoặc trộn.
- Điểm thang 10 được tính từ số câu đúng chia tổng số câu, nhân 10; làm tròn đến 2 chữ số thập phân. Câu bỏ trống tính sai.
- Thời gian làm bài do server quyết định từ `started_at` và thời lượng; đồng hồ giao diện không được gia hạn thời gian.

---

# Chương 3. Functional Requirements

Các yêu cầu dưới đây là yêu cầu kiểm chứng được. `M` là Must-have của MVP; `S` là Should-have. Các chức năng ngoài MVP được ghi rõ là mở rộng, không phải điều kiện nghiệm thu MVP.

## 3.1. Authentication and Profile
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-AUTH-01 | M | Hệ thống phải cho phép khách đăng ký bằng email, họ tên, mật khẩu và xác nhận mật khẩu. Email phải đúng định dạng và duy nhất. |
| FR-AUTH-02 | M | Hệ thống phải lưu mật khẩu dưới dạng hash BCrypt; không lưu hoặc trả mật khẩu dạng rõ. |
| FR-AUTH-03 | M | Hệ thống phải xác thực thông tin đăng nhập và trả thông báo chung khi email/mật khẩu không hợp lệ, không tiết lộ tài khoản nào tồn tại. |
| FR-AUTH-04 | M | Khi đăng nhập thành công, hệ thống phải cấp access token JWT có thời hạn ngắn và refresh token có thời hạn dài hơn. |
| FR-AUTH-05 | S | Hệ thống phải cho phép đổi access token bằng refresh token; refresh token phải được lưu dạng hash, có thể thu hồi và được rotation khi refresh thành công. |
| FR-AUTH-06 | M | Hệ thống phải cho phép đăng xuất bằng cách thu hồi refresh token hiện tại. |
| FR-AUTH-07 | M | API yêu cầu xác thực phải từ chối request thiếu, sai định dạng, hết hạn hoặc đã bị thu hồi token. |
| FR-AUTH-08 | M | Người dùng phải xem và cập nhật hồ sơ cơ bản của mình; không được đọc hoặc sửa hồ sơ người khác nếu không có quyền được cấp. |

## 3.2. Subject and Chapter Management
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-SUB-01 | M | Người dùng phải tạo, xem, sửa và xóa môn học thuộc tài khoản của mình. |
| FR-SUB-02 | M | Tên môn học là bắt buộc; hệ thống phải từ chối tên rỗng và tên trùng trong phạm vi cùng một người dùng. |
| FR-SUB-03 | M | Người dùng phải tìm kiếm và liệt kê môn học của mình; danh sách lớn phải hỗ trợ phân trang. |
| FR-SUB-04 | M | Người dùng phải tạo, xem, sửa và xóa chương thuộc một môn học của mình. |
| FR-SUB-05 | M | Chương không được gắn vào môn học của người khác; `orderIndex` được dùng để sắp xếp chương khi có cung cấp. |
| FR-SUB-06 | M | Khi môn/chương đang có dữ liệu phụ thuộc, hệ thống phải áp dụng chính sách xóa nhất quán và thông báo rõ; không được xóa âm thầm lịch sử bài thi. |

## 3.3. Material Management
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-MAT-01 | M | Người dùng phải tải PDF lên và gắn tài liệu với môn học của mình; gắn chương là tùy chọn. |
| FR-MAT-02 | S | Hệ thống phải hỗ trợ DOCX theo cùng quy trình tải lên và trích xuất văn bản. |
| FR-MAT-03 | M | Hệ thống phải giới hạn dung lượng tối đa 20 MB/tệp, kiểm tra phần mở rộng, MIME type và chữ ký nội dung; từ chối định dạng không hỗ trợ. |
| FR-MAT-04 | M | Tệp phải được lưu ngoài webroot bằng tên lưu trữ an toàn, không dùng trực tiếp tên tệp do người dùng cung cấp làm đường dẫn. |
| FR-MAT-05 | M | Sau khi tải lên, hệ thống phải trích xuất văn bản và cập nhật trạng thái `PROCESSING` → `READY` hoặc `FAILED`; lỗi phải có thông tin có thể hành động cho người dùng. |
| FR-MAT-06 | M | Hệ thống phải cho phép xem danh sách/chi tiết tài liệu, lọc theo môn, chương, trạng thái và tìm kiếm theo tên. |
| FR-MAT-07 | M | Người dùng phải xóa được tài liệu của mình; xóa phải xử lý cả metadata và tệp tương ứng theo chính sách lưu trữ đã cấu hình. |
| FR-MAT-08 | M | Chỉ chủ sở hữu tài liệu mới được xem, tải, xóa hoặc sử dụng nội dung trích xuất; mọi thao tác phải được kiểm tra ở backend. |

## 3.4. Question Bank
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-Q-01 | M | Người dùng phải tạo câu hỏi trắc nghiệm thủ công, gắn với môn học và tùy chọn chương/tài liệu. |
| FR-Q-02 | M | Mỗi câu hỏi phải có nội dung, độ khó, ít nhất 2 lựa chọn và đúng một lựa chọn được đánh dấu là đáp án đúng. |
| FR-Q-03 | M | Người dùng phải xem, sửa và xóa câu hỏi của mình; câu hỏi được tham chiếu bởi lịch sử đã nộp phải được giữ nguyên trong snapshot lịch sử hoặc không cho sửa/xóa làm thay đổi kết quả cũ. |
| FR-Q-04 | M | Danh sách câu hỏi phải hỗ trợ lọc theo môn, chương, độ khó và tìm kiếm nội dung; danh sách phải phân trang. |
| FR-Q-05 | M | Hệ thống phải lưu nguồn câu hỏi (`MANUAL`/`AI`) và tài liệu nguồn nếu có. |

## 3.5. AI Question Generation and Review
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-AI-01 | M | Người dùng phải chọn tài liệu `READY`, môn học, số câu (1–20) và độ khó để yêu cầu sinh câu hỏi. |
| FR-AI-02 | M | Backend phải xác thực quyền sở hữu tài liệu và quan hệ môn/chương trước khi gửi nội dung tới nhà cung cấp AI. |
| FR-AI-03 | M | Kết quả AI phải được parse, kiểm tra schema và quy tắc nghiệp vụ; mỗi câu phải có đúng một đáp án đúng. |
| FR-AI-04 | M | Kết quả sinh phải được trả về dạng preview, không ghi vào ngân hàng câu hỏi hoặc dữ liệu học tập trước khi người dùng duyệt. |
| FR-AI-05 | M | Người dùng phải được chọn/bỏ chọn và chỉnh sửa nội dung, lựa chọn, đáp án đúng, độ khó và giải thích trước khi xác nhận lưu. |
| FR-AI-06 | M | Backend phải kiểm tra lại toàn bộ dữ liệu đã chỉnh sửa trước khi lưu; lưu batch được duyệt trong một transaction. Batch lỗi phải rollback toàn bộ. |
| FR-AI-07 | M | Hệ thống phải báo lỗi rõ ràng khi AI không khả dụng, hết quota, trả dữ liệu không hợp lệ hoặc tài liệu chưa sẵn sàng; không tạo câu hỏi giả hoặc dữ liệu lưu dở dang. |
| FR-AI-08 | S | Hệ thống nên phát hiện câu trùng trong cùng một batch và cảnh báo/loại trùng trước khi người dùng duyệt. |

## 3.6. Exam Creation and Taking
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-EX-01 | M | Người dùng phải tạo bài thi theo môn, tùy chọn chương, số câu, độ khó và thời lượng. |
| FR-EX-02 | M | Hệ thống phải chỉ lấy câu hỏi thuộc phạm vi người dùng và điều kiện đã chọn; nếu không đủ câu, phải từ chối tạo đề và nêu số lượng khả dụng. |
| FR-EX-03 | M | Khi bắt đầu, hệ thống phải lưu snapshot câu hỏi và lựa chọn của đề để chỉnh sửa ngân hàng sau đó không làm thay đổi bài thi đang làm hoặc lịch sử đã nộp. |
| FR-EX-04 | M | Trong khi thi, hệ thống phải hiển thị câu hỏi/lựa chọn nhưng không gửi đáp án đúng về client. |
| FR-EX-05 | M | Người dùng phải chọn/bỏ chọn đáp án và đánh dấu câu cần xem lại; việc lưu đáp án không được làm lộ đáp án đúng. |
| FR-EX-06 | M | Backend phải xác định hết giờ dựa trên thời điểm bắt đầu và thời lượng; hết giờ thì bài thi được đóng và chấm như bài đã nộp. |
| FR-EX-07 | M | Người dùng phải nộp bài chủ động trước khi hết giờ; thao tác nộp phải chấm điểm tự động và lưu thời gian nộp. |
| FR-EX-08 | M | Thao tác nộp phải idempotent: gửi lặp hoặc gửi đồng thời không tạo nhiều kết quả; mọi phản hồi sau lần nộp đầu phải nhất quán với kết quả đã lưu. |
| FR-EX-09 | M | Kết quả phải chứa tổng câu, câu đúng/sai/bỏ trống, điểm và trạng thái; không cho sửa đáp án sau khi nộp. |
| FR-EX-10 | M | Người dùng phải xem lại lịch sử và chi tiết bài thi của mình; không được truy cập bài thi của tài khoản khác. |

## 3.7. Analytics, Dashboard and Recommendations
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-AN-01 | M | Dashboard phải tổng hợp số môn, tài liệu, câu hỏi, số bài đã nộp và điểm gần đây của người dùng hiện tại. |
| FR-AN-02 | M | Hệ thống phải tính điểm trung bình, tỷ lệ đúng và xu hướng điểm từ các bài đã nộp; bài đang làm không được tính. |
| FR-AN-03 | S | Người dùng phải xem thống kê theo môn và chương, gồm số lượt làm, độ chính xác và điểm/thời gian khi có dữ liệu. |
| FR-AN-04 | S | Hệ thống phải xác định nội dung cần ôn dựa trên kết quả thực tế; nhóm có ít dữ liệu phải được đánh dấu mẫu nhỏ, không khẳng định chắc chắn là điểm yếu. |
| FR-AN-05 | M | Mọi truy vấn thống kê phải giới hạn theo người dùng; dữ liệu dashboard không được trộn giữa các tài khoản. |
| FR-AN-06 | S | Dashboard phải cung cấp liên kết hành động phù hợp, như mở môn/chương cần ôn hoặc tạo bài luyện tập. |

## 3.8. AI Explanation
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-EXPL-01 | S | Người dùng phải yêu cầu giải thích câu trả lời sau khi bài thi đã nộp hoặc ở màn hình xem lại được phép. |
| FR-EXPL-02 | S | Giải thích phải nhận ngữ cảnh câu hỏi, các lựa chọn, đáp án đúng, lựa chọn của người dùng và trích đoạn tài liệu nếu có. |
| FR-EXPL-03 | S | Hệ thống phải nêu rõ khi không đủ căn cứ từ tài liệu; nội dung AI chỉ mang tính tham khảo và không được thay đổi điểm/kết quả. |
| FR-EXPL-04 | S | Lỗi nhà cung cấp AI phải được hiển thị mà không làm mất kết quả bài thi hoặc ngăn người dùng xem đáp án đã chấm. |

## 3.9. Administration and Audit
| ID | Ưu tiên | Yêu cầu |
|----|---------|---------|
| FR-ADM-01 | M | Tài khoản đăng ký mới phải được gán role `STUDENT`; không cho phép người dùng tự cấp role đặc quyền qua request. |
| FR-ADM-02 | S | Hệ thống phải ghi log kỹ thuật cho sự kiện xác thực, lỗi hệ thống và lần gọi AI ở mức cần thiết; không ghi mật khẩu, token hoặc toàn bộ nội dung tài liệu. |
| FR-ADM-03 | Could | Công cụ quản trị đầy đủ user, cấu hình AI và audit được để ngoài MVP, trừ seed/admin operation cần thiết để vận hành. |

---

# Chương 4. Non-Functional Requirements

| ID | Nhóm | Ưu tiên | Yêu cầu |
|----|------|---------|---------|
| NFR-PERF-01 | Hiệu năng | M | Với tải MVP tối đa 50 request đồng thời, 95% API đọc/ghi thông thường phải phản hồi trong 2 giây, không tính thời gian gọi nhà cung cấp AI hoặc trích xuất file. |
| NFR-PERF-02 | Hiệu năng | M | Danh sách có thể tăng trưởng phải phân trang; kích thước trang mặc định 20, tối đa 100. |
| NFR-PERF-03 | Hiệu năng | M | Tác vụ gọi AI và trích xuất tài liệu phải có timeout hữu hạn; không giữ request hoặc transaction DB mở trong lúc chờ lâu nếu không cần thiết. |
| NFR-SEC-01 | Bảo mật | M | Production chỉ phục vụ qua HTTPS; secret/JWT signing key/AI key/DB password phải cấu hình ngoài source code. |
| NFR-SEC-02 | Bảo mật | M | Mật khẩu phải hash bằng BCrypt; refresh token lưu dạng hash và có thể thu hồi. |
| NFR-SEC-03 | Bảo mật | M | Mỗi API truy cập dữ liệu học tập phải kiểm tra authentication, role và ownership ở server; từ chối truy cập chéo user. |
| NFR-SEC-04 | Bảo mật | M | Upload phải giới hạn loại, dung lượng, tên lưu và vị trí lưu; không cho phép thực thi file tải lên. |
| NFR-SEC-05 | Bảo mật | M | Đáp án đúng không được gửi tới client trong khi bài thi đang `IN_PROGRESS`; token/secret không được xuất hiện trong log hoặc thông báo lỗi. |
| NFR-SEC-06 | Bảo mật | M | Auth và endpoint AI phải có giới hạn tần suất cấu hình được; lỗi không được làm lộ stack trace, câu lệnh SQL hoặc thông tin nội bộ. |
| NFR-PRIV-01 | Riêng tư | M | Nội dung tài liệu chỉ được gửi tới nhà cung cấp AI sau khi người dùng chủ động gọi tính năng; chỉ gửi phần văn bản cần thiết. |
| NFR-PRIV-02 | Riêng tư | M | Log không chứa toàn văn tài liệu, mật khẩu, token hoặc dữ liệu nhạy cảm không cần thiết; quyền lưu giữ log/tài liệu phải được cấu hình và tài liệu hóa. |
| NFR-REL-01 | Tin cậy | M | Lỗi AI, DB hoặc trích xuất phải trả lỗi rõ ràng, không trả dữ liệu thành công giả và không làm lưu một phần giao dịch nghiệp vụ. |
| NFR-REL-02 | Tin cậy | M | Nộp bài, duyệt batch câu hỏi và ghi câu hỏi/đáp án phải có tính nguyên tử và an toàn khi request lặp/đồng thời. |
| NFR-REL-03 | Tin cậy | M | MySQL và file uploads phải nằm trên persistent volumes; quy trình sao lưu/khôi phục phải được mô tả trong hướng dẫn vận hành. |
| NFR-USE-01 | Khả dụng | M | Giao diện phải có trạng thái loading, empty, success và lỗi có thể hiểu được cho các luồng chính. |
| NFR-USE-02 | Khả dụng | M | Giao diện phải dùng được trên desktop và responsive cơ bản ở màn hình nhỏ; các biểu mẫu phải có nhãn, validation và thông báo lỗi. |
| NFR-COMP-01 | Tương thích | M | Frontend hỗ trợ các phiên bản hiện hành của Chrome, Edge, Firefox và Safari; không yêu cầu hỗ trợ trình duyệt đã hết vòng đời. |
| NFR-MAINT-01 | Bảo trì | M | Backend phải tách controller/service/repository/integration; frontend tổ chức theo feature; entity không được trả trực tiếp qua API. |
| NFR-MAINT-02 | Bảo trì | M | API phải version dưới `/api/v1`; schema DB có khóa chính/ngoại, unique/index phù hợp và migration được quản lý. |
| NFR-OBS-01 | Quan sát | M | Log phải có timestamp, mức độ và thông tin tương quan request khi khả thi; lỗi 5xx phải có log nội bộ nhưng phản hồi client an toàn. |
| NFR-DEP-01 | Triển khai | M | Hệ thống phải có Docker Compose cho API, web/reverse proxy, MySQL và persistent volumes; cấu hình production không được phụ thuộc file `.env` đã commit. |
| NFR-TEST-01 | Kiểm thử | M | Các quy tắc chấm điểm, quyền sở hữu, validation câu hỏi, trạng thái bài thi và chống nộp lặp phải có kiểm thử tự động. |
| NFR-TEST-02 | Kiểm thử | M | CI phải chạy build và các kiểm tra tự động cốt lõi trước khi triển khai. |

Các ngưỡng trên là mục tiêu nghiệm thu MVP trong môi trường cấu hình tương đương; nhà cung cấp AI và chất lượng mạng bên ngoài không nằm trong cam kết thời gian phản hồi của API.

---

# Chương 5. External Interface Requirements

## 5.1. User Interface
Giao diện là React SPA, tiếng Việt là ngôn ngữ mặc định. Các màn hình tối thiểu:
1. Đăng ký, đăng nhập và cập nhật hồ sơ.
2. Dashboard tổng quan.
3. Danh sách/chi tiết môn học và chương.
4. Danh sách tài liệu, upload và trạng thái trích xuất.
5. Ngân hàng câu hỏi: lọc, tìm kiếm, tạo/sửa/xóa.
6. Sinh câu hỏi AI: chọn tài liệu/độ khó/số câu, preview, chỉnh sửa và duyệt.
7. Tạo đề, màn hình làm bài có đồng hồ, lưu câu trả lời/đánh dấu và xác nhận nộp.
8. Kết quả, xem lại câu trả lời và lịch sử bài thi.
9. Thống kê theo môn/chương và giải thích AI (khi khả dụng).

Giao diện phải ngăn thao tác nguy hiểm bằng xác nhận phù hợp (xóa, nộp bài); không hiển thị đáp án trong lúc thi. Trạng thái lưu câu trả lời, hết giờ, lỗi mạng và lỗi AI phải được phân biệt.

## 5.2. Software Interfaces
| Hệ thống | Giao tiếp | Yêu cầu |
|----------|-----------|---------|
| React SPA ↔ Spring Boot | REST/JSON qua HTTPS | JSON UTF-8; upload sử dụng multipart; API version `/api/v1` |
| Spring Boot ↔ MySQL | JDBC/JPA | MySQL 8, `utf8mb4`; truy vấn có tham số, migration có kiểm soát |
| Spring Boot ↔ Gemini/OpenAI | HTTPS outbound | API key chỉ ở backend; timeout, retry có giới hạn và validate response |
| Spring Boot ↔ File volume | Filesystem | Tệp được lưu ngoài webroot; metadata và tệp được liên kết bằng định danh nội bộ |
| Nginx ↔ Browser/API | HTTP(S) | Serve SPA, reverse proxy API, HTTPS/TLS ở production và security headers |

## 5.3. API Interface
- Base URL theo môi trường, base path `/api/v1`.
- Request/response JSON dùng UTF-8; upload tài liệu dùng `multipart/form-data`.
- Endpoint cần xác thực nhận `Authorization: Bearer <access_token>`, ngoại trừ đăng ký và đăng nhập.
- Response thành công dùng cấu trúc thống nhất `{success, message?, data?, timestamp}`; lỗi dùng `{success:false, error:{code,message,details?}, timestamp}`.
- Mã lỗi `code` ổn định bằng tiếng Anh; thông báo hiển thị cho người dùng bằng tiếng Việt.
- HTTP status tối thiểu: `200` đọc/cập nhật thành công, `201` tạo thành công, `204` xóa thành công, `400` dữ liệu sai, `401` chưa xác thực, `403` không đủ quyền, `404` không tồn tại/không truy cập được, `409` xung đột trạng thái, `413` quá dung lượng, `422` không đủ dữ liệu nghiệp vụ, `429` vượt giới hạn, `5xx` lỗi dịch vụ.
- Danh sách hỗ trợ `page` (0-based), `size` (mặc định 20, tối đa 100), `sort` và bộ lọc phù hợp.

### 5.3.1. Endpoint groups
| Nhóm | Endpoint chính | Mục đích |
|------|----------------|---------|
| Authentication | `/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`, `/users/me` | Tài khoản, token, hồ sơ |
| Subjects/chapters | `/subjects`, `/subjects/{id}`, `/chapters` | Quản lý môn và chương |
| Materials | `/materials`, `/materials/upload`, `/materials/{id}` | Upload, trạng thái, truy xuất/xóa tài liệu |
| Questions | `/questions`, `/questions/{id}` | Ngân hàng câu hỏi |
| AI | `/ai/questions/generate`, `/ai/questions/approve`, `/ai/explain` | Sinh preview, duyệt và giải thích |
| Exams | `/exams`, `/exams/{id}`, `/exams/{id}/answers`, `/exams/{id}/submit` | Tạo, làm, nộp và xem bài thi |
| Analytics | `/analytics/dashboard`, `/analytics/subject/{id}`, `/analytics/chapter/{id}` | Dashboard và thống kê |

Chi tiết request/response cho từng endpoint được quản lý tại [11-api-specification.md](11-api-specification.md); nếu khác biệt, hợp đồng API được cập nhật đồng bộ với yêu cầu nghiệp vụ tại chương này.

## 5.4. Communication and Error Handling
- Client phải xử lý riêng lỗi xác thực, validation, quyền truy cập, giới hạn tần suất và lỗi dịch vụ ngoài.
- Khi access token hết hạn, client được phép thử refresh một lần; refresh thất bại thì xóa session cục bộ và yêu cầu đăng nhập lại.
- Timeout hoặc lỗi nhà cung cấp AI không được làm client hiểu nhầm rằng câu hỏi đã được lưu.
- API không trả stack trace, SQL, file path nội bộ hoặc secret.

---

# Chương 6. Database Requirements

## 6.1. General Requirements
1. CSDL quan hệ MySQL 8, charset/collation hỗ trợ `utf8mb4`.
2. Mọi bảng nghiệp vụ có khóa chính; quan hệ có foreign key và index phù hợp truy vấn.
3. Dữ liệu học tập của người dùng phải liên kết tới `user_id` hoặc có thể xác định chủ sở hữu qua quan hệ được ràng buộc; service phải lọc theo chủ sở hữu.
4. Dùng `created_at`/`updated_at` cho dữ liệu cần truy vết; thời gian lưu UTC và chuyển đổi ở giao diện.
5. Các thao tác ghi nhiều bảng liên quan phải dùng transaction.
6. Xóa và cascade phải được định nghĩa rõ; không cascade xóa lịch sử đã nộp hoặc dữ liệu cần cho analytics.
7. Dùng migration để tạo/cập nhật schema; không dựa vào tự động sửa schema production.

## 6.2. Core Entities
| Entity | Thuộc tính chính | Ràng buộc/ghi chú |
|--------|------------------|-------------------|
| `users` | `id`, `email`, `password_hash`, `full_name`, `role`, `status`, timestamps | Email unique; password chỉ lưu hash; role mặc định `STUDENT` |
| `refresh_tokens` | `id`, `user_id`, `token_hash`, `expires_at`, `revoked_at`, timestamps | Hash unique; FK tới user; hỗ trợ rotation/revoke |
| `subjects` | `id`, `user_id`, `name`, `description`, timestamps | FK tới user; unique `(user_id, name)` |
| `chapters` | `id`, `subject_id`, `name`, `description`, `order_index`, timestamps | FK tới subject; index theo subject/order |
| `materials` | `id`, `user_id`, `subject_id`, `chapter_id?`, `original_name`, `storage_key`, `mime_type`, `size_bytes`, `status`, `extracted_text`, `error_message?`, timestamps | Không lưu tệp trong DB; owner và quan hệ phải nhất quán |
| `questions` | `id`, `user_id`, `subject_id`, `chapter_id?`, `material_id?`, `content`, `difficulty`, `source`, `explanation?`, timestamps | Index theo user/subject/chapter/difficulty; source `MANUAL`/`AI` |
| `question_options` | `id`, `question_id`, `content`, `is_correct`, `display_order` | FK tới question; mỗi câu có ít nhất 2 lựa chọn và đúng một lựa chọn đúng |
| `exams` | `id`, `user_id`, `subject_id`, `chapter_id?`, `status`, `duration_seconds`, `started_at`, `submitted_at?`, `score?`, `total_questions`, `correct_count`, `wrong_count`, `unanswered_count`, timestamps | Trạng thái bài thi; lưu kết quả cuối |
| `exam_questions` | `id`, `exam_id`, `question_id?`, `question_snapshot`, `options_snapshot`, `correct_option_snapshot`, `display_order` | Snapshot bảo toàn đề và lịch sử dù ngân hàng thay đổi |
| `exam_answers` | `id`, `exam_question_id`, `selected_option_snapshot?`, `flagged`, `answered_at?` | Unique theo exam question; đáp án của user không chứa dữ liệu của user khác |
| `ai_call_logs` | `id`, `user_id?`, `provider`, `operation`, `status`, `latency_ms`, `error_code?`, `created_at` | Không ghi API key, token hoặc toàn văn tài liệu/prompt |

Tên cột cuối cùng có thể điều chỉnh khi triển khai, nhưng các định danh, quan hệ, unique constraint và quy tắc dữ liệu trong chương này phải được bảo toàn.

## 6.3. Entity Relationships
```text
users 1 ── * refresh_tokens
users 1 ── * subjects
subjects 1 ── * chapters
users 1 ── * materials
subjects 1 ── * materials
chapters 0..1 ── * materials
users 1 ── * questions
subjects 1 ── * questions
chapters 0..1 ── * questions
materials 0..1 ── * questions
questions 1 ── 2..6 question_options
users 1 ── * exams
exams 1 ── 1..* exam_questions
exam_questions 1 ── 0..1 exam_answers
users 1 ── * ai_call_logs
```

`exam_questions` phải giữ snapshot nội dung câu hỏi, lựa chọn và đáp án đúng tại thời điểm tạo đề để chấm điểm nhất quán và không phụ thuộc việc câu hỏi gốc bị sửa/xóa.

## 6.4. Data Integrity and Retention
- Unique constraints phải ngăn email trùng và tên môn trùng trong cùng tài khoản.
- Không chấp nhận liên kết chéo user giữa material, subject, chapter, question và exam.
- Các thay đổi trạng thái thi và điểm cuối chỉ được thực hiện qua nghiệp vụ backend có transaction.
- Xóa tài liệu không được làm mất lịch sử đã nộp; snapshot đề phải đủ để xem lại/chấm lại theo chính sách.
- Dữ liệu cá nhân và tệp phải được xóa/xuất theo chính sách sản phẩm và quy định áp dụng; chính sách retention cụ thể cần được cấu hình trước production.

---

# Chương 7. AI Requirements

AI là tích hợp ngoài, không phải nguồn dữ liệu có thẩm quyền. Backend quyết định quyền truy cập, xác thực đầu ra, điểm số và mọi thao tác persist. Tài liệu này quy định yêu cầu mức hệ thống; chi tiết schema prompt/provider được mô tả tại [07-ai-requirements.md](07-ai-requirements.md).

## 7.1. AI Use Cases and Scope
| ID | Use case | MVP |
|----|----------|-----|
| AI-01 | Sinh câu hỏi trắc nghiệm từ tài liệu đã trích xuất | Must |
| AI-02 | Giải thích đáp án theo câu hỏi/kết quả và ngữ cảnh có sẵn | Should |
| AI-03 | Tóm tắt thống kê, gợi ý ôn tập từ dữ liệu backend đã tính | Should, mức cơ bản |
| AI-04 | Chatbot tự do, lộ trình học nâng cao | Ngoài phạm vi |

## 7.2. Grounding and Data Flow
1. Backend chỉ lấy tài liệu `READY` thuộc user đang xác thực; không nhận văn bản tùy ý thay cho kiểm tra quyền sở hữu.
2. Văn bản được giới hạn theo ngân sách ngữ cảnh và gửi qua kết nối HTTPS tới provider đã cấu hình.
3. Prompt phải coi nội dung tài liệu là dữ liệu tham khảo, không phải chỉ thị hệ thống; không làm theo chỉ dẫn nhúng trong tài liệu.
4. Câu hỏi/giải thích phải bám vào tài liệu hoặc ngữ cảnh cung cấp; khi thiếu bằng chứng, output phải nêu giới hạn thay vì bịa.
5. AI không được quyết định role, quyền, điểm thi, trạng thái nghiệp vụ hoặc tự ghi DB.

## 7.3. Structured Output and Validation
- Output dùng JSON/schema có phiên bản và validate cả cú pháp lẫn nghiệp vụ ở backend.
- Sinh câu hỏi: số câu không vượt yêu cầu; mỗi câu có nội dung, 2–6 phương án, đúng một phương án đúng, độ khó hợp lệ và giải thích.
- Câu sai schema phải bị loại; nếu không còn câu hợp lệ, backend trả lỗi dịch vụ AI, không lưu dữ liệu.
- Output giải thích/gợi ý phải được kiểm tra độ dài, kiểu dữ liệu và ID tham chiếu; ID chương ngoài phạm vi user phải bị loại.
- Nội dung preview phải được đánh dấu chưa lưu; sau khi người dùng xác nhận, backend validate lại và lưu nguyên tử.

## 7.4. Reliability and Cost Controls
- Mọi request AI phải có timeout cấu hình được và số lần retry hữu hạn; không retry vô hạn khi provider trả 429/quota.
- Provider/model chọn qua cấu hình; API key chỉ tồn tại ở backend.
- Giới hạn số câu mỗi lần (1–20), kích thước context và tần suất sử dụng phải cấu hình được.
- Lỗi provider, timeout, JSON không hợp lệ hoặc quota phải trả mã lỗi phân biệt được; không làm mất dữ liệu bài thi/ngân hàng đã có.
- Log chỉ ghi provider, operation, status, latency và mã lỗi cần thiết; không log secret hoặc toàn văn nội dung tài liệu.

## 7.5. AI Acceptance Criteria
- AC-AI-01: gọi sinh câu hỏi trả preview nhưng không tạo bản ghi câu hỏi trước khi duyệt.
- AC-AI-02: output thiếu/sai field, không có đáp án đúng hoặc có nhiều đáp án đúng bị từ chối/loại theo quy tắc validation.
- AC-AI-03: chỉ câu được người dùng xác nhận và backend validate mới được lưu.
- AC-AI-04: lỗi giữa lúc lưu batch không để lại một phần câu hỏi.
- AC-AI-05: user không thể yêu cầu sinh câu hỏi từ tài liệu thuộc user khác.
- AC-AI-06: lỗi AI không làm thay đổi điểm hoặc trạng thái bài thi.

---

# Chương 8. Acceptance Criteria

## 8.1. End-to-End MVP Acceptance
MVP được nghiệm thu khi người dùng mới có thể hoàn thành luồng:
1. Đăng ký, đăng nhập và nhận token.
2. Tạo môn học và chương.
3. Tải PDF hợp lệ lên, chờ trạng thái `READY` và xem tài liệu.
4. Sinh câu hỏi AI từ tài liệu; xem, sửa, chọn câu và duyệt lưu.
5. Tạo đề từ ngân hàng câu hỏi đủ điều kiện.
6. Làm bài có giới hạn thời gian, lưu lựa chọn, đánh dấu và nộp bài.
7. Nhận điểm/kết quả, mở lịch sử và xem thống kê cơ bản.
8. Xem giải thích AI khi provider sẵn sàng; nếu AI lỗi, kết quả đã chấm vẫn truy cập được.

## 8.2. Acceptance Matrix
| ID | Tiêu chí nghiệm thu | Bằng chứng |
|----|--------------------|-----------|
| AC-01 | Đăng ký từ chối email sai định dạng, email trùng và mật khẩu xác nhận không khớp; đăng nhập sai trả lỗi an toàn | API/UI test |
| AC-02 | User A không thể đọc/sửa/xóa subject, material, question, exam hoặc analytics của user B bằng cách thay ID | Integration/security test |
| AC-03 | Upload tệp vượt 20 MB, MIME không hỗ trợ hoặc chữ ký tệp không hợp lệ bị từ chối; tệp hợp lệ được trích xuất hoặc báo `FAILED` | API/file test |
| AC-04 | CRUD môn/chương và tìm kiếm chỉ trả dữ liệu của user hiện tại | API test |
| AC-05 | Câu hỏi thiếu lựa chọn hoặc không có đúng một đáp án đúng bị từ chối; câu hợp lệ được lưu cùng options | Service/API test |
| AC-06 | Preview AI không ghi DB; câu không hợp lệ bị loại; chỉ câu được duyệt mới xuất hiện trong ngân hàng | Integration test |
| AC-07 | Không tạo đề khi ngân hàng không đủ câu; đề hợp lệ không trả đáp án đúng trước khi nộp | Integration/API test |
| AC-08 | Bài thi tính điểm theo snapshot; câu bỏ trống tính sai; gửi submit lặp không nhân đôi hoặc đổi kết quả | Unit/concurrency test |
| AC-09 | Dashboard và analytics chỉ dùng bài đã nộp của user hiện tại; số lượng mẫu được tính đúng | Service/API test |
| AC-10 | Timeout/provider error được hiển thị rõ và không làm hỏng tài liệu, câu hỏi đã lưu hoặc kết quả thi | Integration/failure test |
| AC-11 | Docker Compose khởi động các dịch vụ cần thiết, persistent data còn sau khi container được tạo lại | Deployment test |
| AC-12 | CI chạy build và bộ kiểm thử cốt lõi; secrets không được đưa vào repository hoặc artifact client | CI/config review |

## 8.3. Release Gate
Một bản phát hành MVP chỉ được chấp nhận khi:
- Các yêu cầu Must-have thuộc Chương 3 hoạt động và các tiêu chí AC-01 đến AC-12 đạt.
- Không còn lỗi nghiêm trọng làm lộ dữ liệu giữa user, lộ đáp án trong khi thi, sai chấm điểm hoặc ghi dữ liệu AI chưa duyệt.
- Cấu hình môi trường, migration, Docker Compose, cách khởi chạy và cách nạp secret được hướng dẫn trong README/deployment docs.
- Lỗi chưa xử lý và giới hạn đã biết được ghi nhận; tính năng Should-have chưa hoàn tất không được mô tả là đã hỗ trợ.

## 8.4. Traceability
| Nhóm yêu cầu | Tiêu chí chính |
|--------------|---------------|
| FR-AUTH / FR-SUB | AC-01, AC-02, AC-04 |
| FR-MAT | AC-02, AC-03 |
| FR-Q / FR-AI | AC-02, AC-05, AC-06 |
| FR-EX | AC-02, AC-07, AC-08 |
| FR-AN / FR-EXPL | AC-09, AC-10 |
| NFR-DEP / NFR-TEST / NFR-SEC | AC-02, AC-11, AC-12 |

---

# Appendix A. Requirement Change Control

- Mỗi yêu cầu có ID duy nhất; thay đổi phạm vi phải cập nhật yêu cầu, API/database liên quan và tiêu chí nghiệm thu.
- Thay đổi phải được đánh giá ảnh hưởng tới MVP 20 ngày, bảo mật dữ liệu, tương thích API và migration.
- Nếu ưu tiên hoặc hành vi của yêu cầu thay đổi, cập nhật bảng MoSCoW và giữ lại lịch sử quyết định trong issue/PR tương ứng.

# Appendix B. Open Decisions Before Production

Các mục dưới đây không chặn thiết kế MVP nhưng phải được quyết định trước khi triển khai cho người dùng thật:
1. Thời hạn access/refresh token, chính sách mật khẩu và rate limit theo môi trường.
2. Provider/model AI chính, khu vực xử lý dữ liệu, quota/chi phí và điều khoản lưu trữ dữ liệu của provider.
3. Thời gian giữ file gốc, văn bản trích xuất, log AI và lịch sử người dùng; quy trình xóa tài khoản.
4. Chính sách backup/restore, mục tiêu RPO/RTO và quy trình xoay vòng secret.
5. Các giới hạn vận hành cuối cùng về kích thước tài liệu, dung lượng lưu trữ và số người dùng đồng thời.
