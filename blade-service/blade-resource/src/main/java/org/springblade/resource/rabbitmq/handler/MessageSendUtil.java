package org.springblade.resource.rabbitmq.handler;

import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springblade.resource.vo.TemplateSmsVO;

import java.io.IOException;
import java.util.TreeMap;

public class MessageSendUtil {
	public static final String TIMESTAMP = "https://api-v4.mysubmail.com/service/timestamp";
	private static final String URL = "https://api-v4.mysubmail.com/sms/send";
	public static final String TYPE_MD5 = "md5";
	public static final String TYPE_SHA1 = "sha1";
	public static final String appid = "108123";

	public static final String  appkey = "f46b6e77450a084a59bb3d662929107d";

	public static final String sign_type = "md5";
	public static final String sign_version = "2";

	public static void send(TemplateSmsVO templateSmsVO) {
		TreeMap<String, String> requestData = new TreeMap<String, String>();
		JSONObject paramJson = JSONObject.parseObject(templateSmsVO.getTemplateParam());
		String to = paramJson.getString("phone");
		String content = "【星维鲁】您好，你的验证码是"+paramJson.getString("code");
		//组合请求数据
		requestData.put("appid", appid);
		requestData.put("to", to);
		if (sign_type.equals(TYPE_MD5) || sign_type.equals(TYPE_SHA1)) {
			String timestamp = getTimestamp();
			requestData.put("timestamp", timestamp);
			requestData.put("sign_type", sign_type);
			requestData.put("sign_version", sign_version);
			String signStr = appid + appkey + RequestEncoder.formatRequest(requestData) + appid + appkey;
			System.out.println(signStr);
			requestData.put("signature", RequestEncoder.encode(sign_type, signStr));
		} else {
			requestData.put("signature", appkey);
		}
		requestData.put("content", content);
		//post请求
		HttpPost httpPost = new HttpPost(URL);
		httpPost.setHeader("Accept", "application/json");
		httpPost.setHeader("Content-Type", "application/json");
		StringEntity entity = new StringEntity(JSONObject.toJSONString(requestData), "UTF-8");
		httpPost.setEntity(entity);
		try {
			CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build();
			HttpResponse response = closeableHttpClient.execute(httpPost);
			HttpEntity httpEntity = response.getEntity();
			if (httpEntity != null) {
				String jsonStr = EntityUtils.toString(httpEntity, "UTF-8");
			}
		} catch (ClientProtocolException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	//获取时间戳
	private static String getTimestamp() {
		CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build();
		HttpGet httpget = new HttpGet(TIMESTAMP);
		try {
			HttpResponse response = closeableHttpClient.execute(httpget);
			HttpEntity httpEntity = response.getEntity();
			String jsonStr = EntityUtils.toString(httpEntity, "UTF-8");
			if (jsonStr != null) {
				JSONObject json = JSONObject.parseObject(jsonStr);
				return json.getString("timestamp");
			}
		} catch (ClientProtocolException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return null;
	}

}
