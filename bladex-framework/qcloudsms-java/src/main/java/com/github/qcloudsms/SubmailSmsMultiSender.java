package com.github.qcloudsms;

import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.github.qcloudsms.httpclient.*;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.TreeMap;
public class SubmailSmsMultiSender extends SmsExBase {

	public static final String TIMESTAMP = "https://api-v4.mysubmail.com/service/timestamp";
	private static final String URL = "https://api-v4.mysubmail.com/sms/send";
	public static final String TYPE_MD5 = "md5";
	public static final String TYPE_SHA1 = "sha1";

	private String url="";


	public SubmailSmsMultiSender(String appid, String appkey, String signName) {
		super(appid, appkey,signName, new DefaultHTTPClient());
	}

	public SubmailSmsMultiSender(String appid, String appkey, String signName, HTTPClient httpclient) {
		super(appid, appkey,signName, httpclient);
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

	public SmsMultiSenderResult sendWithParam(String nationCode, ArrayList<String> phoneNumbers, int templateId, ArrayList<String> params, String sign, String extend, String ext)  {

		TreeMap<String, String> requestData = new TreeMap<String, String>();
		String content = "【"+sign+"】"+sign;
		String sign_type = "md5";
		String sign_version = "2";
		//组合请求数据
		requestData.put("appid", appid);
		requestData.put("to", phoneNumbers.get(0));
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
		CloseableHttpClient closeableHttpClient = HttpClientBuilder.create().build();
		SmsMultiSenderResult senderResult=new SmsMultiSenderResult();
		try {
			HttpResponse response = closeableHttpClient.execute(httpPost);
			HttpEntity httpEntity = response.getEntity();
			if (httpEntity != null) {
				try {
					String jsonResult = EntityUtils.toString(httpEntity, "UTF-8");
					JSONObject jsonObject = JSONObject.parseObject(jsonResult);
				} catch (IOException e) {

				}
			}
		} catch (IOException e) {
		}

		return senderResult;
	}

	public SmsMultiSenderResult sendWithParam(String nationCode, String[] phoneNumbers, int templateId, String[] params, String sign, String extend, String ext) throws HTTPException, JSONException, IOException {
		return this.sendWithParam(nationCode, new ArrayList(Arrays.asList(phoneNumbers)), templateId, new ArrayList(Arrays.asList(params)), sign, extend, ext);
	}

	private ArrayList<JSONObject> toTel(String nationCode, ArrayList<String> phoneNumbers) {
		ArrayList<JSONObject> phones = new ArrayList();
		Iterator var4 = phoneNumbers.iterator();

		while(var4.hasNext()) {
			String phoneNumber = (String)var4.next();
			JSONObject phone = new JSONObject();
			phone.put("nationcode", nationCode);
			phone.put("mobile", phoneNumber);
			phones.add(phone);
		}

		return phones;
	}
}
