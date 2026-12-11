package org.springblade.resource.endpoint;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.RequiredArgsConstructor;
import org.apache.tika.Tika;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.resource.builder.OssBuilder;
import org.springblade.resource.entity.Attach;
import org.springblade.resource.service.IAttachService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** Authenticated previews for uploads in private object storage. */
@NonDS
@RestController
@RequiredArgsConstructor
@RequestMapping("/oss/endpoint")
public class ImagePreviewEndpoint {
    private final OssBuilder ossBuilder;
    private final IAttachService attachService;

    @Autowired(required = false)
    private JdbcTemplate jdbcTemplate;

    @GetMapping("/image")
    public ResponseEntity<byte[]> image(@RequestParam String fileName) throws IOException {
        if (AuthUtil.getUserId() == null || AuthUtil.getUserId() <= 0)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (fileName.isBlank() || fileName.startsWith("/") || fileName.contains("..") || fileName.contains(":"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Attach attachment = attachService.getOne(Wrappers.<Attach>lambdaQuery()
            .eq(Attach::getName, fileName).eq(Attach::getTenantId, AuthUtil.getTenantId()).last("LIMIT 1"));
        if (attachment == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Set<String> roles = Arrays.stream(Objects.toString(AuthUtil.getUserRole(), "").split(","))
            .map(String::trim)
            .filter(r -> !r.isEmpty())
            .collect(Collectors.toSet());
        boolean staffReviewer = roles.stream().anyMatch(r -> !"client".equalsIgnoreCase(r));
        if (!staffReviewer && !Objects.equals(attachment.getCreateUser(), AuthUtil.getUserId()) && !isPublicLeadAvatar(fileName))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        byte[] content;
        try (var stream = ossBuilder.template().statFileStream(fileName)) {
            content = stream.readNBytes(10 * 1024 * 1024 + 1);
        }
        if (content.length > 10 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
        String type = new Tika().detect(content);
        if (!Set.of("image/png", "image/jpeg", "image/gif", "image/bmp", "image/webp").contains(type))
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type))
            .header("Cache-Control", "private, no-store").header("X-Content-Type-Options", "nosniff").body(content);
    }

    private boolean isPublicLeadAvatar(String fileName) {
        if (jdbcTemplate == null || fileName == null || fileName.isBlank()) {
            return false;
        }
        try {
            String suffix = "/trade/" + fileName;
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM follow_lead WHERE audit_status = 1 AND enabled_flag = 0 AND (image_url = ? OR image_url = ? OR image_url LIKE ?)",
                Integer.class,
                fileName,
                suffix,
                "%" + suffix
            );
            return count != null && count > 0;
        } catch (Exception ignored) {
            return false;
        }
    }
}
