package org.springblade.plugin.email.builder;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.builder.receive.ExchangeReceiverBuilder;
import org.springblade.plugin.email.builder.receive.ImapReceiverBuilder;
import org.springblade.plugin.email.builder.receive.Pop3ReceiverBuilder;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.entity.EmailPlatFrom;
import org.springblade.plugin.email.enums.EnableStatusEnum;
import org.springblade.plugin.email.enums.ReceiveTypeEnum;
import org.springblade.plugin.email.props.CloudflareSmtpProperties;
import org.springblade.plugin.email.service.*;
import org.springblade.plugin.email.service.impl.SMTPSenderServiceImpl;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 接收服务构建类
 * @author Ricky
 * @since 2021/5/18 14:52
 */
public class MailBuilder {

	public static final String MAIL_USER_CONFIG = "config:user:";
	public static final String MAIL_ID_CONFIG = "config:id:";
	public static final String MAIL_CONFIG_PLAT = "config:platFrom:";

	private static final String SMTP = "smtp";
	private static final String SMTPS = "smtps";
	private final IEmailConfigService configService;
	private final IEmailPlatFromService platFromService;
	private final CloudflareSmtpProperties cloudflareSmtpProperties;

	public MailBuilder(IEmailConfigService configService, IEmailPlatFromService platFromService,
		CloudflareSmtpProperties cloudflareSmtpProperties){
		this.configService = configService;
		this.platFromService = platFromService;
		this.cloudflareSmtpProperties = cloudflareSmtpProperties;
	}

	/**
	 * 用户邮箱服务器配置缓存池
	 */
	private final Map<Long, EmailConfig> emailConfigPool = new ConcurrentHashMap<>();

	/**
	 * 发送服务配置缓存池
	 */
	private final Map<Long, ISenderService> mailSenderPool = new ConcurrentHashMap<>();

	/**
	 * 接收服务配置缓存池
	 */
	private final Map<Long, IReceiverService> mailRecServicePool = new ConcurrentHashMap<>();


	/**
	 * 平台邮箱服务器配置缓存池
	 */
	private final Map<String, EmailPlatFrom> platFromPool = new ConcurrentHashMap<>();

	/**
	 * 平台发送服务配置缓存池
	 */
	private final Map<String, ISenderService> platFromSenderPool = new ConcurrentHashMap<>();
	private volatile ISenderService cloudflareSenderService;

	public boolean isCloudflareConfigured() {
		return cloudflareSmtpProperties.isConfigured();
	}

	public ISenderService getSenderServiceByTenantId(String tenantId){
		ISenderService cloudflareSender = getCloudflareSenderService();
		if (cloudflareSender != null) {
			return cloudflareSender;
		}
		EmailPlatFrom platFrom = getPlatFrom(tenantId);
		EmailPlatFrom platFromCache = platFromPool.get(tenantId);
		ISenderService senderService = platFromSenderPool.get(tenantId);

		// 若为空或者不一致，则重新加载
		if (Func.hasEmpty(platFromCache, senderService) || !platFrom.getId().equals(platFromCache.getId())
			|| !platFrom.getUserName().equals(platFromCache.getUserName()) ) {
			synchronized (MailBuilder.class) {
				senderService = platFromSenderPool.get(tenantId);
				if (Func.hasEmpty(platFromCache, senderService) || !platFrom.getId().equals(platFromCache.getId())
					|| !platFrom.getUserName().equals(platFromCache.getUserName())) {
					JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
					String from = applySenderProperties(platFrom, javaMailSender);
					senderService = new SMTPSenderServiceImpl(javaMailSender, from);
					platFromSenderPool.put(tenantId, senderService);
					platFromPool.put(tenantId, platFrom);
				}
			}
		}
		return senderService;
	}


	public ISenderService getSenderService() {
		ISenderService cloudflareSender = getCloudflareSenderService();
		if (cloudflareSender != null) {
			return cloudflareSender;
		}
		Long userId = AuthUtil.getUserId();
		String tenantId = AuthUtil.getTenantId();
		EmailConfig mailConfig = getUserConfig(tenantId, userId);
		return getSenderService(mailConfig, Boolean.FALSE);
	}

	public ISenderService getSenderService(Long cofMailId){
		ISenderService cloudflareSender = getCloudflareSenderService();
		if (cloudflareSender != null) {
			return cloudflareSender;
		}
		EmailConfig mailConfig = getUserConfig(cofMailId);
		return getSenderService(mailConfig, Boolean.FALSE);
	}

