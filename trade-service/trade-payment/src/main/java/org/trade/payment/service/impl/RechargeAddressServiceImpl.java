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
package org.trade.payment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.jsonwebtoken.lang.Assert;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.secure.utils.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.trade.payment.entity.ChannelConfigEntity;
import org.trade.payment.entity.DepositOrderEntity;
import org.trade.payment.entity.ReceiveResource;
import org.trade.payment.entity.RechargeAddressEntity;
import org.trade.payment.enums.ReceiveEnum;
import org.trade.payment.vo.RechargeAddressVO;
import org.trade.payment.excel.RechargeAddressExcel;
import org.trade.payment.mapper.RechargeAddressMapper;
import org.trade.payment.service.IRechargeAddressService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.core.mp.base.BaseServiceImpl;

import java.util.Date;
import java.util.List;

/**
 * 用户充值地址表 服务实现类
 *
 * @author BladeX
 * @since 2024-12-11
 */
@Service
public class RechargeAddressServiceImpl extends ServiceImpl<RechargeAddressMapper, RechargeAddressEntity> implements IRechargeAddressService {

	@Override
	public IPage<RechargeAddressVO> selectRechargeAddressPage(IPage<RechargeAddressVO> page, RechargeAddressVO rechargeAddress) {
		return page.setRecords(baseMapper.selectRechargeAddressPage(page, rechargeAddress));
	}


	@Override
	public List<RechargeAddressExcel> exportRechargeAddress(Wrapper<RechargeAddressEntity> queryWrapper) {
		List<RechargeAddressExcel> rechargeAddressList = baseMapper.exportRechargeAddress(queryWrapper);
		return rechargeAddressList;
	}

	@Override
	public RechargeAddressEntity getAddress(ChannelConfigEntity channelConfigEntity) {
		QueryWrapper<RechargeAddressEntity> queryWrapperAddress = new QueryWrapper<>();
		queryWrapperAddress.eq("status", 0);
		queryWrapperAddress.eq("symbol", channelConfigEntity.getSymbol());
		queryWrapperAddress.eq("channel_no", channelConfigEntity.getChannelNo());
		queryWrapperAddress.eq("is_deleted", 0);
		queryWrapperAddress.eq("wallet_id",channelConfigEntity.getChannelMenchantNo()+channelConfigEntity.getChannelApiKey());
		List<RechargeAddressEntity> rechargeAddressEntityList = super.getBaseMapper().selectList(queryWrapperAddress);
		if (!CollectionUtils.isEmpty(rechargeAddressEntityList) && null != rechargeAddressEntityList.get(0)) {
			return rechargeAddressEntityList.get(0);
		}
		return null;
	}

	@Override
	public void saveRechargeAddress(DepositOrderEntity depositOrderEntity,RechargeAddressEntity rechargeAddressEntity) {
		//设置为已占用
		rechargeAddressEntity.setStatus(1);
		if(null==rechargeAddressEntity.getId()){
			BeanUtils.copyProperties(depositOrderEntity,rechargeAddressEntity);
			rechargeAddressEntity.setCreateTime(new Date());
		}
		super.saveOrUpdate(rechargeAddressEntity);
	}

}
