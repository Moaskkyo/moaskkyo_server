package com.moaskkyo.server.global.storage;

import com.moaskkyo.server.global.error.BusinessException;
import com.moaskkyo.server.global.error.ErrorCode;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Component
@RequiredArgsConstructor
public class MainImageStorage {

    public static final String URL_PREFIX = "/files/main-images/";
    public static final String DEFAULT_IMAGE_URL = URL_PREFIX + "default.png";

    private static final String TEMP_SUFFIX = ".tmp";

    private final MainImageProperties properties;

    public Path writeTemp(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new BusinessException(ErrorCode.INVALID_IMAGE_TYPE);
        }
        ImageType type = ImageType.fromContentType(image.getContentType())
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_IMAGE_TYPE));
        if (image.getSize() > properties.maxSizeBytes()) {
            throw new BusinessException(ErrorCode.IMAGE_TOO_LARGE);
        }
        Path temp = null;
        try {
            Files.createDirectories(directory());
            try (InputStream in = image.getInputStream()) {
                if (!type.matches(in.readNBytes(ImageType.HEADER_LENGTH))) {
                    throw new BusinessException(ErrorCode.INVALID_IMAGE_TYPE);
                }
            }
            temp = Files.createTempFile(directory(), "upload-", "." + type.getExtension() + TEMP_SUFFIX);
            try (InputStream in = image.getInputStream()) {
                Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
            }
            return temp;
        } catch (IOException e) {
            log.error("메인 이미지 임시 저장에 실패했습니다.", e);
            delete(temp);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    public String extensionOf(Path temp) {
        String name = temp.getFileName().toString();
        String withoutSuffix = name.substring(0, name.length() - TEMP_SUFFIX.length());
        return withoutSuffix.substring(withoutSuffix.lastIndexOf('.') + 1);
    }

    public void replace(Path temp, String fileName) {
        try {
            Files.move(temp, directory().resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("메인 이미지 저장에 실패했습니다.", e);
            delete(temp);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
        String baseName = fileName.substring(0, fileName.lastIndexOf('.'));
        for (ImageType type : ImageType.values()) {
            String other = baseName + "." + type.getExtension();
            if (!other.equals(fileName)) {
                delete(directory().resolve(other));
            }
        }
    }

    public boolean exists(String fileName) {
        return Files.isRegularFile(directory().resolve(fileName));
    }

    public String urlOf(String fileName) {
        try {
            long version = Files.getLastModifiedTime(directory().resolve(fileName)).toMillis();
            return URL_PREFIX + fileName + "?v=" + version;
        } catch (IOException e) {
            log.error("메인 이미지 정보를 읽지 못했습니다.", e);
            throw new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR);
        }
    }

    private Path directory() {
        return Path.of(properties.directory());
    }

    private void delete(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            log.warn("임시 파일을 지우지 못했습니다: {}", path, e);
        }
    }
}
