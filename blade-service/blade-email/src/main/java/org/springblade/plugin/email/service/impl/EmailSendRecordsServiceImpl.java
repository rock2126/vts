package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.dto.EmailSendRecordAddDTO;
import org.springblade.plugin.email.dto.EmailSendRecordDTO;
import org.springblade.plugin.email.entity.EmailSendRecordsEntity;
import org.springblade.plugin.email.enums.MessageStatusEnum;
import org.springblade.plugin.email.enums.RecipientTypeEnum;
import org.springblade.plugin.email.enums.SendTimeEnum;
import org.springblade.plugin.email.mapper.EmailSendRecordsMapper;
import org.springblade.plugin.email.rabbitmq.handler.MailSendUtil;
import org.springblade.plugin.email.service.IEmailSendRecordsService;
import org.springblade.plugin.email.vo.EmailSendRecordsVO;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springblade.plugin.email.constant.KeyConstant;
import org.springframework.util.StringUtils;


@Service
public class EmailSendRecordsServiceImpl extends ServiceImpl<EmailSendRecordsMapper, EmailSendRecordsEntity> implements IEmailSendRecordsService {

	private final ExecutorService executorService = Executors.newFixedThreadPool(10); // 创建

	@Resource
	private IUserClient userClient;

	@Override
	public Boolean saveOrUpdate(EmailSendRecordAddDTO emailSendRecordAddDTO) {
		EmailSendRecordsEntity emailSendRecordsEntity = new EmailSendRecordsEntity();
		BeanUtils.copyProperties(emailSendRecordAddDTO, emailSendRecordsEntity);
		if(emailSendRecordAddDTO.getImmediateSend().equals(SendTimeEnum.IMMEDIATE)){
			emailSendRecordsEntity.setScheduledTime(new Date());
		}
		emailSendRecordsEntity.setStatus(MessageStatusEnum.SENDING);
		emailSendRecordsEntity.setCreateUser(AuthUtil.getUserId());
		emailSendRecordsEntity.setIsDeleted(0);
		return super.saveOrUpdate(emailSendRecordsEntity);
	}

	@Override
	public IPage<EmailSendRecordsVO> selectEmailSendRecordsPage(IPage<EmailSendRecordsVO> page, EmailSendRecordDTO emailSendRecordDTO) {
		List<EmailSendRecordsVO> emailSendRecordsVOList = baseMapper.selectEmailSendRecordsPage(page, emailSendRecordDTO);
		List<Long> userIdList = emailSendRecordsVOList.stream().map(EmailSendRecordsVO::getCreateUser).filter(Objects::nonNull).distinct().collect(Collectors.toList());
		if(CollectionUtils.isEmpty(userIdList)||CollectionUtils.isEmpty(emailSendRecordsVOList)){
			return new Page<>(page.getCurrent(), page.getSize(), 0);
		}
		List<User> userList = userClient.userInfoByIdList(userIdList).getData();
		Map<Long, User> userMap = userList.stream().collect(Collectors.toMap(User::getId, Function.identity()));
		emailSendRecordsVOList.forEach(emailSendRecordsVO -> {
			User user = userMap.get(emailSendRecordsVO.getCreateUser());
			if (user != null) {
				emailSendRecordsVO.setAccount(user.getAccount());
			}
		});
		return page.setRecords(emailSendRecordsVOList);
	}

	@Override
	public void sendMessage() {
		processMessageSendRecords();
	}

	@RedisLock(value = KeyConstant.PROCESS_MSG_LOCK_A)
	public void processMessageSendRecords() {
		Date currentTime = new Date();
		// 查询可以立即发送的记录
		List<EmailSendRecordsEntity> immediateSendRecords = findImmediateSendRecords(1);
		for (EmailSendRecordsEntity record : immediateSendRecords) {
			if (RecipientTypeEnum.ALL_USERS.equals(record.getRecipientType())) {
				// 所有用户群发公告
				R<List<User>> userListR = userClient.userListByType("1");
				List<User> userList = userListR.getData();
				if (!CollectionUtils.isEmpty(userList)) {
					CountDownLatch latch = new CountDownLatch(userList.size()); // 初始化计数器
					for (User user : userList) {
						executorService.submit(() -> {
							try {
								sendMessage(user, record); // 发送消息
							} finally {
								latch.countDown(); // 发送完成，计数器减一
							}
						});
					}
					try {
						latch.await(); // 等待所有发送完成
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt(); // 处理线程中断
					}
				}
			}
			// 更新指定的 record 状态
			updateRecordStatus(record);
		}
		// 查询可以定时发送的记录
		List<EmailSendRecordsEntity> scheduledSendRecords = findScheduledSendRecords(1, currentTime);
		for (EmailSendRecordsEntity record : scheduledSendRecords) {
			// 所有用户群发公告
			R<List<User>> userListR = userClient.userListByType("1");
			List<User> userList = userListR.getData();
			if (!CollectionUtils.isEmpty(userList)) {
				CountDownLatch latch = new CountDownLatch(userList.size()); // 初始化计数器
				for (User user : userList) {
					executorService.submit(() -> {
						try {
							sendMessage(user, record); // 发送消息
						} finally {
							latch.countDown(); // 发送完成，计数器减一
						}
					});
				}
				try {
					latch.await(); // 等待所有发送完成
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt(); // 处理线程中断
				}
			}
		}
	}

	private void updateRecordStatus(EmailSendRecordsEntity record) {
		record.setStatus(MessageStatusEnum.SUCCESS);
		super.saveOrUpdate(record);
	}

	private void sendMessage(User user, EmailSendRecordsEntity record) {
		TemplateEmailVO templateEmailVO=new TemplateEmailVO();
		if(StringUtils.isEmpty(user.getEmail())){
			return;
		}
		templateEmailVO.setToEmail(user.getEmail());
		MailSendUtil.sendEmail(templateEmailVO,record.getTitle());
	}

	public List<EmailSendRecordsEntity> findImmediateSendRecords(int status) {
		return baseMapper.findImmediateSendRecords(status);
	}

	public List<EmailSendRecordsEntity> findScheduledSendRecords(int status, Date currentTime) {
		return baseMapper.findScheduledSendRecords(status, currentTime);
	}

	@Override
	public boolean saveOrUpdate(EmailSendRecordsEntity entity) {
		return false;
	}


}
