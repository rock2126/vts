package org.springblade.core.plugin.license.common.util;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.plugin.license.common.enmus.SecretType;
import org.springblade.core.tool.utils.Func;

import java.util.HashMap;
import java.util.Map;

/**
 * 签名工具类
 */
@Slf4j
public class SignUtil {

	/**
	 * 生成签名
	 *
	 * @param timeStamp  时间戳
	 * @param nonce      随机串
	 * @param secretType 自定义密钥
	 * @param privateKey 客户端私钥
	 * @param params     业务参数
	 * @return
	 * @throws Exception
	 */
	public static String genSign(String timeStamp, String nonce, String symmetryKey, Integer secretType, String privateKey, String params) throws Exception {
		Map<String, String> signParams = new HashMap<>();
		signParams.put("timeStamp", timeStamp);
		signParams.put("nonce", nonce);
		signParams.put("symmetryKey", symmetryKey);
		signParams.put("businessParams", params);

		// 根据不同加密类型做签名
		if (secretType == SecretType.SM2.getType()) {
			return SM2Utils.sign(SM2Utils.loadPrivateKeyByStr(privateKey), sortParams(signParams));
		} else {
			return RSAUtil.sign(RSAUtil.loadPrivateKeyByStr(privateKey), sortParams(signParams));
		}
	}

	public static boolean verifySign(String timeStamp, String nonce, String symmetryKey, Integer secretType, String publicKey, String params, String sign) {
		Map<String, String> signParams = new HashMap<>();
		signParams.put("timeStamp", timeStamp);
		signParams.put("nonce", nonce);
		signParams.put("symmetryKey", symmetryKey);
		signParams.put("businessParams", params);

		// 根据不同加密类型做签名
		try {
			if (secretType == SecretType.SM2.getType()) {
				return SM2Utils.verify(SM2Utils.loadPublicKeyByStr(publicKey), sortParams(signParams), sign);
			} else {
				return RSAUtil.verify(RSAUtil.loadPublicKeyByStr(publicKey), sortParams(signParams), sign);
			}
		} catch (Exception e) {
			log.error("签名验证失败，异常信息", e);
		}
		return false;
	}

	/**
	 * 参数排序
	 *
	 * @param params 业务参数
	 * @return
	 * @throws Exception
	 */
	public static String sortParams(Map<String, String> params) {
		params.remove("sign");
		// 排序并组合字符串
		StringBuffer content = new StringBuffer();
		params.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(entry -> {
			String value = entry.getValue();
			// 过滤空值
			if (Func.isNotEmpty(value)) {
				content.append(entry.getKey() + "=" + value + "&");
			}
		});
		// 截取去掉最后一位&
		content.substring(0, content.lastIndexOf("&"));
		return content.toString();
	}

}
