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
package org.trade.social.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.trade.core.entity.BagOrderEntity;
import org.trade.core.enums.OrderCreateReason;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.OrderType;
import org.trade.core.feign.IAccountClient;
import org.trade.core.feign.ITradeClient;
import org.trade.core.vo.AccountUnsealFollowVO;
import org.trade.core.vo.save.OrderCreateVO;
import org.trade.social.constants.FlagEnum;
import org.trade.social.constants.FollowerStatusEnum;
import org.trade.social.constants.LeadAuditStatusEnum;
import org.trade.social.entity.FollowerEntity;
import org.trade.social.entity.FollowerRecordEntity;
import org.trade.social.entity.LeadEntity;
import org.trade.social.excel.FollowerExcel;
import org.trade.social.mapper.FollowerMapper;
import org.trade.social.mapper.FollowerRecordMapper;
import org.trade.social.service.IFollowerRecordService;
import org.trade.social.service.IFollowerService;
import org.trade.social.service.ILeadService;
import org.trade.social.util.AssertUtils;
import org.trade.social.vo.FollowerVO;
import org.trade.social.vo.admin.FollowHistoryUserVO;
import org.trade.social.vo.admin.FollowInProgressUserVO;
import org.trade.social.vo.detail.TradeAccountVO;
import org.trade.social.vo.save.FollowerSaveVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 跟单人 服务实现类
 *
 * @author BladeX
 * @since 2024-07-15
 */
@Service
public class FollowerRecordServiceImpl extends ServiceImpl<FollowerRecordMapper, FollowerRecordEntity> implements IFollowerRecordService {


}
