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
package org.springblade.plugin.email.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.plugin.email.entity.EmailOutbox;
import org.springblade.plugin.email.vo.EmailOutboxVO;

import java.util.Objects;

/**
 * 发件箱包装类,返回视图层所需的字段
 *
 * @author Ricky
 * @since 2021-05-12
 */
public class EmailOutboxWrapper extends BaseEntityWrapper<EmailOutbox, EmailOutboxVO>  {

	public static EmailOutboxWrapper build() {
		return new EmailOutboxWrapper();
 	}

	@Override
	public EmailOutboxVO entityVO(EmailOutbox emailOutbox) {
		EmailOutboxVO emailOutboxVO = Objects.requireNonNull(BeanUtil.copy(emailOutbox, EmailOutboxVO.class));
		return emailOutboxVO;
	}

}
