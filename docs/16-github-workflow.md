# 16. GitHub Workflow & Git Flow (Solo Agile)

## 16.1. Chiến lược nhánh (Branching Model)
Mô hình Git Flow tinh gọn cho 1 người phát triển:
- `main`: nhánh ổn định, luôn build/test xanh, sẵn sàng deploy production.
- `develop`: nhánh tích hợp các tính năng hoàn chỉnh theo từng ngày/Sprint.
- `feature/<story-or-scope>`: phát triển tính năng mới (ví dụ: `feature/auth-jwt`, `feature/ai-generation`).
- `fix/<scope>`: sửa lỗi phát hiện khi kiểm thử (ví dụ: `fix/exam-submit-idempotency`).

**Quy trình làm việc hằng ngày:**
1. Tạo nhánh `feature/...` từ `develop`.
2. Commit theo từng task nhỏ sau khi chạy test liên quan.
3. Merge vào `develop` cuối ngày khi build & test pass.
4. Cuối mỗi Sprint, merge `develop` → `main` và gắn tag (`v0.1.0-s1`, `v0.2.0-s2`, `v0.3.0-s3`, `v1.0.0`).

## 16.2. Quy ước Commit Message (Conventional Commits)
Cú pháp: `<type>(<scope>): <mô tả ngắn gọn>`

| Type | Ý nghĩa |
|------|---------|
| `feat` | Tính năng mới |
| `fix` | Sửa lỗi |
| `docs` | Tài liệu, README, SRS |
| `test` | Bổ sung/sửa unit & integration test |
| `chore` | Gradle, Docker, CI/CD, cấu hình |
| `refactor` | Tối ưu code không đổi hành vi |

**Ví dụ commit theo từng Sprint:**
- **Sprint 1:**
  - `docs(srs): add IEEE 29148 requirements and product backlog`
  - `feat(db): add Flyway V1 schema migration for 10 core tables`
  - `feat(auth): implement register, JWT login, refresh rotation and logout`
  - `feat(subject): add owner-scoped subject and chapter CRUD APIs`
  - `feat(fe): bootstrap React TypeScript app with login and register`
- **Sprint 2:**
  - `feat(material): implement PDF/DOCX upload validation and text extraction`
  - `feat(question): add question bank CRUD with single-correct-answer rule`
  - `feat(ai): integrate Gemini client with JSON schema validation and preview`
  - `feat(ai): add transactional approve endpoint and rate limit logging`
- **Sprint 3:**
  - `feat(exam): implement exam generation, answer saving and idempotent grading`
  - `feat(analytics): add subject/chapter statistics, weak topics and dashboard API`
  - `feat(ai): add grounded answer explanation and study recommendations`
  - `test(exam): verify grading formula, concurrency submit and post-submit lock`
- **Sprint 4:**
  - `chore(docker): add backend/frontend Dockerfiles, compose and Nginx config`
  - `ci(github): add CI workflow for backend tests and frontend build`
  - `docs(readme): finalize setup, API overview and demo runbook`

## 16.3. Bảo mật Repository
- **Không bao giờ** commit `.env`, API key (`GEMINI_API_KEY`, `OPENAI_API_KEY`), `JWT_SECRET`, mật khẩu DB, hoặc file upload mẫu chứa dữ liệu riêng tư.
- Sử dụng `.gitignore` chặn `.env`, `.env.*` (trừ `.env.example`), `build/`, `dist/`, `node_modules/`, `uploads/`, `.gradle/`.
- Cung cấp `.env.example` với giá trị giả lập để người khác clone và chạy nhanh.
