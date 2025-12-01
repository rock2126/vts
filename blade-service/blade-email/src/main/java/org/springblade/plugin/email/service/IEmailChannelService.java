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
import org.springblade.plugin.email.dto.EmailChannelAddDTO;
import org.springblade.plugin.email.dto.EmailChannelDTO;
import org.springblade.plugin.email.dto.EmailChannelUpdateDTO;
import org.springblade.plugin.email.entity.EmailChannel;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.vo.EmailChannelVO;
import org.springblade.plugin.email.vo.EmailConfigVO;


public interface IEmailChannelService extends BaseService<EmailChannel> {


	Boolean saveOrUpdate(EmailChannelAddDTO emailChannelAddDTO);

	IPage<EmailChannelVO> selectEmailChannelPage(IPage<EmailChannelVO> page, EmailChannelDTO emailChannelDTO);

	Boolean updateStatus(EmailChannelUpdateDTO emailChannelUpdateDTO);
}
