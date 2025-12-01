package org.trade.operation.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.operation.entity.OperationUserDaymoneyEntity;
import org.trade.operation.vo.AccountDayMoneyVO;
import org.trade.operation.vo.ChannelUserVO;
import org.trade.operation.vo.UserDealHourVO;

import java.util.List;
import java.util.Map;

public interface IOperationUserDaymoneyService extends IService<OperationUserDaymoneyEntity> {

	int insertByDay();

	/**
	 * 查询账户的资金情况
	 * @param
	 * @return
	 */
	IPage<AccountDayMoneyVO> accountDayMoney(IPage<AccountDayMoneyVO> page, Map map);


}
