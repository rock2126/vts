
package org.trade.agent.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.trade.agent.enums.UserTypeEnum;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 代理商用户 数据传输对象实体类
 *
 * @author BladeX
 * @since 2025-04-09
 */
@Data
public class AgentRebateConfigUpdateDTO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "用户ID",required = true)
	@NotNull(message = "{param.not_null}")
	private Long userId;

	@ApiModelProperty(value = "代理等级ID",required = true)
	private Long levelId;

	@ApiModelProperty(value = "多层级模式列表")
	@NotNull(message = "{param.not_null}")
	private List<MultiLevelConfigDTO> multiLevelConfigDTOList;


}
