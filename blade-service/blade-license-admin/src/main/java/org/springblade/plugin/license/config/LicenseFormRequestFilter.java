package org.springblade.plugin.license.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.Part;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Locale;
import java.util.Map;

/**
 * Prevents Undertow {@code UT010029: Stream is closed} when {@code @ApiLog}
 * inspects a form-urlencoded or multipart POST request after Spring MVC has
 * already consumed the body via {@code getParameter*} or {@code getParts*}.
 *
 * <p>Root cause: {@code BladeHttpServletRequestWrapper} does not cache the body
 * when form parameters are read via {@code getParameter*} (or skips caching
 * altogether for {@code multipart/form-data}). After controller execution,
 * {@code ApiLogAspect -> WebUtil.getRequestContent} calls
 * {@code request.getInputStream()} before inspecting {@code getParameterNames()},
 * hitting Undertow's closed stream. Returning an empty EOF stream once form
 * parameters/parts have been read lets {@code WebUtil.getRequestContent} cleanly
 * fall back to serializing {@code request.getParameterNames()}.
 */
@Configuration
public class LicenseFormRequestFilter implements Filter {

	@Bean
	public FilterRegistrationBean<LicenseFormRequestFilter> licenseFormRequestFilterRegistration() {
		FilterRegistrationBean<LicenseFormRequestFilter> registration = new FilterRegistrationBean<>();
		registration.setDispatcherTypes(DispatcherType.REQUEST);
		registration.setFilter(this);
		registration.addUrlPatterns("/*");
		registration.setName("licenseFormRequestFilter");
		// Run immediately after BladeRequestFilter (Ordered.HIGHEST_PRECEDENCE)
		registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 1);
		return registration;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		if (request instanceof HttpServletRequest httpRequest && isFormOrMultipart(httpRequest)) {
			chain.doFilter(new FormParamSafeRequestWrapper(httpRequest), response);
			return;
		}
		chain.doFilter(request, response);
	}

	static boolean isFormOrMultipart(HttpServletRequest request) {
		String contentType = request.getHeader(HttpHeaders.CONTENT_TYPE);
		if (contentType == null) {
			contentType = request.getContentType();
		}
		if (contentType == null) {
			return false;
		}
		String normalized = contentType.toLowerCase(Locale.ROOT);
		return normalized.startsWith(MediaType.APPLICATION_FORM_URLENCODED_VALUE)
			|| normalized.startsWith(MediaType.MULTIPART_FORM_DATA_VALUE);
	}

	/**
	 * Request wrapper that shields post-handler {@code getInputStream()}/{@code getReader()}
	 * calls (such as {@code @ApiLog}) from reading a closed Undertow stream after form
	 * parameters or multipart parts have already been parsed.
	 */
	public static class FormParamSafeRequestWrapper extends HttpServletRequestWrapper {

		private boolean formConsumed = false;
		private int parseDepth = 0;

		public FormParamSafeRequestWrapper(HttpServletRequest request) {
			super(request);
		}

		@Override
		public String getParameter(String name) {
			parseDepth++;
			try {
				return super.getParameter(name);
			} finally {
				parseDepth--;
				formConsumed = true;
			}
		}

		@Override
		public Map<String, String[]> getParameterMap() {
			parseDepth++;
			try {
				return super.getParameterMap();
			} finally {
				parseDepth--;
				formConsumed = true;
			}
		}

		@Override
		public Enumeration<String> getParameterNames() {
			parseDepth++;
			try {
				return super.getParameterNames();
			} finally {
				parseDepth--;
				formConsumed = true;
			}
		}

		@Override
		public String[] getParameterValues(String name) {
			parseDepth++;
			try {
				return super.getParameterValues(name);
			} finally {
				parseDepth--;
				formConsumed = true;
			}
		}

		@Override
		public Collection<Part> getParts() throws IOException, ServletException {
			parseDepth++;
			try {
				return super.getParts();
			} finally {
				parseDepth--;
				formConsumed = true;
			}
		}

		@Override
		public Part getPart(String name) throws IOException, ServletException {
			parseDepth++;
			try {
				return super.getPart(name);
			} finally {
				parseDepth--;
				formConsumed = true;
			}
		}

		@Override
		public ServletInputStream getInputStream() throws IOException {
			if (formConsumed && parseDepth == 0) {
				return EMPTY_INPUT_STREAM;
			}
			return super.getInputStream();
		}

		@Override
		public BufferedReader getReader() throws IOException {
			if (formConsumed && parseDepth == 0) {
				return new BufferedReader(new StringReader(""));
			}
			return super.getReader();
		}

		private static final ServletInputStream EMPTY_INPUT_STREAM = new ServletInputStream() {
			@Override
			public int read() {
				return -1;
			}

			@Override
			public boolean isFinished() {
				return true;
			}

			@Override
			public boolean isReady() {
				return true;
			}

			@Override
			public void setReadListener(ReadListener readListener) {
			}
		};
	}
}
