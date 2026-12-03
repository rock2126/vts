package org.trade.im;

import static org.trade.im.ImTypes.*;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;

record ImUpload(Attachment info, String digest, byte[] bytes) {
    static final int LIMIT = 5 * 1024 * 1024;

    static ImUpload from(MultipartFile file) throws IOException {
        require(file.getSize() <= LIMIT, 413, "FILE_TOO_LARGE");
        require(!file.isEmpty(), 400, "EMPTY_FILE");
        String name = file.getOriginalFilename();
        require(name != null, 400, "INVALID_FILENAME");
        name = name.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).strip();
        require(
                !name.isBlank()
                        && !name.equals(".")
                        && !name.equals("..")
                        && name.length() <= 255
                        && name.codePoints()
                                .noneMatch(
                                        c ->
                                                Character.isISOControl(c)
                                                        || Character.getType(c)
                                                                == Character.FORMAT),
                400,
                "INVALID_FILENAME");
        byte[] bytes;
        try (var input = file.getInputStream()) {
            bytes = input.readNBytes(LIMIT + 1);
        }
        require(bytes.length <= LIMIT, 413, "FILE_TOO_LARGE");
        require(bytes.length > 0, 400, "EMPTY_FILE");
        try {
            String digest =
                    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            return new ImUpload(
                    new Attachment(name, mediaType(bytes, file.getContentType()), bytes.length),
                    digest,
                    bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String mediaType(byte[] b, String declared) {
        if (starts(b, 0, "89504e470d0a1a0a")) return "image/png";
        if (starts(b, 0, "ffd8ff")) return "image/jpeg";
        if (starts(b, 0, "474946383761") || starts(b, 0, "474946383961")) return "image/gif";
        if (starts(b, 0, "52494646") && starts(b, 8, "57454250")) return "image/webp";
        if (declared != null && declared.toLowerCase(java.util.Locale.ROOT).startsWith("audio/")) {
            if (starts(b, 0, "1a45dfa3")) return "audio/webm";
            if (starts(b, 4, "66747970")) return "audio/mp4";
            if (starts(b, 0, "4f676753")) return "audio/ogg";
            if (starts(b, 0, "52494646") && starts(b, 8, "57415645")) return "audio/wav";
            if (starts(b, 0, "494433")
                    || (b.length >= 2 && (b[0] & 255) == 255 && (b[1] & 224) == 224))
                return "audio/mpeg";
        }
        return "application/octet-stream";
    }

    private static boolean starts(byte[] bytes, int offset, String hex) {
        byte[] prefix = HexFormat.of().parseHex(hex);
        return bytes.length >= offset + prefix.length
                && Arrays.equals(bytes, offset, offset + prefix.length, prefix, 0, prefix.length);
    }
}
