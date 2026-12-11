# 7. System Architecture

## 7.1. Kiến trúc tổng thể
Ứng dụng **monolithic 3 lớp** (không microservices), triển khai container hoá.

```
┌──────────────────────────────────────────────────────────────┐
│                        CLIENT (Browser)                        │
│  React 18 + Vite + TypeScript + Tailwind + React Router/Axios │
└───────────────────────────────┬──────────────────────────────┘
                                │ HTTPS
┌───────────────────────────────▼──────────────────────────────┐
│                         NGINX (Reverse Proxy)                  │
│  - Serve static build React (/)                                │
│  - Proxy /api → Spring Boot (:8080)                            │
│  - TLS termination, gzip, security headers                     │
└───────────────────────────────┬──────────────────────────────┘
                                │ HTTP (internal network)
┌───────────────────────────────▼──────────────────────────────┐
│                    SPRING BOOT API (:8080)                     │
│  Controller → Service → Repository → MySQL                     │
│  Security Filter (JWT) · Global Exception Handler              │
│  AI Integration (outbound) · File Storage                      │
└───────────┬───────────────────────────┬───────────────────────┘
            │ JDBC                      │ HTTPS (outbound)
┌───────────▼──────────┐     ┌──────────▼──────────────────────┐
│      MySQL 8          │     │   Gemini / OpenAI API            │
│  (volume: db-data)    │     │   (structured JSON output)       │
└──────────────────────┘     └─────────────────────────────────┘
            │
┌───────────▼──────────┐
│ File Storage (volume) │
└──────────────────────┘
```

## 7.2. Layered Architecture (Backend)
```
com.examprep
├── config              # SecurityConfig, CorsConfig, JacksonConfig, OpenApiConfig, AIConfig
├── controller          # REST endpoints (mỏng, không business logic)
├── service             # interface + impl (business logic)
│   ├── impl
├── repository          # Spring Data JPA repositories
├── entity              # JPA entities
├── dto                 # request/response DTO
│   ├── request
│   └── response
├── mapper              # MapStruct/manual mapping entity ↔ dto
├── security            # JWT provider, filters, UserDetailsService, entry points
├── exception           # GlobalExceptionHandler, custom exceptions
├── integration
│   └── ai              # AiClient interface, GeminiAiClient, OpenAiClient, prompt builder, validator
├── util                # FileUtil, TextExtractor, PaginationUtil
└── ExamPrepApplication.java
```

**Nguyên tắc:**
- Controller chỉ: validate input, gọi service, map response.
- Service chứa business rule + transaction.
- Repository chỉ truy vấn dữ liệu.
- Entity không lộ ra API; dùng DTO.
- AI integration sau interface `AiClient` để dễ thay provider.

## 7.3. Frontend Structure (feature-based)
```
src/
├── app/                # App, router, providers
├── features/
│   ├── auth/           # login, register, hooks, api
│   ├── dashboard/
│   ├── subjects/
│   ├── materials/
│   ├── questions/
│   ├── exams/
│   ├── analytics/
│   └── ai/
├── shared/             # components, layouts, hooks, types, utils
├── services/           # axios instance, interceptors, api client
├── store/              # auth context/state
├── styles/             # tailwind entry
└── main.tsx
```

**Quy ước:** mỗi feature có `components/`, `pages/`, `api/`, `types.ts`, `hooks/` (nếu cần). Chỉ import chéo qua `shared` hoặc `services`.

## 7.4. Request Flow & Cross-cutting

### 7.4.1. Luồng request có xác thực
1. Client gắn `Authorization: Bearer <accessToken>`.
2. `JwtAuthenticationFilter` verify token → set `SecurityContext`.
3. Controller → Service (scope `currentUserId`) → Repository.
4. Response bọc bởi `ApiResponse` thống nhất.
5. Lỗi đi qua `GlobalExceptionHandler`.

