package org.trade.crm.api;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.IdentificationType;
import org.trade.crm.service.IKycAuthService;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.vo.KycAuthVO;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class KycAuthApiControllerTest {

	private final IKycAuthService kycAuthService = mock(IKycAuthService.class);
	private final KycAuthApiController controller = new KycAuthApiController(kycAuthService);

	@Test
	void detailReturnsMappedVoWhenRecordExists() {
		KycAuthEntity entity = new KycAuthEntity();
		entity.setId(501L);
		entity.setClientId(9001L);
		entity.setCountry("CN");
		entity.setIdentificationType(IdentificationType.ID_CARD);
		entity.setLastName("Zhang");
		entity.setFirstName("San");
		entity.setStatus(ExamineStatus.TODO);
		when(kycAuthService.getById(501L)).thenReturn(entity);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("not null");

			R<KycAuthVO> response = controller.detail(501L);

			assertTrue(response.isSuccess());
			assertNotNull(response.getData());
			assertEquals(501L, response.getData().getId());
			assertEquals(9001L, response.getData().getClientId());
			assertEquals(ExamineStatus.TODO, response.getData().getStatus());
		}
	}

	@Test
	void detailThrowsWhenRecordMissing() {
		when(kycAuthService.getById(999L)).thenReturn(null);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("kycAuthDetail required");

			IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> controller.detail(999L));
			assertEquals("kycAuthDetail required", ex.getMessage());
		}
	}

	@Test
	void examineDelegatesAndWrapsStatus() {
		ExamineVO vo = new ExamineVO();
		vo.setId(501L);
		vo.setStatus(ExamineStatus.SUCCESS);
		vo.setRemark("verified");
		when(kycAuthService.examine(vo)).thenReturn(true);

		R<?> response = controller.examine(vo);

		assertTrue(response.isSuccess());
		verify(kycAuthService).examine(vo);
	}

	@Test
	void removeMarksRecordSoftDeletedAndPersists() {
		KycAuthEntity entity = new KycAuthEntity();
		entity.setId(501L);
		entity.setIsDeleted(false);
		when(kycAuthService.getById(501L)).thenReturn(entity);
		when(kycAuthService.saveOrUpdate(any(KycAuthEntity.class))).thenReturn(true);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("missing");

			R<?> response = controller.remove(501L);

			assertTrue(response.isSuccess());
			ArgumentCaptor<KycAuthEntity> captor = ArgumentCaptor.forClass(KycAuthEntity.class);
			verify(kycAuthService).saveOrUpdate(captor.capture());
			assertEquals(Boolean.TRUE, captor.getValue().getIsDeleted());
		}
	}

	@Test
	void removeRejectsMissingEntityWithoutSaving() {
		when(kycAuthService.getById(404L)).thenReturn(null);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("missing");

			assertThrows(IllegalArgumentException.class, () -> controller.remove(404L));
			verify(kycAuthService, never()).saveOrUpdate(any());
		}
	}

	@Test
	void endpointsDeclareExpectedPermissionGuards() throws NoSuchMethodException {
		Method detail = KycAuthApiController.class.getMethod("detail", Long.class);
		Method list = KycAuthApiController.class.getMethod("list", Map.class, org.springblade.core.mp.support.Query.class);
		Method examine = KycAuthApiController.class.getMethod("examine", ExamineVO.class);
		Method remove = KycAuthApiController.class.getMethod("remove", Long.class);

		assertEquals("hasPermission('crm:kycAuth:detail')", detail.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:kycAuth:list')", list.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:kycAuth:examine')", examine.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:kycAuth:remove')", remove.getAnnotation(PreAuth.class).value());
	}
}
