package org.springblade.plugin.license.util;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.http.HttpRequest;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.plugin.license.common.util.*;
import org.springblade.core.plugin.license.common.vo.BaseLicenseVO;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.*;
import org.springblade.plugin.license.entity.CurrentAuthInfo;
import org.springblade.plugin.license.service.ICurrentAuthInfoService;
import org.springblade.plugin.license.service.ITradeAmountRecordsService;
import org.springframework.context.ApplicationContext;
import org.trade.core.vo.CollectTradeAmountVO;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.springblade.core.plugin.license.common.constant.UtilConstant.*;
import static org.springblade.plugin.license.constant.AppConstant.LICENSE_CACHE_KEY_JSON_STR;

/**
 * License 基础管理类
 */
@Slf4j
public class LicenseManage extends BaseLicenseVO {

	/**
	 * 缓存有效期 60分钟，防止修改60分钟读取一次
	 */
	private static Duration LICENSE_CACHE_EX = Duration.ofMinutes(60);
	private static BladeRedis bladeRedis;

	public static BladeRedis getBladeRedis() {
		if (bladeRedis == null) {
			bladeRedis = SpringUtil.getBean(BladeRedis.class);
		}
		return bladeRedis;
	}

	private static ICurrentAuthInfoService currentAuthInfoService;

	private static volatile Boolean licenseEnabledOverride;

	public static ICurrentAuthInfoService getCurrentAuthInfoService() {
		if (currentAuthInfoService == null) {
			currentAuthInfoService = SpringUtil.getBean(ICurrentAuthInfoService.class);
		}
		return currentAuthInfoService;
	}

	/**
	 * 判断 License 授权校验开关是否开启（默认 false）
	 */
	public static boolean isLicenseEnabled() {
		Boolean override = licenseEnabledOverride;
		if (override != null) {
			return override;
		}
		ApplicationContext context = SpringUtil.getContext();
		if (context == null) {
			return false;
		}
		return Boolean.parseBoolean(context.getEnvironment().getProperty("vts.license.enabled", "false"));
	}

	/**
	 * 测试或运行时显式覆盖 License 开关，传入 null 恢复读取配置
	 */
	public static void setLicenseEnabledOverride(Boolean enabled) {
		licenseEnabledOverride = enabled;
	}

	/**
	 * 解密 lic 密文字符串（供同模块定时任务与校验复用）
	 */
	public static String decryptLicenseContent(String encryptLic, Integer secretType, String publicKey) throws Exception {
		return decryptLicense(encryptLic, secretType, publicKey);
	}

	/**
	 * 解密 lic 密文字符串
	 *
	 * @param encryptLic 授权信息密文
	 * @param secretType 加密类型，见 SecretType 枚举类
	 * @param publicKey  授权非对称公钥
	 * @return 解密后明文授权信息
	 * @throws Exception
	 */
	private static String decryptLicense(String encryptLic, Integer secretType, String publicKey) throws Exception {
		// 默认 对称密钥长度
		int DEFAULT_KEY_LENGTH = 32;
		// 截取对称密钥
		String key = encryptLic.substring(0, DEFAULT_KEY_LENGTH);
		// 密文16进制字符串的长度，默认为2，兼容老lic文件
		int encDataHexStrLength = 2;
		// 截取 密文16进制字符串长度的起始下标
		int encDataLengthStartIndex = DEFAULT_KEY_LENGTH;
		// 新的拼接方式，aes密钥后多了三位(例如：5==)，记录密钥16进制字符串的长度
		if ("==".equals(encryptLic.substring(DEFAULT_KEY_LENGTH + 1, DEFAULT_KEY_LENGTH + 3))) {
			// 新版本 偏移三位 hex字符串长度记录
			encDataLengthStartIndex = DEFAULT_KEY_LENGTH + 3;
			// 截取aes密钥后第一位为长度的hex字符串长度
			encDataHexStrLength = Func.toInt(encryptLic.substring(DEFAULT_KEY_LENGTH, DEFAULT_KEY_LENGTH + 1));
		}

		// 截取aes密文的hex长度，并转换为10进制
		int encDataLength = Integer.parseInt(encryptLic.substring(encDataLengthStartIndex, encDataLengthStartIndex + encDataHexStrLength), 16);
		// 截取aes密文
		int encDataStartIndex = encDataLengthStartIndex + encDataHexStrLength;
		String encData = encryptLic.substring(encDataStartIndex, encDataStartIndex + encDataLength);
		// 截取签名
		String sign = encryptLic.substring(encDataStartIndex + encDataLength);

		// 验证签名一致性，并解密
		if (SecretType.SM2.getType() == secretType) {
			if (!SM2Utils.verify(SM2Utils.loadPublicKeyByStr(publicKey), encData, sign)) {
				throw new IllegalArgumentException("签名校验失败！");
			}
			return SM4Utils.decryptFormBase64ToString(key, key, encData);
		} else if (SecretType.RSA.getType() == secretType) {
			if (!RSAUtil.verify(RSAUtil.loadPublicKeyByStr(publicKey), encData, sign)) {
				throw new IllegalArgumentException("签名校验失败！");
			}
			// 解密aes密文数据
			return AesUtil.decryptFormBase64ToString(encData, key);
		} else {
			if (!RSAUtil.verify(RSAUtil.loadPublicKeyByStr(publicKey), encData, sign)) {
				throw new IllegalArgumentException("签名校验失败！");
			}
			// 解密aes密文数据
			return AesUtil.decryptFormBase64ToString(encData, key);
		}
	}

