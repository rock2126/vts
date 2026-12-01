package org.springblade.resource.endpoint;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;
import org.springblade.core.oss.OssTemplate;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.resource.builder.OssBuilder;
import org.springblade.resource.entity.Attach;
import org.springblade.resource.service.IAttachService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ImagePreviewEndpointTest {
    private final OssBuilder builder = mock(OssBuilder.class);
    private final IAttachService attachments = mock(IAttachService.class);
    private final ImagePreviewEndpoint endpoint = new ImagePreviewEndpoint(builder, attachments);

    @Test void ownerCanPreviewPrivateImageWithoutMakingBucketPublic() throws Exception {
        try (var auth = mockStatic(AuthUtil.class)) {
            auth.when(AuthUtil::getUserId).thenReturn(12L);
            auth.when(AuthUtil::getTenantId).thenReturn("000000");
            Attach file = new Attach(); file.setCreateUser(12L);
            when(attachments.getOne(any(Wrapper.class))).thenReturn(file);
            OssTemplate storage = mock(OssTemplate.class); when(builder.template()).thenReturn(storage);
            byte[] png = Base64.getDecoder().decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+j2ioAAAAASUVORK5CYII=");
            when(storage.statFileStream("receipt.png")).thenReturn(new ByteArrayInputStream(png));
            var response = endpoint.image("receipt.png");
            assertArrayEquals(png, response.getBody());
            assertEquals("image/png", response.getHeaders().getContentType().toString());
            assertEquals("private, no-store", response.getHeaders().getCacheControl());
        }
    }

    @Test void customerCannotReadAnotherCustomersUpload() {
        try (var auth = mockStatic(AuthUtil.class)) {
            auth.when(AuthUtil::getUserId).thenReturn(12L);
            auth.when(AuthUtil::getTenantId).thenReturn("000000");
            Attach file = new Attach(); file.setCreateUser(13L);
            when(attachments.getOne(any(Wrapper.class))).thenReturn(file);
            assertEquals(HttpStatus.FORBIDDEN, assertThrows(ResponseStatusException.class,
                () -> endpoint.image("receipt.png")).getStatusCode());
            verifyNoInteractions(builder);
        }
    }

    @Test void anonymousAndTraversalRequestsCannotReachStorage() {
        try (var auth = mockStatic(AuthUtil.class)) {
            assertEquals(HttpStatus.UNAUTHORIZED, assertThrows(ResponseStatusException.class,
                () -> endpoint.image("receipt.png")).getStatusCode());
            auth.when(AuthUtil::getUserId).thenReturn(12L);
            assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> endpoint.image("../receipt.png")).getStatusCode());
            verifyNoInteractions(builder, attachments);
        }
    }

    @Test void missingOwnershipMetadataDoesNotExposeAnObject() {
        try (var auth = mockStatic(AuthUtil.class)) {
            auth.when(AuthUtil::getUserId).thenReturn(12L);
            auth.when(AuthUtil::getTenantId).thenReturn("000000");
            assertEquals(HttpStatus.NOT_FOUND, assertThrows(ResponseStatusException.class,
                () -> endpoint.image("unknown.png")).getStatusCode());
            verifyNoInteractions(builder);
        }
    }
}
