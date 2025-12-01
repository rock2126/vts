package org.trade.payment.common;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class ShareDataService {

	private final Map<String, Object> resultMap = new HashMap<>();

	public void putData(String key, Object value) {
		resultMap.put(key, value);
	}

	public String getDataByKey(String key) {
		return (String) resultMap.get(key);
	}
}
