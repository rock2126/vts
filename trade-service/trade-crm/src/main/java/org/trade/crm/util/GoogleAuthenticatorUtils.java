package org.trade.crm.util;

import cn.hutool.core.codec.Base32;
import lombok.extern.slf4j.Slf4j;
import org.jasypt.contrib.org.apache.commons.codec_1_3.binary.Base64;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 谷歌验证器
 */
@Component
@Slf4j
public class GoogleAuthenticatorUtils {


	public static final int SECRET_SIZE = 10;

	// 解密
	public static final String SEED = "g8GjEvTbW5oVSV7avLBdwIHqGlUYNzKFI7izOF8GwLDVKs2m0QN7vxRs2im5MDaNCWGmcD2rvcZx";

	// 算法
	public static final String RANDOM_NUMBER_ALGORITHM = "SHA1PRNG";

	public static  final String MANGE_FORMAT = "otpauth://totp/%s?secret=%s";

	// default 3 - max 17  最多可偏移的时间
	int window_size = 1;

	public void setWindowSize(int s) {
		if (s >= 1 && s <= 17) {
			window_size = s;
		}
	}

	/**
	 * 身份验证代码
	 * @param savedSecret
	 * @param codes
	 * @return
	 */
	public static Boolean authcode(String codes,String savedSecret) {
		long code = Long.parseLong(codes);
		long t = System.currentTimeMillis();
		GoogleAuthenticatorUtils ga = new GoogleAuthenticatorUtils();
		ga.setWindowSize(1); // should give 5 * 30 seconds of grace...
		boolean r = ga.check_code(savedSecret, code, t);
		return r;
	}


	/**
	 * 生成密钥
	 *
	 * @return
	 */
	public static String generateSecretKey() {
		SecureRandom sr = null;
		try {
			sr = SecureRandom.getInstance(RANDOM_NUMBER_ALGORITHM);
			sr.setSeed(Base64.decodeBase64(SEED.getBytes()));
			byte[] buffer = sr.generateSeed(SECRET_SIZE);
			Base32 codec = new Base32();
			byte[] bEncodedKey = Base32.encode(buffer).getBytes();
			String encodedKey = new String(bEncodedKey);
			return encodedKey;
		} catch (NoSuchAlgorithmException e) {
		}
		return null;
	}


	public static String getQRBarcodeURL(String format,String client, String secret) {
		return String.format(format, client, secret);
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
