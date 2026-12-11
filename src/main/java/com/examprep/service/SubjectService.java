package com.examprep.service;

import com.examprep.dto.request.SubjectRequest;
import com.examprep.dto.response.PageResponse;
import com.examprep.dto.response.SubjectResponse;
import org.springframework.data.domain.Pageable;

public interface SubjectService {
    PageResponse<SubjectResponse> list(Long userId, String keyword, Pageable pageable);
    SubjectResponse create(Long userId, SubjectRequest request);
    SubjectResponse getDetail(Long userId, Long subjectId);
    SubjectResponse update(Long userId, Long subjectId, SubjectRequest request);
    void delete(Long userId, Long subjectId);
}
