package org.trade.payment.common;


import java.security.SecureRandom;

public final class SecureRandomUtils {
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	public static SecureRandom secureRandom() {
		return SECURE_RANDOM;
	}
}
