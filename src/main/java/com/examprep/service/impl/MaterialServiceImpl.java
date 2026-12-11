package com.examprep.service.impl;

import com.examprep.dto.response.MaterialResponse;
import com.examprep.dto.response.PageResponse;
import com.examprep.entity.Chapter;
import com.examprep.entity.Material;
import com.examprep.entity.Subject;
import com.examprep.entity.User;
import com.examprep.exception.BadRequestException;
import com.examprep.exception.ResourceNotFoundException;
import com.examprep.repository.ChapterRepository;
import com.examprep.repository.MaterialRepository;
import com.examprep.repository.SubjectRepository;
import com.examprep.repository.UserRepository;
import com.examprep.service.MaterialService;
import com.examprep.util.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialRepository materialRepository;
    private final SubjectRepository subjectRepository;
    private final ChapterRepository chapterRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final MaterialExtractionService extractionService;

    public MaterialServiceImpl(MaterialRepository materialRepository,
                               SubjectRepository subjectRepository,
                               ChapterRepository chapterRepository,
                               UserRepository userRepository,
                               FileStorageService fileStorageService,
                               MaterialExtractionService extractionService) {
        this.materialRepository = materialRepository;
        this.subjectRepository = subjectRepository;
        this.chapterRepository = chapterRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.extractionService = extractionService;
    }

    @Override
    @Transactional
    public MaterialResponse upload(Long userId, MultipartFile file, Long subjectId, Long chapterId) {
        Subject subject = subjectRepository.findByIdAndUserId(subjectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy môn học"));

        Chapter chapter = null;
        if (chapterId != null) {
            chapter = chapterRepository.findByIdAndSubjectUserId(chapterId, userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chương học"));
            if (!chapter.getSubject().getId().equals(subject.getId())) {
                throw new BadRequestException("Chương học không thuộc môn học đã chọn");
            }
        }

        FileStorageService.StoredFileInfo stored = fileStorageService.store(file);
        User user = userRepository.getReferenceById(userId);

        Material material = new Material();
        material.setUser(user);
        material.setSubject(subject);
        material.setChapter(chapter);
        material.setOriginalFilename(stored.originalFilename());
        material.setStoredFilename(stored.storedFilename());
        material.setFileType(stored.fileType());
        material.setFileSize(stored.fileSize());
        material.setStoragePath(stored.storagePath());
        material.setStatus(Material.Status.PROCESSING);

        Material saved = materialRepository.saveAndFlush(material);
        Long savedId = saved.getId();

        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    extractionService.extractAsync(savedId);
                }
            });
        } else {
            extractionService.extractAsync(savedId);
        }

        return MaterialResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MaterialResponse> list(Long userId, Long subjectId, Long chapterId,
                                               Material.Status status, String keyword, Pageable pageable) {
        String q = keyword == null ? null : keyword.trim();
        Page<MaterialResponse> page = materialRepository
                .searchMaterials(userId, subjectId, chapterId, status, q, pageable)
                .map(MaterialResponse::from);
        return PageResponse.from(page);
    }

    @Override
    @Transactional(readOnly = true)
    public MaterialResponse getDetail(Long userId, Long materialId) {
        Material material = materialRepository.findByIdAndUserId(materialId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu"));
        return MaterialResponse.from(material);
    }

    @Override
    @Transactional
    public void delete(Long userId, Long materialId) {
        Material material = materialRepository.findByIdAndUserId(materialId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài liệu"));
        String path = material.getStoragePath();
        materialRepository.delete(material);
        fileStorageService.deleteQuietly(path);
    }
}
