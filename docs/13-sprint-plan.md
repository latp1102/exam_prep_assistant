# 13. Sprint Plan – 20 Ngày

> Kế hoạch **4 Sprint × 5 ngày**, Solo Agile, ưu tiên MVP chạy thực tế.
> Kế hoạch này đã tích hợp 3 điều chỉnh bắt buộc:
> 1. **Frontend khởi tạo sớm** từ Ngày 4–5 và phát triển song song, không dồn vào Sprint 4.
> 2. **Giới hạn AI trong MVP**: chỉ *sinh câu hỏi* + *giải thích đáp án*; cá nhân hoá nâng cao để sau.
> 3. **Kiểm thử liên tục** mỗi Sprint; Ngày 20 dành cho deploy + nghiệm thu, không phải "chữa cháy".

## 13.1. Tổng quan Timeline

| Sprint | Ngày | Chủ đề | Kết quả bắt buộc | SP |
|--------|------|--------|------------------|----|
| **S1** | 1–5 | Foundation & Core Backend | SRS, ERD, DB, Auth/JWT, Subject/Chapter, React skeleton | 21 |
| **S2** | 6–10 | Learning Management & AI | Upload + extract PDF/DOCX, Question Bank, AI generate + duyệt | 25 |
| **S3** | 11–15 | Examination & Analytics | Thi, chấm điểm, lịch sử, analytics, AI giải thích | 24 |
| **S4** | 16–20 | Integration, Hardening & Release | FE hoàn thiện, test, Docker, CI/CD, VPS, README, demo | 12 |

**Tổng:** 82 SP · 160 giờ nỗ lực dự kiến · buffer 10–15% mỗi Sprint.

## 13.2. Sprint 1 – Foundation & Core Backend (Ngày 1–5)

**Sprint Goal:** *Có nền tảng backend + xác thực + quản lý môn học chạy thật; frontend khởi tạo và gọi được API.*

| Hạng mục | Nội dung |
|----------|----------|
| **Story** | US-ENV-01, US-ENV-02, US-AUTH-01..04, US-SUB-01..02, US-FE-01 |
| **Deliverable** | SRS baseline, ERD, Flyway schema, Spring Boot skeleton, Auth/JWT, Subject/Chapter API, React skeleton |
| **Exit Criteria** | Register/login/refresh/logout pass; IDOR âm tính; subject CRUD pass; React login gọi API thật; CI build xanh |
| **Rủi ro chính** | Cấu hình JWT/Security sai; mất thời gian dựng môi trường; scope creep ở auth |
| **Buffer** | 4 giờ (Ngày 5 chiều) |

**Phân bổ ngày:**
| Ngày | Trọng tâm | Output |
|------|-----------|--------|
| 1 | Phân tích, SRS, backlog, repo, Git Flow | Tài liệu + repo + issue board |
| 2 | Kiến trúc, ERD, MySQL, Spring Boot skeleton | App start + migration |
| 3 | Entity/Repository/DTO/Exception, register | API register + test |
| 4 | Login/JWT/Security, React init | Token hoạt động + FE gọi login |
| 5 | Subject/Chapter CRUD, test, review | API pass + demo nội bộ |

**Sprint Review S1:** Demo đăng ký → đăng nhập → tạo môn/chương → React hiển thị danh sách.
**Retro S1:** Hiệu chỉnh estimate, chốt format response/error, ghi nhận thời gian thực tế.

## 13.3. Sprint 2 – Learning Management & AI (Ngày 6–10)

**Sprint Goal:** *Từ tài liệu PDF/DOCX tạo được bộ câu hỏi trắc nghiệm có kiểm duyệt.*

| Hạng mục | Nội dung |
|----------|----------|
| **Story** | US-MAT-01..03, US-QB-01..02, US-AI-01..04, US-FE-02 |
| **Deliverable** | Upload + validate + extract text, Question Bank, AI client, preview + approve, UI materials/questions |
| **Exit Criteria** | PDF có text → READY; file lỗi → FAILED không crash; AI preview không ghi DB; approve all-or-nothing; timeout 503 có log; UI dùng được |
| **Rủi ro chính** | PDF scan không có text; AI trả JSON sai; vượt quota; prompt injection |
| **Buffer** | 4 giờ (Ngày 10 chiều) |

**Phân bổ ngày:**
| Ngày | Trọng tâm | Output |
|------|-----------|--------|
| 6 | Upload + validation + metadata + UI upload | Material API + file lưu an toàn |
| 7 | PDFBox/POI extraction + xử lý lỗi | Text extraction + status |
| 8 | Question Bank CRUD + filter + UI | API + màn hình ngân hàng câu hỏi |
| 9 | AI client + prompt + schema + parse/retry | Generate preview |
| 10 | Approve/persist + rate limit + test + review | Luồng AI hoàn chỉnh + demo |

**Sprint Review S2:** Upload PDF → sinh 5 câu → bỏ 1 câu → duyệt 4 câu → kiểm tra DB đúng 4.
**Retro S2:** Đo chất lượng output AI, tối ưu prompt, kiểm tra chi phí token.

## 13.4. Sprint 3 – Examination & Analytics (Ngày 11–15)

**Sprint Goal:** *Hoàn thành vòng lặp thi – chấm – phân tích – giải thích.*

