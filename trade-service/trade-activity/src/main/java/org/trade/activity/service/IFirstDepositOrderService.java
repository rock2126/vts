
package org.trade.activity.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.activity.dto.FirstDepositOrderDTO;
import org.trade.activity.dto.FirstDepositOrderStopDTO;
import org.trade.activity.dto.MyActivityListDTO;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.vo.*;

public interface IFirstDepositOrderService extends IService<FirstDepositOrderEntity> {

	IPage<FirstDepositOrderVO> selectOrderPage(IPage<FirstDepositOrderVO> page, FirstDepositOrderDTO firstDepositOrderDTO);

	Boolean stopActivity(FirstDepositOrderStopDTO firstDepositOrderStopDTO);

	IPage<MyActivityListVO> myActivityPage(IPage<MyActivityListVO> page, MyActivityListDTO myActivityListDTO);

	Boolean activityOrderHandler(DepositParamVO depositParamVO);

	Boolean tradeOrderHandler(TradeRecordsMsgDTO tradeRecordsCreateVO);
}
