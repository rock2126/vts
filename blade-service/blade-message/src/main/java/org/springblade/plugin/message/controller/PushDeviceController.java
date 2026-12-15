package org.springblade.plugin.message.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.RequiredArgsConstructor;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.message.service.PushDeviceRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Device ownership always comes from the authenticated session. */
@RestController
@RequestMapping("/push/devices")
@RequiredArgsConstructor
public class PushDeviceController {
    private final PushDeviceRegistry registry;

    @PostMapping("/register")
    public R<Boolean> register(@Valid @RequestBody DeviceRequest request) {
        String owner = owner();
        registry.register(owner, request.getInstallationId(), request.getToken(), request.getPlatform());
        return R.data(true);
    }

    @PostMapping("/unregister")
    public R<Boolean> unregister(@Valid @RequestBody DeviceRequest request) {
        registry.unregister(owner(), request.getInstallationId(), request.getToken());
        return R.data(true);
    }

    private String owner() {
        Long userId = AuthUtil.getUserId();
        String tenant = AuthUtil.getTenantId();
        if (userId == null || userId <= 0 || tenant == null || tenant.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return tenant + ":" + userId;
    }

    @Getter @Setter
    public static class DeviceRequest {
        @NotBlank @Pattern(regexp = "[a-f0-9]{64}")
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        private String installationId;
        @NotBlank @Size(min = 32, max = 4096) @Pattern(regexp = "[A-Za-z0-9:_\\-]+")
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
        private String token;
        @NotBlank @Pattern(regexp = "android|ios")
        private String platform;
    }
}
