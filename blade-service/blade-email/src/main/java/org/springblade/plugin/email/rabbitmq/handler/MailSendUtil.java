package org.springblade.plugin.email.rabbitmq.handler;

import com.alibaba.csp.sentinel.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.tencentcloudapi.common.AbstractModel;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.ses.v20201002.SesClient;
import com.tencentcloudapi.ses.v20201002.models.SendEmailRequest;
import com.tencentcloudapi.ses.v20201002.models.SendEmailResponse;
import com.tencentcloudapi.ses.v20201002.models.Template;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springblade.common.constant.PlatFormConstant;
import org.springblade.common.log.ContentLog;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.plugin.email.vo.TemplateEmailVO;

import java.io.IOException;
import java.util.TreeMap;

public class MailSendUtil {
	public static void sendEmail(TemplateEmailVO templateEmailVO,String title) {
		try {
			// 1. 认证信息（请从配置文件或环境变量中获取）
			Credential cred = new Credential(System.getenv("TENCENT_SECRET_ID"), System.getenv("TENCENT_SECRET_KEY"));
			// 2. 配置HTTP选项
			HttpProfile httpProfile = new HttpProfile();
			httpProfile.setEndpoint("ses.ap-hongkong.tencentcloudapi.com");
			// 3. 配置客户端选项
			ClientProfile clientProfile = new ClientProfile();
			clientProfile.setHttpProfile(httpProfile);
			// 4. 创建SES客户端
			SesClient client = new SesClient(cred, "ap-hongkong", clientProfile);
			// 5. 构建发送请求
			SendEmailRequest req = new SendEmailRequest();
			// 设置发件人（必须是已验证的邮箱）
			req.setFromEmailAddress("mrjyg@mrjyglobal.com"); // 替换为已验证的邮箱
			// 设置收件人（单个收件人示例）
			req.setDestination(new String[]{templateEmailVO.getToEmail()}); // 替换实际收件邮箱
			// 设置邮件主题
			req.setSubject(title);
			// 使用模板发送（需先在控制台创建模板）
			Template template = new Template();
			template.setTemplateID(Long.valueOf(templateEmailVO.getTemplateCode())); // 替换为实际模板ID
			template.setTemplateData(templateEmailVO.getTemplateParam()); // 模板变量JSON
			req.setTemplate(template);
            /* 不使用模板的纯文本/HTML邮件示例
            Simple simple = new Simple();
            simple.setSubject("您的邮件主题");
            simple.setContent("邮件正文内容");
            req.setSimple(simple);
            */
			// 6. 发送邮件
			SendEmailResponse resp = client.SendEmail(req);
			// 7. 输出结果
			//log.info("邮箱发送结果={}",AbstractModel.toJsonString(resp));
		} catch (TencentCloudSDKException e) {
			//log.info("发送失败: " + e.toString());
		}
	}

}
