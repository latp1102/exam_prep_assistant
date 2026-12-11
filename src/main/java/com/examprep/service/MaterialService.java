package com.examprep.service;

import com.examprep.dto.response.MaterialResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.entity.Material;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface MaterialService {
    MaterialResponse upload(Long userId, MultipartFile file, Long subjectId, Long chapterId);
    PageResponse<MaterialResponse> list(Long userId, Long subjectId, Long chapterId, Material.Status status, String keyword, Pageable pageable);
    MaterialResponse getDetail(Long userId, Long materialId);
    void delete(Long userId, Long materialId);
}
