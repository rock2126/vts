package org.trade.crm.conf;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CustomLocaleResolverTest {

	private final CustomLocaleResolver resolver = new CustomLocaleResolver();

	@Test
	void resolvesLocaleFromLanguageHeader() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		when(request.getHeader("Language")).thenReturn("zh-CN");

		assertEquals(Locale.SIMPLIFIED_CHINESE, resolver.resolveLocale(request));
	}

	@Test
	void fallsBackToDefaultLocaleWhenLanguageHeaderMissingOrBlank() {
		HttpServletRequest request = mock(HttpServletRequest.class);
		when(request.getHeader("Language")).thenReturn(null).thenReturn("");

		assertEquals(Locale.getDefault(), resolver.resolveLocale(request));
		assertEquals(Locale.getDefault(), resolver.resolveLocale(request));
	}
}
