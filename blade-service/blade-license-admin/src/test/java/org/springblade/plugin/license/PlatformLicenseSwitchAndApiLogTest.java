package org.springblade.plugin.license;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.core.boot.request.BladeHttpServletRequestWrapper;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.log.logger.BladeLogger;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.RSAUtil;
import org.springblade.core.plugin.license.common.util.SignUtil;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.license.config.LicenseFormRequestFilter;
import org.springblade.plugin.license.enmus.AuditStatusType;
import org.springblade.plugin.license.endpoint.PlatformLicenseEndpoint;
import org.springblade.plugin.license.entity.PlatformLicense;
import org.springblade.plugin.license.entity.PlatformTradeAmountEntity;
import org.springblade.plugin.license.service.IPlatformTradeAmountService;
import org.springblade.plugin.license.service.impl.PlatformLicenseServiceImpl;

import java.io.IOException;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springblade.core.plugin.license.common.constant.UtilConstant.PRIVATE_KEY;
import static org.springblade.core.plugin.license.common.constant.UtilConstant.PUBLIC_KEY;

class PlatformLicenseSwitchAndApiLogTest {

	@Test
	void auditEndpointHasApiLogAnnotationEnabled() throws Exception {
		Method auditMethod = PlatformLicenseEndpoint.class.getMethod("submit", Long.class, String.class, String.class);
		ApiLog apiLog = auditMethod.getAnnotation(ApiLog.class);
		assertNotNull(apiLog, "@ApiLog should be enabled on PlatformLicenseEndpoint.submit(Long, String, String)");
		assertEquals("License平台授权管理-审核", apiLog.value());
	}

	@Test
	void formRequestFilterPreventsStreamClosedWhenApiLogReadsAfterFormBinding() throws Exception {
		// Simulate Undertow behavior: once getParameter() is called on an application/x-www-form-urlencoded POST,
		// Undertow consumes and closes the underlying ServletInputStream; subsequent getInputStream().read() throws UT010029.
		Map<String, String> formParams = new LinkedHashMap<>();
		formParams.put("id", "101");
		formParams.put("auditStatus", "2");
		formParams.put("auditComment", "approved");

		AtomicBoolean streamClosed = new AtomicBoolean(false);
		HttpServletRequest undertowRequest = mockUndertowFormRequest(
			"application/x-www-form-urlencoded; charset=UTF-8", formParams, streamClosed);

		// Baseline proof: BladeHttpServletRequestWrapper alone triggers UT010029 after getParameter()
		BladeHttpServletRequestWrapper bladeWrapper = new BladeHttpServletRequestWrapper(undertowRequest);
		assertEquals("101", bladeWrapper.getParameter("id"));
		assertTrue(streamClosed.get(), "Undertow closes stream after form parameter parsing");

		// Now apply LicenseFormRequestFilter on top of BladeHttpServletRequestWrapper (exact runtime chain)
		AtomicBoolean streamClosedWithFilter = new AtomicBoolean(false);
		HttpServletRequest freshUndertowRequest = mockUndertowFormRequest(
			"application/x-www-form-urlencoded; charset=UTF-8", formParams, streamClosedWithFilter);
		BladeHttpServletRequestWrapper outerBladeWrapper = new BladeHttpServletRequestWrapper(freshUndertowRequest);

		LicenseFormRequestFilter filter = new LicenseFormRequestFilter();
		AtomicReference<HttpServletRequest> captured = new AtomicReference<>();
		FilterChain chain = (req, res) -> {
			HttpServletRequest httpReq = (HttpServletRequest) req;
			captured.set(httpReq);
			// Spring MVC resolves form arguments before controller executes
			assertEquals("101", httpReq.getParameter("id"));
			assertEquals("2", httpReq.getParameter("auditStatus"));
			assertEquals("approved", httpReq.getParameter("auditComment"));
			// Post-handler ApiLogAspect -> WebUtil.getRequestContent(request)
			// Must NOT touch closed underlying stream and must extract form parameters cleanly
			assertEquals(-1, httpReq.getInputStream().read());
			String loggedContent = WebUtil.getRequestContent(httpReq);
			assertEquals("id=101&auditStatus=2&auditComment=approved", loggedContent);
		};

		filter.doFilter(outerBladeWrapper, mock(HttpServletResponse.class), chain);
		assertInstanceOf(LicenseFormRequestFilter.FormParamSafeRequestWrapper.class, captured.get());
		// Underlying closed stream was never read again after getParameter()
		verify(freshUndertowRequest, never()).getInputStream();
	}

