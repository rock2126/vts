package org.springblade.plugin.license;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.RSAUtil;
import org.springblade.core.plugin.license.common.util.SM2Utils;
import org.springblade.core.plugin.license.common.util.SM4Utils;
import org.springblade.core.plugin.license.common.util.SignUtil;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.license.config.LicenseInitConfiguration;
import org.springblade.plugin.license.cron.CheckLicenseCron;
import org.springblade.plugin.license.cron.CollectTradeAmountCron;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springblade.plugin.license.util.LicenseManage;
import org.trade.core.feign.IOrdersClient;
import org.trade.core.vo.CollectTradeAmountVO;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springblade.core.plugin.license.common.constant.UtilConstant.PRIVATE_KEY;
import static org.springblade.core.plugin.license.common.constant.UtilConstant.PUBLIC_KEY;

class LicenseSwitchTest {

	@AfterEach
	void resetOverride() {
		LicenseManage.setLicenseEnabledOverride(null);
	}

	@Test
	void licenseInitConfigurationSkipsStartupCheckWhenDisabled() throws Exception {
		LicenseInitConfiguration config = new LicenseInitConfiguration();
		ICurrentAuthInfoService authInfoService = mock(ICurrentAuthInfoService.class);
		setField(config, "currentAuthInfoService", authInfoService);
		setField(config, "licenseEnabled", false);

		config.run(null);

		verifyNoInteractions(authInfoService);
	}

	@Test
	void collectTradeAmountCronSkipsWhenDisabled() throws Exception {
		CollectTradeAmountCron cron = new CollectTradeAmountCron();
		ICurrentAuthInfoService authInfoService = mock(ICurrentAuthInfoService.class);
		ITradeAmountRecordsService tradeAmountRecordsService = mock(ITradeAmountRecordsService.class);
		IOrdersClient ordersClient = mock(IOrdersClient.class);
		setField(cron, "currentAuthInfoService", authInfoService);
		setField(cron, "tradeAmountRecordsService", tradeAmountRecordsService);
		setField(cron, "ordersClient", ordersClient);
		setField(cron, "licenseEnabled", false);

		cron.checkLicense();

		verifyNoInteractions(authInfoService, tradeAmountRecordsService, ordersClient);
	}

	@Test
	void checkLicenseCronSkipsWhenDisabled() throws Exception {
		CheckLicenseCron cron = new CheckLicenseCron();
		ICurrentAuthInfoService authInfoService = mock(ICurrentAuthInfoService.class);
		ITradeAmountRecordsService tradeAmountRecordsService = mock(ITradeAmountRecordsService.class);
		setField(cron, "currentAuthInfoService", authInfoService);
		setField(cron, "tradeAmountRecordsService", tradeAmountRecordsService);
		setField(cron, "licenseEnabled", false);

		cron.checkLicense();

		verifyNoInteractions(authInfoService, tradeAmountRecordsService);
	}

	@Test
	void checkLicenseCronPerformsRemoteCheckWithTradeAmountWhenEnabled() throws Exception {
		Map<String, String> keyPair = RSAUtil.genKeyPair0();
		Map<String, Object> licPayload = new HashMap<>();
		licPayload.put("licenseId", "LIC-2026-001");
		licPayload.put("machineSn", "SN-NODE-01");
		licPayload.put("validateDate", System.currentTimeMillis() + 86_400_000L);
		licPayload.put("gracePeriod", 5);
		licPayload.put("address", "http://license-admin.local/platform-license/remote-check");
		String encryptLic = buildEncryptedLic(SecretType.RSA.getType(), keyPair.get(PRIVATE_KEY), JsonUtil.toJson(licPayload));

		CurrentAuthInfo authInfo = new CurrentAuthInfo();
		authInfo.setId(9L);
		authInfo.setLicenseId("LIC-2026-001");
		authInfo.setSecretType(SecretType.RSA.getType());
		authInfo.setPublicKey(keyPair.get(PUBLIC_KEY));
		authInfo.setEncryptLic(encryptLic);

		ICurrentAuthInfoService authInfoService = mock(ICurrentAuthInfoService.class);
		when(authInfoService.list(any(Wrapper.class))).thenReturn(List.of(authInfo));
		ITradeAmountRecordsService tradeAmountRecordsService = mock(ITradeAmountRecordsService.class);
		CollectTradeAmountVO stats = new CollectTradeAmountVO();
		stats.setTradeAmount(new BigDecimal("123456.78"));
		stats.setTradeCount(42);
		when(tradeAmountRecordsService.countTradeCountOrAmount()).thenReturn(stats);

		AtomicReference<BigDecimal> capturedAmount = new AtomicReference<>();
		AtomicReference<Integer> capturedCount = new AtomicReference<>();
		CheckLicenseCron cron = new CheckLicenseCron() {
			@Override
			protected boolean executeRemoteCheck(String licenseId, String address, Integer secretType,
					String publicKey, String licJsonStr, BigDecimal tradeAmount, Integer tradeCount) {
				capturedAmount.set(tradeAmount);
				capturedCount.set(tradeCount);
				return true;
			}
		};
		setField(cron, "currentAuthInfoService", authInfoService);
		setField(cron, "tradeAmountRecordsService", tradeAmountRecordsService);
		setField(cron, "licenseEnabled", true);

		cron.checkLicense();

		assertEquals(new BigDecimal("123456.78"), capturedAmount.get());
		assertEquals(42, capturedCount.get());
		verify(authInfoService).checkAuthAvailable(any(), eq(9L));
		verify(authInfoService, never()).updateById(any());
	}

