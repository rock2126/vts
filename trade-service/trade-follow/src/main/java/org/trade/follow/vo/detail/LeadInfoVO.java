package org.trade.follow.vo.detail;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.trade.follow.entity.LeadEntity;

@Data
@EqualsAndHashCode(callSuper = false)
public class LeadInfoVO extends LeadEntity {

    @Schema(description = "组别")
    private String groupCode;
}
