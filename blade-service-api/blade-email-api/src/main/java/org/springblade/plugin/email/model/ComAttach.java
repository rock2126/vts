package org.springblade.plugin.email.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 附件信息
 * @author Ricky
 * @since 2021/5/18 13:55
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComAttach {

	/**
	 * 附件名称
	 */
	private String label;

	/**
	 * 附件地址
	 */
	private String value;
}
