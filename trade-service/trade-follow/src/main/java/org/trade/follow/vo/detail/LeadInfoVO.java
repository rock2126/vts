package org.trade.follow.vo.detail;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.follow.entity.LeadEntity;

@Data
public class LeadInfoVO extends LeadEntity {

    @ApiModelProperty(value = "组别")
    private String groupCode;
}
