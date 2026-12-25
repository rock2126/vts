package org.trade.crm.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.test.util.ReflectionTestUtils;
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.IdentificationType;
import org.trade.crm.mapper.BankCardMapper;
import org.trade.crm.service.IClientService;
import org.trade.crm.vo.ExamineVO;
import org.trade.crm.vo.save.BaseAuthSubmitVO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class BankCardAndBaseAuthServiceTest {

	private BankCardMapper bankCardMapper;
	private IClientService clientService;
	private IUserClient userClient;
	private BankCardServiceImpl bankCardService;
	private BaseAuthServiceImpl baseAuthService;

	@BeforeEach
	void setUp() {
		bankCardMapper = mock(BankCardMapper.class);
		clientService = mock(IClientService.class);
		userClient = mock(IUserClient.class);

		bankCardService = spy(new BankCardServiceImpl());
		ReflectionTestUtils.setField(bankCardService, "baseMapper", bankCardMapper);
		ReflectionTestUtils.setField(bankCardService, "clientService", clientService);

		baseAuthService = new BaseAuthServiceImpl();
		ReflectionTestUtils.setField(baseAuthService, "clientService", clientService);
		ReflectionTestUtils.setField(baseAuthService, "userClient", userClient);
		ReflectionTestUtils.setField(baseAuthService, "kycOpen", Boolean.FALSE);
	}

	@Test
	void bankCardExamineApproveMarksClientBankCardBound() {
		BankCardEntity pending = new BankCardEntity();
		pending.setId(401L);
		pending.setClientId(8801L);
		pending.setStatus(ExamineStatus.TODO);

		ClientEntity client = new ClientEntity();
		client.setId(8801L);
		client.setIsBankcardBind(false);

		when(bankCardMapper.selectById(401L)).thenReturn(pending);
		doReturn(true).when(bankCardService).saveOrUpdate(any(BankCardEntity.class));
		when(clientService.getById(8801L)).thenReturn(client);
		when(clientService.saveOrUpdate(client)).thenReturn(true);

		ExamineVO examine = new ExamineVO();
		examine.setId(401L);
		examine.setStatus(ExamineStatus.SUCCESS);
		examine.setRemark("ok");

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(55L);
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("err");
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("err");

			assertTrue(bankCardService.examine(examine));
		}

		assertEquals(55L, pending.getAuditUserId());
		assertEquals(ExamineStatus.SUCCESS, pending.getStatus());
		assertEquals(Boolean.TRUE, client.getIsBankcardBind());
		verify(bankCardService).saveOrUpdate(pending);
		verify(clientService).saveOrUpdate(client);
	}

	@Test
	void bankCardExamineRejectsMissingOrAlreadyProcessedCard() {
		when(bankCardMapper.selectById(404L)).thenReturn(null);
		BankCardEntity done = new BankCardEntity();
		done.setId(405L);
		done.setStatus(ExamineStatus.DISALLOW);
		when(bankCardMapper.selectById(405L)).thenReturn(done);

		ExamineVO missingVo = new ExamineVO();
		missingVo.setId(404L);
		missingVo.setStatus(ExamineStatus.SUCCESS);

		ExamineVO doneVo = new ExamineVO();
		doneVo.setId(405L);
		doneVo.setStatus(ExamineStatus.SUCCESS);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("missing");
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("already processed");

			assertThrows(IllegalArgumentException.class, () -> bankCardService.examine(missingVo));
			assertThrows(IllegalArgumentException.class, () -> bankCardService.examine(doneVo));
		}

		verifyNoInteractions(clientService);
	}

	@Test
	void tencentPhoneVerifyRequiresBoundPhoneAndUpdatesClientWhenKycSwitchOff() {
		User userNoPhone = new User();
		userNoPhone.setId(8801L);
		userNoPhone.setPhone(null);

		User userWithPhone = new User();
		userWithPhone.setId(8801L);
		userWithPhone.setPhone("13900139000");

		ClientEntity client = new ClientEntity();
		client.setId(8801L);
		client.setIsBaseAuth(false);

		when(userClient.userInfoById(8801L))
			.thenReturn(R.data(userNoPhone))
			.thenReturn(R.data(userWithPhone));
		when(clientService.getById(8801L)).thenReturn(client);
		when(clientService.saveOrUpdate(client)).thenReturn(true);

		BaseAuthSubmitVO submit = new BaseAuthSubmitVO();
		submit.setCountry("CN");
		submit.setIdentificationType(IdentificationType.ID_CARD);
		submit.setIdentificationCode("110101199202020022");
		submit.setLastName("Zhao");
		submit.setFirstName("Liu");

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(8801L);
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("missing");
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("phone not bound");

			assertThrows(IllegalArgumentException.class, () -> baseAuthService.tencentPhoneVerify(submit));

			R<?> ok = baseAuthService.tencentPhoneVerify(submit);
			assertTrue(ok.isSuccess());
		}

		assertEquals(Boolean.TRUE, client.getIsBaseAuth());
		assertEquals("110101199202020022", client.getIdentificationCode());
		assertEquals("Zhao", client.getLastName());
		assertEquals("Liu", client.getFirstName());
		verify(clientService).saveOrUpdate(client);
	}
}
