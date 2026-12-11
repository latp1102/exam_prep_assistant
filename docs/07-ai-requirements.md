# SRS – Chương 7. AI Requirements

## 7.1. Nguyên tắc cốt lõi
1. **AI là trợ lý, không phải chủ thể nghiệp vụ.** Backend giữ quyền quyết định và ghi DB.
2. **Human-in-the-loop:** câu hỏi do AI sinh chỉ được lưu sau khi người dùng xem và duyệt.
3. **Grounding:** AI chỉ dựa trên nội dung tài liệu/ngữ cảnh được cung cấp; thiếu căn cứ phải nói rõ.
4. **Fail safe:** lỗi AI không tạo dữ liệu rác, không mất dữ liệu người dùng.
5. **Structured output:** mọi phản hồi cần dùng đều phải là JSON đúng schema và được validate.

## 7.2. AI Use Cases
| ID | Use case | Actor | Output |
|----|----------|-------|--------|
| AI-UC-01 | Sinh câu hỏi trắc nghiệm từ tài liệu | Student | Danh sách câu hỏi (preview) |
| AI-UC-02 | Giải thích đáp án đúng/sai | Student | Văn bản giải thích có cấu trúc |
| AI-UC-03 | Phân tích kết quả & gợi ý ôn tập | Student | Tóm tắt + gợi ý chủ đề/số câu |

> Trong MVP: ưu tiên AI-UC-01 và AI-UC-02. AI-UC-03 ở mức đơn giản (dựa trên thống kê có sẵn).

## 7.3. AI-UC-01 – Sinh câu hỏi trắc nghiệm

### 7.3.1. Input
| Trường | Kiểu | Ràng buộc |
|--------|------|-----------|
| subjectId | long | thuộc user |
| materialId | long | material `READY`, thuộc user |
| chapterId | long? | thuộc subject (tùy chọn) |
| questionCount | int | 1–20 |
| difficulty | enum | EASY/MEDIUM/HARD/MIXED |
| language | string | `vi` (mặc định) |

**Ngữ cảnh gửi AI:** `extracted_text` của material, cắt theo token budget (khuyến nghị ≤ 12k ký tự/lần; nếu dài thì chunk + chọn đoạn liên quan hoặc sinh theo từng chunk).

### 7.3.2. Output mong đợi (JSON)
```json
{
  "questions": [
    {
      "content": "Nội dung câu hỏi?",
      "options": [
        { "content": "Phương án A", "isCorrect": false },
        { "content": "Phương án B", "isCorrect": true },
        { "content": "Phương án C", "isCorrect": false },
        { "content": "Phương án D", "isCorrect": false }
      ],
      "difficulty": "MEDIUM",
      "explanation": "Giải thích ngắn gọn dựa trên tài liệu."
    }
  ]
}
```

### 7.3.3. JSON Schema (dùng để validate)
```json
{
  "type": "object",
  "required": ["questions"],
  "properties": {
    "questions": {
      "type": "array",
      "minItems": 1,
      "items": {
        "type": "object",
        "required": ["content", "options", "difficulty", "explanation"],
        "properties": {
          "content": { "type": "string", "minLength": 10 },
          "options": {
            "type": "array",
            "minItems": 2,
            "maxItems": 6,
            "items": {
              "type": "object",
              "required": ["content", "isCorrect"],
              "properties": {
                "content": { "type": "string", "minLength": 1 },
                "isCorrect": { "type": "boolean" }
              }
            }
          },
          "difficulty": { "type": "string", "enum": ["EASY", "MEDIUM", "HARD"] },
          "explanation": { "type": "string", "minLength": 1 }
        }
      }
    }
  }
}
```

