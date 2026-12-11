package com.examprep.service;

import com.examprep.dto.request.CreateExamRequest;
import com.examprep.dto.request.SaveExamAnswerRequest;
import com.examprep.dto.response.ExamResponse;
import com.examprep.dto.response.ExamSummaryResponse;
import com.examprep.dto.response.PageResponse;
import org.springframework.data.domain.Pageable;

public interface ExamService {
    ExamResponse createExam(Long userId, CreateExamRequest request);
    ExamResponse getExam(Long userId, Long examId);
    ExamResponse saveAnswer(Long userId, Long examId, SaveExamAnswerRequest request);
    ExamResponse submitExam(Long userId, Long examId);
    PageResponse<ExamSummaryResponse> getHistory(Long userId, Long subjectId, Pageable pageable);
}
