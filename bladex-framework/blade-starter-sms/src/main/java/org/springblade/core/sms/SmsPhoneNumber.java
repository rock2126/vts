package org.springblade.core.sms;

public final class SmsPhoneNumber {
	private SmsPhoneNumber() {}

	/** Explicit international numbers take precedence over a separate dialing code. */
	public static String international(String nationCode, String phone) {
		String number = phone == null ? "" : phone.trim();
		if (number.startsWith("00")) {
			number = "+" + number.substring(2);
		} else if (!number.startsWith("+")) {
			String prefix = nationCode == null ? "" : nationCode.trim().replaceFirst("^(?:\\+|00)", "");
			if (!prefix.matches("[1-9][0-9]{0,2}")) {
				throw new IllegalArgumentException("An international phone number or dialing code is required");
			}
			number = "+" + prefix + number;
		}
		if (!number.matches("\\+[1-9][0-9]{1,14}")) {
			throw new IllegalArgumentException("Invalid international phone number");
		}
		return number;
	}
}
