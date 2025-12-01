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
package org.trade.core.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.trade.core.entity.DelayUserEntity;
import org.trade.core.vo.DelayUserInfoVO;
import org.trade.core.vo.DelayUserVO;
import org.trade.core.excel.DelayUserExcel;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

/**
 * 交易延迟用户记录 服务类
 *
 * @author BladeX
 * @since 2025-02-10
 */
public interface IDelayUserService extends IService<DelayUserEntity> {
	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param accountEmailPhone
	 * @return
	 */
	IPage<DelayUserInfoVO> selectDelayUserPage(IPage<DelayUserInfoVO> page, String accountEmailPhone);

	/**
	 * 添加交易延迟用户
	 * @param accountEmailPhone
	 * @return
	 */
	Boolean addDelayUser(String accountEmailPhone);

	/**
	 * 移除交易延迟用户
	 * @param ids
	 * @return
	 */
	Boolean removeDelayUser(String ids);

	/**
	 * 更新Redis延迟用户
	 * @return
	 */
	void updateRedisDelayUser();

	/**
	 * 导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
//	List<DelayUserExcel> exportDelayUser(Wrapper<DelayUserEntity> queryWrapper);

}
