package org.trade.agent.util;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

public class PhoneNumberValidator {

	public static boolean validatePhoneNumber(String phoneNumber) {
		String regex = "^(?:\\+?\\d{1,3})?[-.\\s]?\\(?[\\d]{1,4}?\\)?[-\\s.]?[\\d]{1,4}[-.\\s]?[\\d]{1,4}[-.\\s]?[\\d]{1,9}$";
		try {
			Pattern pattern = Pattern.compile(regex);
			Matcher matcher = pattern.matcher(phoneNumber);
			return matcher.matches();
		} catch (PatternSyntaxException e) {
			return true;
		}
	}

}
