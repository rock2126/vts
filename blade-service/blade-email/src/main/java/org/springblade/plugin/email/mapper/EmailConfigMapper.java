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
package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.vo.EmailConfigVO;

import java.util.List;

/**
 * 我的邮箱配置 Mapper 接口
 *
 * @author Ricky
 * @since 2021-05-12
 */
public interface EmailConfigMapper extends BaseMapper<EmailConfig> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailConfig
	 * @return
	 */
	List<EmailConfigVO> selectEmailConfigPage(IPage page, EmailConfigVO emailConfig);

}
