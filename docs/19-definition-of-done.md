# 19. Definition of Done (DoD)

## 19.1. DoD cho từng Task / User Story
Một task hoặc User Story chỉ được đánh dấu `Done` khi thỏa mãn toàn bộ các tiêu chí sau:
1. Code hoàn chỉnh theo đúng kiến trúc phân tầng (Backend: Controller/Service/Repository/DTO; Frontend: Feature-based).
2. Không có business logic trong Controller; không trả trực tiếp JPA Entity ra API; không lộ secret/API key.
3. Dữ liệu user được cách ly (`user_id` ownership check ở Service).
4. Các trường hợp lỗi và validation trả về đúng mã HTTP và cấu trúc lỗi thống nhất.
5. Có unit test / integration test cho nghiệp vụ cốt lõi và pass toàn bộ test suite (`./gradlew test`).
6. Giao diện (nếu có) chạy sạch TypeScript (`tsc`) và kết nối được API thật.
7. Code được commit theo Conventional Commits và cập nhật trạng thái trên bảng quản lý dự án.

## 19.2. DoD cho toàn bộ Dự án (MVP 20 Ngày)
Đối chiếu trực tiếp với các điều kiện hoàn thành dự án:
- [ ] Đăng ký, đăng nhập, refresh token, đăng xuất và phân quyền theo role hoạt động.
- [ ] Quản lý môn học và chương học (CRUD, tìm kiếm, phân trang).
- [ ] Upload tài liệu PDF (và DOCX) kèm kiểm tra định dạng, magic bytes, dung lượng ≤ 20MB.
- [ ] Trích xuất văn bản từ PDF/DOCX và xử lý lỗi file hỏng/scan không crash hệ thống.
- [ ] Quản lý ngân hàng câu hỏi thủ công (bắt buộc đúng 1 đáp án đúng).
- [ ] AI sinh câu hỏi trắc nghiệm có cấu trúc JSON từ tài liệu và validate 100% trước khi hiển thị.
- [ ] Người dùng xem trước, chỉnh sửa, chọn/bỏ chọn và duyệt câu hỏi trước khi lưu vào database.
- [ ] Tạo bài thi thử giới hạn thời gian, làm bài, đánh dấu câu xem lại, nộp bài và tự động chấm điểm chính xác.
- [ ] Lưu lịch sử thi và khóa bất biến bài thi sau khi nộp (không sửa được kết quả, submit lặp idempotent).
- [ ] AI giải thích đáp án đúng/sai dựa trên ngữ cảnh và gợi ý ôn tập.
- [ ] Dashboard thống kê tổng số liệu, điểm trung bình, biểu đồ tiến bộ và chủ đề yếu.
- [ ] Cách ly dữ liệu chặt chẽ: không truy cập được tài liệu, câu hỏi, bài thi của tài khoản khác.
- [ ] Docker Compose (`db` + `api` + `web`/Nginx) khởi chạy được toàn hệ thống từ lệnh duy nhất.
- [ ] Có `README.md`, tài liệu SRS/kế hoạch đầy đủ và tài liệu API (OpenAPI/Swagger + Markdown).
- [ ] Có bộ kiểm thử tự động pass, GitHub Actions CI xanh và sẵn sàng triển khai/demo.
