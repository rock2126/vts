package org.trade.websocket.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.tenant.mp.TenantEntity;

/**
 * Websocket 客户端信息 表实体类
 *
 * @author zhaoxz
 */
@Data
@TableName("trade_websocket_client_info")
@EqualsAndHashCode(callSuper = true)
public class ClientInfo extends TenantEntity {

	private static final long serialVersionUID = 1L;


	@ApiModelProperty("用户ID")
	private String userId;

	@ApiModelProperty("用户名称")
	private String userName;

	@ApiModelProperty("会话数量")
	private Integer sessionNum;

}
