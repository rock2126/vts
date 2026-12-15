package org.springblade.plugin.message.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.plugin.message.controller.PushDeviceController;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PushDeviceControllerTest {
    @Test
    void authenticatedOwnerOnlyAndNoTokenInSerializedRequest() throws Exception {
        var registry = mock(PushDeviceRegistry.class);
        var mvc = MockMvcBuilders.standaloneSetup(new PushDeviceController(registry)).build();
        var mapper = new ObjectMapper();
        String id = "a".repeat(64);
        String token = "test:".repeat(12);
        String json = """
            {"installationId":"%s","token":"%s","platform":"android"}
            """.formatted(id, token);
        var body = mapper.readValue(json, PushDeviceController.DeviceRequest.class);
        assertEquals("{\"platform\":\"android\"}", mapper.writeValueAsString(body));
        try (var auth = mockStatic(AuthUtil.class)) {
            String path = "/push/devices/register";
            mvc.perform(post(path).contentType("application/json").content(json))
                .andExpect(status().isUnauthorized());
            auth.when(AuthUtil::getTenantId).thenReturn("example");
            auth.when(AuthUtil::getUserId).thenReturn(101L);
            mvc.perform(post(path).contentType("application/json").content(json.replace("android", "web")))
                .andExpect(status().isBadRequest());
            verifyNoInteractions(registry);
            mvc.perform(post(path).contentType("application/json").content(json))
                .andExpect(status().isOk());
            verify(registry).register("example:101", id, token, "android");
            mvc.perform(post("/push/devices/unregister").contentType("application/json").content(json))
                .andExpect(status().isOk());
            verify(registry).unregister("example:101", id, token);
        }
    }
}
