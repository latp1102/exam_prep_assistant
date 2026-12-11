package com.examprep.util;

import com.examprep.exception.BusinessException;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final String PDF_MIME = "application/pdf";
    private static final String DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".docx");

    private final Path uploadRoot;
    private final long maxFileSizeBytes;

    public FileStorageService(
            @Value("${app.storage.upload-dir:./uploads}") String uploadDir,
            @Value("${app.storage.max-file-size-bytes:20971520}") long maxFileSizeBytes) {
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.maxFileSizeBytes = maxFileSizeBytes;
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(uploadRoot);
    }

    public StoredFileInfo store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "Vui lòng chọn tệp để tải lên");
        }
        if (file.getSize() > maxFileSizeBytes) {
            throw new BusinessException(HttpStatus.PAYLOAD_TOO_LARGE, "FILE_TOO_LARGE",
                    "Dung lượng tệp vượt quá giới hạn 20MB");
        }

        String originalName = sanitizeFilename(file.getOriginalFilename());
        String ext = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_FILE_TYPE",
                    "Chỉ hỗ trợ định dạng tệp PDF hoặc DOCX");
        }

        String normalizedMime = normalizeAndValidateMagicBytes(file, ext);
        String storedFilename = UUID.randomUUID() + ext;
        Path targetPath = uploadRoot.resolve(storedFilename).normalize();
        if (!targetPath.startsWith(uploadRoot)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_FILE_PATH", "Đường dẫn lưu tệp không hợp lệ");
        }

        try {
            Files.createDirectories(uploadRoot);
            try (InputStream is = file.getInputStream()) {
                Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new BusinessException(HttpStatus.INTERNAL_SERVER_ERROR, "STORAGE_ERROR",
                    "Không thể lưu tệp lên hệ thống");
        }

        return new StoredFileInfo(originalName, storedFilename, normalizedMime, file.getSize(), targetPath.toString());
    }

    public void deleteQuietly(String storagePath) {
        if (storagePath == null || storagePath.isBlank()) return;
        try {
            Path path = Paths.get(storagePath).toAbsolutePath().normalize();
            if (path.startsWith(uploadRoot)) {
                Files.deleteIfExists(path);
            }
        } catch (IOException ignored) {
        }
    }

    private String normalizeAndValidateMagicBytes(MultipartFile file, String ext) {
        byte[] header = new byte[8];
        int read;
        try (InputStream is = file.getInputStream()) {
            read = is.read(header);
        } catch (IOException e) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "UNREADABLE_FILE", "Không thể đọc nội dung tệp tải lên");
        }

        if (".pdf".equals(ext)) {
            boolean isPdfMagic = read >= 4
                    && header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
            if (!isPdfMagic) {
                throw new BusinessException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_FILE_TYPE",
                        "Tệp không đúng định dạng PDF hợp lệ");
            }
            return PDF_MIME;
        }

        boolean isZipMagic = read >= 4
                && header[0] == 0x50 && header[1] == 0x4B && header[2] == 0x03 && header[3] == 0x04;
        if (!isZipMagic) {
            throw new BusinessException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_FILE_TYPE",
                    "Tệp không đúng định dạng DOCX hợp lệ");
        }
        return DOCX_MIME;
    }

    private String sanitizeFilename(String raw) {
        if (raw == null || raw.isBlank()) return "document";
        String name = Paths.get(raw).getFileName().toString();
        return name.replaceAll("[\\r\\n\\\\/]+", "_").trim();
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0) return "";
        return filename.substring(idx).toLowerCase(Locale.ROOT);
    }

    public record StoredFileInfo(
            String originalFilename,
            String storedFilename,
            String fileType,
            long fileSize,
            String storagePath
    ) {}
}
