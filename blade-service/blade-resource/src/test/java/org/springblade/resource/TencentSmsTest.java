package org.springblade.resource;

import com.alibaba.fastjson.JSONException;
import com.github.qcloudsms.SmsSingleSender;
import com.github.qcloudsms.SmsSingleSenderResult;
import com.github.qcloudsms.httpclient.HTTPException;
//import com.tencentcloudapi.common.Credential;
//import com.tencentcloudapi.common.exception.TencentCloudSDKException;
//import com.tencentcloudapi.common.profile.ClientProfile;
//import com.tencentcloudapi.common.profile.HttpProfile;
//import com.tencentcloudapi.sms.v20210111.SmsClient;
//import com.tencentcloudapi.sms.v20210111.models.SendSmsRequest;
//import com.tencentcloudapi.sms.v20210111.models.SendSmsResponse;

import java.io.IOException;

public class TencentSmsTest {

	public static void main(String[] args) {
		qcloudsms();
//		tencentcloud();
	}

	/**
	 * qcloudsms 包
	 */
	public static void qcloudsms() {
		try {
			String appid = "2400002514";
			String appkey = "ccb2dc6963830876cc37e2a508f1e0de";
			Integer templateId = 2913478;

			String[] params = {"5678", "5"};
			SmsSingleSender ssender = new SmsSingleSender(appid, appkey);
			SmsSingleSenderResult result = ssender.sendWithParam("852", "67020902",
				templateId, params, "Trade", "", "");  // 签名不能为空串
			System.out.println(result);
		} catch (HTTPException e) {
			// HTTP响应码错误
			e.printStackTrace();
		} catch (JSONException e) {
			// json解析错误
			e.printStackTrace();
		} catch (IOException e) {
			// 网络IO错误
			e.printStackTrace();
		}
	}

