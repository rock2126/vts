package org.trade.core.feign;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.core.entity.AccountEntity;
import org.trade.core.entity.SymbolsEntity;
import org.trade.core.service.IAccountService;
import org.trade.core.service.ISymbolsService;

import java.util.List;

@RestController
@AllArgsConstructor
public class SymbolsClientImpl implements ISymbolsClient {

	@Autowired
	private ISymbolsService symbolsService;

	@Override
	@GetMapping(API_PREFIX + "/getSymbol")
	public R<SymbolsEntity> getSymbol(String symbol) {
		return R.data(symbolsService.getSymbol(symbol));
	}

	/**
	 * 查询全部交易品种信息
	 * @return
	 */
	@Override
	@GetMapping(API_PREFIX + "/symbolList")
	public R<List<SymbolsEntity>> symbolList() {
		QueryWrapper<SymbolsEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_deleted", 0);
		List<SymbolsEntity> symbolList = symbolsService.list(queryWrapper);
		return R.data(symbolList);
	}

}
