package com.examprep.service.impl;

import com.examprep.entity.Material;
import com.examprep.repository.MaterialRepository;
import com.examprep.util.TextExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Paths;

@Service
public class MaterialExtractionService {

    private static final Logger log = LoggerFactory.getLogger(MaterialExtractionService.class);

    private final MaterialRepository materialRepository;
    private final TextExtractor textExtractor;

    public MaterialExtractionService(MaterialRepository materialRepository, TextExtractor textExtractor) {
        this.materialRepository = materialRepository;
        this.textExtractor = textExtractor;
    }

    @Async("materialExecutor")
    @Transactional
    public void extractAsync(Long materialId) {
        extractSync(materialId);
    }

    @Transactional
    public void extractSync(Long materialId) {
        Material material = materialRepository.findById(materialId).orElse(null);
        if (material == null) {
            return;
        }
        try {
            String text = textExtractor.extractText(Paths.get(material.getStoragePath()), material.getFileType());
            material.setExtractedText(text);
            material.setStatus(Material.Status.READY);
            material.setErrorMessage(null);
            log.info("Material id={} extracted successfully ({} chars)", materialId, text.length());
        } catch (Exception ex) {
            material.setStatus(Material.Status.FAILED);
            String msg = ex.getMessage() != null ? ex.getMessage() : "Không thể đọc nội dung tài liệu";
            material.setErrorMessage(msg.length() > 490 ? msg.substring(0, 490) : msg);
            log.warn("Material id={} extraction failed: {}", materialId, msg);
        }
        materialRepository.save(material);
    }
}
