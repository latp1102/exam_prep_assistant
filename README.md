# AI Study Assistant

Ứng dụng web ôn thi cá nhân: quản lý môn học và tài liệu, xây dựng ngân hàng câu hỏi, tạo câu hỏi bằng AI có bước duyệt, làm bài thi có giới hạn thời gian và xem lại kết quả. Dự án cũng có workspace lập kế hoạch cá nhân, lưu theo tài khoản và hỗ trợ nhập/xuất Excel.

> **Trạng thái demo:** repository hiện chưa có môi trường demo công khai hoặc tài khoản mẫu. Có thể chạy cục bộ theo hướng dẫn bên dưới; không có URL triển khai hay thông tin đăng nhập công khai để cung cấp.

## Tính năng hiện có

- Đăng ký/đăng nhập, hồ sơ cá nhân và xác thực JWT với refresh token.
- Quản lý môn học, chương và bài học (mục tiêu, nội dung, video); có thể mở quiz theo môn/chương từ trang chi tiết môn học. Tải tài liệu PDF/DOCX tối đa 20 MB và theo dõi trạng thái trích xuất.
- Quản lý câu hỏi thủ công; sinh câu hỏi từ tài liệu bằng Gemini hoặc OpenAI ở chế độ xem trước, sau đó người dùng chọn và duyệt trước khi lưu.
- Tạo đề thi theo môn/chương, độ khó, số câu và thời lượng; lưu câu trả lời, nộp bài và xem lại đáp án đúng/sai. Có thể yêu cầu AI giải thích đáp án trên trang kết quả.
- Dashboard lấy thống kê từ bài thi đã lưu: tiến độ điểm, chủ đề có ít nhất 2 câu trả lời và tỷ lệ đúng dưới 60%, cùng gợi ý luyện chương. Lịch sử thi hỗ trợ tiếp tục bài chưa nộp và mở lại kết quả.
- Project Planner lưu mục tiêu, tính năng, task, kế hoạch tuần, rủi ro, nhật ký và tài nguyên; có nhập/xuất workbook `.xlsx`.
- Trang quản trị dành cho ADMIN: tổng quan, người dùng và audit logs.

Các tính năng AI cần API key hợp lệ. Các chức năng học tập không dùng AI vẫn có thể chạy mà không cấu hình key.

## Công nghệ và kiến trúc

- **Frontend:** React 18, TypeScript, Vite, React Router, Axios, Tailwind CSS, Recharts.
- **Backend:** Java 17, Spring Boot 3.2.2, Spring Security, JWT, Spring Data JPA, Flyway, Gradle.
- **Database:** MySQL 8; backend tests dùng H2 ở chế độ tương thích MySQL.
- **Tích hợp:** Gemini/OpenAI; PDFBox và Apache POI cho PDF/DOCX; Apache POI cho workbook.
- **Chạy container:** Docker Compose với ba dịch vụ `db`, `api`, `web`; Nginx phục vụ SPA và proxy API.

```text
Browser → Nginx (React SPA, port 80) → Spring Boot API (port 8080)
                                      ├─ MySQL 8
                                      ├─ uploads volume
                                      └─ Gemini/OpenAI (outbound, khi dùng AI)
```

API có base path `/api/v1`; các trang đăng nhập được bảo vệ dùng API theo tài khoản hiện tại. Chi tiết request/response xem [đặc tả API](docs/11-api-specification.md), kiến trúc xem [tài liệu kiến trúc](docs/10-system-architecture.md).

## Chạy nhanh bằng Docker Compose

Cần Docker Engine và Docker Compose plugin. Từ thư mục gốc:

1. Tạo `.env` từ mẫu, rồi đổi các mật khẩu và secret trước khi chạy:

   ```bash
   cp .env.example .env
   ```

   Đặt `JWT_SECRET` ngẫu nhiên dài ít nhất 32 ký tự, `MYSQL_PASSWORD` và `MYSQL_ROOT_PASSWORD`. Đặt `AI_API_KEY` nếu muốn dùng sinh câu hỏi/giải thích AI. Có thể đặt cả `BOOTSTRAP_ADMIN_EMAIL` và `BOOTSTRAP_ADMIN_PASSWORD` để tạo admin khi khởi động lần đầu; để trống nếu không cần.

   Để bật đăng nhập Facebook, điền `FACEBOOK_APP_ID` và `FACEBOOK_APP_SECRET` của Meta app trong `.env` ở thư mục gốc. App ID được truyền vào frontend khi build; App Secret chỉ được backend sử dụng để xác minh access token. Với Docker Compose, build lại web và API sau khi đổi cấu hình:

   ```bash
   docker compose up -d --build
   ```

