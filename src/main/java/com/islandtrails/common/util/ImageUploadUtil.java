package com.islandtrails.common.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Base64;

public final class ImageUploadUtil {

    private ImageUploadUtil() {
    }

    public static byte[] toByteArray(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        return file.getBytes();
    }

    public static String toBase64DataUrl(byte[] imageData, String mimeType) {
        if (imageData == null || imageData.length == 0) {
            return null;
        }
        String type = (mimeType != null && !mimeType.isBlank()) ? mimeType : "image/jpeg";
        return "data:" + type + ";base64," + Base64.getEncoder().encodeToString(imageData);
    }
}
