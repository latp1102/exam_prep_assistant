# SRS – Chương 3. Functional Requirements

> Mỗi yêu cầu có **ID duy nhất**, actor, preconditions, main/alternative/exception flow, postconditions và acceptance criteria kiểm thử được.
> Quy ước mã: `FR-<MODULE>-<số 3 chữ số>`.

## Mục lục
- [3.1 Authentication & Authorization](#31-authentication--authorization)
- [3.2 Subject & Chapter](#32-subject--chapter)
- [3.3 Material](#33-material)
- [3.4 Question Bank](#34-question-bank)
- [3.5 AI Question Generation](#35-ai-question-generation)
- [3.6 Examination](#36-examination)
- [3.7 Analytics](#37-analytics)
- [3.8 AI Explanation & Personalization](#38-ai-explanation--personalization)
- [3.9 Dashboard](#39-dashboard)
- [3.10 Admin (tối thiểu)](#310-admin-tối-thiểu)

---

## 3.1. Authentication & Authorization

### FR-AUTH-001 – Đăng ký tài khoản
- **Mô tả:** Người dùng tạo tài khoản mới bằng email + mật khẩu.
- **Actor:** Guest
- **Preconditions:** Chưa đăng nhập; hệ thống hoạt động.
- **Main Flow:**
  1. Người dùng nhập email, họ tên, mật khẩu, xác nhận mật khẩu.
  2. Hệ thống validate định dạng email, độ mạnh mật khẩu (≥ 8 ký tự, có chữ + số).
  3. Kiểm tra email chưa tồn tại.
  4. Mã hóa mật khẩu (BCrypt) và lưu user với role `STUDENT`, status `ACTIVE`.
  5. Trả về thông tin user (không trả mật khẩu).
- **Alternative Flow:** Không có.
- **Exception Flow:**
  - Email sai định dạng → 400 `VALIDATION_ERROR`.
  - Email đã tồn tại → 409 `EMAIL_ALREADY_EXISTS`.
  - Mật khẩu yếu → 400 với thông báo quy tắc.
- **Postconditions:** User mới tồn tại; mật khẩu lưu dạng hash.
- **Acceptance Criteria:**
  - AC1: Đăng ký email mới → 201, DB có bản ghi, `password_hash` khác plaintext.
  - AC2: Đăng ký email trùng → 409, không tạo bản ghi.
  - AC3: Response không chứa trường mật khẩu.

### FR-AUTH-002 – Đăng nhập
- **Mô tả:** Xác thực và cấp JWT access + refresh token.
- **Actor:** Guest
- **Preconditions:** Tài khoản tồn tại, `ACTIVE`.
- **Main Flow:**
  1. Nhập email + mật khẩu.
  2. Hệ thống so khớp hash.
  3. Cấp `accessToken` (15 phút) và `refreshToken` (7 ngày).
  4. Lưu refresh token (hash) vào DB.
  5. Trả token + thông tin user + role.
- **Alternative Flow:** Không.
- **Exception Flow:**
  - Sai email/mật khẩu → 401 `INVALID_CREDENTIALS` (không tiết lộ email tồn tại hay không).
  - Tài khoản `LOCKED` → 403 `ACCOUNT_LOCKED`.
- **Postconditions:** Client có token hợp lệ; refresh token được lưu.
- **Acceptance Criteria:**
  - AC1: Đúng thông tin → 200 + access & refresh token.
  - AC2: Sai mật khẩu → 401, không cấp token.
  - AC3: Access token dùng được cho API bảo vệ.

### FR-AUTH-003 – Làm mới token
- **Mô tả:** Dùng refresh token để lấy access token mới.
- **Actor:** Authenticated User
- **Preconditions:** Có refresh token hợp lệ, chưa hết hạn, chưa thu hồi.
- **Main Flow:** Gửi refresh token → hệ thống verify → cấp access token mới (và rotate refresh token).
- **Exception Flow:** Token sai/hết hạn/thu hồi → 401 `INVALID_REFRESH_TOKEN`.
- **Postconditions:** Access token mới; refresh token cũ bị vô hiệu (rotation).
- **Acceptance Criteria:** AC1 refresh hợp lệ → 200 token mới; AC2 dùng lại refresh token cũ sau rotation → 401.

### FR-AUTH-004 – Đăng xuất
- **Mô tả:** Thu hồi refresh token hiện tại.
- **Actor:** Authenticated User
- **Preconditions:** Đã đăng nhập.
- **Main Flow:** Client gửi refresh token → server đánh dấu revoked.
- **Postconditions:** Refresh token không dùng lại được.
- **Acceptance Criteria:** AC1 sau logout, refresh token → 401.

### FR-AUTH-005 – Xem & cập nhật hồ sơ
- **Mô tả:** Xem/sửa họ tên; đổi mật khẩu.
- **Actor:** Authenticated User
- **Preconditions:** Đã đăng nhập.
- **Main Flow:** GET `/users/me` trả hồ sơ; PUT cập nhật họ tên; PUT đổi mật khẩu yêu cầu mật khẩu cũ.
- **Exception Flow:** Mật khẩu cũ sai → 400; mật khẩu mới yếu → 400.
- **Postconditions:** Hồ sơ cập nhật; mật khẩu mới đã hash.
- **Acceptance Criteria:** AC1 cập nhật tên thành công; AC2 đổi mật khẩu đúng thì login bằng mật khẩu mới được, mật khẩu cũ không.

### FR-AUTH-006 – Phân quyền theo role
- **Mô tả:** API được bảo vệ theo role (`STUDENT`, `TEACHER`, `ADMIN`).
- **Actor:** System
- **Preconditions:** Request có JWT.
- **Main Flow:** Filter xác thực token → kiểm tra role theo rule endpoint.
- **Exception Flow:** Không token → 401; sai role → 403 `FORBIDDEN`.
- **Acceptance Criteria:** AC1 không token → 401; AC2 role không đủ → 403; AC3 role đủ → 200.

### FR-AUTH-007 – Cách ly dữ liệu theo user
- **Mô tả:** Mọi truy vấn dữ liệu học tập chỉ trả dữ liệu thuộc `user_id` hiện tại (trừ ADMIN theo policy).
- **Actor:** System
- **Preconditions:** Đã xác thực.
- **Main Flow:** Service luôn scope query theo `currentUserId`.
- **Exception Flow:** Truy cập resource của user khác → 404 (không tiết lộ tồn tại) hoặc 403.
- **Acceptance Criteria:**
  - AC1: User A gọi GET subject của User B → 404/403.
  - AC2: User A không thể PUT/DELETE resource của B.
  - AC3: Danh sách trả về chỉ chứa dữ liệu của A.

---

## 3.2. Subject & Chapter

### FR-SUB-001 – Tạo môn học
- **Mô tả:** Tạo môn học mới thuộc user hiện tại.
- **Actor:** Student
- **Preconditions:** Đã đăng nhập.
- **Main Flow:** Nhập tên (bắt buộc), mô tả (tùy chọn) → validate → lưu với `user_id`.
- **Exception Flow:** Tên rỗng/quá dài → 400; trùng tên trong cùng user → 409.
- **Postconditions:** Môn học được tạo.
- **Acceptance Criteria:** AC1 tạo hợp lệ → 201; AC2 trùng tên cùng user → 409; AC3 user khác tạo cùng tên vẫn được.

### FR-SUB-002 – Xem & tìm kiếm môn học
- **Mô tả:** Liệt kê môn học của user, có phân trang + tìm theo tên.
- **Actor:** Student
- **Preconditions:** Đã đăng nhập.
- **Main Flow:** `GET /subjects?q=&page=&size=` trả danh sách phân trang.
- **Exception Flow:** `page/size` không hợp lệ → 400 hoặc clamp về mặc định.
- **Acceptance Criteria:** AC1 chỉ trả môn của user; AC2 `q` lọc đúng theo tên; AC3 phân trang đúng metadata.

### FR-SUB-003 – Cập nhật môn học
- **Actor:** Student (owner)
- **Main Flow:** PUT tên/mô tả → validate → cập nhật.
- **Exception Flow:** Không phải owner → 403/404; trùng tên → 409.
- **Acceptance Criteria:** AC1 owner cập nhật → 200; AC2 non-owner → 403/404.

### FR-SUB-004 – Xóa môn học
- **Actor:** Student (owner)
- **Main Flow:** DELETE → kiểm tra tồn tại & quyền → xóa (cascade có kiểm soát hoặc chặn nếu còn dữ liệu phụ thuộc).
- **Exception Flow:** Còn tài liệu/câu hỏi → trả 409 yêu cầu xác nhận xóa cascade hoặc từ chối.
- **Postconditions:** Môn học và dữ liệu con liên quan bị xóa (theo policy).
- **Acceptance Criteria:** AC1 xóa môn rỗng → 204; AC2 xóa môn còn dữ liệu → hành vi đúng policy (409 hoặc cascade có xác nhận); AC3 non-owner → 403/404.

### FR-SUB-005 – Tạo chương
- **Actor:** Student (owner subject)
- **Main Flow:** Nhập tên + thứ tự → validate → lưu `subject_id`.
- **Exception Flow:** Subject không tồn tại/không phải owner → 404/403.
- **Acceptance Criteria:** AC1 tạo chương đúng subject; AC2 chương hiển thị theo `order_index`.

### FR-SUB-006 – Xem danh sách chương
- **Actor:** Student
- **Main Flow:** GET chapters theo subject, sắp theo `order_index`.
- **Acceptance Criteria:** AC1 chỉ trả chương của subject thuộc user.

### FR-SUB-007 – Cập nhật chương
- **Actor:** Student (owner)
- **Main Flow:** PUT tên/mô tả/thứ tự.
- **Acceptance Criteria:** AC1 cập nhật thành công; AC2 non-owner bị chặn.

### FR-SUB-008 – Xóa chương
- **Actor:** Student (owner)
- **Main Flow:** DELETE → xử lý dữ liệu phụ thuộc (câu hỏi/tài liệu gắn chương).
- **Exception Flow:** Chương còn câu hỏi → policy chặn hoặc set null.
- **Acceptance Criteria:** AC1 xóa chương rỗng → 204; AC2 policy phụ thuộc được áp dụng nhất quán.

---

## 3.3. Material

### FR-MAT-001 – Upload tài liệu
- **Mô tả:** Upload tài liệu PDF/DOCX gắn với môn/chương.
- **Actor:** Student
- **Preconditions:** Đã đăng nhập; subject thuộc user.
- **Main Flow:**
  1. Chọn file + subjectId + chapterId (tùy chọn).
  2. Validate loại file & dung lượng.
  3. Lưu file vào storage với tên an toàn (UUID), lưu metadata DB.
  4. Kích hoạt trích xuất text.
  5. Trả metadata material + trạng thái xử lý.
- **Exception Flow:** Sai định dạng → 400 `UNSUPPORTED_FILE_TYPE`; quá dung lượng → 413; subject không thuộc user → 403/404.
- **Postconditions:** File được lưu; material `status=PROCESSING` → `READY` (hoặc `FAILED`).
- **Acceptance Criteria:** AC1 PDF hợp lệ → 201 + file lưu; AC2 file .exe → 400; AC3 > 20MB → 413; AC4 metadata gắn đúng user/subject/chapter.

### FR-MAT-002 – Kiểm tra loại & dung lượng
- **Mô tả:** Chỉ chấp nhận `application/pdf`, DOCX (`.docx`); giới hạn ≤ 20MB.
- **Actor:** System
- **Main Flow:** Kiểm tra MIME + magic bytes + phần mở rộng + kích thước.
- **Acceptance Criteria:** AC1 file giả mạo đuôi bị chặn; AC2 file đúng loại & ≤ 20MB được nhận.

### FR-MAT-003 – Trích xuất văn bản
- **Mô tả:** Đọc nội dung PDF bằng PDFBox, DOCX bằng POI, lưu `extracted_text`.
- **Actor:** System
- **Main Flow:** Đọc file → trích text → chuẩn hóa khoảng trắng → lưu; cập nhật status.
- **Exception Flow:** File lỗi/không đọc được/rỗng → `status=FAILED` + `error_message`.
- **Acceptance Criteria:** AC1 PDF có text → trích được nội dung; AC2 PDF scan ảnh không có text → `FAILED` hoặc cảnh báo "không có text"; AC3 lỗi xử lý không làm sập request.

### FR-MAT-004 – Xem & liên kết tài liệu
- **Actor:** Student
- **Main Flow:** GET danh sách material theo subject/chapter, kèm trạng thái & kích thước.
- **Acceptance Criteria:** AC1 chỉ trả material của user; AC2 lọc theo subject/chapter đúng.

### FR-MAT-005 – Xóa tài liệu
- **Actor:** Student (owner)
- **Main Flow:** DELETE → xóa file storage + metadata (hoặc soft delete).
- **Exception Flow:** Non-owner → 403/404.
- **Acceptance Criteria:** AC1 xóa thành công, file không còn truy cập; AC2 câu hỏi tham chiếu material được xử lý theo policy (set null).

### FR-MAT-006 – Xử lý tài liệu lỗi
- **Mô tả:** Hiển thị lý do lỗi và cho phép upload lại/xóa.
- **Actor:** Student
- **Acceptance Criteria:** AC1 material `FAILED` hiển thị error_message; AC2 không thể dùng material FAILED để sinh câu hỏi.

---

## 3.4. Question Bank

### FR-QB-001 – Tạo câu hỏi thủ công
- **Actor:** Student
- **Main Flow:**
  1. Nhập nội dung câu hỏi, môn/chương, độ khó, 4 phương án, đánh dấu 1 đáp án đúng, giải thích (tùy chọn).
  2. Validate: ≥ 2 phương án, **đúng 1 đáp án đúng**, độ khó hợp lệ.
  3. Lưu question + options (`source=MANUAL`).
- **Exception Flow:** 0 hoặc >1 đáp án đúng → 400 `INVALID_OPTIONS`; thiếu nội dung → 400.
- **Postconditions:** Câu hỏi thuộc user, dùng được để tạo đề.
- **Acceptance Criteria:** AC1 tạo hợp lệ → 201; AC2 thiếu đáp án đúng → 400; AC3 nhiều đáp án đúng → 400.

### FR-QB-002 – Cập nhật câu hỏi
- **Actor:** Student (owner)
- **Main Flow:** PUT cập nhật nội dung/options; re-validate đáp án đúng.
- **Acceptance Criteria:** AC1 cập nhật thành công; AC2 cập nhật tạo ra 2 đáp án đúng → 400; AC3 non-owner → 403/404.

### FR-QB-003 – Xóa câu hỏi
- **Actor:** Student (owner)
- **Main Flow:** DELETE → nếu câu hỏi đã thuộc exam đã nộp thì soft-delete/giữ lịch sử.
- **Acceptance Criteria:** AC1 xóa câu chưa dùng → 204; AC2 câu đã dùng trong exam đã nộp → không làm hỏng kết quả lịch sử.

### FR-QB-004 – Danh sách, lọc, tìm kiếm
- **Actor:** Student
- **Main Flow:** `GET /questions?subjectId=&chapterId=&difficulty=&q=&page=&size=`.
- **Acceptance Criteria:** AC1 lọc đúng theo từng tiêu chí; AC2 tìm theo nội dung; AC3 phân trang đúng.

### FR-QB-005 – Ràng buộc đáp án
- **Mô tả:** Mọi câu hỏi phải có ≥ 2 phương án và đúng 1 đáp án đúng.
- **Actor:** System
- **Acceptance Criteria:** AC1 DB/service chặn câu không hợp lệ ở mọi entry point (manual, AI bulk).

### FR-QB-006 – Xem chi tiết câu hỏi
- **Actor:** Student (owner)
- **Main Flow:** GET detail kèm options + đáp án đúng (chỉ owner).
- **Acceptance Criteria:** AC1 owner xem đầy đủ; AC2 non-owner bị chặn.

---

## 3.5. AI Question Generation

### FR-AI-001 – Sinh câu hỏi từ tài liệu
- **Actor:** Student
- **Preconditions:** Có material `READY` thuộc user; cấu hình AI hợp lệ.
- **Main Flow:**
  1. Chọn subject, material, chapter, số lượng (1–20), độ khó.
  2. Backend lấy `extracted_text` (cắt theo giới hạn token).
  3. Gọi AI với prompt + JSON schema.
  4. Nhận JSON, validate schema + nghiệp vụ.
  5. Trả **preview** (chưa lưu DB).
- **Exception Flow:** Material chưa READY → 409; số lượng ngoài khoảng → 400; AI timeout/quota → 503 với thông báo thân thiện.
- **Postconditions:** Không có gì được ghi vào Question Bank ở bước này.
- **Acceptance Criteria:**
  - AC1 sinh 5 câu → trả preview 5 câu, DB **không** đổi.
  - AC2 số lượng 0/21 → 400.
  - AC3 material lỗi → 409.

### FR-AI-002 – Validate JSON AI
- **Mô tả:** Kiểm tra cấu trúc & nghiệp vụ của JSON AI trả về.
- **Actor:** System
- **Rule:**
  - JSON parse được; đúng schema (`content`, `options[4]`, `correctIndex`, `difficulty`, `explanation`).
  - Mỗi câu có ≥ 2 phương án, đúng 1 đáp án đúng.
  - `difficulty ∈ {EASY, MEDIUM, HARD}`.
  - Loại bỏ câu trùng nội dung trong batch.
- **Exception Flow:** JSON sai → loại câu lỗi, trả danh sách câu hợp lệ + lỗi; nếu tất cả lỗi → 502 `AI_INVALID_RESPONSE`.
- **Acceptance Criteria:** AC1 JSON thiếu đáp án đúng bị loại; AC2 JSON không parse được → 502; AC3 câu trùng bị loại.

### FR-AI-003 – Xem trước & duyệt
- **Mô tả:** Người dùng xem preview, sửa, chọn/bỏ chọn từng câu trước khi lưu.
- **Actor:** Student
- **Main Flow:** Hiển thị preview; người dùng tick chọn câu; có thể chỉnh nội dung/options.
- **Acceptance Criteria:** AC1 UI cho phép bỏ chọn câu; AC2 câu bị bỏ chọn không được lưu.

### FR-AI-004 – Lưu câu hỏi đã duyệt
- **Mô tả:** Lưu các câu đã duyệt vào ngân hàng với `source=AI`.
- **Actor:** Student
- **Main Flow:** Gửi danh sách câu duyệt → re-validate → lưu transaction.
- **Exception Flow:** Bất kỳ câu không hợp lệ → rollback toàn bộ (all-or-nothing) và trả lỗi.
- **Acceptance Criteria:** AC1 lưu đúng số câu duyệt; AC2 có câu lỗi → không lưu câu nào; AC3 câu lưu gắn `material_id` nguồn.

### FR-AI-005 – Xử lý lỗi AI (timeout/quota)
- **Actor:** System
- **Rule:** Timeout cấu hình (vd 30s), retry tối đa 2 lần với backoff; khi hết quota trả 503 + thông báo; **không** lưu dữ liệu rác.
- **Acceptance Criteria:** AC1 timeout trả 503 trong thời gian hợp lý; AC2 không có side-effect DB khi lỗi; AC3 log ghi nhận lỗi.

### FR-AI-006 – Ghi log & giới hạn sử dụng AI
- **Mô tả:** Ghi log mỗi lần gọi AI (user, loại, model, thời gian, status, tokens) và áp rate limit theo user.
- **Acceptance Criteria:** AC1 mỗi request AI tạo 1 log; AC2 vượt giới hạn/ngày → 429.

### FR-AI-007 – Không đưa dữ liệu user khác vào AI
- **Mô tả:** Nội dung gửi AI chỉ từ tài liệu thuộc user hiện tại.
- **Acceptance Criteria:** AC1 không thể chọn material của user khác để sinh câu hỏi.

---

## 3.6. Examination

### FR-EXAM-001 – Tạo bài thi
- **Actor:** Student
- **Main Flow:**
  1. Chọn subject, số câu, độ khó, thời gian.
  2. Hệ thống lấy ngẫu nhiên câu hỏi đủ điều kiện từ ngân hàng của user.
  3. Tạo `Exam` (status `IN_PROGRESS`) + `exam_questions`.
  4. Trả examId + danh sách câu (không kèm đáp án đúng).
- **Exception Flow:** Không đủ câu theo điều kiện → 422 `NOT_ENOUGH_QUESTIONS`.
- **Acceptance Criteria:** AC1 tạo đề đúng số câu; AC2 không đủ câu → 422; AC3 response không lộ `is_correct`.

### FR-EXAM-002 – Lấy câu hỏi khi đang thi
- **Actor:** Student (owner exam)
- **Main Flow:** GET exam → trả câu hỏi + options (ẩn đáp án đúng) + trạng thái đã chọn/đánh dấu.
- **Exception Flow:** Không phải owner → 403/404.
- **Acceptance Criteria:** AC1 không lộ đáp án đúng; AC2 khôi phục trạng thái làm bài khi reload.

### FR-EXAM-003 – Lưu câu trả lời & đánh dấu
- **Actor:** Student
- **Main Flow:** PUT answer (questionId, selectedOptionId, flagged) → upsert `exam_questions`.
- **Exception Flow:** Exam đã nộp → 409 `EXAM_ALREADY_SUBMITTED`; option không thuộc câu → 400; nếu lưu đáp án thất bại, hiển thị lỗi và không cho nộp bài cho đến khi lưu thành công.
- **Acceptance Criteria:** AC1 lưu/khôi phục đáp án đúng; AC2 sửa sau khi nộp bị chặn.

### FR-EXAM-004 – Nộp bài & chấm điểm
- **Actor:** Student
- **Preconditions:** Exam `IN_PROGRESS`, thuộc owner.
- **Main Flow:**
  1. Submit → khóa exam (status `SUBMITTED`, `submitted_at`).
  2. So khớp đáp án đã chọn với đáp án đúng.
  3. Tính `correct_count`, `wrong_count`, `score` (thang 10, 1 hoặc 2 chữ số thập phân).
  4. Lưu kết quả bất biến.
- **Exception Flow:** Nộp lần 2 → 409 (xem FR-EXAM-005); exam hết giờ → auto-submit.
- **Acceptance Criteria:** AC1 điểm tính đúng theo công thức; AC2 điểm trong [0,10]; AC3 sau nộp status `SUBMITTED` và không sửa được.

### FR-EXAM-005 – Chống nộp trùng (idempotency)
- **Mô tả:** Request submit lặp không tạo kết quả thứ hai.
- **Actor:** System
- **Rule:** Update có điều kiện `status=IN_PROGRESS`; nếu đã `SUBMITTED` trả kết quả hiện có (200) hoặc 409 — thống nhất một hành vi.
- **Acceptance Criteria:** AC1 gửi submit 2 lần đồng thời → chỉ 1 kết quả; AC2 DB không có 2 bản ghi kết quả.

### FR-EXAM-006 – Bất biến sau khi nộp
- **Mô tả:** Không cho sửa đáp án/điểm sau khi nộp.
- **Acceptance Criteria:** AC1 PUT answer sau submit → 409; AC2 không có API nào sửa score.

### FR-EXAM-007 – Giới hạn thời gian
- **Actor:** System
- **Main Flow:** Ghi `started_at`; client hiển thị countdown; server kiểm tra khi submit; quá hạn → auto-submit/đánh dấu `EXPIRED`.
- **Acceptance Criteria:** AC1 nộp sau hạn → bị xử lý theo policy (chấm với đáp án đã lưu hoặc 0); AC2 không thể gia hạn.

### FR-EXAM-008 – Lịch sử thi
- **Actor:** Student
- **Main Flow:** GET history phân trang: subject, thời gian, điểm, số đúng/sai.
- **Acceptance Criteria:** AC1 chỉ hiển thị exam của user; AC2 sắp xếp mới nhất trước.

---

## 3.7. Analytics

### FR-ANA-001 – Điểm từng lần thi
- **Actor:** Student
- **Main Flow:** Hiển thị điểm của từng exam đã nộp.
- **Acceptance Criteria:** AC1 điểm khớp dữ liệu đã chấm.

### FR-ANA-002 – Tỷ lệ đúng/sai & thời gian
- **Actor:** Student
- **Main Flow:** Tính % đúng, số sai, thời gian làm bài từ `started_at`/`submitted_at`.
- **Acceptance Criteria:** AC1 tổng đúng + sai = tổng câu; AC2 thời gian ≥ 0.

### FR-ANA-003 – Thống kê theo môn
- **Actor:** Student
- **Main Flow:** Aggregate điểm trung bình, số bài, tỷ lệ đúng theo subject.
- **Acceptance Criteria:** AC1 chỉ tính exam của user; AC2 số liệu khớp khi đối chiếu thủ công.

### FR-ANA-004 – Thống kê theo chương & chủ đề yếu
- **Actor:** Student
- **Main Flow:** Aggregate theo chapter; xác định chapter có tỷ lệ đúng thấp dưới ngưỡng (vd < 60%) và đủ mẫu.
- **Acceptance Criteria:** AC1 chapter yếu xác định đúng theo ngưỡng; AC2 chapter thiếu mẫu không bị gắn nhãn yếu.

### FR-ANA-005 – Tiến bộ theo thời gian
- **Actor:** Student
- **Main Flow:** Chuỗi điểm theo ngày/tuần.
- **Acceptance Criteria:** AC1 dữ liệu sắp theo thời gian; AC2 hiển thị biểu đồ.

---

## 3.8. AI Explanation & Personalization

### FR-AI-EXPL-001 – Giải thích đáp án
- **Actor:** Student
- **Preconditions:** Exam đã nộp hoặc xem câu hỏi cụ thể.
- **Main Flow:** Gửi question + đáp án đúng + đáp án đã chọn + ngữ cảnh material → AI trả giải thích vì sao đúng/sai.
- **Rule:** AI **không** khẳng định thông tin ngoài ngữ cảnh; nếu thiếu căn cứ phải nêu rõ "không đủ thông tin".
- **Acceptance Criteria:** AC1 có giải thích cho đáp án đúng; AC2 có giải thích cho phương án sai; AC3 response không chứa lời khuyên y tế/pháp lý ngoài phạm vi.

### FR-AI-EXPL-002 – Phân tích kết quả & gợi ý ôn tập
- **Actor:** Student
- **Main Flow:** Gửi thống kê exam (điểm, chapter yếu) → AI trả tóm tắt + gợi ý nội dung/chapter ôn + số câu luyện đề xuất.
- **Rule:** Gợi ý dựa trên dữ liệu làm bài thật; không bịa chương không tồn tại.
- **Acceptance Criteria:** AC1 gợi ý chỉ tham chiếu chapter/subject tồn tại; AC2 nêu rõ căn cứ (dựa trên tỷ lệ sai).

---

## 3.9. Dashboard

### FR-DASH-001 – Thẻ tổng hợp
- **Actor:** Student
- **Main Flow:** Trả tổng số môn, tài liệu, bài thi, điểm trung bình, tỷ lệ hoàn thành.
- **Acceptance Criteria:** AC1 số liệu khớp DB của user; AC2 điểm TB xử lý trường hợp chưa có bài thi (null/0 an toàn).

### FR-DASH-002 – Biểu đồ tiến bộ
- **Actor:** Student
- **Acceptance Criteria:** AC1 biểu đồ render từ dữ liệu analytics; AC2 không lỗi khi dữ liệu rỗng.

### FR-DASH-003 – Chủ đề yếu & gợi ý
- **Actor:** Student
- **Acceptance Criteria:** AC1 hiển thị các chủ đề yếu; AC2 có nút xem gợi ý ôn tập (AI).

---

## 3.10. Admin (tối thiểu)

### FR-ADM-001 – Quản lý người dùng (mở rộng)
- **Actor:** Admin
- **Main Flow:** Xem danh sách user, khóa/mở khóa tài khoản.
- **Acceptance Criteria:** AC1 admin khóa user → user không đăng nhập được.
- **Trạng thái MVP:** Ngoài phạm vi (Could), có role sẵn.

### FR-ADM-002 – Giám sát AI usage (mở rộng)
- **Actor:** Admin
- **Main Flow:** Xem log/thống kê lỗi AI.
- **Trạng thái MVP:** Ngoài phạm vi.
