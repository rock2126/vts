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
package org.springblade.plugin.email.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseService;
import org.springblade.core.mp.support.Query;
import org.springblade.plugin.email.entity.EmailOutbox;
import org.springblade.plugin.email.model.MailRequest;
import org.springblade.plugin.email.vo.EmailOutboxVO;

/**
 * 发件箱 服务类
 *
 * @author Ricky
 * @since 2021-05-12
 */
public interface IEmailOutboxService extends BaseService<EmailOutbox> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailOutbox
	 * @return
	 */
	IPage<EmailOutboxVO> selectEmailOutboxPage(IPage<EmailOutboxVO> page, EmailOutboxVO emailOutbox);

	/**
	 * 获取发件箱信息
	 *
	 * @param query
	 * @param emailOutbox
	 *
	 * @return
	 */
	IPage<EmailOutbox> getEmailOutboxPage(Query query, EmailOutbox emailOutbox);

	/**
	 * 发送邮件
	 *
	 * @return
	 */
	boolean submitAndSend(EmailOutbox emailOutbox);

	/**
	 * 调试发送邮件
	 *
	 * @return
	 */
	boolean sendMsg(Long id, String toUser);

	/**
	 * 保存邮箱发件箱
	 * @param mailRequest
	 * @param cofMailId
	 * @return
	 */
	boolean saveEmailOutbox(MailRequest mailRequest, Long cofMailId);
}
