package org.trade.operation.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum StatSymbolOrderBy {

	DEFAULTDESC("(close_volume + open_volume) desc", "开仓交易量+平仓交易量 降序"),
	OPENVOLUMEDESC("open_volume desc", "开仓交易量降序"),
	CLOSEVOLUMEDESC("close_volume desc", "平仓交易量降序"),
	OPENGVMEDESC("open_gvm desc", "开仓交易额降序"),
	CLOSEGVMEDESC("close_gvm desc", "平仓交易额降序"),

	DEFAULTASC("(close_volume + open_volume) asc", "开仓交易量+平仓交易量升序·"),
	OPENVOLUMEASC("open_volume asc", "开仓交易量升序"),
	CLOSEVOLUMEASC("close_volume asc", "平仓交易量升序"),
	OPENGVMEASC("open_gvm asc", "开仓交易额升序"),
	CLOSEGVMEASC("close_gvm asc", "平仓交易额升序");

	@EnumValue
	private final String sql;

	private final String info;

}