### 7.3.4. Validation nghiệp vụ (backend)
1. Parse JSON thành công.
2. `questions` không rỗng; số câu ≤ yêu cầu (nếu thiếu thì chấp nhận kèm cảnh báo).
3. Mỗi câu: ≥ 2 option, **đúng 1** `isCorrect=true`.
4. `difficulty` hợp lệ; `content`/`explanation` không rỗng.
5. Loại câu trùng nội dung (chuẩn hóa lowercase/trim) trong batch.
6. Nếu `questionCount` yêu cầu nhưng AI trả dư → cắt bớt.
7. Câu không hợp lệ bị loại khỏi preview + trả danh sách lỗi; nếu **tất cả** lỗi → `502 AI_INVALID_RESPONSE`.

### 7.3.5. Human Review Flow
```
AI response
  → validate schema + nghiệp vụ
  → trả preview (KHÔNG ghi DB)
  → UI cho chọn/bỏ chọn/sửa câu
  → POST /ai/questions/approve (danh sách câu đã duyệt)
  → re-validate toàn bộ
  → lưu transaction (all-or-nothing), source=AI, material_id=nguồn
```

### 7.3.6. Acceptance
- AC-AI-01: preview không ghi DB.
- AC-AI-02: câu sai cấu trúc bị loại.
- AC-AI-03: chỉ câu được duyệt được lưu.
- AC-AI-04: batch có lỗi → rollback toàn bộ.

## 7.4. AI-UC-02 – Giải thích đáp án

### 7.4.1. Input
| Trường | Mô tả |
|--------|-------|
| questionContent | Nội dung câu hỏi |
| options | Danh sách phương án |
| correctAnswer | Đáp án đúng |
| selectedAnswer | Đáp án người dùng đã chọn |
| context | Trích đoạn tài liệu liên quan (nếu có) |

### 7.4.2. Output (JSON)
```json
{
  "correctExplanation": "Vì sao đáp án đúng...",
  "wrongExplanations": [
    { "option": "Phương án A", "reason": "Sai vì..." }
  ],
  "keyPoints": ["Điểm cần nhớ 1", "Điểm cần nhớ 2"],
  "grounded": true
}
```
- `grounded=false` khi không đủ ngữ cảnh → UI hiển thị cảnh báo "Giải thích mang tính tham khảo".

### 7.4.3. Ràng buộc
- Không khẳng định thông tin ngoài `context`/kiến thức chắc chắn.
- Nếu không đủ căn cứ: nêu rõ thay vì bịa.
- Không đưa lời khuyên ngoài phạm vi học tập.

## 7.5. AI-UC-03 – Phân tích kết quả & gợi ý

### 7.5.1. Input (dữ liệu do backend tính, không để AI tự bịa)
```json
{
  "score": 6.5,
  "correctCount": 13,
  "wrongCount": 7,
  "timeSpentMinutes": 22,
  "weakChapters": [
    { "chapterId": 3, "name": "Chương 3", "accuracy": 0.4, "sampleSize": 5 }
  ]
}
```

### 7.5.2. Output (JSON)
```json
{
  "summary": "Tóm tắt ngắn...",
  "weakTopics": ["Chương 3"],
  "recommendations": [
    { "chapterId": 3, "advice": "Ôn lại...", "suggestedQuestionCount": 10 }
  ],
  "disclaimer": "Gợi ý dựa trên kết quả làm bài thực tế."
}
```
**Rule:** `chapterId` trả về **phải tồn tại** và thuộc user; backend lọc/loại id lạ.

## 7.6. Prompt Design

### 7.6.1. System Prompt (Generation)
```
Bạn là trợ lý soạn đề trắc nghiệm cho sinh viên.
Chỉ sử dụng thông tin trong ĐOẠN TÀI LIỆU được cung cấp.
Không bịa đặt. Nếu tài liệu không đủ thông tin cho câu hỏi, hãy bỏ qua.
Trả về DUY NHẤT JSON theo schema, không thêm markdown, không giải thích ngoài JSON.
Mỗi câu có đúng một đáp án đúng.
Ngôn ngữ: tiếng Việt.
```

