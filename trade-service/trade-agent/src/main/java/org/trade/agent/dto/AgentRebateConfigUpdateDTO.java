
package org.trade.agent.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.trade.agent.enums.UserTypeEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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

	@Schema(description = "用户ID",requiredMode = Schema.RequiredMode.REQUIRED)
	@NotNull(message = "{param.not_null}")
	private Long userId;

	@Schema(description = "代理等级ID",requiredMode = Schema.RequiredMode.REQUIRED)
	private Long levelId;

	@Schema(description = "多层级模式列表")
	@NotNull(message = "{param.not_null}")
	private List<MultiLevelConfigDTO> multiLevelConfigDTOList;


}
