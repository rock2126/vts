package org.trade.core.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.dto.MoneyRecordsDTO;
import org.trade.core.mapper.TradeRecordsMapper;
import org.trade.core.service.IMoneyRecordsService;
import org.trade.core.vo.MoneyRecordsVO;

import java.util.List;

@RestController
@AllArgsConstructor
public class TradeMoneyRecordsClientImpl implements  ITradeMoneyRecordsClient{
	@Autowired
	private IMoneyRecordsService moneyRecordsService;
	@Override
	@PostMapping(API_PREFIX + "/getUserMoneyByType")
	public R<List<MoneyRecordsVO>> getUserMoneyByType(MoneyRecordsDTO moneyRecordsDTO) {
		return R.data(moneyRecordsService.getUserMoneyByType(moneyRecordsDTO));
	}
}