	/**
	 * 解析并获取LicenseId
	 *
	 * @param secretType 加密类型，见 SecretType 枚举类
	 * @param publicKey  授权非对称公钥
	 * @param encryptLic 授权信息密文
	 * @return
	 */
	public static String decryptLicenseId(Integer secretType, String publicKey, String encryptLic) {
		try {
			// 解密 lic 密文信息
			String jsonStr = decryptLicense(encryptLic, secretType, publicKey);
			// 校验license服务器唯一标识
			Map<String, Object> licMap = JsonUtil.readMap(Func.toStr(jsonStr, "{}"), String.class, String.class);

			return licMap.containsKey("licenseId") ? licMap.get("licenseId").toString() : null;
		} catch (Exception e) {
			log.error("License管理，本地校验，校验异常", e);
		}
		return null;
	}

	/**
	 * 解析并校验lic文件合法性
	 *
	 * @param secretType 加密类型，见 SecretType 枚举类
	 * @param publicKey  授权非对称公钥
	 * @param encryptLic 授权信息密文
	 * @return
	 */
	public static boolean decryptAndVerifyLicense(Integer secretType, String publicKey, String encryptLic) {
		try {
			// 解密 lic 密文信息
			String jsonStr = decryptLicense(encryptLic, secretType, publicKey);

			// 校验license服务器唯一标识
			Map<String, Object> licMap = JsonUtil.readMap(Func.toStr(jsonStr, "{}"), String.class, String.class);
			if (!licMap.containsKey("unique") || !licMap.get("unique").equals("DA8E1604B20051603991DF059D752AE6")) {
				log.error("校验License服务器唯一标识失败！");
				return false;
			}

			// 根据json字符串转换为lic基础实体对象，方便校验基础信息
			BaseLicenseVO licenseVO = JsonUtil.parse(jsonStr, BaseLicenseVO.class);

			// 校验机器码
			if (!checkMachineSn(licenseVO)) {
				return false;
			}
			// 校验截止时间（独立方法，方便外部调用验证进行拦截）
			if (!checkValidateDate(licenseVO)) {
				return false;
			}

			// 校验远程授权
			String address = licenseVO.getAddress();
			if (Func.isNotEmpty(address) && !LicenseManage.remoteCheckLicense(licenseVO.getLicenseId(), address, secretType, publicKey, jsonStr)) {
				log.error("License管理，本地校验，合法性失败[远程授权失败]！");
				return false;
			}
			// 如有其它的基础信息校验，请在此处依次添加

			// 加密存儲
			String licenseEncrypt = LicenseEncrypt.licenseEncrypt(jsonStr, LICENSE_CACHE_EX);
			// 写入Redis缓存
			getBladeRedis().setEx(LICENSE_CACHE_KEY_JSON_STR, licenseEncrypt, LICENSE_CACHE_EX);
			log.info("License管理，本地校验，校验通过，有效期截止[{}]，宽限天数[{}]",
					DateUtil.formatDateTime(new Date(licenseVO.getValidateDate())), licenseVO.getGracePeriod());

			return true;
		} catch (Exception e) {
			log.error("License管理，本地校验，校验异常", e);
		}
		return false;
	}

