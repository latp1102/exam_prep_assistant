# KẾ HOẠCH TRIỂN KHAI DỰ ÁN – AI STUDY ASSISTANT

> **Tên dự án:** AI Study Assistant – Trợ lý ôn thi thông minh  
> **Mô hình phát triển:** Solo Agile (1 lập trình viên), 20 ngày liên tục (4 Sprint × 5 ngày)  
> **Mục tiêu:** Xây dựng MVP hoàn chỉnh, ổn định, chạy thực tế trên Docker & sẵn sàng triển khai VPS.

---

## 1. Tổng quan & 3 Điều chỉnh Chiến lược

So với kế hoạch gốc, kế hoạch triển khai này áp dụng **3 điều chỉnh cốt lõi** để kiểm soát rủi ro quá tải cho dự án cá nhân 20 ngày:

1. **Khởi tạo Frontend sớm (Ngày 4–5):** Tạo dự án React + TypeScript + Tailwind + Axios từ Sprint 1 và kiểm tra kết nối thật với API Auth ngay lập tức, sau đó phát triển song song ở Sprint 2–3 thay vì dồn sang Sprint 4.
2. **Giới hạn phạm vi AI trong MVP:** Tập trung làm thật chắc 2 luồng AI mang lại giá trị trực tiếp nhất:
   - **AI Sinh câu hỏi trắc nghiệm từ tài liệu** (có validate JSON schema + bước người dùng duyệt trước khi lưu).
   - **AI Giải thích đáp án & gợi ý ôn tập đơn giản** (dựa trên dữ liệu làm bài và ngữ cảnh tài liệu có sẵn).
   - Các tính năng cá nhân hóa lộ trình phức tạp hoặc chatbot tự do để ở giai đoạn mở rộng.
3. **Kiểm thử liên tục ở từng Sprint:** Mỗi Sprint đều có exit criteria và bộ test tự động (Unit + MockMvc + IDOR + UI smoke), không dồn sửa lỗi sang Ngày 20.

---

## 2. Lộ trình 4 Sprint (20 Ngày)

| Sprint | Thời gian | Mục tiêu Sprint | Sản phẩm bàn giao (Deliverables) | Mốc kiểm soát |
|--------|-----------|-----------------|----------------------------------|---------------|
| **Sprint 1: Foundation** | Ngày 1–5 | Nền tảng kiến trúc, DB, Auth/JWT, CRUD môn học & kết nối FE sớm | SRS, ERD, Flyway V1, Spring Boot + Security/JWT, Subject/Chapter API, React Skeleton + Login/Register | **M1** (Cuối ngày 5) |
| **Sprint 2: AI & Learning** | Ngày 6–10 | Đưa tài liệu vào hệ thống và sinh câu hỏi AI có kiểm duyệt | Upload PDF/DOCX + trích xuất PDFBox/POI, Ngân hàng câu hỏi, Gemini/OpenAI Client, Preview & Approve UI | **M2** (Cuối ngày 10) |
| **Sprint 3: Examination** | Ngày 11–15 | Hoàn thiện vòng lặp thi – chấm – phân tích – giải thích | Tạo đề thi, làm bài & flag, nộp bài idempotent + chấm tự động, Lịch sử thi, Analytics/Dashboard, AI Giải thích | **M3** (Cuối ngày 15) |
| **Sprint 4: Release** | Ngày 16–20 | Cứng hóa hệ thống, kiểm thử hồi quy, đóng gói và triển khai | Hoàn thiện UI, Regression & Security test, Dockerfile, Docker Compose, Nginx, GitHub Actions, VPS & Demo | **M4** (Ngày 19), **M5** (Ngày 20) |

Chi tiết từng User Story và Task hàng ngày xem tại:
- [12-product-backlog.md](12-product-backlog.md) (40 User Stories, 82 Story Points)
- [13-sprint-plan.md](13-sprint-plan.md) (Kế hoạch 4 Sprint & quy tắc cắt scope)
- [14-daily-tasks.md](14-daily-tasks.md) (Bảng task chi tiết từ Ngày 1 đến Ngày 20)

---

## 3. Kiến trúc & Tech Stack Thực thi

