package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.trade.operation.entity.StatUserEntity;
import org.trade.operation.entity.TradeBagOrderEntity;
import org.trade.operation.mapper.StatUserMapper;
import org.trade.operation.mapper.TradeBagOrderMapper;
import org.trade.operation.service.IStatUserService;
import org.trade.operation.service.ITradeBagOrderService;

import java.util.Map;

/**
 * Created by lwb on 2024/8/28.
 */
@Service
public class TradeBagOrderServiceImpl extends ServiceImpl<TradeBagOrderMapper, TradeBagOrderEntity> implements ITradeBagOrderService {

	@Override
	public IPage<TradeBagOrderEntity> findBagOrderByPage(IPage<TradeBagOrderEntity> page, Map map) {
		return page.setRecords(super.baseMapper.findBagOrderByPage(page,map));
	}
}