	/**
	 * 校验机器码，传入机器码
	 * machineSnParam
	 * @return
	 */
	public static boolean checkMachineSn(String machineSnParam) {
		try {
			// 获取授权信息
			BaseLicenseVO baseLicense = getBaseLicenseVO();
			String machineSn = baseLicense.getMachineSn();

			// 兼容多台机器的情况，多台机器码之间逗号分隔
			if (Func.isEmpty(machineSn) || Func.isEmpty(machineSnParam)
				|| !Func.toStrList(machineSn).contains(machineSnParam)) {
				log.error("License机器码校验失败[SN验证不通过]，授权SN[{}]，校验SN[{}]", machineSn, machineSnParam);
				return false;
			}
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		return true;
	}

	/**
	 * 校验机器码
	 *
	 * @param baseLicenseVO
	 * @return
	 */
	public static boolean checkMachineSn(BaseLicenseVO baseLicenseVO) {
		if (Func.isEmpty(baseLicenseVO)) {
			return false;
		}
		// 校验机器码
		String currentMachineSn = GetMachineUtil.getMachineKey();
		// 兼容多台机器的情况，多台机器码之间逗号分隔
		if (Func.isEmpty(baseLicenseVO.getMachineSn()) || Func.isEmpty(currentMachineSn)
				|| !Func.toStrList(baseLicenseVO.getMachineSn()).contains(currentMachineSn)) {
			log.error("License管理，本地校验，校验失败[SN验证不通过]，授权SN[{}]，当前系统SN[{}]", baseLicenseVO.getMachineSn(), currentMachineSn);
			return false;
		}
		return true;
	}

	/**
	 * 检查有效期（请在解析之后在使用，不然内存数据为空，一直校验不过）
	 *
	 * @return true通过，false不通过
	 */
	public static boolean checkValidateDate() {
		return checkValidateDate(JsonUtil.parse(getCurrentLicense(), BaseLicenseVO.class));
	}

	/**
	 * 检查有效期
	 *
	 * @param baseLicenseVO
	 * @return true通过，false不通过
	 */
	public static boolean checkValidateDate(BaseLicenseVO baseLicenseVO) {
		if (Func.isEmpty(baseLicenseVO)) {
			return false;
		}
		// 校验截止时间
		long currentTime = System.currentTimeMillis();
		Date validateTime = new Date(baseLicenseVO.getValidateDate());
		if (DateUtil.plusDays(validateTime, baseLicenseVO.getGracePeriod()).getTime() - currentTime < 0) {
			log.error("License管理，本地校验，校验失败[授权过期]，截止时间[{}]，宽限天数[{}]",
					DateUtil.formatDateTime(validateTime), baseLicenseVO.getGracePeriod());
			return false;
		}

		return true;
	}

	/**
	 * 获取授权的基础解析内容
	 *
	 * @return
	 */
	public static BaseLicenseVO getBaseLicenseVO() {
		return JsonUtil.parse(getCurrentLicense(), BaseLicenseVO.class);
	}

	/**
	 * 获取缓存中的有效授权
	 *
	 * @return
	 */
	public static String getCurrentLicense() {
		// 解析授权
		String currentLicense = null;

		// 从缓存中获取
		String encryptStr = getBladeRedis().get(LICENSE_CACHE_KEY_JSON_STR);
		if (encryptStr != null) {
			try {
				currentLicense = LicenseEncrypt.licenseDecrypt(encryptStr);
			} catch (Exception e) {
				log.error("授权信息失效：{}", encryptStr);
				throw new RuntimeException(e);
			}
		}
		// 缓存有，直接返回
		if (Func.isNotEmpty(currentLicense)) {
			return currentLicense;
		}

		// 当前缓存中没有，读取数据库并写入缓存
		List<CurrentAuthInfo> list = getCurrentAuthInfoService().list(Wrappers.<CurrentAuthInfo>lambdaQuery().eq(CurrentAuthInfo::getStatus, 1));
		// 判断数据库是否有有效授权
		if (Func.isEmpty(list) || list.size() > 1) {
			return "";
		}
		// 解析授权，并写入缓存
		try {
			currentLicense = decryptLicense(list.get(0).getEncryptLic(), list.get(0).getSecretType(), list.get(0).getPublicKey());
			// 检查授权状态
			getCurrentAuthInfoService().checkAuthAvailable(JsonUtil.parse(currentLicense, BaseLicenseVO.class), list.get(0).getId());

		} catch (Exception e) {
		}
		if (Func.isEmpty(currentLicense)) {
			throw new ServiceException("非法授权！");
		}

		// 重新解析授权后，再次获取
		// 加密重新存储
		String licenseEncrypt = LicenseEncrypt.licenseEncrypt(currentLicense, LICENSE_CACHE_EX);
		getBladeRedis().setEx(LICENSE_CACHE_KEY_JSON_STR, licenseEncrypt, LICENSE_CACHE_EX);
		return currentLicense;

	}


	/**
	 * 客户请求远程鉴权
	 *
	 * @param licenseId
	 * @param remoteUrl
	 * @param secretType
	 * @param serverPublicKey
	 * @param licStr
	 * @return
	 * @throws Exception
	 */
	public static boolean remoteCheckLicense(String licenseId, String remoteUrl, Integer secretType, String serverPublicKey, String licStr) throws Exception {
		CollectTradeAmountVO tradeStats = loadCurrentTradeStats();
		BigDecimal tradeAmount = (tradeStats != null && tradeStats.getTradeAmount() != null)
			? tradeStats.getTradeAmount() : BigDecimal.ZERO;
		Integer tradeCount = (tradeStats != null && tradeStats.getTradeCount() != null)
			? tradeStats.getTradeCount() : 0;
		return remoteCheckLicense(licenseId, remoteUrl, secretType, serverPublicKey, licStr, tradeAmount, tradeCount);
	}

	/**
	 * 客户请求远程鉴权（携带统计交易额与交易次数）
	 */
	public static boolean remoteCheckLicense(String licenseId, String remoteUrl, Integer secretType,
			String serverPublicKey, String licStr, BigDecimal tradeAmount, Integer tradeCount) throws Exception {
		if (!isLicenseEnabled()) {
			log.debug("License remote check skipped because vts.license.enabled=false.");
			return true;
		}
		String timestamp = String.valueOf(System.currentTimeMillis());
		String nonce = Func.randomUUID();
		RemoteCheckRequest checkRequest = buildRemoteCheckRequest(
			licenseId, secretType, serverPublicKey, licStr, tradeAmount, tradeCount, timestamp, nonce);

		// post服务器公钥加密报文信息，最后发送消息体， licenseID+非对称密文
		Map<String, String> headers = new HashMap<>();
		headers.put("nonce", nonce);
		headers.put("timestamp", timestamp);
		R result = JsonUtil.parse(HttpRequest.post(remoteUrl).addHeader(headers).multipartFormBuilder().addMap(checkRequest.requestParams).execute().asString(), R.class);
		if (result == null || !result.isSuccess() || result.getData() == null) {
			return false;
		}
		// 根据不同加密类型做解密
		if (secretType != null && secretType == SecretType.SM2.getType()) {
			return Func.toBoolean(SM4Utils.decryptFormBase64ToString(checkRequest.symmetryKey, checkRequest.symmetryKey, result.getData().toString()), false);
		} else {
			return Func.toBoolean(AesUtil.decryptFormBase64ToString(result.getData().toString(), checkRequest.symmetryKey), false);
		}
	}

	/**
	 * 构造包含交易额信息的远程校验加密报文
	 */
	public static RemoteCheckRequest buildRemoteCheckRequest(String licenseId, Integer secretType,
			String serverPublicKey, String licStr, BigDecimal tradeAmount, Integer tradeCount,
			String timestamp, String nonce) throws Exception {
		// 生成自有的非对称密钥对（私钥签名、公钥验签）
		Map<String, String> asymmetricKey = new HashMap<>();
		if (secretType != null && secretType == SecretType.RSA.getType()) {
			asymmetricKey = RSAUtil.genKeyPair0();
		} else if (secretType != null && secretType == SecretType.SM2.getType()) {
			asymmetricKey = SM2Utils.genKeyPair0();
		} else {
			asymmetricKey.put(PUBLIC_KEY, DEFAULT_RSA_PUBLIC_KEY);
			asymmetricKey.put(PRIVATE_KEY, DEFAULT_RSA_PRIVATE_KEY);
		}

		String enrichedLicStr = enrichLicPayloadWithTradeAmount(licStr, tradeAmount, tradeCount);

		Map<String, Object> requestParams = new HashMap<>();
		requestParams.put("licenseId", licenseId);
		// 设置客户端公钥（方便服务端验证签名）
		requestParams.put("clientPublicKey", asymmetricKey.get(PUBLIC_KEY));

		String symmetryKey = StringUtil.randomUUID();
		// 通过服务器公钥对参数做加密
		if (secretType != null && secretType == SecretType.SM2.getType()) {
			// 对称加密，lic内容
			String encryptLic = SM4Utils.encryptToBase64(symmetryKey, symmetryKey, enrichedLicStr);
			requestParams.put("encryptLic", encryptLic);
			requestParams.put("sign", SignUtil.genSign(timestamp, nonce, symmetryKey, secretType, asymmetricKey.get(PRIVATE_KEY), encryptLic));
			requestParams.put("encryptSymmetryKey", SM2Utils.encrypt(serverPublicKey, symmetryKey));
		} else {
			// 对称加密，lic内容
			String encryptLic = AesUtil.encryptToBase64(enrichedLicStr, symmetryKey);
			requestParams.put("encryptLic", encryptLic);
			requestParams.put("sign", SignUtil.genSign(timestamp, nonce, symmetryKey, secretType, asymmetricKey.get(PRIVATE_KEY), encryptLic));
			requestParams.put("encryptSymmetryKey", RSAUtil.encrypt(serverPublicKey, symmetryKey));
		}
		return new RemoteCheckRequest(requestParams, symmetryKey);
	}

	/**
	 * 在 License 明文 JSON 中注入交易额与交易次数信息
	 */
	public static String enrichLicPayloadWithTradeAmount(String licStr, BigDecimal tradeAmount, Integer tradeCount) {
		Map<String, Object> rawMap = JsonUtil.readMap(Func.toStr(licStr, "{}"), String.class, Object.class);
		Map<String, Object> licMap = rawMap != null ? new LinkedHashMap<>(rawMap) : new LinkedHashMap<>();
		BigDecimal normalizedAmount = tradeAmount != null ? tradeAmount : BigDecimal.ZERO;
		licMap.put("tradeAmount", normalizedAmount.toPlainString());
		if (tradeCount != null) {
			licMap.put("tradeCount", String.valueOf(tradeCount));
		}
		return JsonUtil.toJson(licMap);
	}

	private static CollectTradeAmountVO loadCurrentTradeStats() {
		try {
			ApplicationContext context = SpringUtil.getContext();
			if (context == null) {
				return null;
			}
			ITradeAmountRecordsService tradeAmountRecordsService = context.getBean(ITradeAmountRecordsService.class);
			return tradeAmountRecordsService.countTradeCountOrAmount();
		} catch (Exception e) {
			log.debug("Unable to resolve current trade amount stats from Spring context: {}", e.getMessage());
			return null;
		}
	}

	/**
	 * 远程校验请求封装
	 */
	public static final class RemoteCheckRequest {
		private final Map<String, Object> requestParams;
		private final String symmetryKey;

		public RemoteCheckRequest(Map<String, Object> requestParams, String symmetryKey) {
			this.requestParams = requestParams;
			this.symmetryKey = symmetryKey;
		}

		public Map<String, Object> getRequestParams() {
			return requestParams;
		}

		public String getSymmetryKey() {
			return symmetryKey;
		}
	}

}
