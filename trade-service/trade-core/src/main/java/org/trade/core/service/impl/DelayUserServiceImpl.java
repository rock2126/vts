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
package org.trade.core.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springblade.common.constant.RedisKey;
import org.trade.core.entity.DelayUserEntity;
import org.trade.core.mapper.DelayUserMapper;
import org.trade.core.service.IDelayUserService;
import org.trade.core.vo.DelayUserInfoVO;

import java.util.List;

/**
 * 交易延迟用户记录 服务实现类
 *
 * @author BladeX
 * @since 2025-02-10
 */
@Slf4j
@Service
public class DelayUserServiceImpl extends ServiceImpl<DelayUserMapper, DelayUserEntity> implements IDelayUserService {

	@Autowired
	private BladeRedis bladeRedis;
	@Autowired
	private IUserSearchClient userSearchClient;

	@Override
	public IPage<DelayUserInfoVO> selectDelayUserPage(IPage<DelayUserInfoVO> page, String accountEmailPhone) {
		return page.setRecords(baseMapper.selectDelayUserPage(page, accountEmailPhone));
	}

	/**
	 * 添加交易延迟用户
	 * @param accountEmailPhone
	 * @return
	 */
	@Override
	@Transactional
	public Boolean addDelayUser(String accountEmailPhone) {
		R<List<Long>> userIdR = userSearchClient.selectUserId(new SelectUserAccountVO(accountEmailPhone, null));
		Assert.isTrue(userIdR.isSuccess() && userIdR.getData() != null && !userIdR.getData().isEmpty(), "没有找到用户信息！");
		for (Long userId : userIdR.getData()) {
			DelayUserEntity delayUser = super.getById(userId);
			Assert.isNull(delayUser, "重复添加！");
			super.save(new DelayUserEntity(userId));
			bladeRedis.getSetOps().add(RedisKey.TRADE_DELAY_USER, userId);	// 添加 redis
		}
		return true;
	}

	/**
	 * 移除交易延迟用户
	 * @param ids
	 * @return
	 */
	@Override
	public Boolean removeDelayUser(String ids) {
		List<Long> idList = Func.toLongList(ids);
		super.removeByIds(idList);
		bladeRedis.getSetOps().remove(RedisKey.TRADE_DELAY_USER, idList);// 移除 redis
		return true;
	}

	/**
	 * 更新Redis延迟用户
	 */
	@Override
	public void updateRedisDelayUser() {
		List<DelayUserEntity> delayUserList = super.list();
		for (DelayUserEntity delayUser : delayUserList) {
			bladeRedis.getSetOps().add(RedisKey.TRADE_DELAY_USER, delayUser.getId());
		}
		log.info("更新Redis延迟用户数据完成！");
	}


//	@Override
//	public List<DelayUserExcel> exportDelayUser(Wrapper<DelayUserEntity> queryWrapper) {
//		List<DelayUserExcel> delayUserList = baseMapper.exportDelayUser(queryWrapper);
//		//delayUserList.forEach(delayUser -> {
//		//	delayUser.setTypeName(DictCache.getValue(DictEnum.YES_NO, DelayUser.getType()));
//		//});
//		return delayUserList;
//	}

}
