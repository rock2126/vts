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
package org.trade.payment.mapper;

import org.trade.payment.entity.WithdrawalAddressEntity;
import org.trade.payment.vo.WithdrawalAddressPageVO;
import org.trade.payment.vo.WithdrawalAddressVO;
import org.trade.payment.excel.WithdrawalAddressExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 用户出金地址管理表 Mapper 接口
 *
 * @since 2024-12-11
 */
public interface WithdrawalAddressMapper extends BaseMapper<WithdrawalAddressEntity> {

	/**
	 * 自定义分页
	 */
	List<WithdrawalAddressPageVO> selectWithdrawalAddressPage(IPage page,@Param("userId") Long userId);


	/**
	 * 获取导出数据
	 */
	List<WithdrawalAddressExcel> exportWithdrawalAddress(@Param("ew") Wrapper<WithdrawalAddressEntity> queryWrapper);


	int updateOwnedRemark(@Param("id") Long id, @Param("userId") Long userId, @Param("remark") String remark);

	int deleteOwned(@Param("id") Long id, @Param("userId") Long userId);
}
