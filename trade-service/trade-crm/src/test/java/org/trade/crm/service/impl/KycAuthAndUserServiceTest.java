package org.trade.crm.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.constant.MockConstant;
import org.trade.crm.dto.FaceAuthDTO;
import org.trade.crm.dto.FaceAuthUpdateDTO;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.IdentificationType;
import org.trade.crm.mapper.KycAuthMapper;
import org.trade.crm.service.IClientService;
import org.trade.crm.serviceUtils.ISendEmailService;
import org.trade.crm.serviceUtils.ISendSmsService;
import org.trade.crm.vo.ExamineVO;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class KycAuthAndUserServiceTest {

	private KycAuthMapper kycAuthMapper;
	private IClientService clientService;
	private IUserClient userClient;
	private ISendSmsService sendSmsService;
	private ISendEmailService sendEmailService;
	@SuppressWarnings("unchecked")
	private RedisTemplate<Object, Object> redisTemplate;
	@SuppressWarnings("unchecked")
	private ValueOperations<Object, Object> valueOps;

	private KycAuthServiceImpl kycAuthService;
	private UserServiceImpl userService;

	@BeforeEach
	@SuppressWarnings("unchecked")
	void setUp() {
		kycAuthMapper = mock(KycAuthMapper.class);
		clientService = mock(IClientService.class);
		userClient = mock(IUserClient.class);
		sendSmsService = mock(ISendSmsService.class);
		sendEmailService = mock(ISendEmailService.class);
		redisTemplate = mock(RedisTemplate.class);
		valueOps = mock(ValueOperations.class);

		kycAuthService = spy(new KycAuthServiceImpl());
		ReflectionTestUtils.setField(kycAuthService, "baseMapper", kycAuthMapper);
		ReflectionTestUtils.setField(kycAuthService, "clientService", clientService);
		ReflectionTestUtils.setField(kycAuthService, "userClient", userClient);
		ReflectionTestUtils.setField(kycAuthService, "sendSmsService", sendSmsService);
		ReflectionTestUtils.setField(kycAuthService, "redisTemplate", redisTemplate);

		userService = new UserServiceImpl();
		ReflectionTestUtils.setField(userService, "userClient", userClient);
		ReflectionTestUtils.setField(userService, "sendEmailService", sendEmailService);
		ReflectionTestUtils.setField(userService, "smsOpen", Boolean.TRUE);
	}

	@Test
	void examineApproveUpdatesUserRealNameAndMarksClientKycAuthenticated() {
		KycAuthEntity pending = new KycAuthEntity();
		pending.setId(301L);
		pending.setClientId(8801L);
		pending.setStatus(ExamineStatus.TODO);
		pending.setCountry("CN");
		pending.setIdentificationType(IdentificationType.ID_CARD);
		pending.setIdentificationCode("110101199001010011");
		pending.setLastName("Wang");
		pending.setFirstName("Wu");

		ClientEntity client = new ClientEntity();
		client.setId(8801L);
		client.setIsKycAuth(false);

		when(kycAuthMapper.selectById(301L)).thenReturn(pending);
		doReturn(true).when(kycAuthService).saveOrUpdate(any(KycAuthEntity.class));
		when(userClient.updateUserInfo(any(User.class))).thenReturn(R.data(Boolean.TRUE));
		when(clientService.getById(8801L)).thenReturn(client);
		when(clientService.saveOrUpdate(any(ClientEntity.class))).thenReturn(true);

		ExamineVO examineVO = new ExamineVO();
		examineVO.setId(301L);
		examineVO.setStatus(ExamineStatus.SUCCESS);
		examineVO.setRemark("approved");

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(99L);
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("err");
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("err");

			assertTrue(kycAuthService.examine(examineVO));
		}

		assertEquals(99L, pending.getAuditUserId());
		assertEquals(ExamineStatus.SUCCESS, pending.getStatus());
		verify(sendSmsService).sendKycAuthMsg(pending);

		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userClient).updateUserInfo(userCaptor.capture());
		assertEquals(8801L, userCaptor.getValue().getId());
		assertEquals("Wang•Wu", userCaptor.getValue().getRealName());

		assertEquals(Boolean.TRUE, client.getIsKycAuth());
		assertEquals(301L, client.getKycAuthId());
		assertEquals("110101199001010011", client.getIdentificationCode());
		verify(clientService).saveOrUpdate(client);
	}

	@Test
	void examineDisallowDoesNotTouchUserOrClientKycStatus() {
		KycAuthEntity pending = new KycAuthEntity();
		pending.setId(302L);
		pending.setClientId(8802L);
		pending.setStatus(ExamineStatus.TODO);

		when(kycAuthMapper.selectById(302L)).thenReturn(pending);
		doReturn(true).when(kycAuthService).saveOrUpdate(any(KycAuthEntity.class));

		ExamineVO examineVO = new ExamineVO();
		examineVO.setId(302L);
		examineVO.setStatus(ExamineStatus.DISALLOW);
		examineVO.setRemark("blurry document");

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(99L);
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("err");
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("err");

			assertTrue(kycAuthService.examine(examineVO));
		}

		verify(sendSmsService).sendKycAuthMsg(pending);
		verifyNoInteractions(userClient);
		verifyNoInteractions(clientService);
	}

	@Test
	void examineRejectsAlreadyReviewedRecord() {
		KycAuthEntity alreadyApproved = new KycAuthEntity();
		alreadyApproved.setId(303L);
		alreadyApproved.setStatus(ExamineStatus.SUCCESS);
		when(kycAuthMapper.selectById(303L)).thenReturn(alreadyApproved);

		ExamineVO examineVO = new ExamineVO();
		examineVO.setId(303L);
		examineVO.setStatus(ExamineStatus.DISALLOW);

		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("err");
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("already reviewed");

			IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> kycAuthService.examine(examineVO));
			assertEquals("already reviewed", ex.getMessage());
		}

		verify(kycAuthMapper, never()).updateById(any(KycAuthEntity.class));
		verifyNoInteractions(sendSmsService);
	}

	@Test
	void getFaceAuthUrlEnforcesClientExistenceAndDailyRateLimit() {
		FaceAuthDTO dto = new FaceAuthDTO();
		dto.setRedirectUrl("https://app.test/callback");

		ClientEntity client = new ClientEntity();
		client.setId(8801L);

		when(clientService.getClientInfo(8801L)).thenReturn(null).thenReturn(client);
		when(redisTemplate.opsForValue()).thenReturn(valueOps);
		when(valueOps.increment(KeyConstant.VALIDATE_FACE_COUNT + 8801L, 1)).thenReturn(10L);

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(8801L);

			assertThrows(IllegalArgumentException.class, () -> kycAuthService.getFaceAuthUrl(dto));
			assertThrows(IllegalArgumentException.class, () -> kycAuthService.getFaceAuthUrl(dto));
		}

		verify(redisTemplate, never()).expire(anyString(), anyLong(), any(TimeUnit.class));
	}

	@Test
	void updateFaceResultReturnsFalseWhenBizTokenIsEmpty() {
		FaceAuthUpdateDTO emptyToken = new FaceAuthUpdateDTO();
		emptyToken.setBizToken("");
		assertEquals(Boolean.FALSE, kycAuthService.updateFaceResult(emptyToken));
	}

	@Test
	void checkValidateCodesRespectSmsOpenFlagAndRejectMismatch() {
		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("invalid code");

			assertDoesNotThrow(() -> userService.checkPhoneValidateCode(555666, 555666));
			assertDoesNotThrow(() -> userService.checkEmailValidateCode(555666, 555666));

			// With smsOpen=true, mock code must be rejected when cache does not match
			assertThrows(IllegalArgumentException.class, () -> userService.checkPhoneValidateCode(MockConstant.MOCK_CODE, 999999));
			assertThrows(IllegalArgumentException.class, () -> userService.checkEmailValidateCode(MockConstant.MOCK_CODE, null));

			// With smsOpen=false, mock code is allowed for test environments
			ReflectionTestUtils.setField(userService, "smsOpen", Boolean.FALSE);
			assertDoesNotThrow(() -> userService.checkPhoneValidateCode(MockConstant.MOCK_CODE, null));
			assertDoesNotThrow(() -> userService.checkEmailValidateCode(MockConstant.MOCK_CODE, 999999));
			assertThrows(IllegalArgumentException.class, () -> userService.checkEmailValidateCode(888888, 999999));
		}
	}

	@Test
	void editPwdSendsNotificationEmailOnlyOnSuccessWithNonBlankEmail() {
		User withEmail = new User();
		withEmail.setId(501L);
		withEmail.setAccount("80010001");
		withEmail.setEmail("user@example.com");

		User withoutEmail = new User();
		withoutEmail.setId(502L);
		withoutEmail.setAccount("80010002");
		withoutEmail.setEmail("   ");

		when(userClient.editPassword(any(PasswordSubmitVO.class))).thenReturn(R.data(Boolean.TRUE));

		assertTrue(userService.editPwd(withEmail, "Pass!1"));
		verify(sendEmailService).emailEditPassword("user@example.com", "80010001", 501L);

		assertTrue(userService.editPwd(withoutEmail, "Pass!2"));
		verifyNoMoreInteractions(sendEmailService);

		when(userClient.userInfoById(999L)).thenReturn(R.fail("not found"));
		try (MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			i18n.when(() -> I18nUtil.language(anyString(), any())).thenReturn("missing user");
			assertThrows(IllegalArgumentException.class, () -> userService.editPwd(999L, "Pass!3"));
		}
	}
}
