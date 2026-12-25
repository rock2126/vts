package org.trade.crm.api;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springblade.common.cache.CacheKeys;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserApiControllerTest {

	@SuppressWarnings("unchecked")
	private final RedisTemplate<Object, Object> redisTemplate = mock(RedisTemplate.class);
	@SuppressWarnings("unchecked")
	private final ValueOperations<Object, Object> valueOps = mock(ValueOperations.class);
	private final IUserClient userClient = mock(IUserClient.class);
	private final UserApiController controller = new UserApiController(userClient, redisTemplate);

	@Test
	void validatePasswordDelegatesToUserClient() {
		PasswordSubmitVO submit = new PasswordSubmitVO(1001L, "secret-pass");
		when(userClient.validatePassword(submit)).thenReturn(R.data(Boolean.TRUE));

		R<?> result = controller.validatePassword(submit);

		assertTrue(result.isSuccess());
		assertEquals(Boolean.TRUE, result.getData());
		verify(userClient).validatePassword(submit);
	}

	@Test
	void editPasswordPropagatesFailureFromUserClient() {
		PasswordSubmitVO submit = new PasswordSubmitVO(1001L, "new-pass");
		when(userClient.editPassword(submit)).thenReturn(R.fail("invalid old password"));

		R<?> result = controller.editPassword(submit);

		assertFalse(result.isSuccess());
		assertEquals("invalid old password", result.getMsg());
		verify(userClient).editPassword(submit);
	}

	@Test
	void setLanguageUpdatesAuthenticatedUserAndBothCaches() {
		when(userClient.updateUserInfo(any(User.class))).thenReturn(R.data(Boolean.TRUE));
		when(redisTemplate.opsForValue()).thenReturn(valueOps);

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<CacheUtil> cache = mockStatic(CacheUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(42001L);

			R<?> result = controller.setLanguage("zh-CN");

			assertTrue(result.isSuccess());
			ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
			verify(userClient).updateUserInfo(userCaptor.capture());
			assertEquals(42001L, userCaptor.getValue().getId());
			assertEquals("zh-CN", userCaptor.getValue().getLanguage());

			cache.verify(() -> CacheUtil.put(CacheKeys.USER_LANGUAGE_KEY, "", 42001L, "zh-CN"));
			verify(valueOps).set(CacheKeys.USER_LANGUAGE_KEY + 42001L, "zh-CN");
		}
	}

	@Test
	void setLanguageSkipsCacheUpdateWhenUserServiceFails() {
		when(userClient.updateUserInfo(any(User.class))).thenReturn(R.fail("update failed"));

		try (MockedStatic<AuthUtil> auth = mockStatic(AuthUtil.class);
			 MockedStatic<CacheUtil> cache = mockStatic(CacheUtil.class)) {
			auth.when(AuthUtil::getUserId).thenReturn(42001L);

			R<?> result = controller.setLanguage("en-US");

			assertFalse(result.isSuccess());
			cache.verifyNoInteractions();
			verifyNoInteractions(redisTemplate);
		}
	}

	@Test
	void endpointsDeclareExpectedPermissionGuards() throws NoSuchMethodException {
		Method validate = UserApiController.class.getMethod("validatePassword", PasswordSubmitVO.class);
		Method edit = UserApiController.class.getMethod("editPassword", PasswordSubmitVO.class);
		Method setLanguage = UserApiController.class.getMethod("setLanguage", String.class);

		assertEquals("hasPermission('crm:user:validatePassword')", validate.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:user:editPassword')", edit.getAnnotation(PreAuth.class).value());
		assertEquals("hasPermission('crm:user:setLanguage')", setLanguage.getAnnotation(PreAuth.class).value());
	}
}