### 7.4.2. Luồng AI Generation (sequence)
```mermaid
sequenceDiagram
    participant U as Student
    participant FE as React
    participant API as Spring Boot
    participant DB as MySQL
    participant AI as Gemini/OpenAI

    U->>FE: Chọn material + số câu + độ khó
    FE->>API: POST /ai/questions/generate
    API->>DB: Lấy material (verify owner, READY)
    API->>AI: Prompt + schema (timeout/retry)
    AI-->>API: JSON câu hỏi
    API->>API: Validate schema + nghiệp vụ + dedup
    API-->>FE: Preview (KHÔNG ghi DB)
    U->>FE: Duyệt/sửa chọn câu
    FE->>API: POST /ai/questions/approve
    API->>API: Re-validate
    API->>DB: Lưu transaction (source=AI)
    API-->>FE: Kết quả lưu
```

### 7.4.3. Luồng nộp bài (idempotent)
```
POST /exams/{id}/submit
  ├─ if status != IN_PROGRESS → trả kết quả hiện có (200) hoặc 409
  ├─ UPDATE exams SET status='SUBMITTED' WHERE id=? AND status='IN_PROGRESS'
  │     (affected=0 → đã bị submit bởi request khác → trả kết quả hiện có)
  ├─ Tính điểm từ exam_questions + question_options
  ├─ Lưu score/correct/wrong/submitted_at (cùng transaction)
  └─ Trả kết quả
```

## 7.5. Security Architecture
- **Stateless JWT**: access token ngắn hạn, refresh token lưu DB (hash) + rotation.
- **Password**: BCrypt.
- **Authorization**: `@PreAuthorize`/Security rules theo role; **data isolation** ở service bằng `user_id`.
- **File upload**: whitelist MIME + magic bytes, size limit, lưu ngoài webroot, tên UUID.
- **Secret**: env var; `.env` không commit; production bắt buộc secret mạnh.
- **CORS**: chỉ origin frontend.
- **Rate limit**: auth + AI endpoint.
- **Headers**: Nginx thêm HSTS, X-Content-Type-Options, X-Frame-Options.
- **AI key**: chỉ backend; mọi call qua `AiClient`.

## 7.6. Error Handling Architecture
- `@RestControllerAdvice` xử lý: ValidationException, BusinessException(code), AccessDenied, Authentication, NotFound, AI exceptions, generic Exception.
- Response lỗi thống nhất (xem Ch.5).
- Log ERROR cho 5xx (không lộ chi tiết ra client), WARN cho lỗi nghiệp vụ/ AI.

## 7.7. Transaction & Concurrency
- `@Transactional` cho: save question+options, approve AI batch, submit/grade exam, delete cascade nghiệp vụ.
- Grade/submit dùng **conditional update** để idempotent & chống race.
- Chọn câu tạo đề: query random có filter, giới hạn count.

## 7.8. Caching & Performance (MVP)
- Không cache phức tạp ở MVP; có thể cache read-only analytics ngắn hạn nếu cần.
- Connection pool HikariCP.
- Pagination bắt buộc cho list.
- Async xử lý trích xuất text (`@Async` hoặc executor) để không block upload.
- Index DB theo thiết kế Ch.6.

## 7.9. Package/Module Responsibilities
| Layer | Trách nhiệm | Không được làm |
|-------|-------------|----------------|
| Controller | Nhận request, validate, trả response | Business logic, truy cập DB trực tiếp |
| Service | Business rules, transaction, authorization (owner) | Trả entity thô ra ngoài |
| Repository | Truy vấn DB | Business logic |
| Integration AI | Gọi provider, parse, validate schema | Ghi DB, áp business rule lưu |
| Security | Xác thực, tạo/verify token | Business logic |

## 7.10. Deployment Topology (Docker Compose)
| Service | Image | Port | Phụ thuộc |
|---------|-------|------|-----------|
| `db` | mysql:8.0 | 3306 (internal) | volume `db-data` |
| `api` | build từ backend Dockerfile | 8080 (internal) | db healthy |
| `web` | build React → Nginx hoặc phục vụ qua nginx chính | 80 | api |
| `nginx` | nginx:alpine | 80/443 | web, api |
| volume | `db-data`, `uploads` | — | — |

Chi tiết xem [17-devops-deployment.md](17-devops-deployment.md).
