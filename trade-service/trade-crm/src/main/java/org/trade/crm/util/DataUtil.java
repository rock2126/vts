package org.trade.crm.util;

import java.util.regex.Pattern;

public class DataUtil {

	// 定义正则表达式
	private static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
	private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

	// 定义正则表达式
	private static final String PHONE_REGEX = "^\\+?[1-9]\\d{1,14}$";
	private static final Pattern PHONE_PATTERN = Pattern.compile(PHONE_REGEX);

	public static boolean isValidEmail(String email) {
		if (email == null || email.isEmpty()) {
			return false;
		}
		return EMAIL_PATTERN.matcher(email).matches();
	}





	public static boolean isValidPhoneNumber(String phoneNumber) {
		if (phoneNumber == null || phoneNumber.isEmpty()) {
			return false;
		}
		return PHONE_PATTERN.matcher(phoneNumber).matches();
	}
}
