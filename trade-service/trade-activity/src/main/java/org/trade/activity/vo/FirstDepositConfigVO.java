package org.trade.activity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.activity.entity.FirstDepositConfigEntity;

@Data
@EqualsAndHashCode(callSuper = false)
@Schema(description = "活动配置信息VO")
public class FirstDepositConfigVO extends FirstDepositConfigEntity {
}
