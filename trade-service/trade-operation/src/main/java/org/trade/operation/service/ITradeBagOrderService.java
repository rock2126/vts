package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.operation.entity.TradeBagOrderEntity;
import org.trade.operation.vo.StatChannelVO;

import java.util.Map;

public interface ITradeBagOrderService extends IService<TradeBagOrderEntity> {

	IPage<TradeBagOrderEntity> findBagOrderByPage(IPage<TradeBagOrderEntity> page, Map map);

}
