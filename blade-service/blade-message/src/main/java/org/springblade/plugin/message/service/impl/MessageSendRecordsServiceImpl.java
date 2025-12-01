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
package org.springblade.plugin.message.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.secure.utils.SecureUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.BladeConstant;
import org.springblade.plugin.message.dto.MessageSendRecordAddDTO;
import org.springblade.plugin.message.dto.MessageSendRecordDTO;
import org.springblade.plugin.message.entity.Message;
import org.springblade.plugin.message.entity.MessageLog;
import org.springblade.plugin.message.entity.MessageSendRecordsEntity;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.enums.*;
import org.springblade.plugin.message.mapper.MessageLogMapper;
import org.springblade.plugin.message.mapper.MessageSendRecordsMapper;
import org.springblade.plugin.message.mapper.MessageTemplateLanguageMapper;
import org.springblade.plugin.message.params.MessageParams;
import org.springblade.plugin.message.sender.IMqSender;
import org.springblade.plugin.message.service.IMessageSendRecordsService;
import org.springblade.plugin.message.service.IMessageService;
import org.springblade.plugin.message.service.IMessageTemplateLanguageService;
import org.springblade.plugin.message.service.ISendMessageService;
import org.springblade.plugin.message.vo.MessageSendRecordsVO;
import org.springblade.plugin.message.vo.MqMessageVO;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class MessageSendRecordsServiceImpl extends ServiceImpl<MessageSendRecordsMapper, MessageSendRecordsEntity> implements IMessageSendRecordsService {

	@Autowired
	private IUserClient userClient;

	@Autowired
	private IMessageService messageService;

	@Autowired
	private MessageLogMapper messageLogMapper;

	@Resource(name = "${message.type.name}")
	private IMqSender mqSender;

	@Resource
	@Lazy
	private MessageSendRecordsServiceImpl messageSendRecordsService;

	private final ExecutorService executorService = Executors.newFixedThreadPool(10); // 创建

	@Override
	public IPage<MessageSendRecordsVO> selectMessageSendRecordsPage(IPage<MessageSendRecordsVO> page, MessageSendRecordDTO messageSendRecordDTO) {
		List<MessageSendRecordsVO> messageSendRecordsVOList = baseMapper.selectMessageSendRecordsPage(page, messageSendRecordDTO);
		List<Long> userIdList = messageSendRecordsVOList.stream().map(MessageSendRecordsVO::getCreateUser).filter(Objects::nonNull).distinct().collect(Collectors.toList());
		if (CollectionUtils.isEmpty(userIdList) || CollectionUtils.isEmpty(messageSendRecordsVOList)) {
			return new Page<>(page.getCurrent(), page.getSize(), 0);
		}
		List<User> userList = userClient.userInfoByIdList(userIdList).getData();
		Map<Long, User> userMap = userList.stream().collect(Collectors.toMap(User::getId, Function.identity()));
		messageSendRecordsVOList.forEach(messageSendRecordsVO -> {
			User user = userMap.get(messageSendRecordsVO.getCreateUser());
			if (user != null) {
				messageSendRecordsVO.setAccount(user.getAccount());
			}
		});
		return page.setRecords(messageSendRecordsVOList);
	}

	@Override
	public Boolean saveOrUpdate(MessageSendRecordAddDTO messageSendRecordAddDTO) {
		MessageSendRecordsEntity messageSendRecordsEntity = new MessageSendRecordsEntity();
		BeanUtils.copyProperties(messageSendRecordAddDTO, messageSendRecordsEntity);
		if (messageSendRecordAddDTO.getImmediateSend().equals(SendTimeEnum.IMMEDIATE)) {
			messageSendRecordsEntity.setScheduledTime(new Date());
		}
		messageSendRecordsEntity.setStatus(MessageStatusEnum.SENDING);
		messageSendRecordsEntity.setCreateUser(AuthUtil.getUserId());
		messageSendRecordsEntity.setIsDeleted(0);
		messageSendRecordsEntity.setCreateTime(new Date());
		return super.saveOrUpdate(messageSendRecordsEntity);
	}

	@Override
	public void sendMessage() {
		processMessageSendRecords();
	}

	@RedisLock(value = KeyConstant.PROCESS_MSG_LOCK_A, type = LockType.FAIR)
	public void processMessageSendRecords() {
		Date currentTime = new Date();
		// 查询可以立即发送的记录
		List<MessageSendRecordsEntity> immediateSendRecords = findImmediateSendRecords(1);
		List<MessageSendRecordsEntity> scheduledSendRecords = findScheduledSendRecords(1, new Date());
		List<MessageSendRecordsEntity> messageSendRecordsEntityList = new ArrayList<>();
		messageSendRecordsEntityList.addAll(immediateSendRecords);
		messageSendRecordsEntityList.addAll(scheduledSendRecords);
		for (MessageSendRecordsEntity record : messageSendRecordsEntityList) {
			// 更新指定的 record 状态
			record.setStatus(MessageStatusEnum.SENDING);
			messageSendRecordsService.updateRecordStatus(record);
			switch (record.getRecipientType()) {
				case ALL_USERS:
					sendToUsers(record, () -> userClient.userListByType("1"));
					break;
				case BUSINESS_LINE:
					sendToUsers(record, () -> userClient.userListByBusinessLine(record.getBusinessLine()));
					break;
				case ACCOUNT_TYPE:
					sendToUsers(record, () -> userClient.userListByAccountType(record.getAccountGroupId()));
					break;
				case CUSTOMER:
					sendToUsers(record, () -> userClient.userListByUserUid(record.getUserUid()));
					break;
			}
			// 更新指定的 record 状态
			record.setStatus(MessageStatusEnum.SUCCESS);
			messageSendRecordsService.updateRecordStatus(record);
		}
	}

	private void sendToUsers(MessageSendRecordsEntity record, Supplier<R<List<User>>> userSupplier) {
		R<List<User>> userListR = userSupplier.get();
		List<User> userList = userListR.getData();
		if (CollectionUtils.isEmpty(userList)) return;
		CountDownLatch latch = new CountDownLatch(userList.size());
		for (User user : userList) {
			executorService.submit(() -> {
				try {
					sendMessage(user, record);
				} finally {
					latch.countDown();
				}
			});
		}
		try {
			latch.await(); // 处理InterruptedException
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt(); // 处理线程中断
		}
	}

	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public void updateRecordStatus(MessageSendRecordsEntity record) {
		super.saveOrUpdate(record);
	}

	private void sendMessage(User user, MessageSendRecordsEntity record) {
		MessageParams msgParams = MessageParams.builder().title(record.getTitle()).content(record.getContent()).type(MessageTypeEnum.GROUP).receiveUser(user.getId()).build();
		MessageLog messageLog = new MessageLog(msgParams);
		messageLog.setCreateUser(user.getId());
		messageLog.setIsDeleted(BladeConstant.DB_NOT_DELETED);
		//保存发送记录
		messageLogMapper.insert(messageLog);
		//消息详情保存
		Message message = new Message(messageLog);
		//mq消息封装
		MqMessageVO mqMessageVO = new MqMessageVO(messageLog);
		messageService.save(message);
		mqSender.sendSingleMsg(user.getId(), mqMessageVO);
	}

	@Override
	public List<MessageSendRecordsEntity> findImmediateSendRecords(int status) {
		return baseMapper.findImmediateSendRecords(status);
	}

	@Override
	public List<MessageSendRecordsEntity> findScheduledSendRecords(int status, Date currentTime) {
		return baseMapper.findScheduledSendRecords(status, currentTime);
	}
}
