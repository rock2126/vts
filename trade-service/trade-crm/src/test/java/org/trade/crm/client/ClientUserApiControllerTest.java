package org.trade.crm.client;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.trade.crm.constant.KeyConstant;
import org.trade.crm.entity.BankCardEntity;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.entity.KycAuthEntity;
import org.trade.crm.enums.ExamineStatus;
import org.trade.crm.enums.IdentificationType;
import org.trade.crm.service.*;
import org.trade.crm.vo.detail.ClientDetailVO;
import org.trade.crm.vo.detail.ClientUserVO;
import org.trade.crm.vo.save.BankCardSubmitVO;
import org.trade.crm.vo.save.BaseAuthSubmitVO;
import org.trade.crm.vo.save.ClientPasswordEditVO;
import org.trade.crm.vo.save.KycAuthSubmitVO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class ClientUserApiControllerTest {

	private final IBankCardService bankCardService = mock(IBankCardService.class);
	private final IKycAuthService kycAuthService = mock(IKycAuthService.class);
	private final IBaseAuthService baseAuthService = mock(IBaseAuthService.class);
	private final IClientService clientService = mock(IClientService.class);
	private final IUserClient userClient = mock(IUserClient.class);
	private final IUserService userService = mock(IUserService.class);
	@SuppressWarnings("unchecked")
	private final RedisTemplate<Object, Object> redisTemplate = mock(RedisTemplate.class);
	@SuppressWarnings("unchecked")
	private final ValueOperations<Object, Object> valueOps = mock(ValueOperations.class);

	private final ClientUserApiController controller = new ClientUserApiController(
		bankCardService, kycAuthService, baseAuthService, clientService, userClient, userService, redisTemplate
	);

	@Test
	void controllerEnforcesClientRoleGuard() {
		PreAuth preAuth = ClientUserApiController.class.getAnnotation(PreAuth.class);
		assertNotNull(preAuth);
		assertEquals("hasAnyRole('client')", preAuth.value());
	}

	@Test
	void detailAndKycFlagAlwaysScopeToAuthenticatedUserId() {
		ClientDetailVO detail = new ClientDetailVO();
		detail.setId(7701L);
		when(clientService.detail(7701L)).thenReturn(detail);
		when(clientService.getUserKycFlag(7701L)).thenReturn(Boolean.TRUE);

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(7701L);

			assertSame(detail, controller.detail().getData());
			assertEquals(Boolean.TRUE, controller.getUserKycFlag().getData());
		}

		verify(clientService).detail(7701L);
		verify(clientService).getUserKycFlag(7701L);
	}

	@Test
	void editPasswordEmailValidatesCodeAgainstAuthenticatedUserEmail() {
		User user = new User();
		user.setId(7701L);
		user.setEmail("alice@example.com");
		ClientUserVO clientUser = new ClientUserVO();
		clientUser.setUserInfo(user);

		when(clientService.clientUser(7701L)).thenReturn(clientUser);
		when(redisTemplate.opsForValue()).thenReturn(valueOps);
		when(valueOps.get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_EMAIL + "alice@example.com")).thenReturn(654321);
		when(userService.editPwd(user, "NewPass!123")).thenReturn(Boolean.TRUE);

		ClientPasswordEditVO req = new ClientPasswordEditVO();
		req.setValidateCode(654321);
		req.setNewPassword("NewPass!123");

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(7701L);

			R<Boolean> result = controller.editPasswordEmail(req);

			assertTrue(result.isSuccess());
			assertEquals(Boolean.TRUE, result.getData());
			verify(userService).checkEmailValidateCode(654321, 654321);
			verify(userService).editPwd(user, "NewPass!123");
		}
	}

	@Test
	void editPasswordPhoneAbortsBeforePasswordChangeWhenCodeInvalid() {
		User user = new User();
		user.setId(7701L);
		user.setPhone("13800138000");
		ClientUserVO clientUser = new ClientUserVO();
		clientUser.setUserInfo(user);

		when(clientService.clientUser(7701L)).thenReturn(clientUser);
		when(redisTemplate.opsForValue()).thenReturn(valueOps);
		when(valueOps.get(KeyConstant.CODE_KEY_PREFIX + KeyConstant.VALIDATE_CODE_PHONE + "13800138000")).thenReturn(111111);
		doThrow(new IllegalArgumentException("bad code")).when(userService).checkPhoneValidateCode(999999, 111111);

		ClientPasswordEditVO req = new ClientPasswordEditVO();
		req.setValidateCode(999999);
		req.setNewPassword("NewPass!123");

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(7701L);

			assertThrows(IllegalArgumentException.class, () -> controller.editPasswordPhone(req));
			verify(userService, never()).editPwd(any(User.class), anyString());
		}
	}

	@Test
	void bankCardRejectsDuplicatePendingReviewAndBindsAuthenticatedClientId() {
		BankCardSubmitVO submit = new BankCardSubmitVO();
		submit.setBankName("ICBC");
		submit.setBankCardCode("6222000011112222");
		submit.setHolder("Alice");

		when(bankCardService.count(any())).thenReturn(1L).thenReturn(0L);
		when(bankCardService.save(any(BankCardEntity.class))).thenReturn(true);

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(7701L);
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("in review");

			assertThrows(IllegalArgumentException.class, () -> controller.bankCard(submit));

			R<?> ok = controller.bankCard(submit);
			assertTrue(ok.isSuccess());

			ArgumentCaptor<BankCardEntity> captor = ArgumentCaptor.forClass(BankCardEntity.class);
			verify(bankCardService).save(captor.capture());
			assertEquals(7701L, captor.getValue().getClientId());
			assertEquals(ExamineStatus.TODO, captor.getValue().getStatus());
			assertEquals("ICBC", captor.getValue().getBankName());
		}
	}

	@Test
	void baseAuthAllowsIdCardAndRejectsUnsupportedTypes() {
		BaseAuthSubmitVO idCard = new BaseAuthSubmitVO();
		idCard.setIdentificationType(IdentificationType.ID_CARD);
		when(baseAuthService.tencentPhoneVerify(idCard)).thenReturn(R.status(true));

		assertTrue(controller.baseAuth(idCard).isSuccess());
		verify(baseAuthService).tencentPhoneVerify(idCard);

		BaseAuthSubmitVO passport = new BaseAuthSubmitVO();
		passport.setIdentificationType(IdentificationType.PASSPORT);
		assertThrows(IllegalArgumentException.class, () -> controller.baseAuth(passport));
	}

	@Test
	void seniorAuthRequiresCompletedBaseAuthAndCreatesPendingKycRecord() {
		ClientEntity incomplete = new ClientEntity();
		incomplete.setId(7701L);
		incomplete.setIsBaseAuth(false);

		ClientEntity verified = new ClientEntity();
		verified.setId(7701L);
		verified.setIsBaseAuth(true);
		verified.setCountry("CN");
		verified.setIdentificationType(IdentificationType.ID_CARD);
		verified.setIdentificationCode("110101199001010011");
		verified.setLastName("Li");
		verified.setFirstName("Si");

		when(kycAuthService.count(any())).thenReturn(0L);
		when(clientService.getById(7701L)).thenReturn(incomplete).thenReturn(verified);
		when(kycAuthService.save(any(KycAuthEntity.class))).thenReturn(true);

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(7701L);
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("auth error");

			assertThrows(IllegalArgumentException.class, () -> controller.seniorAuth("https://cdn.test/kyc.png"));

			R<?> response = controller.seniorAuth("https://cdn.test/kyc.png");
			assertTrue(response.isSuccess());

			ArgumentCaptor<KycAuthEntity> captor = ArgumentCaptor.forClass(KycAuthEntity.class);
			verify(kycAuthService).save(captor.capture());
			KycAuthEntity saved = captor.getValue();
			assertEquals(7701L, saved.getClientId());
			assertEquals(ExamineStatus.TODO, saved.getStatus());
			assertEquals("https://cdn.test/kyc.png", saved.getAuthImgsUrl());
			assertEquals("110101199001010011", saved.getIdentificationCode());
		}
	}

	@Test
	void kycAuthRejectsWhenExistingSubmissionPendingOrApproved() {
		KycAuthSubmitVO submit = new KycAuthSubmitVO();
		submit.setCountry("SG");
		submit.setIdentificationType(IdentificationType.PASSPORT);
		submit.setIdentificationCode("P1234567");
		submit.setLastName("Tan");
		submit.setFirstName("Wei");
		submit.setAuthImgsUrl("https://cdn.test/passport.png");

		when(kycAuthService.count(any())).thenReturn(1L).thenReturn(0L);
		when(kycAuthService.save(any(KycAuthEntity.class))).thenReturn(true);

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<I18nUtil> i18n = mockStatic(I18nUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(7701L);
			i18n.when(() -> I18nUtil.language(anyString())).thenReturn("duplicate kyc");

			assertThrows(IllegalArgumentException.class, () -> controller.kycAuth(submit));

			R<?> ok = controller.kycAuth(submit);
			assertTrue(ok.isSuccess());

			ArgumentCaptor<KycAuthEntity> captor = ArgumentCaptor.forClass(KycAuthEntity.class);
			verify(kycAuthService).save(captor.capture());
			assertEquals(7701L, captor.getValue().getClientId());
			assertEquals(ExamineStatus.TODO, captor.getValue().getStatus());
		}
	}
}
