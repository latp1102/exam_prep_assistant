# 1. Project Overview

## 1.1. Tên dự án
**AI Study Assistant – Trợ lý ôn thi thông minh**

## 1.2. Bối cảnh
Học sinh, sinh viên thường phải ôn tập từ khối lượng lớn tài liệu PDF/DOCX rời rạc và tự soạn đề trắc nghiệm một cách thủ công, tốn thời gian và thiếu phản hồi cá nhân hóa. Các công cụ hiện có hoặc chỉ quản lý file, hoặc chỉ sinh câu hỏi mà không gắn với tài liệu của người học, dẫn tới câu hỏi lan man, không bám sát nội dung ôn thi.

AI Study Assistant giải quyết bằng cách: **tài liệu → tri thức → câu hỏi → luyện thi → phân tích → gợi ý ôn tập**, trong đó AI chỉ đóng vai trò trợ lý sinh nội dung, còn người dùng **luôn duyệt** trước khi dữ liệu được lưu và nghiệp vụ cốt lõi do backend kiểm soát.

## 1.3. Mục tiêu
- Số hóa quy trình ôn thi: quản lý môn học, chương, tài liệu tập trung.
- Tự động sinh câu hỏi trắc nghiệm từ tài liệu bằng LLM, có kiểm chứng JSON trước khi lưu.
- Tổ chức luyện thi có giới hạn thời gian, chấm điểm tự động, lưu lịch sử bất biến.
- Phân tích điểm mạnh/yếu theo môn và chương, đề xuất nội dung ôn tiếp theo.
- Triển khai thực tế bằng Docker, CI/CD, có thể demo trên VPS.

## 1.4. Đối tượng sử dụng
| Actor | Mô tả | Phạm vi MVP |
|-------|-------|-------------|
| Student | Sinh viên/học sinh – chủ thể chính sử dụng toàn bộ tính năng học tập | Có (đầy đủ) |
| Teacher | Giảng viên – chia sẻ tài liệu, ngân hàng câu hỏi cho lớp | Không bắt buộc (mở rộng) |
| Admin | Quản trị hệ thống – quản lý user, cấu hình AI, giám sát | Tối thiểu (seed + audit) |

> Trong MVP, mọi dữ liệu học tập được **cách ly theo user_id**. Teacher/Admin chỉ ở mức khung quyền (role) để mở rộng, chưa xây workflow đầy đủ.

## 1.5. Quy mô
- Dự án cá nhân, **một người phát triển** (Solo Agile).
- Thời gian: **20 ngày liên tục**, 4 Sprint × 5 ngày.
- Ưu tiên **MVP chạy thực tế** hơn là nhiều tính năng hình thức.

## 1.6. Giá trị cốt lõi (Value Proposition)
1. **Bám tài liệu**: câu hỏi sinh ra từ chính nội dung người học upload.
2. **Human-in-the-loop**: AI không tự ghi DB; người dùng duyệt từng câu.
3. **Đo lường được**: điểm, thời gian, tỷ lệ đúng, chủ đề yếu.
4. **Cá nhân hóa có căn cứ**: gợi ý dựa trên dữ liệu làm bài thật, không bịa.

---

# 2. Project Scope

## 2.1. Trong phạm vi (In Scope – MVP)
| Nhóm | Chức năng |
|------|-----------|
| Auth & Security | Đăng ký, đăng nhập, đăng xuất, JWT (access + refresh), phân quyền role, hồ sơ cá nhân, mã hóa mật khẩu |
| Subject Management | CRUD môn học, chương; tìm kiếm; cách ly dữ liệu theo user |
| Material Management | Upload PDF/DOCX, kiểm tra loại & dung lượng, trích xuất text, gắn môn/chương, xóa |
| Question Bank | CRUD câu hỏi + đáp án, mức độ Easy/Medium/Hard, lọc/tìm kiếm |
| AI Question Generation | Sinh câu hỏi từ tài liệu, validate JSON, **preview + duyệt** trước khi lưu |
| Exam | Tạo đề từ ngân hàng, giới hạn thời gian, làm bài, đánh dấu, nộp, chấm điểm, chống nộp 2 lần |
| Analytics | Điểm, tỷ lệ đúng/sai, thời gian, thống kê theo môn/chương, chủ đề yếu, tiến bộ |
| AI Explanation | Giải thích đáp án đúng/sai, phân tích chủ đề yếu, gợi ý ôn tập |
| Dashboard | Tổng hợp số liệu + biểu đồ tiến bộ + gợi ý |
| DevOps | Docker, Docker Compose, Nginx, GitHub Actions, deploy VPS |

## 2.2. Ngoài phạm vi (Out of Scope – giai đoạn sau)
- Chatbot hội thoại tự do (chỉ dùng AI cho các tác vụ có cấu trúc).
- Multi-tenant / tổ chức lớp học, chia sẻ đề giữa nhiều user.
- Thanh toán, gói subscription.
- Mobile app native.
- Microservices, message queue, CQRS/Event Sourcing.
- Realtime collaboration, WebSocket.
- Cá nhân hóa lộ trình học đầy đủ (chỉ gợi ý mức đơn giản trong MVP).

## 2.3. Ràng buộc phạm vi
- Không dùng công nghệ vượt quá nhu cầu (không Kafka, không Kubernetes).
- AI **không** trực tiếp ghi database; mọi dữ liệu AI đi qua bước validate + duyệt.
- Ưu tiên nghiệp vụ cốt lõi trước giao diện đẹp.

---

# 3. MVP Definition

## 3.1. Tiêu chí MVP
MVP đạt khi một người dùng thật có thể thực hiện **trọn vòng lặp giá trị**:

```
Đăng ký → Tạo môn/chương → Upload tài liệu PDF → Sinh câu hỏi bằng AI
→ Duyệt & lưu câu hỏi → Tạo đề & thi → Nộp bài & chấm điểm
→ Xem phân tích + AI giải thích → Dashboard gợi ý ôn tập
```

## 3.2. Phân loại tính năng theo MoSCoW
| Ưu tiên | Tính năng |
|---------|-----------|
| **Must** | Auth/JWT, Subject/Chapter, Upload+extract PDF, Question Bank, AI generate + duyệt, Exam+grading, Exam history, Dashboard cơ bản, Docker deploy |
| **Should** | AI giải thích đáp án, Analytics theo chương, biểu đồ tiến bộ, DOCX, refresh token, rate limit AI |
| **Could** | AI phân tích chủ đề yếu nâng cao, gợi ý số câu luyện tập động, Teacher role |
| **Won't (20 ngày)** | Chatbot, thanh toán, mobile, multi-tenant, microservices |

## 3.3. Điều chỉnh kế hoạch so với bản gốc (theo yêu cầu)
1. **Frontend khởi tạo sớm** ở Ngày 4–5 (React skeleton + gọi thử API auth) để phát triển song song thay vì dồn vào Sprint 4.
2. **Giới hạn AI trong MVP**: chỉ *sinh câu hỏi* và *giải thích đáp án*; phân tích/cá nhân hóa nâng cao để giai đoạn sau.
3. **Kiểm thử liên tục mỗi Sprint**, không dồn toàn bộ việc sửa lỗi/deploy vào Ngày 20.
