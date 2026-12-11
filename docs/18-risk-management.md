# 18. Risk Management

## 18.1. Ma trận Rủi ro & Phương án Giảm thiểu

| Mã | Rủi ro | Nhóm | Mức độ | Xác suất | Tác động | Phương án phòng ngừa (Mitigation) | Phương án dự phòng (Contingency) |
|----|--------|------|--------|----------|----------|----------------------------------|-----------------------------------|
| R-01 | PDF dạng ảnh scan không trích được văn bản | Kỹ thuật | Cao | Trung bình | Tài liệu `FAILED`, không sinh được câu hỏi AI | Kiểm tra độ dài text trích xuất (< 50 ký tự coi như rỗng), ghi rõ thông báo lỗi tiếng Việt | Cho phép người dùng upload PDF có text/DOCX hoặc nhập câu hỏi thủ công |
| R-02 | AI trả về JSON sai schema hoặc lẫn markdown | AI | Cao | Cao | Lỗi parse, hỏng luồng sinh đề | Prompt ép JSON-only + responseMimeType JSON, strip markdown fence, validator 2 lớp | Retry 1 lần; loại câu lỗi khỏi preview; toàn bộ lỗi trả `502`, không ghi DB |
| R-03 | Hết quota / timeout / mất kết nối Gemini API | AI | Cao | Trung bình | Người dùng không sinh/giải thích được | Timeout 30s, retry tối đa 2 lần có backoff, giới hạn daily limit/user, log `ai_call_logs` | Trả `503 AI_UNAVAILABLE` thân thiện; chuyển `AI_PROVIDER=openai` hoặc dùng chế độ thủ công |
| R-04 | AI bịa đặt thông tin (Hallucination) | AI | Trung bình | Trung bình | Câu hỏi/giải thích sai kiến thức | Temperature thấp (0.3), grounding prompt, cờ `grounded`, bước **Human Review** bắt buộc | Người dùng sửa/bỏ chọn trước khi bấm Approve; disclaimer khi thiếu ngữ cảnh |
| R-05 | Race condition khi nộp bài thi 2 lần đồng thời | Nghiệp vụ | Cao | Thấp | Tạo 2 kết quả hoặc ghi đè điểm | Conditional SQL update `where id=? and status='IN_PROGRESS'` trong `@Transactional` | Request sau đọc kết quả đã chấm và trả idempotent hoặc `409` |
| R-06 | Lỗ hổng IDOR (truy cập dữ liệu user khác) | Bảo mật | Nghiêm trọng | Trung bình | Rò rỉ tài liệu, câu hỏi, lịch sử thi | Mọi service query luôn lọc theo `currentUserId` lấy từ JWT | Bổ sung test IDOR tự động ở mỗi Sprint cho mọi endpoint |
| R-07 | Lộ `AI_API_KEY` hoặc `JWT_SECRET` lên GitHub | Bảo mật | Nghiêm trọng | Thấp | Mất kiểm soát tài khoản / chi phí AI | Dùng biến môi trường, `.gitignore` chặn `.env`, không gửi key xuống frontend | Thu hồi/rotate key ngay lập tức và dọn lịch sử Git |
| R-08 | Upload file độc hại / Path Traversal / quá tải ổ đĩa | Bảo mật | Cao | Thấp | Thực thi mã hoặc sập server | Kiểm tra extension + MIME + magic bytes, giới hạn 20MB, đổi tên UUID, lưu ngoài webroot | Chặn ở Nginx (`client_max_body_size`) và Spring Multipart |
| R-09 | Trễ tiến độ do solo dev 20 ngày | Quản lý | Cao | Trung bình | Không kịp demo ngày 20 | Khởi tạo React từ Ngày 4–5, kiểm thử mỗi Sprint, giữ buffer 10–15% | Cắt story `Low/Could` (gợi ý nâng cao, UI polish), bảo vệ luồng MVP cốt lõi |
| R-10 | Lỗi cấu hình Docker / CORS / volume trên VPS | DevOps | Trung bình | Trung bình | Không truy cập được bản deploy | Dùng Nginx reverse proxy cùng origin `/api`, test `docker compose up` từ Ngày 19 | Sửa env/proxy trên VPS theo runbook và kiểm tra log container |