	@Test
	void formRequestFilterHandlesMultipartAfterGetPartsWithoutStreamClosed() throws Exception {
		Map<String, String> formParams = new LinkedHashMap<>();
		formParams.put("licenseId", "LIC-MULTI-1");
		formParams.put("sign", "sig123");

		AtomicBoolean streamClosed = new AtomicBoolean(false);
		HttpServletRequest multipartReq = mockUndertowFormRequest(
			"multipart/form-data; boundary=----TestBoundary", formParams, streamClosed);
		when(multipartReq.getParts()).thenAnswer(inv -> {
			streamClosed.set(true);
			return Collections.emptyList();
		});

		BladeHttpServletRequestWrapper bladeWrapper = new BladeHttpServletRequestWrapper(multipartReq);
		LicenseFormRequestFilter filter = new LicenseFormRequestFilter();
		filter.doFilter(bladeWrapper, mock(HttpServletResponse.class), (req, res) -> {
			HttpServletRequest httpReq = (HttpServletRequest) req;
			httpReq.getParts();
			assertTrue(streamClosed.get());
			assertEquals(-1, httpReq.getInputStream().read());
			assertEquals("licenseId=LIC-MULTI-1&sign=sig123", WebUtil.getRequestContent(httpReq));
		});
		verify(multipartReq, never()).getInputStream();
	}

	@Test
	void formRequestFilterAllowsUnderlyingStreamReadDuringMultipartAndFormParsing() throws Exception {
		// Regression test for live Undertow UT000036: Undertow's parseFormData invokes getInputStream()
		// re-entrantly while inside super.getParts() / super.getParameter(). The wrapper must NOT return
		// EOF until parsing finishes, and MUST return EOF afterward for @ApiLog.
		byte[] multipartBody = "------TestBoundary\r\nContent-Disposition: form-data; name=\"id\"\r\n\r\n101\r\n------TestBoundary--\r\n"
			.getBytes(StandardCharsets.UTF_8);
		AtomicBoolean streamClosed = new AtomicBoolean(false);
		AtomicReference<HttpServletRequest> wrapperRef = new AtomicReference<>();
		AtomicReference<String> parsedBodyDuringGetParts = new AtomicReference<>();

		HttpServletRequest undertowReq = mock(HttpServletRequest.class);
		when(undertowReq.getHeader("Content-Type")).thenReturn("multipart/form-data; boundary=----TestBoundary");
		when(undertowReq.getContentType()).thenReturn("multipart/form-data; boundary=----TestBoundary");
		when(undertowReq.getQueryString()).thenReturn(null);
		when(undertowReq.getParameterNames()).thenReturn(Collections.enumeration(Collections.singletonList("id")));
		when(undertowReq.getParameter("id")).thenReturn("101");
		when(undertowReq.getInputStream()).thenAnswer(inv -> new ServletInputStream() {
			int idx = 0;

			@Override
			public int read() throws IOException {
				if (streamClosed.get()) {
					throw new IOException("UT010029: Stream is closed");
				}
				return idx < multipartBody.length ? (multipartBody[idx++] & 0xff) : -1;
			}

			@Override
			public boolean isFinished() {
				return streamClosed.get() || idx >= multipartBody.length;
			}

			@Override
			public boolean isReady() {
				return !streamClosed.get();
			}

			@Override
			public void setReadListener(ReadListener readListener) {
			}
		});
		when(undertowReq.getParts()).thenAnswer(inv -> {
			// Simulate Undertow reading through the active wrapper's getInputStream() mid-parse
			byte[] bytes = wrapperRef.get().getInputStream().readAllBytes();
			parsedBodyDuringGetParts.set(new String(bytes, StandardCharsets.UTF_8));
			streamClosed.set(true);
			return Collections.emptyList();
		});

		LicenseFormRequestFilter filter = new LicenseFormRequestFilter();
		filter.doFilter(undertowReq, mock(HttpServletResponse.class), (req, res) -> {
			HttpServletRequest httpReq = (HttpServletRequest) req;
			wrapperRef.set(httpReq);
			httpReq.getParts();
			assertTrue(parsedBodyDuringGetParts.get().contains("name=\"id\""),
				"getInputStream() during getParts() must read real multipart bytes, not EOF");
			assertTrue(streamClosed.get());
			// After getParts() completes, post-handler @ApiLog reads must get clean EOF and fall back to params
			assertEquals(-1, httpReq.getInputStream().read());
			assertEquals("id=101", WebUtil.getRequestContent(httpReq));
		});
	}

