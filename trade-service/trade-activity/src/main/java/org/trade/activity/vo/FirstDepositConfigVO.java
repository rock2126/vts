package org.trade.activity.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import org.trade.activity.entity.FirstDepositConfigEntity;

@Data
@ApiModel(value = "活动配置信息VO", description = "活动配置信息VO")
public class FirstDepositConfigVO extends FirstDepositConfigEntity {
}
