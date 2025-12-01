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
package org.springblade.resource.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.springblade.resource.entity.WebsiteEntity;
import org.springblade.resource.vo.WebsiteVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * StelluX网站内容 服务类
 *
 * @author BladeX
 * @since 2025-07-09
 */
public interface IWebsiteService extends IService<WebsiteEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param website
	 * @return
	 */
	IPage<WebsiteVO> selectWebsitePage(IPage<WebsiteVO> page, WebsiteVO website);

}
