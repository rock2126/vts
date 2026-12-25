package org.trade.crm.util;

import cn.hutool.core.codec.Base32;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import static org.junit.jupiter.api.Assertions.*;

class GoogleAuthenticatorUtilsTest {

	@Test
	void generateSecretKeyProducesDistinctBase32Secrets() {
		String s1 = GoogleAuthenticatorUtils.generateSecretKey();
		String s2 = GoogleAuthenticatorUtils.generateSecretKey();
		assertNotNull(s1);
		assertNotNull(s2);
		assertEquals(16, s1.length());
		assertNotEquals(s1, s2, "Secret keys must use a fresh CSPRNG seed, never a fixed seed");
	}

	@Test
	void qrBarcodeUrlIncludesBayGoldIssuerAndEncodedAccount() {
		String url = GoogleAuthenticatorUtils.getQRBarcodeURL(GoogleAuthenticatorUtils.MANGE_FORMAT, "admin@baygold.com", "JBSWY3DPEHPK3PXP");
		assertTrue(url.startsWith("otpauth://totp/BayGold:"));
		assertTrue(url.contains("secret=JBSWY3DPEHPK3PXP"));
		assertTrue(url.contains("issuer=BayGold"));
	}

	@Test
	void authcodeValidatesCurrentTotpAndRejectsMalformedInputs() throws Exception {
		String secret = GoogleAuthenticatorUtils.generateSecretKey();
		String validCode = computeTotp(secret, System.currentTimeMillis() / 1000L / 30L);

		assertTrue(GoogleAuthenticatorUtils.authcode(validCode, secret));
		assertFalse(GoogleAuthenticatorUtils.authcode("", secret));
		assertFalse(GoogleAuthenticatorUtils.authcode(null, secret));
		assertFalse(GoogleAuthenticatorUtils.authcode("abcdef", secret));
		assertFalse(GoogleAuthenticatorUtils.authcode("12345", secret));
		assertFalse(GoogleAuthenticatorUtils.authcode(validCode, null));
		assertFalse(GoogleAuthenticatorUtils.authcode(validCode, ""));
	}

	private String computeTotp(String base32Secret, long timeStep) throws Exception {
		byte[] key = Base32.decode(base32Secret);
		byte[] data = new byte[8];
		long value = timeStep;
		for (int i = 8; i-- > 0; value >>>= 8) {
			data[i] = (byte) value;
		}
		Mac mac = Mac.getInstance("HmacSHA1");
		mac.init(new SecretKeySpec(key, "HmacSHA1"));
		byte[] hash = mac.doFinal(data);
		int offset = hash[hash.length - 1] & 0xF;
		long truncated = ((hash[offset] & 0x7F) << 24)
			| ((hash[offset + 1] & 0xFF) << 16)
			| ((hash[offset + 2] & 0xFF) << 8)
			| (hash[offset + 3] & 0xFF);
		return String.format("%06d", truncated % 1_000_000L);
	}
}
