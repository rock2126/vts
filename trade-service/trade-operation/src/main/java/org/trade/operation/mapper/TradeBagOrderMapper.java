package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.TradeBagOrderEntity;

import java.util.List;
import java.util.Map;

/**
 * 持仓订单 mapper
 */
public interface TradeBagOrderMapper extends BaseMapper<TradeBagOrderEntity> {

	List<TradeBagOrderEntity> findBagOrderByPage(@Param("page") IPage page, @Param("map") Map map);

}
