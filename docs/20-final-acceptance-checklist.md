# 20. Final Acceptance Checklist

> Danh sách nghiệm thu cuối dự án trước khi bàn giao và demo.

## 20.1. Nghiệm thu Chức năng (Functional)
| STT | Hạng mục kiểm tra | Tham chiếu | Kết quả | Ghi chú |
|-----|-------------------|------------|---------|---------|
| 1 | Đăng ký tài khoản mới thành công, mật khẩu hash BCrypt, email trùng trả 409 | FR-AUTH-001 | [ ] Đạt | |
| 2 | Đăng nhập trả JWT access + refresh token; sai mật khẩu trả 401 | FR-AUTH-002 | [ ] Đạt | |
| 3 | Refresh token rotate và logout thu hồi token hoạt động đúng | FR-AUTH-003/004 | [ ] Đạt | |
| 4 | Tạo/sửa/xóa/tìm kiếm môn học & chương học theo user | FR-SUB-001..008 | [ ] Đạt | |
| 5 | Upload PDF/DOCX hợp lệ (201), chặn sai loại (415) và >20MB (413) | FR-MAT-001/002 | [ ] Đạt | |
| 6 | Trích xuất text PDF/DOCX chuyển `READY`; file scan/lỗi chuyển `FAILED` | FR-MAT-003 | [ ] Đạt | |
| 7 | CRUD câu hỏi thủ công, chặn câu hỏi 0 hoặc ≥2 đáp án đúng (400) | FR-QB-001..006 | [ ] Đạt | |
| 8 | AI sinh câu hỏi trả preview JSON, **không** tự ghi DB | FR-AI-001/002 | [ ] Đạt | |
| 9 | Người dùng duyệt & chỉnh sửa câu hỏi AI rồi bấm lưu (transaction all-or-nothing) | FR-AI-003/004 | [ ] Đạt | |
| 10 | Tạo đề thi thử giới hạn thời gian, không lộ `isCorrect` khi đang thi | FR-EXAM-001/002 | [ ] Đạt | |
| 11 | Lưu đáp án, đánh dấu câu, nộp bài tự động chấm điểm chính xác [0, 10] | FR-EXAM-003..005 | [ ] Đạt | |
| 12 | Chống nộp lặp (idempotent) và chặn sửa bài sau khi đã nộp (409) | FR-EXAM-006/007 | [ ] Đạt | |
| 13 | Lịch sử thi, thống kê môn/chương, chủ đề yếu và Dashboard render đúng | FR-ANA-001..005 | [ ] Đạt | |
| 14 | AI giải thích đáp án đúng/sai và gợi ý ôn tập có căn cứ | FR-AI-EXPL-001/002 | [ ] Đạt | |

## 20.2. Nghiệm thu Phi chức năng & Bảo mật
| STT | Hạng mục kiểm tra | Tham chiếu | Kết quả | Ghi chú |
|-----|-------------------|------------|---------|---------|
| 15 | User A không truy cập/sửa/xóa được dữ liệu của User B (IDOR = 0) | NFR-SEC-004 | [ ] Đạt | |
| 16 | Không có `AI_API_KEY`, `JWT_SECRET`, mật khẩu thật trong code/git/bundle FE | NFR-SEC-006 | [ ] Đạt | |
| 17 | AI lỗi/timeout/hết quota trả `503` an toàn, ghi `ai_call_logs` | NFR-REL-002 | [ ] Đạt | |
| 18 | Mọi lỗi API trả đúng format thống nhất, không lộ stack trace | NFR-ERR | [ ] Đạt | |

## 20.3. Nghiệm thu DevOps, Kiểm thử & Tài liệu
| STT | Hạng mục kiểm tra | Tham chiếu | Kết quả | Ghi chú |
|-----|-------------------|------------|---------|---------|
| 19 | Bộ unit & integration test backend (`./gradlew test`) pass 100% | Ch.15 | [ ] Đạt | |
| 20 | Frontend build (`npm run build`) không lỗi TypeScript | Ch.15 | [ ] Đạt | |
| 21 | `docker compose up --build` khởi chạy thành công `db` + `api` + `web` | Ch.17 | [ ] Đạt | |
| 22 | GitHub Actions CI chạy pass trên push/PR | Ch.17 | [ ] Đạt | |
| 23 | `README.md`, tài liệu SRS/Kế hoạch (`docs/01`..`20`) và Swagger UI đầy đủ | Ch.19 | [ ] Đạt | |
| 24 | Kịch bản demo 10 phút trọn vòng lặp chạy mượt mà | Ch.13 | [ ] Đạt | |