	@Test
	void checkLicenseCronMarksUnavailableWhenRemoteCheckFails() throws Exception {
		Map<String, String> keyPair = RSAUtil.genKeyPair0();
		Map<String, Object> licPayload = new HashMap<>();
		licPayload.put("licenseId", "LIC-2026-002");
		licPayload.put("machineSn", "SN-NODE-02");
		licPayload.put("validateDate", System.currentTimeMillis() + 86_400_000L);
		licPayload.put("gracePeriod", 0);
		licPayload.put("address", "http://license-admin.local/platform-license/remote-check");
		String encryptLic = buildEncryptedLic(SecretType.RSA.getType(), keyPair.get(PRIVATE_KEY), JsonUtil.toJson(licPayload));

		CurrentAuthInfo authInfo = new CurrentAuthInfo();
		authInfo.setId(15L);
		authInfo.setLicenseId("LIC-2026-002");
		authInfo.setSecretType(SecretType.RSA.getType());
		authInfo.setPublicKey(keyPair.get(PUBLIC_KEY));
		authInfo.setEncryptLic(encryptLic);

		ICurrentAuthInfoService authInfoService = mock(ICurrentAuthInfoService.class);
		when(authInfoService.list(any(Wrapper.class))).thenReturn(Collections.singletonList(authInfo));
		ITradeAmountRecordsService tradeAmountRecordsService = mock(ITradeAmountRecordsService.class);
		when(tradeAmountRecordsService.countTradeCountOrAmount()).thenReturn(null);

		CheckLicenseCron cron = new CheckLicenseCron() {
			@Override
			protected boolean executeRemoteCheck(String licenseId, String address, Integer secretType,
					String publicKey, String licJsonStr, BigDecimal tradeAmount, Integer tradeCount) {
				return false;
			}
		};
		setField(cron, "currentAuthInfoService", authInfoService);
		setField(cron, "tradeAmountRecordsService", tradeAmountRecordsService);
		setField(cron, "licenseEnabled", true);

		cron.checkLicense();

		ArgumentCaptor<CurrentAuthInfo> captor = ArgumentCaptor.forClass(CurrentAuthInfo.class);
		verify(authInfoService).updateById(captor.capture());
		assertEquals(15L, captor.getValue().getId());
		assertEquals(2, captor.getValue().getAvailable());
	}

	@Test
	void remoteCheckLicenseReturnsTrueWithoutNetworkWhenSwitchDisabled() throws Exception {
		LicenseManage.setLicenseEnabledOverride(false);
		assertFalse(LicenseManage.isLicenseEnabled());
		assertTrue(LicenseManage.remoteCheckLicense(
			"LIC-OFF", "http://127.0.0.1:1/unreachable", SecretType.RSA.getType(), "unused", "{}"));
	}

