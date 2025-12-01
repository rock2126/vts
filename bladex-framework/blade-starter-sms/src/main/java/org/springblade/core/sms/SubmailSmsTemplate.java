/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.core.sms;

import com.github.qcloudsms.SmsMultiSenderResult;
import com.github.qcloudsms.SubmailSmsMultiSender;
import com.github.qcloudsms.httpclient.HTTPException;
import com.yunpian.sdk.constant.Code;
import lombok.AllArgsConstructor;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.sms.model.SmsCode;
import org.springblade.core.sms.model.SmsData;
import org.springblade.core.sms.model.SmsResponse;
import org.springblade.core.sms.props.SmsProperties;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.PlaceholderUtil;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;

import java.io.IOException;
import java.time.Duration;
import java.util.Collection;
import java.util.TreeMap;
import com.alibaba.fastjson.JSONObject;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
public class SubmailSmsTemplate implements SmsTemplate {

	private final SmsProperties smsProperties;
	private final BladeRedis bladeRedis;

	public static final String TIMESTAMP = "https://api-v4.mysubmail.com/service/timestamp";
	private static final String URL = "https://api-v4.mysubmail.com/sms/send";
	public static final String TYPE_MD5 = "md5";
	public static final String TYPE_SHA1 = "sha1";

	private final SubmailSmsMultiSender smsSender;





	@Override
	public SmsResponse sendMessage(SmsData smsData, Collection<String> phones) {
		return sendMessage(null, smsData, phones);
	}

	@Override
	public SmsResponse sendMessage(String nationCode, SmsData smsData, Collection<String> phones) {
		try {
			Collection<String> values = smsData.getParams().values();
			String[] params = StringUtil.toStringArray(values);
			SmsMultiSenderResult senderResult = this.smsSender.sendWithParam(nationCode, StringUtil.toStringArray(phones), Func.toInt(this.smsProperties.getTemplateId()), params, this.smsProperties.getSignName(), "", "");
			return new SmsResponse(senderResult.result == 0, senderResult.result, senderResult.toString());
		} catch (IOException | HTTPException var7) {
			var7.printStackTrace();
			return new SmsResponse(Boolean.FALSE, HttpStatus.INTERNAL_SERVER_ERROR.value(), var7.getMessage());
		}
	}

	@Override
	public SmsCode sendValidate(SmsData smsData, String phone) {
		SmsCode smsCode = new SmsCode();
		boolean temp = sendSingle(smsData, phone);
		if (temp && StringUtil.isNotBlank(smsData.getKey())) {
			String id = StringUtil.randomUUID();
			String value = smsData.getParams().get(smsData.getKey());
			bladeRedis.setEx(cacheKey(phone, id), value, Duration.ofMinutes(30));
			smsCode.setId(id).setValue(value);
		} else {
			smsCode.setSuccess(Boolean.FALSE);
		}
		return smsCode;
	}

	@Override
	public boolean validateMessage(SmsCode smsCode) {
		String id = smsCode.getId();
		String value = smsCode.getValue();
		String phone = smsCode.getPhone();
		String cache = bladeRedis.get(cacheKey(phone, id));
		if (StringUtil.isNotBlank(value) && StringUtil.equalsIgnoreCase(cache, value)) {
			bladeRedis.del(cacheKey(phone, id));
			return true;
		}
		return false;
	}


}
