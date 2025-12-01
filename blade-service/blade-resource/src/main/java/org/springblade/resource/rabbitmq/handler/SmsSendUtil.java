package org.springblade.resource.rabbitmq.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.ipi.cloud.interfaces.dto.ErrorInfo;
import com.ipi.cloud.sms.access.request.CloudSmsCore;
import com.ipi.cloud.sms.access.vo.SmsAccount;
import com.ipi.cloud.sms.access.vo.response.SmsBatchSmbitResult;
import com.ipi.cloud.sms.access.vo.response.SmsBatchSumbitResponse;
import lombok.extern.slf4j.Slf4j;
import org.springblade.resource.vo.TemplateSmsVO;

import java.io.UnsupportedEncodingException;
import java.util.HashMap;
import java.util.Map;

public class SmsSendUtil {

	public static void send(TemplateSmsVO templateSmsVO) {
		JSONObject paramJson = JSONObject.parseObject(templateSmsVO.getTemplateParam());
		String phone = paramJson.getString("phone");
		String pageResp = "";
		Map<String, String> phoneContentMap = new HashMap<>();
		phoneContentMap.put(phone, paramJson.getString("code"));
		SmsBatchSumbitResponse resp = CloudSmsCore
			.getInstance()
			.batchTemplateSms("http://interface.i314.net:6666/interface/SendMsg",
				new SmsAccount("21727172609008", "13004975694", "Yrk83696"), "1", "250116112708664", phoneContentMap);
		if (resp.isSuccess()) {
			SmsBatchSmbitResult result = resp.getBatchSmbitResult();
			pageResp = JSONObject.toJSONString(result);
		} else { // 提交返回错误
			ErrorInfo errorInfo = resp.getErrorInfo();
			pageResp = JSONObject.toJSONString(errorInfo);
		}
	}

//	public static void main(String[] args) {
//		TemplateSmsVO templateSmsVO=new TemplateSmsVO();
//		templateSmsVO.setTemplateCode("sms-validate-code");
//		templateSmsVO.setToSms("123432432");
//		templateSmsVO.setTemplateParam("{\"code\":\"984235\",\"phone\":\"17820393295\",\"nationCode\":\"86\"}");
//		send(templateSmsVO);
//	}


}
