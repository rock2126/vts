package org.springblade.resource.endpoint;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import org.apache.tika.Tika;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tenant.annotation.NonDS;
import org.springblade.resource.builder.OssBuilder;
import org.springblade.resource.entity.Attach;
import org.springblade.resource.service.IAttachService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.Set;

/** Authenticated previews for uploads in private object storage. */
@NonDS
@RestController
@AllArgsConstructor
@RequestMapping("/oss/endpoint")
public class ImagePreviewEndpoint {
    private final OssBuilder ossBuilder;
    private final IAttachService attachService;

    @GetMapping("/image")
    public ResponseEntity<byte[]> image(@RequestParam String fileName) throws IOException {
        if (AuthUtil.getUserId() == null || AuthUtil.getUserId() <= 0)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        if (fileName.isBlank() || fileName.startsWith("/") || fileName.contains("..") || fileName.contains(":"))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Attach attachment = attachService.getOne(Wrappers.<Attach>lambdaQuery()
            .eq(Attach::getName, fileName).eq(Attach::getTenantId, AuthUtil.getTenantId()).last("LIMIT 1"));
        if (attachment == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        boolean admin = Arrays.asList(Objects.toString(AuthUtil.getUserRole(), "").split(",")).contains("administrator");
        if (!admin && !Objects.equals(attachment.getCreateUser(), AuthUtil.getUserId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        byte[] content;
        try (var stream = ossBuilder.template().statFileStream(fileName)) {
            content = stream.readNBytes(5 * 1024 * 1024 + 1);
        }
        if (content.length > 5 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
        String type = new Tika().detect(content);
        if (!Set.of("image/png", "image/jpeg", "image/gif", "image/bmp", "image/webp").contains(type))
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type))
            .header("Cache-Control", "private, no-store").header("X-Content-Type-Options", "nosniff").body(content);
    }
}
