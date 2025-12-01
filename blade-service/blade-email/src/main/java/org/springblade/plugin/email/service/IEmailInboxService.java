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
import org.springblade.plugin.email.entity.EmailInbox;
import org.springblade.plugin.email.vo.EmailInboxVO;

import java.util.List;

/**
 * 收件箱 服务类
 *
 * @author Ricky
 * @since 2021-05-12
 */
public interface IEmailInboxService extends BaseService<EmailInbox> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailInbox
	 * @return
	 */
	IPage<EmailInboxVO> selectEmailInboxPage(IPage<EmailInboxVO> page, EmailInboxVO emailInbox);


	/**
	 * 获取收件箱信息
	 *
	 * @param query
	 * @param emailInbox
	 *
	 * @return
	 */
	IPage<EmailInbox> getEmailInboxPage(Query query, EmailInbox emailInbox);

	/**
	 * 根据配置邮箱获取Uid
	 *
	 * @param mailCofId
	 * @return
	 */
	List<String> getUidByMailCofId(Long mailCofId);
}
