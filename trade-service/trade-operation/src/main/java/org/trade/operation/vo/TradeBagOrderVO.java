package org.trade.operation.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.trade.operation.entity.TradeBagOrderEntity;

/**
 * Created by lwb on 2024/9/6.
 */
@Data
@ApiModel(value = "订单VO", description = "持仓订单VO")
public class TradeBagOrderVO extends TradeBagOrderEntity {


}