	/**
	 * tencentcloud-sdk-java 包
	 */
	public static void tencentcloud() {
		String appid = "2400002514";
		String appkey = "ccb2dc6963830876cc37e2a508f1e0de";
		String secretId = "IKIDtc7OkBoRF6CxgGi2CC1hGk3B9yc3JUYS";
		String secretKey = "qW2PdiayOgrrfKm6IKCuQipkT5mI8xc4";

//<!--        <dependency>-->
//<!--            <groupId>com.tencentcloudapi</groupId>-->
//<!--            <artifactId>tencentcloud-sdk-java</artifactId>-->
//<!--            <version>3.1.1000</version>-->
//<!--        </dependency>-->
//<!--        <dependency>-->
//<!--            <groupId>com.tencentcloudapi</groupId>-->
//<!--            <artifactId>tencentcloud-sdk-java-common</artifactId>-->
//<!--            <version>3.1.1000</version>-->
//<!--        </dependency>-->

//		try {
//			// 实例化一个认证对象，入参需要传入腾讯云账户 SecretId，SecretKey。
//			// 为了保护密钥安全，建议将密钥设置在环境变量中或者配置文件中，请参考凭证管理 https://github.com/TencentCloud/tencentcloud-sdk-java?tab=readme-ov-file#%E5%87%AD%E8%AF%81%E7%AE%A1%E7%90%86。
//			// 硬编码密钥到代码中有可能随代码泄露而暴露，有安全隐患，并不推荐。
//			// SecretId、SecretKey 查询: https://console.tencentcloud.com/cam/capi
//			// Credential cred = new Credential("SecretId", "SecretKey");
//			Credential cred = new Credential(secretId, secretKey);
//
//			// 实例化一个http选项，可选的，没有特殊需求可以跳过
//			HttpProfile httpProfile = new HttpProfile();
//			// 从3.0.96版本开始, 单独设置 HTTP 代理（无需要直接忽略）
//			// httpProfile.setProxyHost("真实代理ip");
//			// httpProfile.setProxyPort(真实代理端口);
//			httpProfile.setReqMethod("GET"); // get请求(默认为post请求)
//			httpProfile.setConnTimeout(10); // 请求连接超时时间，单位为秒(默认60秒)
//			httpProfile.setWriteTimeout(10);  // 设置写入超时时间，单位为秒(默认0秒)
//			httpProfile.setReadTimeout(10);  // 设置读取超时时间，单位为秒(默认0秒)
//
//			/* 指定接入地域域名，默认就近地域接入域名为 sms.tencentcloudapi.com ，也支持指定地域域名访问，例如新加坡地域的域名为 sms.ap-singapore.tencentcloudapi.com */
//			httpProfile.setEndpoint("sms.tencentcloudapi.com");
//
//			/* 非必要步骤:
//			 * 实例化一个客户端配置对象，可以指定超时时间等配置 */
//			ClientProfile clientProfile = new ClientProfile();
//			/* SDK默认用TC3-HMAC-SHA256进行签名
//			 * 非必要请不要修改这个字段 */
//			clientProfile.setSignMethod("HmacSHA256");
//			clientProfile.setHttpProfile(httpProfile);
//			/* 实例化要请求产品(以sms为例)的client对象
//			 * 第二个参数是地域信息，根据您选择的国际站地域，如您选择的是新加坡国际站，则应该填入字符串ap-singapore，地域列表可参考  https://intl.cloud.tencent.com/document/api/382/40466?lang=en#region-list */
//			SmsClient client = new SmsClient(cred, "ap-singapore",clientProfile);
//			/* 实例化一个请求对象，根据调用的接口和实际情况，可以进一步设置请求参数
//			 * 你可以直接查询SDK源码确定接口有哪些属性可以设置
//			 * 属性可能是基本类型，也可能引用了另一个数据结构
//			 * 推荐使用IDE进行开发，可以方便的跳转查阅各个接口和数据结构的文档说明 */
//			SendSmsRequest req = new SendSmsRequest();
//
//			/* 填充请求参数,这里request对象的成员变量即对应接口的入参
//			 * 你可以通过官网接口文档或跳转到request对象的定义处查看请求参数的定义
//			 * 基本类型的设置:
//			 * 帮助链接：
//			 * 短信控制台: https://console.tencentcloud.com/smsv2
//			 * sms helper: https://www.tencentcloud.com/document/product/382/3773 */
//
//			/* 短信应用ID: 短信SdkAppId在 [短信控制台] 添加应用后生成的实际SdkAppId，示例如2400006666 */
//			String sdkAppId = appid;
//			req.setSmsSdkAppId(sdkAppId);
//
//			/* 短信签名内容: 使用 UTF-8 编码，必须填写已审核通过的签名，签名信息可登录 [短信控制台] 查看 */
//			String signName = "Trade";
//			req.setSignName(signName);
//
//			/* 国际/港澳台短信 SenderId: 中国大陆地区短信填空，默认未开通，如需开通请联系 [sms helper] */
////			String senderid = "";
////			req.setSenderId(senderid);
//
//			/* 用户的 session 内容: 可以携带用户侧 ID 等上下文信息，server 会原样返回 */
////			String sessionContext = "xxx";
////			req.setSessionContext(sessionContext);
//
//			/* 短信号码扩展号: 默认未开通，如需开通请联系 [sms helper] */
////			String extendCode = "";
////			req.setExtendCode(extendCode);
//
//			/* 模板 ID: 必须填写已审核通过的模板 ID。模板ID可登录 [短信控制台] 查看 */
//			String templateId = "2913478";
//			req.setTemplateId(templateId);
//
//			/* 下发手机号码，采用 E.164 标准，+[国家或地区码][手机号]
//			 * 示例如：+60198890000， 其中前面有一个+号 ，60为国家码，198890000为手机号，最多不要超过200个手机号 */
//			String[] phoneNumberSet = {"+85267020902"};
//			req.setPhoneNumberSet(phoneNumberSet);
//
//			/* 模板参数: 若无模板参数，则设置为空 */
//			String[] templateParamSet = {"5678", "5"};
//			req.setTemplateParamSet(templateParamSet);
//
//			/* 通过 client 对象调用 SendSms 方法发起请求。注意请求方法名与请求对象是对应的
//			 * 返回的 res 是一个 SendSmsResponse 类的实例，与请求对象对应 */
//			SendSmsResponse res = client.SendSms(req);
//
//			// 输出json格式的字符串回包
//			System.out.println(SendSmsResponse.toJsonString(res));
//
//			// 也可以取出单个值，你可以通过官网接口文档或跳转到response对象的定义处查看返回字段的定义
//			System.out.println(res.getRequestId());
//		} catch (TencentCloudSDKException e) {
//			e.printStackTrace();
//		}
	}

}
