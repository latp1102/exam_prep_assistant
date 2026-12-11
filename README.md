
# AI Study Assistant – Trợ lý ôn thi thông minh

Dự án cá nhân phát triển trong **20 ngày** theo mô hình **Solo Agile (4 Sprint × 5 ngày)**.
Nền tảng web hỗ trợ sinh viên quản lý môn học và tài liệu (PDF/DOCX), trích xuất văn bản tự động, sinh câu hỏi trắc nghiệm bằng AI có bước **kiểm duyệt trước khi lưu**, thi thử có giới hạn thời gian, chấm điểm tự động bất biến, thống kê chủ đề yếu và giải thích đáp án bằng AI.

Ứng dụng cũng có module **Quản lý dự án cá nhân** để theo dõi thông tin dự án, mục tiêu, tính năng, task theo tuần, kế hoạch tuần, rủi ro, nhật ký và tài nguyên; tiến độ, giờ làm, task quá hạn và cảnh báo tải được tổng hợp từ dữ liệu đã nhập. Module hỗ trợ nhập và xuất workbook `.xlsx` theo template quản lý dự án cá nhân.

## Tech Stack

| Lớp | Công nghệ |
|-----|-----------|
| **Backend** | Java 17, Spring Boot 3.2.2, Spring Security, JWT (Access + Refresh rotation), Spring Data JPA, Flyway, Gradle |
| **Frontend** | React 18, Vite, TypeScript, React Router v6, Axios, Tailwind CSS, Recharts, Lucide Icons |
| **Database** | MySQL 8.0 (`utf8mb4_unicode_ci`) |
| **Tài liệu** | Apache PDFBox (`.pdf`), Apache POI (`.docx`) |
| **AI** | Google Gemini API / OpenAI API (Structured JSON Output, validation, retry, rate limit, `ai_call_logs`) |
| **DevOps** | Docker, Docker Compose, Nginx Reverse Proxy, GitHub Actions CI |

---

## Khởi chạy nhanh với Docker Compose

1. Tạo file `.env` từ mẫu:
   ```bash
   cp .env.example .env
   ```
   Cập nhật `JWT_SECRET` (≥ 32 ký tự), `MYSQL_PASSWORD` và `AI_API_KEY` (Gemini/OpenAI API key). Để tạo admin lần đầu, đặt `BOOTSTRAP_ADMIN_EMAIL` và `BOOTSTRAP_ADMIN_PASSWORD` (có thể đặt tên qua `BOOTSTRAP_ADMIN_FULL_NAME`).

2. Khởi chạy toàn bộ hệ thống (`db` + `api` + `web`/Nginx):
   ```bash
   docker compose up -d --build
   ```

3. Truy cập:
   - **Ứng dụng Web:** http://localhost
   - **Swagger API Docs:** http://localhost/swagger-ui.html
   - **Health Check:** http://localhost/actuator/health

Admin bootstrap chỉ được tạo nếu email chưa tồn tại. Nếu email đã thuộc tài khoản thường, ứng dụng dừng khởi động thay vì tự nâng quyền; nếu email đã là admin, mật khẩu hiện tại không bị thay đổi.

---

## Khởi chạy phát triển (Local Dev)

### 1. Backend (Java 17 + MySQL 8)
- Khởi động MySQL 8 (hoặc chạy `docker compose up -d db`).
- Thiết lập biến môi trường (`AI_API_KEY`, `JWT_SECRET`, `SPRING_DATASOURCE_*`) hoặc dùng cấu hình mặc định dev trong `src/main/resources/application.yml`.
- Chạy ứng dụng & kiểm thử:
  ```bash
  gradle test
  gradle bootRun
  ```

### 2. Frontend (Node.js 20+)
```bash
cd frontend
npm install
npm run dev
```
Truy cập http://localhost:5173 (Vite tự proxy `/api` về `http://localhost:8080`).

---

## Tài liệu Dự án & Kế hoạch Triển khai (`docs/`)

| # | File | Nội dung |
|---|------|----------|
| 0 | [docs/KE_HOACH_TRIEN_KHAI.md](docs/KE_HOACH_TRIEN_KHAI.md) | Kế hoạch triển khai tổng thể & 3 điều chỉnh chiến lược |
| 1 | [docs/01-project-overview.md](docs/01-project-overview.md) | Project Overview, Scope, MVP |
| 2 | [docs/02-srs.md](docs/02-srs.md) | SRS Chương 1–2 (Introduction, Overall Description) |
| 3 | [docs/03-functional-requirements.md](docs/03-functional-requirements.md) | SRS Chương 3 – Functional Requirements (`FR-*`) |
| 4 | [docs/04-non-functional-requirements.md](docs/04-non-functional-requirements.md) | SRS Chương 4 – Non-functional Requirements (`NFR-*`) |
| 5 | [docs/05-interface-requirements.md](docs/05-interface-requirements.md) | SRS Chương 5 – External Interface Requirements |
| 6 | [docs/06-database-design.md](docs/06-database-design.md) | SRS Chương 6 – Database Design & ERD |
| 7 | [docs/07-ai-requirements.md](docs/07-ai-requirements.md) | SRS Chương 7 – AI Requirements & Prompt/JSON Schema |
| 8 | [docs/08-acceptance-criteria.md](docs/08-acceptance-criteria.md) | SRS Chương 8 – Acceptance Criteria |
| 9 | [docs/09-use-cases.md](docs/09-use-cases.md) | Use Case Specification |
| 10 | [docs/10-system-architecture.md](docs/10-system-architecture.md) | Kiến trúc hệ thống & cấu trúc source code |
| 11 | [docs/11-api-specification.md](docs/11-api-specification.md) | API Specification (`/api/v1/*`) |
| 12 | [docs/12-product-backlog.md](docs/12-product-backlog.md) | Product Backlog & Sprint Backlog |
| 13 | [docs/13-sprint-plan.md](docs/13-sprint-plan.md) | Sprint Plan 20 ngày |
| 14 | [docs/14-daily-tasks.md](docs/14-daily-tasks.md) | Daily Task Breakdown Ngày 1–20 |
| 15 | [docs/15-testing-strategy.md](docs/15-testing-strategy.md) | Testing Strategy & Test Cases |
| 16 | [docs/16-github-workflow.md](docs/16-github-workflow.md) | Git Flow & Commit Convention |
| 17 | [docs/17-devops-deployment.md](docs/17-devops-deployment.md) | Docker, Nginx, CI/CD & VPS Deployment Plan |
| 18 | [docs/18-risk-management.md](docs/18-risk-management.md) | Risk Management |
| 19 | [docs/19-definition-of-done.md](docs/19-definition-of-done.md) | Definition of Done |
| 20 | [docs/20-final-acceptance-checklist.md](docs/20-final-acceptance-checklist.md) | Final Acceptance Checklist |

File quản lý tiến độ bảng tính: [Template_quản_lý_dự_án_cá_nhân.xlsx](Template_quản_lý_dự_án_cá_nhân.xlsx).