	@Test
	void buildRemoteCheckRequestEmbedsTradeAmountAndVerifiesForRsaAndSm2() throws Exception {
		// RSA round-trip verification
		Map<String, String> serverRsaKeys = RSAUtil.genKeyPair0();
		String timestamp = String.valueOf(System.currentTimeMillis());
		String nonce = "nonce-rsa-1";
		LicenseManage.RemoteCheckRequest rsaReq = LicenseManage.buildRemoteCheckRequest(
			"LIC-RSA-1", SecretType.RSA.getType(), serverRsaKeys.get(PUBLIC_KEY),
			"{\"licenseId\":\"LIC-RSA-1\",\"machineSn\":\"SN-1\"}",
			new BigDecimal("987654.32"), 12, timestamp, nonce);

		Map<String, Object> rsaParams = rsaReq.getRequestParams();
		String decryptedSymKey = RSAUtil.decrypt(serverRsaKeys.get(PRIVATE_KEY), String.valueOf(rsaParams.get("encryptSymmetryKey")));
		assertEquals(rsaReq.getSymmetryKey(), decryptedSymKey);
		assertTrue(SignUtil.verifySign(timestamp, nonce, decryptedSymKey, SecretType.RSA.getType(),
			String.valueOf(rsaParams.get("clientPublicKey")),
			String.valueOf(rsaParams.get("encryptLic")),
			String.valueOf(rsaParams.get("sign"))));
		String decryptedRsaJson = AesUtil.decryptFormBase64ToString(String.valueOf(rsaParams.get("encryptLic")), decryptedSymKey);
		Map<String, Object> rsaMap = JsonUtil.readMap(decryptedRsaJson, String.class, Object.class);
		assertEquals("987654.32", String.valueOf(rsaMap.get("tradeAmount")));
		assertEquals("12", String.valueOf(rsaMap.get("tradeCount")));
		assertEquals("SN-1", String.valueOf(rsaMap.get("machineSn")));

		// SM2/SM4 round-trip verification
		Map<String, String> serverSm2Keys = SM2Utils.genKeyPair0();
		String sm2Nonce = "nonce-sm2-1";
		LicenseManage.RemoteCheckRequest sm2Req = LicenseManage.buildRemoteCheckRequest(
			"LIC-SM2-1", SecretType.SM2.getType(), serverSm2Keys.get(PUBLIC_KEY),
			"{\"licenseId\":\"LIC-SM2-1\",\"machineSn\":\"SN-2\"}",
			new BigDecimal("5000.00"), 3, timestamp, sm2Nonce);

		Map<String, Object> sm2Params = sm2Req.getRequestParams();
		String decryptedSm2SymKey = SM2Utils.decrypt(serverSm2Keys.get(PRIVATE_KEY), String.valueOf(sm2Params.get("encryptSymmetryKey")));
		assertEquals(sm2Req.getSymmetryKey(), decryptedSm2SymKey);
		assertTrue(SignUtil.verifySign(timestamp, sm2Nonce, decryptedSm2SymKey, SecretType.SM2.getType(),
			String.valueOf(sm2Params.get("clientPublicKey")),
			String.valueOf(sm2Params.get("encryptLic")),
			String.valueOf(sm2Params.get("sign"))));
		String decryptedSm2Json = SM4Utils.decryptFormBase64ToString(decryptedSm2SymKey, decryptedSm2SymKey, String.valueOf(sm2Params.get("encryptLic")));
		Map<String, Object> sm2Map = JsonUtil.readMap(decryptedSm2Json, String.class, Object.class);
		assertEquals("5000.00", String.valueOf(sm2Map.get("tradeAmount")));
		assertEquals("3", String.valueOf(sm2Map.get("tradeCount")));
	}

	private static String buildEncryptedLic(int secretType, String privateKey, String json) throws Exception {
		String aesKey = StringUtil.randomUUID();
		String encData = AesUtil.encryptToBase64(json, aesKey);
		String sign = RSAUtil.sign(RSAUtil.loadPrivateKeyByStr(privateKey), encData);
		String hexLen = Integer.toHexString(encData.length());
		return aesKey + hexLen.length() + "==" + hexLen + encData + sign;
	}

	private static void setField(Object target, String name, Object value) throws Exception {
		Class<?> clazz = target.getClass();
		while (clazz != null) {
			try {
				Field f = clazz.getDeclaredField(name);
				f.setAccessible(true);
				f.set(target, value);
				return;
			} catch (NoSuchFieldException e) {
				clazz = clazz.getSuperclass();
			}
		}
		throw new NoSuchFieldException(name);
	}
}