### 7.6.2. User Prompt (Generation)
```
ĐOẠN TÀI LIỆU:
"""
{{extractedText}}
"""

YÊU CẦU:
- Sinh {{count}} câu hỏi trắc nghiệm mức độ {{difficulty}}.
- Mỗi câu có {{optionCount}} phương án, đúng một đáp án đúng.
- explanation ngắn gọn, dựa trên tài liệu.
- Trả về JSON đúng schema.
```

### 7.6.3. Prompt Engineering Guidelines
- Luôn đặt tài liệu trong delimiter rõ ràng (`"""`).
- Nêu rõ "chỉ dùng thông tin trong tài liệu".
- Yêu cầu output JSON-only; dùng chế độ **structured output / response schema** của provider nếu hỗ trợ.
- Giới hạn độ dài context; chunk tài liệu dài.
- Temperature thấp (0.2–0.4) cho tính nhất quán.

## 7.7. Error Handling & Retry

| Tình huống | Xử lý | HTTP |
|-----------|-------|------|
| Timeout (mặc định 30s, cấu hình) | Retry tối đa 2 lần, backoff lũy thừa | 503 `AI_UNAVAILABLE` |
| HTTP 429 / hết quota | Không retry vô hạn; trả thông báo | 503 `AI_UNAVAILABLE` |
| JSON không parse được | Retry 1 lần với nhắc "JSON only"; vẫn lỗi → 502 | 502 |
| JSON đúng cú pháp sai nghiệp vụ | Loại câu lỗi; toàn bộ lỗi → 502 | 502 |
| Response rỗng | 502 | 502 |
| Provider 5xx | Retry có giới hạn | 503 |

**Quy tắc:** mọi lỗi phải ghi `ai_call_logs` (status, latency, error_message) nhưng **không log nội dung tài liệu nhạy cảm đầy đủ**.

## 7.8. Giới hạn & Rủi ro AI

| Rủi ro | Mô tả | Giảm thiểu |
|--------|-------|-----------|
| Hallucination | Câu hỏi/giải thích bịa | Grounding theo tài liệu; human review; disclaimer |
| Sai schema | Output không parse | Structured output + validate + retry |
| Trùng câu | Sinh trùng nội dung | Dedup theo content hash/chuẩn hóa |
| Chi phí/quota | Tốn token, hết quota | Giới hạn số câu, rate limit/ngày, log usage |
| Lộ dữ liệu | Gửi nhầm tài liệu user khác | Scope theo user; kiểm tra owner trước khi gọi |
| Chất lượng thấp | Câu quá dễ/khó, mơ hồ | Temperature thấp, prompt rõ, cho phép sửa ở preview |
| Nội dung độc hại | Prompt injection trong tài liệu | Coi tài liệu là dữ liệu, không phải chỉ thị; giới hạn hành vi |

## 7.9. Human Review Requirements
- Không có endpoint AI nào tự động persist dữ liệu học tập.
- Preview hiển thị: nội dung, options, đáp án đúng, độ khó, giải thích.
- Người dùng có thể: chọn/bỏ chọn, sửa nội dung/options, đổi đáp án đúng trước khi lưu.
- Lưu chỉ khi người dùng bấm xác nhận; re-validate toàn bộ ở server.

## 7.10. Cấu hình AI
| Biến môi trường | Mô tả |
|-----------------|-------|
| `AI_PROVIDER` | `gemini` hoặc `openai` |
| `AI_API_KEY` | API key (server-side only) |
| `AI_MODEL` | Ví dụ `gemini-1.5-flash` |
| `AI_TIMEOUT_MS` | Mặc định 30000 |
| `AI_MAX_RETRIES` | Mặc định 2 |
| `AI_DAILY_LIMIT_PER_USER` | Giới hạn request/ngày |
| `AI_MAX_INPUT_CHARS` | Giới hạn ký tự gửi đi |

> API key **không** xuất hiện trong frontend, response, log hay repository.