| Hạng mục | Nội dung |
|----------|----------|
| **Story** | US-EXAM-01..04, US-ANA-01..02, US-AIEX-01..02, US-FE-03..04 |
| **Deliverable** | Exam, answer state, submit/grading idempotent, history, analytics, dashboard, AI explanation, UI thi/kết quả |
| **Exit Criteria** | Tạo đề đúng; không lộ đáp án; nộp lặp 1 kết quả; sửa sau nộp 409; analytics khớp; dashboard render; AI giải thích có căn cứ |
| **Rủi ro chính** | Race condition submit; công thức điểm sai; query analytics chậm; AI giải thích bịa |
| **Buffer** | 5 giờ (Ngày 15 chiều) |

**Phân bổ ngày:**
| Ngày | Trọng tâm | Output |
|------|-----------|--------|
| 11 | Exam schema, chọn câu, tạo đề | API tạo exam ẩn đáp án |
| 12 | Get/answer/flag/state + UI thi | Làm bài + khôi phục trạng thái |
| 13 | Submit/grading/idempotency + UI nộp | Kết quả chấm đúng, khóa bài |
| 14 | History + analytics theo môn/chương + UI | Lịch sử + thống kê |
| 15 | Progress/weak topics + AI explain + regression | Dashboard + giải thích + demo |

**Sprint Review S3:** Thi 10 câu → nộp → xem điểm → xem chương yếu → AI giải thích câu sai.
**Retro S3:** Test tải đồng thời submit, tối ưu N+1 query, chốt scope còn lại cho S4.

## 13.5. Sprint 4 – Integration, Hardening & Release (Ngày 16–20)

**Sprint Goal:** *Sản phẩm chạy end-to-end trên môi trường thật, có CI/CD, tài liệu và demo.*

| Hạng mục | Nội dung |
|----------|----------|
| **Story** | US-FE-05, US-OPS-01..03, US-QA-01, US-DOC-01 |
| **Deliverable** | UI hoàn thiện, regression test, Docker Compose, Nginx, GitHub Actions, deploy VPS, README, demo |
| **Exit Criteria** | Clone sạch + `docker compose up` chạy; CI xanh; deploy truy cập; test pass; demo 10 phút; không lộ secret |
| **Rủi ro chính** | Cấu hình Nginx/CORS; volume permission; HTTPS; bug phát sinh muộn |
| **Buffer** | 4 giờ (Ngày 20 chiều) |

**Phân bổ ngày:**
| Ngày | Trọng tâm | Output |
|------|-----------|--------|
| 16 | Hoàn thiện layout, route guard, error/loading, responsive | FE đồng bộ toàn hệ thống |
| 17 | Functional + API + auth/authorization testing, sửa lỗi | Test report v1 |
| 18 | Integration/E2E + file upload + AI validation + grading test | Test report v2, bug Critical = 0 |
| 19 | Dockerfile, Compose, Nginx, test container | Hệ thống chạy bằng Docker |
| 20 | CI/CD, deploy VPS, smoke test, README, evidence, demo | Release + báo cáo + demo |

**Sprint Review S4:** Demo trọn vòng lặp trên môi trường VPS; đối chiếu Final Acceptance Checklist.
**Retro S4:** Tổng kết bài học, đề xuất mở rộng (Teacher role, chia sẻ đề, cá nhân hoá nâng cao).

## 13.6. Mốc kiểm soát (Milestones)

| Mốc | Ngày | Điều kiện đạt |
|------|------|----------------|
| M1 – Backend foundation | Cuối ngày 5 | Auth + Subject/Chapter API pass, CI xanh |
| M2 – AI loop | Cuối ngày 10 | Upload → extract → AI preview → approve chạy được |
| M3 – Core business complete | Cuối ngày 15 | Thi → chấm → analytics → explain chạy được |
| M4 – Release candidate | Cuối ngày 19 | Docker Compose chạy full hệ thống |
| M5 – Production demo | Cuối ngày 20 | Deploy VPS + nghiệm thu + demo |

## 13.7. Quy tắc điều chỉnh khi trễ

| Mức trễ | Hành động |
|---------|-----------|
| < 1 ngày | Dùng buffer cuối Sprint; không đổi scope |
| 1–2 ngày | Cắt story `Low` (US-FE-05, DOCX nếu chưa xong), giữ `Critical` |
| > 2 ngày | Descope `Should/Could`: AI explain nâng cao, biểu đồ phức tạp; **không** cắt Auth/Exam/Grading |
| Rủi ro AI provider | Chuyển sang provider dự phòng hoặc chế độ "nhập câu hỏi thủ công"; không chặn release |

## 13.8. Lịch kiểm thử liên tục (không dồn Ngày 20)

| Sprint | Hoạt động kiểm thử tối thiểu |
|--------|-------------------------------|
| S1 | Unit auth, MockMvc register/login, IDOR test, Postman collection |
| S2 | Upload file lỗi/đúng, extraction, AI schema validation, approve rollback |
| S3 | Grading formula, submit concurrency, exam immutability, analytics đối chiếu |
| S4 | Regression toàn bộ, E2E, security headers, Docker smoke, post-deploy smoke |

## 13.9. Deliverable tổng hợp cuối dự án

- [ ] SRS đầy đủ (Chương 1–8) + Use Case + ERD + API spec.
- [ ] Backend Spring Boot: auth, subject, material, question, AI, exam, analytics.
- [ ] Frontend React: toàn bộ luồng người dùng.
- [ ] Test report + bộ test tự động.
- [ ] Docker Compose + Nginx + GitHub Actions.
- [ ] Triển khai VPS + smoke test.
- [ ] README + hướng dẫn API + ảnh minh chứng + kịch bản demo.
