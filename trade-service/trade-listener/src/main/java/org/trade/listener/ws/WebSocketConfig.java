package org.trade.listener.ws;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
public class WebSocketConfig {

	/** websocket 链接地址 */
	@Value("${listener.websocket.conf.uri}")
	private String uri;

	/** websocket 登录Token */
	@Value("${listener.websocket.conf.accountToken}")
	private String accountToken;

}
