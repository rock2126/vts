package org.springblade.plugin.email.service.impl;

import org.junit.jupiter.api.Test;
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.service.IEmailConfigService;
import org.springblade.plugin.email.service.IEmailOutboxService;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springblade.plugin.email.service.ISenderService;
import org.springblade.plugin.email.vo.TemplateEmailVO;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SendFeignServiceImplTest {

	@Test
	void sendTemplateEmailUsesCachedEnabledConfigLookup() throws Exception {
		MailBuilder mailBuilder = mock(MailBuilder.class);
		IEmailOutboxService outboxService = mock(IEmailOutboxService.class);
		IEmailConfigService configService = mock(IEmailConfigService.class);
		IEmailTemplateService templateService = mock(IEmailTemplateService.class);
		ISenderService senderService = mock(ISenderService.class);

		EmailConfig cfg = new EmailConfig();
		cfg.setId(7L);
		when(configService.getEnabledConfig("000000")).thenReturn(cfg);
		when(templateService.getTemplate("email-validate-code", "en-US")).thenReturn(null);
		when(mailBuilder.getSenderService(7L)).thenReturn(senderService);

		SendFeignServiceImpl service = new SendFeignServiceImpl();
		inject(service, "mailBuilder", mailBuilder);
		inject(service, "emailOutboxService", outboxService);
		inject(service, "emailConfigService", configService);
		inject(service, "emailTemplateService", templateService);

		Boolean sent = service.sendTemplateEmail(
			new TemplateEmailVO("user@example.com", "email-validate-code", "{\"code\":123456}", "en-US"));

		assertTrue(sent);
		verify(configService).getEnabledConfig("000000");
		verify(senderService).sendMail(any());
		verify(outboxService).saveEmailOutbox(any(), org.mockito.ArgumentMatchers.eq(7L));
	}

	@Test
	void sendTemplateEmailThrowsWhenNeitherDbNorCloudflareConfigured() throws Exception {
		MailBuilder mailBuilder = mock(MailBuilder.class);
		IEmailConfigService configService = mock(IEmailConfigService.class);
		when(configService.getEnabledConfig("000000")).thenReturn(null);
		when(mailBuilder.isCloudflareConfigured()).thenReturn(false);

		SendFeignServiceImpl service = new SendFeignServiceImpl();
		inject(service, "mailBuilder", mailBuilder);
		inject(service, "emailConfigService", configService);

		assertThrows(IllegalStateException.class, () -> service.sendTemplateEmail(
			new TemplateEmailVO("user@example.com", "email-validate-code", "{\"code\":123456}", "en-US")));
	}

	private static void inject(Object target, String name, Object value) throws Exception {
		Field field = target.getClass().getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}
}
