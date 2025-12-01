package org.trade.operation.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.trade.operation.entity.OperationUserDaymoneyEntity;
import org.trade.operation.mapper.OperationUserDaymoneyMapper;
import org.trade.operation.service.IOperationUserDaymoneyService;
import org.trade.operation.vo.AccountDayMoneyVO;
import org.trade.operation.vo.ChannelUserVO;
import org.trade.operation.vo.UserDealHourVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Created by lwb on 2024/9/7.
 */
@Service
public class OperationUserDaymoneyServiceImpl extends ServiceImpl<OperationUserDaymoneyMapper, OperationUserDaymoneyEntity> implements IOperationUserDaymoneyService {
	@Override
	public int insertByDay() {
		return super.baseMapper.insertByDay();
	}

	@Override
	public IPage<AccountDayMoneyVO> accountDayMoney(IPage<AccountDayMoneyVO> page, Map map) {
		return page.setRecords(super.baseMapper.accountDayMoney(page,map));
	}
}
