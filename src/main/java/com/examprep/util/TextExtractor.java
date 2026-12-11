package com.examprep.util;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class TextExtractor {

    private static final int MIN_EXTRACTED_CHARS = 30;

    public String extractText(Path filePath, String fileType) throws IOException {
        String rawText;
        if ("application/pdf".equalsIgnoreCase(fileType)) {
            rawText = extractPdf(filePath);
        } else {
            rawText = extractDocx(filePath);
        }

        String cleaned = rawText == null ? "" : rawText.replaceAll("\\r\\n?", "\n")
                .replaceAll("[ \\t]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();

        if (cleaned.replaceAll("\\s+", "").length() < MIN_EXTRACTED_CHARS) {
            throw new IllegalStateException(
                    "Tài liệu không chứa đủ văn bản để trích xuất (có thể là file scan/hình ảnh hoặc rỗng)");
        }
        return cleaned;
    }

    private String extractPdf(Path filePath) throws IOException {
        try (PDDocument document = PDDocument.load(filePath.toFile())) {
            if (document.isEncrypted()) {
                throw new IllegalStateException("Tài liệu PDF được đặt mật khẩu bảo vệ, không thể đọc");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDocx(Path filePath) throws IOException {
        try (InputStream is = Files.newInputStream(filePath);
             XWPFDocument doc = new XWPFDocument(is);
             XWPFWordExtractor extractor = new XWPFWordExtractor(doc)) {
            return extractor.getText();
        }
    }
}