| Thành phần | Công nghệ & Cấu hình |
|------------|----------------------|
| **Backend** | Java 17, Spring Boot 3.2.2, Spring Security, JWT (Access 15m + Refresh 7d rotation), Spring Data JPA/Hibernate, Flyway, Gradle |
| **Database** | MySQL 8.0 (`utf8mb4_unicode_ci`, 10 bảng: `users`, `refresh_tokens`, `subjects`, `chapters`, `materials`, `questions`, `question_options`, `exams`, `exam_questions`, `ai_call_logs`) |
| **Xử lý tài liệu** | Apache PDFBox (`.pdf`), Apache POI (`.docx`), giới hạn 20MB, kiểm tra MIME + Magic Bytes, lưu file UUID ngoài webroot |
| **Tích hợp AI** | `AiClient` interface → `GeminiAiClient` (mặc định) & `OpenAiClient` (dự phòng), structured JSON output, timeout 30s, retry tối đa 2 lần, rate limit theo user/ngày |
| **Frontend** | React 18, Vite, TypeScript, React Router v6, Axios (auto refresh token interceptor), Tailwind CSS, Recharts, Lucide Icons |
| **DevOps** | Docker multi-stage build, `docker-compose.yml`, Nginx reverse proxy (`/api` → `api:8080`), GitHub Actions CI |

---

## 4. Bản đồ Tài liệu Dự án (`docs/`)

Toàn bộ đặc tả chuẩn IEEE 29148 & kế hoạch quản trị dự án được tổ chức thống nhất trong thư mục `docs/`:

1. [01-project-overview.md](01-project-overview.md) – Tổng quan, Phạm vi MVP, MoSCoW
2. [02-srs.md](02-srs.md) – SRS Chương 1–2 (Giới thiệu & Mô tả tổng thể)
3. [03-functional-requirements.md](03-functional-requirements.md) – SRS Chương 3 (Yêu cầu chức năng `FR-*`)
4. [04-non-functional-requirements.md](04-non-functional-requirements.md) – SRS Chương 4 (Yêu cầu phi chức năng `NFR-*`)
5. [05-interface-requirements.md](05-interface-requirements.md) – SRS Chương 5 (Giao diện & Tích hợp ngoài)
6. [06-database-design.md](06-database-design.md) – SRS Chương 6 (10 bảng, Index, FK, ERD Mermaid)
7. [07-ai-requirements.md](07-ai-requirements.md) – SRS Chương 7 (Prompt, JSON Schema, Validation, Human Review)
8. [08-acceptance-criteria.md](08-acceptance-criteria.md) – SRS Chương 8 (Tiêu chí nghiệm thu `AC-*`)
9. [09-use-cases.md](09-use-cases.md) – Đặc tả Use Case chi tiết
10. [10-system-architecture.md](10-system-architecture.md) – Kiến trúc hệ thống & cấu trúc source code
11. [11-api-specification.md](11-api-specification.md) – Đặc tả REST API `/api/v1/*`
12. [12-product-backlog.md](12-product-backlog.md) – Product Backlog & Sprint Backlog (Solo Agile)
13. [13-sprint-plan.md](13-sprint-plan.md) – Sprint Plan 20 ngày & Mốc kiểm soát
14. [14-daily-tasks.md](14-daily-tasks.md) – Daily Task Breakdown Ngày 1–20
15. [15-testing-strategy.md](15-testing-strategy.md) – Chiến lược & Kịch bản kiểm thử
16. [16-github-workflow.md](16-github-workflow.md) – Git Flow & Commit Convention
17. [17-devops-deployment.md](17-devops-deployment.md) – Kế hoạch Docker, Nginx, CI/CD & VPS
18. [18-risk-management.md](18-risk-management.md) – Ma trận rủi ro & phương án xử lý
19. [19-definition-of-done.md](19-definition-of-done.md) – Definition of Done (Task & MVP)
20. [20-final-acceptance-checklist.md](20-final-acceptance-checklist.md) – Checklist nghiệm thu cuối dự án

File quản lý tiến độ bảng tính: [`Template_quản_lý_dự_án_cá_nhân.xlsx`](../Template_quản_lý_dự_án_cá_nhân.xlsx).

---

## 5. Quy trình Khởi chạy & Nghiệm thu Kỹ thuật

- **Chạy phát triển local:**
  1. Khởi chạy MySQL 8 (hoặc Docker `db`), cấu hình `.env` từ `.env.example`.
  2. Backend: `./gradlew bootRun` (port `8080`, Swagger UI tại `/swagger-ui/index.html`).
  3. Frontend: `cd frontend && npm install && npm run dev` (port `5173`, proxy `/api` → `8080`).
- **Chạy kiểm thử tự động:**
  - Backend: `./gradlew test`
  - Frontend: `cd frontend && npx tsc --noEmit && npm run build`
- **Chạy toàn hệ thống bằng Docker Compose:**
  - `docker compose up --build -d` → Truy cập `http://localhost` (Nginx phục vụ React + proxy `/api`).
