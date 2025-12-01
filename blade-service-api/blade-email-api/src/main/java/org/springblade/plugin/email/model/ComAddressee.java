package org.springblade.plugin.email.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收件人信息
 * @author Ricky
 * @since 2021/5/18 13:55
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComAddressee {

	/**
	 * 附件名称
	 */
    private String name;

	/**
	 * 邮箱
	 */
    private String email;
}
