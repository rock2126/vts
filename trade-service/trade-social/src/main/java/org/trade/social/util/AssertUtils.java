package org.trade.social.util;


import org.trade.social.exception.BizException;

public class AssertUtils {

	public static void assertTrue(boolean condition, String message) {
		if (!condition) {
			throw new BizException(0, message);
		}
	}


}

