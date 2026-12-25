package org.springblade.plugin.email.api;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springblade.plugin.email.service.ISenderService;
import org.springframework.beans.factory.annotation.Value;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class EmailPublicApiControllerTest {

	@Test
	void consultRecipientIsBoundFromConfigurableProperty() throws Exception {
		Constructor<EmailPublicApiController> ctor = EmailPublicApiController.class.getConstructor(
			IEmailOutboxService.class,
			IEmailConfigService.class,
			MailBuilder.class,
			BladeRedis.class,
			String.class
		);
		Parameter recipientParam = ctor.getParameters()[4];
		Value valueAnnotation = recipientParam.getAnnotation(Value.class);
		assertNotNull(valueAnnotation);
		assertEquals("${vts.email.consult-recipient:}", valueAnnotation.value());
	}

	@Test
	void consultThrowsClearErrorWhenRecipientNotConfigured() {
		IEmailOutboxService outboxService = mock(IEmailOutboxService.class);
		IEmailConfigService configService = mock(IEmailConfigService.class);
		MailBuilder mailBuilder = mock(MailBuilder.class);
		BladeRedis bladeRedis = mock(BladeRedis.class);

		for (String invalid : new String[]{null, "", "   ", "ops@example.com\r\nBcc:evil@example.com"}) {
			EmailPublicApiController controller = new EmailPublicApiController(
				outboxService, configService, mailBuilder, bladeRedis, invalid
			);
			IllegalStateException ex = assertThrows(IllegalStateException.class, () -> controller.consult("hello"));
			assertTrue(ex.getMessage().contains("vts.email.consult-recipient"));
		}
		verifyNoInteractions(outboxService, configService, mailBuilder, bladeRedis);
	}

	@Test
	void consultSendsToConfiguredRecipient() {
		IEmailOutboxService outboxService = mock(IEmailOutboxService.class);
		IEmailConfigService configService = mock(IEmailConfigService.class);
		MailBuilder mailBuilder = mock(MailBuilder.class);
		BladeRedis bladeRedis = mock(BladeRedis.class);
		ISenderService senderService = mock(ISenderService.class);

		EmailConfig cfg = new EmailConfig();
		cfg.setId(42L);
		when(bladeRedis.get(EmailPublicApiController.TMP_WEBSITE_CONSULT_IP + "::127.0.0.1")).thenReturn(null);
		when(configService.getEnabledConfig("000000")).thenReturn(cfg);
		when(mailBuilder.getSenderService(42L)).thenReturn(senderService);
		when(senderService.sendMail(any(MailRequest.class))).thenReturn(true);

		EmailPublicApiController controller = new EmailPublicApiController(
			outboxService, configService, mailBuilder, bladeRedis, "  support@vtstrade.com  "
		);

		try (MockedStatic<WebUtil> webUtil = mockStatic(WebUtil.class);
			 MockedStatic<CacheUtil> cacheUtil = mockStatic(CacheUtil.class)) {
			webUtil.when(WebUtil::getIP).thenReturn("127.0.0.1");

			R result = controller.consult("Need account help");

			assertTrue(result.isSuccess());
			ArgumentCaptor<MailRequest> captor = ArgumentCaptor.forClass(MailRequest.class);
			verify(senderService).sendMail(captor.capture());
			assertEquals("support@vtstrade.com", captor.getValue().getTo());
			assertEquals("Need account help", captor.getValue().getTextContent());
			verify(outboxService).saveEmailOutbox(eq(captor.getValue()), eq(42L));
			cacheUtil.verify(() -> CacheUtil.put(EmailPublicApiController.TMP_WEBSITE_CONSULT_IP + "#180", "", "127.0.0.1", "127.0.0.1"));
		}
	}
}
