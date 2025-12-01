package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.TradeMoneyRecordsEntity;
import org.trade.operation.vo.StatMoneyVO;
import org.trade.operation.dto.DepositOrderDetailReqDTO;
import org.trade.operation.dto.DepositOrderReqDTO;
import org.trade.operation.dto.WithdrawalOrderDetailReqDTO;
import org.trade.operation.dto.WithdrawalOrderReqDTO;
import org.trade.operation.vo.DepositOrderCPageVO;
import org.trade.operation.vo.DepositOrderDetailCPageVO;
import org.trade.operation.vo.WithdrawalOrderCPageVO;
import org.trade.operation.vo.WithdrawalOrderDetailCPageVO;

import java.util.List;
import java.util.Map;

public interface TradeMoneyRecordsMapper extends BaseMapper<TradeMoneyRecordsEntity> {

	List<TradeMoneyRecordsEntity> findAllByMoneyByPage(@Param("page") IPage page, @Param("map") Map map);

	StatMoneyVO findStatMoney(@Param("map") Map map);

	List<WithdrawalOrderDetailCPageVO> selectWithdrawalOrderDetailPage(IPage<WithdrawalOrderDetailCPageVO> page, @Param("dto") WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO);

	List<DepositOrderCPageVO> selectDepositUerOrderPage(IPage<DepositOrderCPageVO> page, @Param("dto") DepositOrderReqDTO depositOrderReqDTO);

	List<DepositOrderDetailCPageVO> selectDepositOrderUserDetailPage(IPage<DepositOrderDetailCPageVO> page, @Param("dto") DepositOrderDetailReqDTO depositOrderDetailReqDTO);

	List<WithdrawalOrderCPageVO> selectWithdrawalOrderCPage(IPage<WithdrawalOrderCPageVO> page, @Param("dto") WithdrawalOrderReqDTO withdrawalOrderReqDTO);
}