2. Build và chạy:

   ```bash
   docker compose up -d --build
   ```

3. Mở:
   - Web: <http://localhost>
   - Health: <http://localhost/actuator/health>
   - Swagger UI: <http://localhost/swagger-ui/index.html>
   - OpenAPI JSON: <http://localhost/v3/api-docs>

Đăng ký người dùng tại `/register` hoặc dùng tài khoản admin đã bootstrap. Không có tài khoản demo mặc định. Dữ liệu MySQL và tài liệu tải lên được giữ trong Docker volumes; `docker compose down -v` sẽ xóa các volumes này.

## Chạy frontend/backend riêng

### Backend

Cần JDK 17; không cần MySQL để chạy test:

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun
```

`bootRun` dùng MySQL theo cấu hình `src/main/resources/application.yml` (mặc định `localhost:3306`, database `exam_prep`, user `root`). Nếu dùng database khác, đặt `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD` và `JWT_SECRET` trong môi trường trước khi chạy. Có thể khởi động riêng MySQL Compose bằng `docker compose up -d db`; host port mặc định là `3307`, nên cần đặt datasource URL thành `jdbc:mysql://localhost:3307/exam_prep?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC` cùng username/password đã cấu hình trong `.env`.

### Frontend

Cần Node.js 20+. Backend cần chạy tại `http://localhost:8080`; Vite proxy `/api` đến địa chỉ này theo mặc định. Để đăng nhập Facebook khi chạy frontend riêng, sao chép `frontend/.env.example` thành `frontend/.env` và đặt `VITE_FACEBOOK_APP_ID` bằng cùng App ID trong `.env` gốc. Backend vẫn cần `FACEBOOK_APP_ID` và `FACEBOOK_APP_SECRET` trong môi trường của nó. Tại thư mục `frontend`:

```bash
npm ci
npm run dev
```

Mở <http://localhost:5173>. Có thể đổi proxy bằng `VITE_API_PROXY_TARGET`.

## Kiểm tra

Chạy từ các thư mục tương ứng:

```powershell
# Backend tests và đóng gói
.\gradlew.bat test bootJar

# Frontend tests và production build
cd frontend
npm ci
npm test
npm run build
```

Frontend tests dùng Node.js test runner; build chạy TypeScript compiler và Vite. CI hiện chạy `gradle test bootJar` và `npm install`/`npm run build`; workflow chưa chạy frontend unit tests hoặc build Docker images.

## Luồng demo gợi ý

1. Đăng ký, đăng nhập, tạo môn học và chương.
2. Tạo câu hỏi thủ công hoặc tải PDF/DOCX. Để demo AI, cấu hình API key, chờ tài liệu ở trạng thái `READY`, sinh câu hỏi xem trước, chọn/chỉnh sửa và duyệt lưu.
3. Tạo đề thi, trả lời một số câu rồi nộp. Trang kết quả hiển thị đáp án và hỗ trợ yêu cầu giải thích AI.
4. Quay lại Dashboard để xem điểm, chủ đề yếu khi đã đủ dữ liệu, tiếp tục bài đang làm hoặc mở lại một bài có câu sai. Gợi ý yếu chỉ xuất hiện khi có tối thiểu 2 câu đã chấm trong chương và độ chính xác dưới 60%.
5. Tuỳ chọn: mở Project Planner, nhập workbook mẫu ở `Template_quản_lý_dự_án_cá_nhân.xlsx`, chỉnh sửa và xuất workbook.

Để có dữ liệu dashboard có ý nghĩa, cần hoàn thành bài thi; số liệu được tính từ dữ liệu tài khoản, không có dữ liệu mẫu dựng sẵn.

## Tài liệu

- [Tổng quan dự án](docs/01-project-overview.md)
- [Kiến trúc hệ thống](docs/10-system-architecture.md)
- [Đặc tả API](docs/11-api-specification.md)
- [Chiến lược kiểm thử](docs/15-testing-strategy.md)
- [Kế hoạch triển khai](docs/17-devops-deployment.md)
- [Kế hoạch triển khai dự án](docs/KE_HOACH_TRIEN_KHAI.md)
