package org.springblade.plugin.email.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 代理类型
 * @author Ricky
 * @since 2021/5/13 10:05
 */
@Getter
@AllArgsConstructor
public enum ProxyTypeEnum {

    /**
     * SOCKS
     */
    SOCKS,

	/**
	 * HTTP
	 */
	HTTP;
}
