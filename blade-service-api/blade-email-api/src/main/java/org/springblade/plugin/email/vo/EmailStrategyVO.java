package org.springblade.plugin.email.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.email.entity.EmailStrategy;

/**
 * 邮件发送策略视图实体类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "EmailStrategyVO 对象", description = "邮件发送策略")
public class EmailStrategyVO extends EmailStrategy {
	private static final long serialVersionUID = 1L;
	/**
	 * 接收人姓名
	 */
	private String toName;
	/**
	 * 接收人姓名
	 */
	private String ccName;
	/**
	 * 接收人姓名
	 */
	private String bccToName;
}
