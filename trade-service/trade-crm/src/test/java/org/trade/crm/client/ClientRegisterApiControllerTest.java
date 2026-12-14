package org.trade.crm.client;

import org.junit.jupiter.api.Test;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.feign.ISysClient;
import org.springframework.test.util.ReflectionTestUtils;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.enums.RegisterWay;
import org.trade.crm.service.IClientGroupService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClientRegisterApiControllerTest {
    private final IClientGroupService groups = mock(IClientGroupService.class);
    private final ISysClient system = mock(ISysClient.class);
    private final ClientRegisterApiController controller = new ClientRegisterApiController(
        null, groups, null, null, null, system, null, null, null);

    private ClientGroupEntity group(RegisterWay way) {
        ClientGroupEntity group = new ClientGroupEntity();
        group.setCode("STANDARD");
        group.setRegisterWay(way);
        when(groups.getOne(any())).thenReturn(group);
        return group;
    }

    @Test
    void emailGroupOverridesGlobalPhoneMode() {
        ClientGroupEntity group = group(RegisterWay.EMAIL);
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertSame(group, ReflectionTestUtils.invokeMethod(controller, "registrationGroup", "STANDARD", RegisterWay.EMAIL));
        }
        verifyNoInteractions(system);
    }

    @Test
    void phoneGroupOverridesGlobalEmailMode() {
        ClientGroupEntity group = group(RegisterWay.PHONE);
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertSame(group, ReflectionTestUtils.invokeMethod(controller, "registrationGroup", "STANDARD", RegisterWay.PHONE));
        }
        verifyNoInteractions(system);
    }

    @Test
    void rejectsRegistrationMethodDisabledForGroup() {
        group(RegisterWay.PHONE);
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertThrows(IllegalArgumentException.class, () -> ReflectionTestUtils.invokeMethod(controller, "registrationGroup", "STANDARD", RegisterWay.EMAIL));
        }
        verifyNoInteractions(system);
    }

    @Test
    void missingGroupFailsBeforeGlobalConfigurationLookup() {
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertThrows(IllegalArgumentException.class, () -> ReflectionTestUtils.invokeMethod(controller, "registrationGroup", "UNKNOWN", RegisterWay.EMAIL));
        }
        verifyNoInteractions(system);
    }

    @Test
    void groupWithoutRegistrationMethodFallsBackToGlobal() {
        ClientGroupEntity group = group(null);
        when(system.getParamValue("trade.recharge")).thenReturn(R.data("EMAIL"));
        try (var ignored = mockStatic(I18nUtil.class)) {
            assertSame(group, ReflectionTestUtils.invokeMethod(controller, "registrationGroup", "STANDARD", RegisterWay.EMAIL));
        }
        verify(system).getParamValue("trade.recharge");
    }
}