	@Test
	void formRequestFilterPassesJsonRequestsThroughUntouched() throws Exception {
		HttpServletRequest jsonRequest = mock(HttpServletRequest.class);
		when(jsonRequest.getHeader("Content-Type")).thenReturn("application/json");
		when(jsonRequest.getContentType()).thenReturn("application/json");

		LicenseFormRequestFilter filter = new LicenseFormRequestFilter();
		AtomicReference<HttpServletRequest> captured = new AtomicReference<>();
		filter.doFilter(jsonRequest, mock(HttpServletResponse.class), (req, res) -> captured.set((HttpServletRequest) req));

		assertSame(jsonRequest, captured.get());
	}

	@Test
	void checkRemoteLicenseSkipsEnforcementAndPersistenceWhenSwitchDisabled() throws Exception {
		Map<String, String> serverKeys = RSAUtil.genKeyPair0();
		PlatformLicense license = createValidLicense("LIC-ADMIN-1", serverKeys);
		// Even expired & over limit, disabled switch must stay non-blocking
		license.setValidateDate(new Date(System.currentTimeMillis() - 86_400_000L));
		license.setLicenseParams(Map.of("tradeAmountLimit", "100"));

		IPlatformTradeAmountService tradeAmountService = mock(IPlatformTradeAmountService.class);
		PlatformLicenseServiceImpl service = stubService(license, tradeAmountService, false);

		SignedPayload payload = buildSignedPayload(
			"LIC-ADMIN-1", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-1", "machineSn", "SN-WRONG", "tradeAmount", "999999", "tradeCount", "5"));

		String encryptedResp = service.checkRemoteLicense(
			payload.nonce, payload.timestamp, "LIC-ADMIN-1",
			payload.encryptLic, payload.clientPublicKey, payload.sign, payload.encryptSymmetryKey);

		assertEquals("true", AesUtil.decryptFormBase64ToString(encryptedResp, payload.symmetryKey));
		verifyNoInteractions(tradeAmountService);
	}

	@Test
	void checkRemoteLicenseExtractsAndPersistsTradeAmountWhenSwitchEnabled() throws Exception {
		Map<String, String> serverKeys = RSAUtil.genKeyPair0();
		PlatformLicense license = createValidLicense("LIC-ADMIN-2", serverKeys);
		license.setLicenseParams(Map.of("tradeAmountLimit", "500000"));

		IPlatformTradeAmountService tradeAmountService = mock(IPlatformTradeAmountService.class);
		PlatformLicenseServiceImpl service = stubService(license, tradeAmountService, true);

		SignedPayload payload = buildSignedPayload(
			"LIC-ADMIN-2", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-2", "machineSn", "SN-A", "tradeAmount", "123456.78", "tradeCount", "18"));

		String encryptedResp = service.checkRemoteLicense(
			payload.nonce, payload.timestamp, "LIC-ADMIN-2",
			payload.encryptLic, payload.clientPublicKey, payload.sign, payload.encryptSymmetryKey);

		assertEquals("true", AesUtil.decryptFormBase64ToString(encryptedResp, payload.symmetryKey));

		ArgumentCaptor<PlatformTradeAmountEntity> captor = ArgumentCaptor.forClass(PlatformTradeAmountEntity.class);
		verify(tradeAmountService).save(captor.capture());
		PlatformTradeAmountEntity saved = captor.getValue();
		assertEquals("LIC-ADMIN-2", saved.getLicenseId());
		assertEquals(new BigDecimal("123456.78"), saved.getTradeAmount());
		assertEquals(18, saved.getTradeCount());
		assertNotNull(saved.getSign());
	}

	@Test
	void checkRemoteLicenseReturnsFalseWhenTradeAmountExceedsLimitAndSwitchEnabled() throws Exception {
		Map<String, String> serverKeys = RSAUtil.genKeyPair0();
		PlatformLicense license = createValidLicense("LIC-ADMIN-3", serverKeys);
		license.setLicenseParams(Map.of("tradeAmountLimit", "10000"));

		IPlatformTradeAmountService tradeAmountService = mock(IPlatformTradeAmountService.class);
		PlatformLicenseServiceImpl service = stubService(license, tradeAmountService, true);

		SignedPayload payload = buildSignedPayload(
			"LIC-ADMIN-3", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-3", "machineSn", "SN-A", "tradeAmount", "10000.01", "tradeCount", "5"));

		String encryptedResp = service.checkRemoteLicense(
			payload.nonce, payload.timestamp, "LIC-ADMIN-3",
			payload.encryptLic, payload.clientPublicKey, payload.sign, payload.encryptSymmetryKey);

		assertEquals("false", AesUtil.decryptFormBase64ToString(encryptedResp, payload.symmetryKey));
		verify(tradeAmountService).save(any(PlatformTradeAmountEntity.class));
	}

	@Test
	void checkRemoteLicenseRejectsMissingBlankOrMismatchedMachineSnWhenBoundAndEnabled() throws Exception {
		Map<String, String> serverKeys = RSAUtil.genKeyPair0();
		PlatformLicense license = createValidLicense("LIC-ADMIN-SN", serverKeys);

		IPlatformTradeAmountService tradeAmountService = mock(IPlatformTradeAmountService.class);
		PlatformLicenseServiceImpl service = stubService(license, tradeAmountService, true);

		// Missing machineSn
		SignedPayload missingSn = buildSignedPayload(
			"LIC-ADMIN-SN", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-SN", "tradeAmount", "100"));
		String missingResp = service.checkRemoteLicense(
			missingSn.nonce, missingSn.timestamp, "LIC-ADMIN-SN",
			missingSn.encryptLic, missingSn.clientPublicKey, missingSn.sign, missingSn.encryptSymmetryKey);
		assertEquals("false", AesUtil.decryptFormBase64ToString(missingResp, missingSn.symmetryKey));

		// Blank machineSn
		SignedPayload blankSn = buildSignedPayload(
			"LIC-ADMIN-SN", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-SN", "machineSn", "   ", "tradeAmount", "100"));
		String blankResp = service.checkRemoteLicense(
			blankSn.nonce, blankSn.timestamp, "LIC-ADMIN-SN",
			blankSn.encryptLic, blankSn.clientPublicKey, blankSn.sign, blankSn.encryptSymmetryKey);
		assertEquals("false", AesUtil.decryptFormBase64ToString(blankResp, blankSn.symmetryKey));

		// Mismatched machineSn
		SignedPayload wrongSn = buildSignedPayload(
			"LIC-ADMIN-SN", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-SN", "machineSn", "SN-UNTRUSTED", "tradeAmount", "100"));
		String wrongResp = service.checkRemoteLicense(
			wrongSn.nonce, wrongSn.timestamp, "LIC-ADMIN-SN",
			wrongSn.encryptLic, wrongSn.clientPublicKey, wrongSn.sign, wrongSn.encryptSymmetryKey);
		assertEquals("false", AesUtil.decryptFormBase64ToString(wrongResp, wrongSn.symmetryKey));

		verifyNoInteractions(tradeAmountService);
	}

	@Test
	void checkRemoteLicenseRejectsUnknownLicenseOrNegativeTradeAmount() throws Exception {
		PlatformLicenseServiceImpl missingLicenseService = stubService(null, mock(IPlatformTradeAmountService.class), true);
		assertThrows(ServiceException.class, () -> missingLicenseService.checkRemoteLicense(
			"n1", "1000", "MISSING", "enc", "pub", "sig", "key"));

		Map<String, String> serverKeys = RSAUtil.genKeyPair0();
		PlatformLicense license = createValidLicense("LIC-ADMIN-4", serverKeys);
		PlatformLicenseServiceImpl service = stubService(license, mock(IPlatformTradeAmountService.class), true);
		SignedPayload badAmountPayload = buildSignedPayload(
			"LIC-ADMIN-4", serverKeys.get(PUBLIC_KEY),
			Map.of("licenseId", "LIC-ADMIN-4", "machineSn", "SN-A", "tradeAmount", "-50"));

		assertThrows(ServiceException.class, () -> service.checkRemoteLicense(
			badAmountPayload.nonce, badAmountPayload.timestamp, "LIC-ADMIN-4",
			badAmountPayload.encryptLic, badAmountPayload.clientPublicKey,
			badAmountPayload.sign, badAmountPayload.encryptSymmetryKey));
	}

	@Test
	void auditLicenseFormatsAuditCommentProperlyWithoutNpe() {
		PlatformLicense existing = new PlatformLicense();
		existing.setId(55L);
		existing.setLicenseId("LIC-AUDIT-1");
		existing.setProjectName("VTS");
		existing.setMachineSn("SN-01");
		existing.setAuditStatus(AuditStatusType.WAIT.getStatus());

		BladeLogger bladeLogger = mock(BladeLogger.class);
		PlatformLicenseServiceImpl service = spy(new PlatformLicenseServiceImpl());
		service.enableAudit = true;
		service.bladeLogger = bladeLogger;
		doReturn(existing).when(service).getById(55L);
		doReturn(true).when(service).updateById(any(PlatformLicense.class));

		assertTrue(service.auditLicense(55L, AuditStatusType.PASS.getStatus(), "looks good"));

		ArgumentCaptor<String> logCaptor = ArgumentCaptor.forClass(String.class);
		verify(bladeLogger).info(eq("license"), logCaptor.capture());
		assertTrue(logCaptor.getValue().contains("审核意见[looks good]"));
	}

	private static HttpServletRequest mockUndertowFormRequest(
			String contentType, Map<String, String> formParams, AtomicBoolean streamClosed) throws IOException {
		HttpServletRequest req = mock(HttpServletRequest.class);
		when(req.getHeader("Content-Type")).thenReturn(contentType);
		when(req.getContentType()).thenReturn(contentType);
		when(req.getQueryString()).thenReturn(null);
		when(req.getParameter(anyString())).thenAnswer(inv -> {
			streamClosed.set(true);
			return formParams.get(inv.getArgument(0, String.class));
		});
		when(req.getParameterNames()).thenAnswer(inv -> {
			streamClosed.set(true);
			return Collections.enumeration(formParams.keySet());
		});
		when(req.getInputStream()).thenAnswer(inv -> new ServletInputStream() {
			@Override
			public int read() throws IOException {
				if (streamClosed.get()) {
					throw new IOException("UT010029: Stream is closed");
				}
				return -1;
			}

			@Override
			public boolean isFinished() {
				return streamClosed.get();
			}

			@Override
			public boolean isReady() {
				return !streamClosed.get();
			}

			@Override
			public void setReadListener(ReadListener readListener) {
			}
		});
		return req;
	}

	private static PlatformLicense createValidLicense(String licenseId, Map<String, String> serverKeys) {
		PlatformLicense license = new PlatformLicense();
		license.setLicenseId(licenseId);
		license.setSecretType(SecretType.RSA.getType());
		license.setPublicKey(serverKeys.get(PUBLIC_KEY));
		license.setPrivateKey(serverKeys.get(PRIVATE_KEY));
		license.setRemoteCheckEnable("2");
		license.setMachineSn("SN-A,SN-B");
		license.setValidateDate(new Date(System.currentTimeMillis() + 86_400_000L));
		license.setGracePeriod(3);
		license.setAuditStatus(AuditStatusType.PASS.getStatus());
		return license;
	}

	private static PlatformLicenseServiceImpl stubService(
			PlatformLicense license, IPlatformTradeAmountService tradeAmountService, boolean licenseEnabled) {
		PlatformLicenseServiceImpl service = spy(new PlatformLicenseServiceImpl());
		service.platformTradeAmountService = tradeAmountService;
		service.licenseEnabled = licenseEnabled;
		doReturn(license).when(service).getOne(any(Wrapper.class));
		return service;
	}

	private static SignedPayload buildSignedPayload(String licenseId, String serverPublicKey, Map<String, Object> licMap) throws Exception {
		Map<String, String> clientKeys = RSAUtil.genKeyPair0();
		String symmetryKey = StringUtil.randomUUID();
		String timestamp = String.valueOf(System.currentTimeMillis());
		String nonce = "nonce-" + licenseId;
		String encryptLic = AesUtil.encryptToBase64(JsonUtil.toJson(licMap), symmetryKey);
		String sign = SignUtil.genSign(timestamp, nonce, symmetryKey, SecretType.RSA.getType(), clientKeys.get(PRIVATE_KEY), encryptLic);
		String encryptSymmetryKey = RSAUtil.encrypt(serverPublicKey, symmetryKey);
		return new SignedPayload(nonce, timestamp, symmetryKey, encryptLic, clientKeys.get(PUBLIC_KEY), sign, encryptSymmetryKey);
	}

	private record SignedPayload(
		String nonce, String timestamp, String symmetryKey,
		String encryptLic, String clientPublicKey, String sign, String encryptSymmetryKey) {}
}
