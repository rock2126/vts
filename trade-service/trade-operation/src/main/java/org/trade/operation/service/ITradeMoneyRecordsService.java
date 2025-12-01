package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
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

import java.util.Map;

public interface ITradeMoneyRecordsService extends IService<TradeMoneyRecordsEntity> {

	IPage<TradeMoneyRecordsEntity> findAllByMoneyByPage(IPage<TradeMoneyRecordsEntity> page,Map map);

	StatMoneyVO findStatMoney(Map map);

	Page<DepositOrderCPageVO> depositCrmOrderPageList(IPage<DepositOrderCPageVO> page,DepositOrderReqDTO depositOrderReqDTO);

	Page<DepositOrderDetailCPageVO> depositOrderDetailPageList(IPage<DepositOrderDetailCPageVO> page,DepositOrderDetailReqDTO depositOrderDetailReqDTO);

	Page<WithdrawalOrderCPageVO> withdrawalCrmOrderPageList(IPage<WithdrawalOrderCPageVO> page,WithdrawalOrderReqDTO withdrawalOrderReqDTO);

	Page<WithdrawalOrderDetailCPageVO> withdrawalOrderDetailPageList(IPage<WithdrawalOrderDetailCPageVO> page,WithdrawalOrderDetailReqDTO withdrawalOrderDetailReqDTO);
}
