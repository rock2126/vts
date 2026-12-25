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
import org.springblade.plugin.email.entity.EmailConfig;
import org.springblade.plugin.email.vo.EmailConfigVO;

/**
 * 我的邮箱配置 服务类
 *
 * @author Ricky
 * @since 2021-05-12
 */
public interface IEmailConfigService extends BaseService<EmailConfig> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param emailConfig
	 * @return
	 */
	IPage<EmailConfigVO> selectEmailConfigPage(IPage<EmailConfigVO> page, EmailConfigVO emailConfig);

	/**
	 * 保存邮箱配置
	 *
	 * @param emailConfig
	 * @return
	 */
	boolean submit(EmailConfig emailConfig);

	/**
	 * 启动配置
	 *
	 * @param id
	 * @return
	 */
	boolean enable(Long id);

	/**
	 * 手动同步邮箱
	 *
	 * @param id
	 * @return
	 */
	boolean handleSync(Long id);

	/**
	 * 获取租户下已启用的邮箱配置（带缓存）
	 *
	 * @param tenantId 租户ID
	 * @return 邮箱配置
	 */
	EmailConfig getEnabledConfig(String tenantId);
}
