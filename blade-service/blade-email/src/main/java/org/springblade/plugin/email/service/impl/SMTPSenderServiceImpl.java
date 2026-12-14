package org.springblade.plugin.email.service.impl;

import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.cache.EmailCache;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.model.ComAttach;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.model.StrategyRequest;
import org.springblade.plugin.email.service.ISenderService;
import org.springblade.plugin.email.utils.MailUtils;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.web.multipart.MultipartFile;

import jakarta.activation.DataSource;
import jakarta.activation.URLDataSource;
import jakarta.mail.internet.MimeMessage;
import java.net.URL;

/**
 * SMTP邮件发送服务 实现类
 * @author Ricky
 * @since 2021/5/11 10:16
 */
public class SMTPSenderServiceImpl implements ISenderService {

	private final JavaMailSenderImpl javaMailSender;
	private final String fromAddress;

	public SMTPSenderServiceImpl(JavaMailSenderImpl javaMailSender) {
		this(javaMailSender, javaMailSender.getUsername());
	}

	public SMTPSenderServiceImpl(JavaMailSenderImpl javaMailSender, String fromAddress) {
		this.javaMailSender = javaMailSender;
		this.fromAddress = fromAddress;
	}

	@Override
	public boolean sendMail(MailRequest mailRequest) {
		MailUtils.checkEmail(mailRequest);
		return sent(mailRequest);
	}

	@Override
	public boolean sendEmailByStrategy(StrategyRequest strategyRequest) {
		MailUtils.validateStrategyParam(strategyRequest);

		// 获取发送策略信息
		EmailStrategy strategy = EmailCache.getStrategy(strategyRequest.getTenantId(), strategyRequest.getCode());
		if(Func.isEmpty(strategy)){
			throw new ServiceException("策略配置不存在");
		}

		MailRequest mailRequest = MailRequest.builder().subject(strategy.getSubject())
			.to(MailUtils.processUser(strategy.getToId()))
			.cc(MailUtils.processUser(strategy.getCcId()))
			.htmlContent(MailUtils.processContent(strategy.getTemplateId().toString(), strategyRequest))
			.attaches(strategyRequest.getAttaches())
			.multipartFiles(strategyRequest.getMultipartFiles()).build();

		return sent(mailRequest);
	}

	/**
	 * 发送件
	 */
	private boolean sent(MailRequest mailRequest) {
		System.setProperty("mail.mime.splitlongparameters", "false");//设置附件名过长显示乱码问题
		try {
			MimeMessage mimeMessage = javaMailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, Boolean.TRUE);
			helper.setFrom(MailUtils.processAddress(fromAddress));

			helper.setTo(MailUtils.processToCcBccName(mailRequest.getTo()));

			if (Func.isNotEmpty(mailRequest.getCc())){
				helper.setCc(MailUtils.processToCcBccName(mailRequest.getCc()));
			}
			if (Func.isNotEmpty(mailRequest.getBcc())){
				helper.setBcc(MailUtils.processToCcBccName(mailRequest.getBcc()));
			}
			helper.setSubject(mailRequest.getSubject());

			if (Func.isNotEmpty(mailRequest.getTextContent())){
				helper.setText(mailRequest.getTextContent());
			}

			if (Func.isNotEmpty(mailRequest.getHtmlContent())){
				helper.setText(mailRequest.getHtmlContent(), Boolean.TRUE);
			}

			if (Func.isNotEmpty(mailRequest.getMultipartFiles())){
				for (MultipartFile multipartFile : mailRequest.getMultipartFiles()) {
					helper.addAttachment(multipartFile.getName(),multipartFile.getResource());
				}
			}
			if (Func.isNotEmpty(mailRequest.getAttaches())){
				for (ComAttach attach : mailRequest.getAttaches()) {
					URL url = new URL(attach.getValue());
					DataSource dataSource = new URLDataSource(url);
					helper.addAttachment(attach.getLabel(),dataSource);
				}
			}
			javaMailSender.send(mimeMessage);
		}catch (Exception e){
			e.printStackTrace();
			throw new ServiceException(StringUtil.format("邮件发送失败，异常信息为：[{}]", e.getMessage()));
		}
		return true;
	}
}
