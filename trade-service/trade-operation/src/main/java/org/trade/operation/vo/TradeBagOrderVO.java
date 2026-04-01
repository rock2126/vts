package org.trade.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.operation.entity.TradeBagOrderEntity;

/**
 * Created by lwb on 2024/9/6.
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "订单VO")
public class TradeBagOrderVO extends TradeBagOrderEntity {


}
