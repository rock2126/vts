package org.trade.crm.util;

import cn.hutool.core.codec.Base32;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 谷歌验证器 (RFC 6238 TOTP)
 */
@Component
@Slf4j
public class GoogleAuthenticatorUtils {

	public static final int SECRET_SIZE = 10;

	public static final String ISSUER = "BayGold";

	public static final String MANGE_FORMAT = "otpauth://totp/" + ISSUER + ":%s?secret=%s&issuer=" + ISSUER;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	// 允许前后各偏移 1 个 30s 时间窗口（共 ±30s 容错）
	int window_size = 1;

	public void setWindowSize(int s) {
		if (s >= 1 && s <= 17) {
			window_size = s;
		}
	}

	/**
	 * 校验 6 位动态验证码
	 *
	 * @param codes       用户输入的 6 位数字验证码
	 * @param savedSecret Base32 密钥
	 * @return 是否验证通过
	 */
	public static Boolean authcode(String codes, String savedSecret) {
		if (codes == null || savedSecret == null || savedSecret.trim().isEmpty()) {
			return false;
		}
		String trimmed = codes.trim();
		if (!trimmed.matches("^\\d{6}$")) {
			return false;
		}
		long code = Long.parseLong(trimmed);
		long t = System.currentTimeMillis();
		GoogleAuthenticatorUtils ga = new GoogleAuthenticatorUtils();
		ga.setWindowSize(1);
		return ga.check_code(savedSecret.trim(), code, t);
	}

	/**
	 * 使用系统加密安全随机源生成 Base32 密钥
	 *
	 * @return 16 位 Base32 密钥
	 */
	public static String generateSecretKey() {
		byte[] buffer = new byte[SECRET_SIZE];
		SECURE_RANDOM.nextBytes(buffer);
		return Base32.encode(buffer);
	}

	public static String getQRBarcodeURL(String format, String client, String secret) {
		String safeClient = URLEncoder.encode(client == null ? "user" : client, StandardCharsets.UTF_8);
		return String.format(format, safeClient, secret);
	}

	/**
	 * 校验码
	 *
	 * @param secret
	 * @param code
	 * @param timeMsec
	 * @return
	 */
	public boolean check_code(String secret, long code, long timeMsec) {
		Base32 codec = new Base32();
		byte[] decodedKey = Base32.decode(secret);
		long t = (timeMsec / 1000L) / 30L;
		for (int i = -window_size; i <= window_size; ++i) {
			long hash;
			try {
				hash = verify_code(decodedKey, t + i);
			} catch (Exception e) {
				log.error("异常 Exception: ", e);
				throw new RuntimeException(e.getMessage());
			}
			if (hash == code) {
				return true;
			}
		}
		return false;
	}

	/**
	 * 验证代码
	 *
	 * @param key
	 * @param t
	 * @return
	 * @throws NoSuchAlgorithmException
	 * @throws InvalidKeyException
	 */
	private static int verify_code(byte[] key, long t) throws NoSuchAlgorithmException, InvalidKeyException {
		byte[] data = new byte[8];
		long value = t;
		for (int i = 8; i-- > 0; value >>>= 8) {
			data[i] = (byte) value;
		}
		SecretKeySpec signKey = new SecretKeySpec(key, "HmacSHA1");
		Mac mac = Mac.getInstance("HmacSHA1");
		mac.init(signKey);
		byte[] hash = mac.doFinal(data);
		int offset = hash[20 - 1] & 0xF;
		long truncatedHash = 0;
		for (int i = 0; i < 4; ++i) {
			truncatedHash <<= 8;
			truncatedHash |= (hash[offset + i] & 0xFF);
		}
		truncatedHash &= 0x7FFFFFFF;
		truncatedHash %= 1000000;
		return (int) truncatedHash;
	}

//	public static void main(String[] args) {
//		String s = GoogleAuthenticatorUtils.generateSecretKey();
////		System.out.println(s);
//		Boolean flag = GoogleAuthenticatorUtils.authcode("902688", "J6TUWLNGV4RHVMFR");
//		String qrBarcodeURL = GoogleAuthenticatorUtils.getQRBarcodeURL(GoogleAuthenticatorUtils.ACC_FORMAT,"Acceptor_admin", "110", "J6TUWLNGV4RHVMFR");
//		System.out.println(qrBarcodeURL);
//
//	}

}
