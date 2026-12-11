package com.examprep.service;

import com.examprep.dto.request.QuestionRequest;
import com.examprep.dto.response.PageResponse;
import com.examprep.dto.response.QuestionResponse;
import com.examprep.entity.Question;
import org.springframework.data.domain.Pageable;

public interface QuestionService {
    PageResponse<QuestionResponse> list(Long userId, Long subjectId, Long chapterId, Question.Difficulty difficulty, String keyword, Pageable pageable);
    QuestionResponse getDetail(Long userId, Long questionId);
    QuestionResponse create(Long userId, QuestionRequest request);
    QuestionResponse update(Long userId, Long questionId, QuestionRequest request);
    void delete(Long userId, Long questionId);
}
