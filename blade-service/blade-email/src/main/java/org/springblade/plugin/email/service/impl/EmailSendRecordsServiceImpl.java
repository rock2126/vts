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
import org.springblade.plugin.email.builder.MailBuilder;
import org.springblade.plugin.email.mapper.EmailSendRecordsMapper;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.service.IEmailSendRecordsService;
import org.springblade.plugin.email.vo.EmailSendRecordsVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import jakarta.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springblade.plugin.email.constant.KeyConstant;


@Service
public class EmailSendRecordsServiceImpl extends ServiceImpl<EmailSendRecordsMapper, EmailSendRecordsEntity> implements IEmailSendRecordsService {

	private final ExecutorService executorService = Executors.newFixedThreadPool(10); // 创建

	@Resource
	private IUserClient userClient;

	@Resource
	private MailBuilder mailBuilder;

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
				updateRecordStatus(record, sendToUsers(userList, record));
			}
			else {
				updateRecordStatus(record, true);
			}
		}
		// 查询可以定时发送的记录
		List<EmailSendRecordsEntity> scheduledSendRecords = findScheduledSendRecords(1, currentTime);
		for (EmailSendRecordsEntity record : scheduledSendRecords) {
			R<List<User>> userListR = userClient.userListByType("1");
			updateRecordStatus(record, sendToUsers(userListR.getData(), record));
		}
	}

	private boolean sendToUsers(List<User> userList, EmailSendRecordsEntity record) {
		if (CollectionUtils.isEmpty(userList)) {
			return true;
		}
		AtomicBoolean failed = new AtomicBoolean(false);
		CountDownLatch latch = new CountDownLatch(userList.size());
		for (User user : userList) {
			executorService.submit(() -> {
				try {
					sendMessage(user, record);
				} catch (RuntimeException failure) {
					failed.set(true);
				} finally {
					latch.countDown();
				}
			});
		}
		try {
			latch.await();
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			failed.set(true);
		}
		return !failed.get();
	}

	private void updateRecordStatus(EmailSendRecordsEntity record, boolean success) {
		record.setStatus(success ? MessageStatusEnum.SUCCESS : MessageStatusEnum.FAIL);
		super.saveOrUpdate(record);
	}

	private void sendMessage(User user, EmailSendRecordsEntity record) {
		if (user.getEmail() == null || user.getEmail().isBlank()) {
			return;
		}
		MailRequest mailRequest = MailRequest.builder()
			.to(user.getEmail())
			.subject(record.getTitle())
			.htmlContent(record.getContent())
			.build();
		mailBuilder.getSenderServiceByTenantId("000000").sendMail(mailRequest);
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