	public ISenderService getSenderService(EmailConfig mailConfig, boolean platFrom) {
		ISenderService cloudflareSender = getCloudflareSenderService();
		if (cloudflareSender != null) {
			return cloudflareSender;
		}
		Long userId = mailConfig.getCreateUser();
		EmailConfig mailConfigCache = emailConfigPool.get(userId);
		ISenderService senderService = mailSenderPool.get(userId);

		// 若为空或者不一致，则重新加载
		if (Func.hasEmpty(mailConfigCache, senderService) || !mailConfig.getId().equals(mailConfigCache.getId())
			|| !mailConfig.getUserName().equals(mailConfigCache.getUserName()) ) {
			synchronized (MailBuilder.class) {
				senderService = mailSenderPool.get(userId);
				if (Func.hasEmpty(mailConfigCache, senderService) || !mailConfig.getId().equals(mailConfigCache.getId())
					|| !mailConfig.getUserName().equals(mailConfigCache.getUserName())) {
					JavaMailSenderImpl javaMailSender = new JavaMailSenderImpl();
					String from = applySenderProperties(mailConfig, javaMailSender);
					senderService = new SMTPSenderServiceImpl(javaMailSender, from);
					mailSenderPool.put(userId, senderService);
					emailConfigPool.put(userId, mailConfig);
				}
			}
		}
		return senderService;
	}

	private ISenderService getCloudflareSenderService() {
		if (!cloudflareSmtpProperties.isConfigured()) {
			return null;
		}
		if (cloudflareSenderService == null) {
			synchronized (this) {
				if (cloudflareSenderService == null) {
					JavaMailSenderImpl sender = new JavaMailSenderImpl();
					applyCloudflareProperties(sender);
					cloudflareSenderService = new SMTPSenderServiceImpl(sender, cloudflareSmtpProperties.getFrom());
				}
			}
		}
		return cloudflareSenderService;
	}

	private String applySenderProperties(EmailPlatFrom platFrom, JavaMailSenderImpl sender) {
		if (cloudflareSmtpProperties.isConfigured()) {
			applyCloudflareProperties(sender);
			return cloudflareSmtpProperties.getFrom();
		}
		applyProperties(platFrom, sender);
		return platFrom.getUserName();
	}

	private String applySenderProperties(EmailConfig mailConfig, JavaMailSenderImpl sender) {
		if (cloudflareSmtpProperties.isConfigured()) {
			applyCloudflareProperties(sender);
			return cloudflareSmtpProperties.getFrom();
		}
		applyProperties(mailConfig, sender);
		return mailConfig.getUserName();
	}

	private void applyCloudflareProperties(JavaMailSenderImpl sender) {
		sender.setHost(cloudflareSmtpProperties.getSmtpHost());
		sender.setPort(cloudflareSmtpProperties.getSmtpPort());
		sender.setUsername(cloudflareSmtpProperties.getUsername());
		sender.setPassword(cloudflareSmtpProperties.getEffectiveToken());
		sender.setDefaultEncoding(BladeConstant.UTF_8);
		Properties properties = new Properties();
		properties.setProperty("mail.smtp.auth", "true");
		properties.setProperty("mail.smtps.auth", "true");
		properties.setProperty("mail.smtp.ssl.enable", "true");
		properties.setProperty("mail.smtps.ssl.enable", "true");
		properties.setProperty("mail.smtp.connectiontimeout", "5000");
		properties.setProperty("mail.smtp.timeout", "15000");
		properties.setProperty("mail.smtp.writetimeout", "15000");
		sender.setJavaMailProperties(properties);
		sender.setProtocol(SMTPS);
	}

	private void applyProperties(EmailPlatFrom platFrom, JavaMailSenderImpl sender) {
		sender.setHost(platFrom.getHost());
		sender.setPort(platFrom.getPort());
		sender.setUsername(platFrom.getUserName());
		sender.setPassword(platFrom.getPassword());
		sender.setDefaultEncoding(BladeConstant.UTF_8);
		Properties properties = new Properties();
		properties.setProperty("mail.smtp.timeout", platFrom.getTimeout());//超时
		sender.setJavaMailProperties(properties);
		sender.setProtocol(Func.equals(platFrom.getEnableSsl(), EnableStatusEnum.ENABLE.getNum())? SMTPS : SMTP);
	}

