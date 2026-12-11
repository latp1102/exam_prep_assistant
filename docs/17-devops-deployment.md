# 17. DevOps & Deployment Plan

## 17.1. Kiến trúc Container (`docker-compose.yml`)
Hệ thống gồm 3–4 container chạy trên cùng Docker bridge network `examprep-net`:
1. **`db` (`mysql:8.0`)**:
   - Charset `utf8mb4`, collation `utf8mb4_unicode_ci`, timezone UTC.
   - Volume `db-data:/var/lib/mysql` đảm bảo không mất dữ liệu khi restart.
   - Healthcheck `mysqladmin ping` trước khi `api` khởi động.
2. **`api` (Spring Boot Java 17)**:
   - Multi-stage `Dockerfile`: stage build dùng Gradle/JDK 17, stage runtime dùng `eclipse-temurin:17-jre-alpine`.
   - Biến môi trường: `SPRING_DATASOURCE_*`, `JWT_SECRET`, `AI_PROVIDER`, `AI_API_KEY`, `AI_MODEL`, `FILE_STORAGE_DIR`.
   - Volume `uploads-data:/app/uploads` lưu tài liệu ngoài webroot.
   - Healthcheck `GET /actuator/health`.
3. **`web` (React + Nginx Reverse Proxy)**:
   - Multi-stage `frontend/Dockerfile`: stage 1 `node:20-alpine` (`npm ci && npm run build`), stage 2 `nginx:alpine`.
   - Nginx phục vụ static React SPA (`try_files $uri $uri/ /index.html`), proxy `/api/` và `/swagger-ui/` về `http://api:8080`.
   - Cấu hình `client_max_body_size 25M` (vượt ngưỡng 20MB upload để backend trả `413` đúng chuẩn), gzip, và security headers (`X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`).

## 17.2. Cấu hình Biến môi trường (`.env`)
| Biến | Mô tả | Ghi chú bảo mật |
|------|-------|-----------------|
| `MYSQL_DATABASE` | `exam_prep` | — |
| `MYSQL_USER` / `MYSQL_PASSWORD` | Tài khoản DB | Không dùng mặc định yếu ở prod |
| `MYSQL_ROOT_PASSWORD` | Mật khẩu root MySQL | Chỉ nội bộ Docker |
| `JWT_SECRET` | Chuỗi ký JWT ≥ 32 ký tự (256-bit) | Bắt buộc random mạnh ở prod |
| `AI_PROVIDER` | `gemini` hoặc `openai` | `gemini` mặc định |
| `AI_API_KEY` | API key của provider | Chỉ nằm ở backend env |
| `AI_MODEL` | `gemini-2.0-flash` / `gemini-1.5-flash` | Cấu hình linh hoạt |
| `CORS_ALLOWED_ORIGINS` | Origin frontend | Giới hạn domain thực tế |

## 17.3. CI/CD Pipeline (`.github/workflows/ci.yml`)
Chạy tự động trên `push` (`main`, `develop`) và `pull_request`:
1. **Backend Job**:
   - Checkout code, setup JDK 17 + Gradle cache.
   - Chạy `./gradlew test` (unit + integration test trên H2 MySQL mode).
   - Chạy `./gradlew bootJar` xác nhận đóng gói thành công.
2. **Frontend Job**:
   - Setup Node 20, `npm ci`, `npx tsc --noEmit`, `npm run build`.
3. **Docker Verify Job**:
   - Build Docker image cho backend và frontend để đảm bảo Dockerfile không lỗi cú pháp.

## 17.4. Quy trình triển khai lên VPS (Ubuntu Linux)
1. Cài đặt Docker Engine & Docker Compose plugin trên VPS; mở port `80`, `443` trên UFW firewall.
2. Clone repository về `/opt/exam-prep-assistant`.
3. Tạo file `.env` từ `.env.example` với `JWT_SECRET`, `MYSQL_PASSWORD`, `AI_API_KEY` thật.
4. Chạy `docker compose up -d --build`.
5. Kiểm tra trạng thái: `docker compose ps`, `curl http://localhost/api/actuator/health` (hoặc `/actuator/health`).
6. Cấu hình SSL/TLS (Certbot + Let's Encrypt hoặc Nginx host reverse proxy sang port `80` container) để bật HTTPS bắt buộc.
7. Thiết lập cron backup MySQL hằng ngày (`mysqldump` ra thư mục backup ngoài container).
