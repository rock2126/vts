package org.trade.crm.api;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.trade.core.feign.IAccountClient;
import org.trade.crm.service.IClientService;
import org.trade.crm.vo.detail.ClientDetailVO;
import org.trade.crm.vo.save.ClientSaveVO;
import org.trade.crm.vo.save.ClientUpdateVO;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ClientApiControllerTest {

	private final IClientService clientService = mock(IClientService.class);
	private final IAccountClient accountClient = mock(IAccountClient.class);
	private final ClientApiController controller = new ClientApiController(clientService, accountClient);

	@Test
	void detailReturnsClientDetailFromService() {
		ClientDetailVO detail = new ClientDetailVO();
		detail.setId(100L);
		when(clientService.detail(100L)).thenReturn(detail);

		R<ClientDetailVO> response = controller.detail(100L);

		assertTrue(response.isSuccess());
		assertSame(detail, response.getData());
	}

	@Test
	void submitReturnsSuccessOnlyWhenUidIsGenerated() {
		ClientSaveVO saveVO = new ClientSaveVO();
		when(clientService.clientSave(saveVO)).thenReturn("80012345").thenReturn(null);

		assertTrue(controller.submit(saveVO).isSuccess());
		assertFalse(controller.submit(saveVO).isSuccess());
	}

	@Test
	void updateRejectsNullIdBeforeCallingService() {
		ClientUpdateVO updateVO = new ClientUpdateVO();

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("id required");

			IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.update(updateVO));
			assertEquals("id required", ex.getMessage());
			verifyNoInteractions(clientService);
		}
	}

	@Test
	void updateAndRemoveDelegateToService() {
		ClientUpdateVO updateVO = new ClientUpdateVO();
		updateVO.setId(100L);
		when(clientService.clientUpdate(updateVO)).thenReturn(true);
		when(clientService.clientDelete("100,101")).thenReturn(true);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("id required");

			assertTrue(controller.update(updateVO).isSuccess());
			assertTrue(controller.remove("100,101").isSuccess());
		}

		verify(clientService).clientUpdate(updateVO);
		verify(clientService).clientDelete("100,101");
	}

	@Test
	void endpointsDeclareExpectedPermissionGuards() throws NoSuchMethodException {
		Method detail = ClientApiController.class.getMethod("detail", Long.class);
		Method submit = ClientApiController.class.getMethod("submit", ClientSaveVO.class);
		Method update = ClientApiController.class.getMethod("update", ClientUpdateVO.class);
		Method remove = ClientApiController.class.getMethod("remove", String.class);

		assertEquals("hasPermission('crm:client:detail')", detail.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:client:submit')", submit.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:client:update')", update.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:client:remove')", remove.getAnnotation(PreAuth.class).value());
	}
}
