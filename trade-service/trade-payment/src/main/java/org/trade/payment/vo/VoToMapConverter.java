package org.trade.payment.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class VoToMapConverter {

	public <T> Map<String, Object> convertToMap(T vo) {
		// 创建一个局部的 ObjectMapper 实例
		ObjectMapper localMapper = new ObjectMapper();
		// 设置只序列化非空字段
		localMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
		try {
			return localMapper.convertValue(vo, Map.class);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
