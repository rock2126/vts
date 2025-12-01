package org.trade.follow.util;


import org.trade.follow.exception.BizException;

public class AssertUtils {

	public static void assertTrue(boolean condition, String message) {
		if (!condition) {
			try {
				throw new BizException(0, message);
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
		}
	}


}