	private void applyProperties(EmailConfig mailConfig, JavaMailSenderImpl sender) {
		sender.setHost(mailConfig.getSmtpHost());
		sender.setPort(mailConfig.getSmtpPort());
		sender.setUsername(mailConfig.getUserName());
		sender.setPassword(mailConfig.getPassword());
		sender.setDefaultEncoding(BladeConstant.UTF_8);
		Properties properties = new Properties();
		properties.setProperty("mail.smtp.timeout", mailConfig.getTimeout());//超时
		sender.setJavaMailProperties(properties);
		sender.setProtocol(Func.equals(mailConfig.getSmtpSsl(), EnableStatusEnum.ENABLE.getNum())? SMTPS : SMTP);
	}

	public IReceiverService getReceiveService(){
		Long userId = AuthUtil.getUserId();
		String tenantId = AuthUtil.getTenantId();
		EmailConfig mailConfig = getUserConfig(tenantId, userId);
		return getReceiveService(mailConfig);
	}

	public IReceiverService getReceiveService(EmailConfig mailConfig){
		Long userId = mailConfig.getCreateUser();
		EmailConfig mailConfigCache = emailConfigPool.get(userId);
		IReceiverService receiveService = mailRecServicePool.get(userId);
		// 若为空或者不一致，则重新加载
		if (Func.hasEmpty(mailConfigCache, receiveService) || !mailConfig.getId().equals(mailConfigCache.getId())
			|| !mailConfig.getUserName().equals(mailConfigCache.getUserName())) {
			synchronized (MailBuilder.class) {
				receiveService = mailRecServicePool.get(userId);
				if (Func.hasEmpty(mailConfigCache, receiveService) || !mailConfig.getId().equals(mailConfigCache.getId())
					|| !mailConfig.getUserName().equals(mailConfigCache.getUserName())) {
					if (mailConfig.getReceiveType() == ReceiveTypeEnum.IMAP.getType()){
						receiveService = ImapReceiverBuilder.build(mailConfig);
					} else if (mailConfig.getReceiveType() == ReceiveTypeEnum.POP3.getType()){
						receiveService = Pop3ReceiverBuilder.build(mailConfig);
					}else if (mailConfig.getReceiveType() == ReceiveTypeEnum.EXCHANGE.getType()){
						receiveService = ExchangeReceiverBuilder.build(mailConfig);
					}
					emailConfigPool.put(userId, mailConfig);
					mailRecServicePool.put(userId, receiveService);
				}
			}
		}
		return receiveService;
	}

	public EmailConfig getUserConfig(){
		return getUserConfig(AuthUtil.getTenantId(), AuthUtil.getUserId());
	}

	public EmailConfig getUserConfig(String tenantId, Long userId){
		LambdaQueryWrapper<EmailConfig> lqw = Wrappers.<EmailConfig>query().lambda().eq(EmailConfig::getCreateUser, userId)
			.eq(EmailConfig::getTenantId, tenantId).eq(EmailConfig::getStatus, EnableStatusEnum.ENABLE.getNum());
		// 根据用户Id获取邮件配置信息
		EmailConfig emailConfig = CacheUtil.get(EMAIL_CACHE, MAIL_USER_CONFIG, userId, () -> configService.getOne(lqw));
		if (emailConfig == null || emailConfig.getId() == null) {
			throw new ServiceException("未获取到对应用户的邮箱配置，请自行配置并启用");
		} else {
			return emailConfig;
		}
	}

	public EmailConfig getUserConfig(Long cofMailId){
		// 根据用户Id获取邮件配置信息
		EmailConfig emailConfig = CacheUtil.get(EMAIL_CACHE, MAIL_ID_CONFIG, cofMailId, () -> configService.getById(cofMailId));
		if (emailConfig == null || emailConfig.getId() == null) {
			throw new ServiceException("未获取到对应用户的邮箱配置，请自行配置并启用");
		} else {
			return emailConfig;
		}
	}


	public EmailPlatFrom getPlatFrom(String tenantId){
		// 根据租户Id获取平台发件人配置信息
		EmailPlatFrom emailPlatFrom = CacheUtil.get(EMAIL_CACHE, MAIL_CONFIG_PLAT, tenantId, () -> platFromService.getPlatFromByTenantId(tenantId));
		if (emailPlatFrom == null || emailPlatFrom.getId() == null) {
			throw new ServiceException("未获取到对应用户的邮箱配置，请自行配置并启用");
		} else {
			return emailPlatFrom;
		}
	}
}
