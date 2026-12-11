# SRS – Chương 8. Acceptance Criteria (tổng hợp)

> Tiêu chí nghiệm thu theo từng nhóm chức năng, kiểm thử được. Dùng làm checklist demo & Definition of Done (chi tiết xem `19-definition-of-done.md`).

## 8.1. Authentication & Authorization
| ID | Tiêu chí | Cách kiểm |
|----|----------|-----------|
| AC-AUTH-01 | Đăng ký email mới thành công, mật khẩu hash BCrypt | Gọi API + query DB |
| AC-AUTH-02 | Đăng ký email trùng bị chặn (409) | Gọi lặp |
| AC-AUTH-03 | Đăng nhập đúng trả access + refresh token | Gọi API |
| AC-AUTH-04 | Sai mật khẩu → 401, không lộ email tồn tại | Gọi API |
| AC-AUTH-05 | Access token hết hạn bị từ chối; refresh cấp lại được | Chỉnh TTL test |
| AC-AUTH-06 | Logout thu hồi refresh token | Gọi refresh sau logout → 401 |
| AC-AUTH-07 | Không token gọi API bảo vệ → 401 | Gọi API |
| AC-AUTH-08 | Sai role → 403 | Token student gọi API admin |
| AC-AUTH-09 | Không truy cập/chỉnh/xóa dữ liệu user khác | Test IDOR nhiều resource |
| AC-AUTH-10 | Không có secret trong repo | Quét `.env`, lịch sử git |

## 8.2. Subject & Chapter
| ID | Tiêu chí |
|----|----------|
| AC-SUB-01 | Tạo/sửa/xóa môn đúng quyền, đúng dữ liệu |
| AC-SUB-02 | Tìm kiếm & phân trang môn hoạt động |
| AC-SUB-03 | Tạo/sửa/xóa chương gắn đúng môn |
| AC-SUB-04 | Không thao tác được môn/chương của user khác |
| AC-SUB-05 | Xóa môn/chương còn dữ liệu con xử lý theo policy nhất quán |

## 8.3. Material
| ID | Tiêu chí |
|----|----------|
| AC-MAT-01 | Upload PDF/DOCX hợp lệ → 201, file lưu, metadata đúng user/subject/chapter |
| AC-MAT-02 | File sai loại → 415; quá 20MB → 413 |
| AC-MAT-03 | PDF có text trích xuất được (status READY) |
| AC-MAT-04 | File lỗi/không có text → status FAILED + lý do, không crash |
| AC-MAT-05 | Xóa tài liệu xóa file + metadata an toàn |
| AC-MAT-06 | Không upload/dùng tài liệu của user khác |

## 8.4. Question Bank
| ID | Tiêu chí |
|----|----------|
| AC-QB-01 | Tạo/sửa/xóa câu hỏi + đáp án đúng quyền |
| AC-QB-02 | Câu thiếu/không có đáp án đúng → 400 |
| AC-QB-03 | Câu có nhiều hơn 1 đáp án đúng → 400 |
| AC-QB-04 | Lọc theo môn/chương/độ khó & tìm kiếm hoạt động |
| AC-QB-05 | Xóa câu đã dùng trong exam đã nộp không làm hỏng lịch sử |

## 8.5. AI Generation
| ID | Tiêu chí |
|----|----------|
| AC-AI-01 | Sinh câu hỏi từ tài liệu READY trả preview, **không** ghi DB |
| AC-AI-02 | JSON sai schema bị loại; toàn bộ sai → 502 |
| AC-AI-03 | Người dùng duyệt chọn → chỉ câu được chọn mới lưu |
| AC-AI-04 | Có câu lỗi trong batch duyệt → rollback toàn bộ |
| AC-AI-05 | AI timeout/quota → 503, không side-effect DB, có log |
| AC-AI-06 | Vượt rate limit → 429 |
| AC-AI-07 | Nội dung gửi AI chỉ của user hiện tại |

## 8.6. Examination
| ID | Tiêu chí |
|----|----------|
| AC-EXAM-01 | Tạo đề đúng số câu & độ khó; không đủ câu → 422 |
| AC-EXAM-02 | Khi thi không lộ `is_correct` |
| AC-EXAM-03 | Lưu/khôi phục đáp án + đánh dấu khi reload |
| AC-EXAM-04 | Nộp bài chấm điểm đúng công thức, score ∈ [0,10] |
| AC-EXAM-05 | Submit 2 lần → chỉ 1 kết quả (idempotent) |
| AC-EXAM-06 | Không sửa được đáp án/kết quả sau khi nộp (409) |
| AC-EXAM-07 | Quá thời gian xử lý theo policy (auto-submit/expired) |
| AC-EXAM-08 | Lịch sử thi hiển thị đúng, chỉ của user |

## 8.7. Analytics & Dashboard
| ID | Tiêu chí |
|----|----------|
| AC-ANA-01 | Điểm/tỷ lệ đúng-sai/thời gian khớp dữ liệu chấm |
| AC-ANA-02 | Thống kê theo môn & chương chính xác |
| AC-ANA-03 | Xác định chapter yếu đúng ngưỡng & đủ mẫu |
| AC-ANA-04 | Biểu đồ tiến bộ render, không lỗi khi dữ liệu rỗng |
| AC-DASH-01 | Thẻ tổng hợp (môn, tài liệu, bài thi, điểm TB, % hoàn thành) đúng |
| AC-DASH-02 | Gợi ý ôn tập hiển thị và tham chiếu dữ liệu thật |

## 8.8. AI Explanation
| ID | Tiêu chí |
|----|----------|
| AC-EXPL-01 | Giải thích vì sao đáp án đúng/sai dựa trên ngữ cảnh |
| AC-EXPL-02 | Không khẳng định thông tin ngoài căn cứ (nêu rõ khi thiếu) |
| AC-EXPL-03 | Gợi ý ôn tập chỉ tham chiếu chương/môn tồn tại |

## 8.9. Non-functional
| ID | Tiêu chí |
|----|----------|
| AC-NFR-01 | p95 API CRUD < 500ms (MVP dataset) |
| AC-NFR-02 | File > 20MB / sai loại bị chặn |
| AC-NFR-03 | Không lộ stack trace/secret ở response/log |
| AC-NFR-04 | Response lỗi thống nhất schema |
| AC-NFR-05 | `/actuator/health` trả 200 |
| AC-NFR-06 | Restart container không mất dữ liệu |
| AC-NFR-07 | HTTPS ở production, CORS giới hạn đúng |

## 8.10. DevOps & Deployment
| ID | Tiêu chí |
|----|----------|
| AC-DEV-01 | `docker compose up` chạy toàn hệ thống (db + api + web + nginx) |
| AC-DEV-02 | Nginx phục vụ frontend & proxy API đúng |
| AC-DEV-03 | GitHub Actions build + test pass trên push/PR |
| AC-DEV-04 | Deploy VPS thành công, truy cập qua domain/https |
| AC-DEV-05 | README hướng dẫn chạy & deploy đầy đủ |
