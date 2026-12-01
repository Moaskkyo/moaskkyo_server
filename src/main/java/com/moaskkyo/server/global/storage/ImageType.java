package com.moaskkyo.server.global.storage;

import java.util.Arrays;
import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ImageType {

    PNG("image/png", "png"),
    JPEG("image/jpeg", "jpg"),
    GIF("image/gif", "gif"),
    WEBP("image/webp", "webp");

    public static final int HEADER_LENGTH = 12;

    private final String contentType;
    private final String extension;

    public static Optional<ImageType> fromContentType(String contentType) {
        return Arrays.stream(values())
                .filter(type -> type.contentType.equals(contentType))
                .findFirst();
    }

    public boolean matches(byte[] header) {
        return switch (this) {
            case PNG -> startsWith(header, 0, 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A);
            case JPEG -> startsWith(header, 0, 0xFF, 0xD8, 0xFF);
            case GIF -> startsWith(header, 0, 'G', 'I', 'F', '8')
                    && (startsWith(header, 4, '7', 'a') || startsWith(header, 4, '9', 'a'));
            case WEBP -> startsWith(header, 0, 'R', 'I', 'F', 'F')
                    && startsWith(header, 8, 'W', 'E', 'B', 'P');
        };
    }

    private static boolean startsWith(byte[] header, int offset, int... expected) {
        if (header.length < offset + expected.length) {
            return false;
        }
        for (int i = 0; i < expected.length; i++) {
            if ((header[offset + i] & 0xFF) != expected[i]) {
                return false;
            }
        }
        return true;
    }
}
