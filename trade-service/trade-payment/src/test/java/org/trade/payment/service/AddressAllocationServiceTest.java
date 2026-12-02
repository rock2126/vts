package org.trade.payment.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.cregis.core.client.CregisClient;
import com.cregis.core.model.ProjectAddress;
import com.cregis.core.model.Result;
import org.junit.jupiter.api.Test;
import org.trade.payment.entity.RechargeAddressEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AddressAllocationServiceTest {
    @Test void bindsAddressToUserAndAccountAndNeverSendsSecretInCallbackUrl() {
        var addresses = mock(IRechargeAddressService.class); var clients = mock(CregisClientFactory.class);
        var cregis = mock(CregisClient.class);
        when(clients.forChannel(any())).thenReturn(cregis);
        var projectAddress = new ProjectAddress("synthetic-address");
        Result<ProjectAddress> result = new Result<>(); result.setCode("00000"); result.setData(projectAddress);
        when(cregis.addressCreate(anyString(), anyString(), anyString())).thenReturn(result);
        when(addresses.saveOrUpdate(any(RechargeAddressEntity.class))).thenAnswer(call -> {
            ((RechargeAddressEntity) call.getArgument(0)).setId(7L); return true;
        });
        var service = new AddressAllocationService(addresses, clients);
        var address = service.allocate(PaymentSafetyTest.channel(), 3L, 4L, "https://synthetic.invalid/recharge?apiKey=obsolete-key");
        assertEquals(3L, address.getUserId()); assertEquals(4L, address.getTradeAccountId());
        assertEquals(1, address.getStatus()); assertEquals("synthetic-address", address.getAddress());
        assertFalse(address.getWalletId().contains("synthetic-test-key"));
        var callback = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(cregis).addressCreate(eq("195"), callback.capture(), eq("synthetic-currency"));
        assertTrue(callback.getValue().contains("channelId=2"));
        assertFalse(callback.getValue().contains("apiKey"));
        assertFalse(callback.getValue().contains("obsolete-key"));
    }

    @Test void reusesAccountAddressWithoutConsumingAnotherProviderAddress() {
        var addresses = mock(IRechargeAddressService.class); var clients = mock(CregisClientFactory.class);
        var existing = new RechargeAddressEntity(); existing.setId(7L); existing.setAddress("existing-address");
        existing.setUserId(3L); existing.setTradeAccountId(4L); existing.setStatus(0);
        when(addresses.getOne(any(Wrapper.class))).thenReturn(existing);
        when(addresses.saveOrUpdate(any(RechargeAddressEntity.class))).thenReturn(true);
        var actual = new AddressAllocationService(addresses, clients).allocate(PaymentSafetyTest.channel(), 3L, 4L,
            "https://synthetic.invalid/recharge");
        assertSame(existing, actual); assertEquals(1, actual.getStatus());
        verifyNoInteractions(clients);
    }

    @Test void incompleteConfigurationNeverAttemptsProviderCallOrAllocatesPool() {
        var addresses = mock(IRechargeAddressService.class); var clients = mock(CregisClientFactory.class);
        var channel = PaymentSafetyTest.channel(); channel.setChannelApiKey(null);
        assertThrows(IllegalArgumentException.class, () -> new AddressAllocationService(addresses, clients)
            .allocate(channel, 3L, 4L, "https://synthetic.invalid/recharge"));
        verifyNoInteractions(addresses, clients);
    }
}
