package org.trade.listener.ws;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

@Configuration
public class WebSocketInit {

	@Autowired
	private WebSocketService webSocketService;

	@EventListener(ApplicationReadyEvent.class)
	public void init() throws Exception {
		webSocketService.connect();
	}

}
