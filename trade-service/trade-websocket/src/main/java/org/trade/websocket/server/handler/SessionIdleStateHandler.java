package org.trade.websocket.server.handler;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.session.SessionManager;

/**
 * 用于检测channel读写超时的handler
 */
@Slf4j
public class SessionIdleStateHandler extends ChannelInboundHandlerAdapter {

	private int timeout;

	private SessionManager sessionManager = SessionManager.getInstance();


	public SessionIdleStateHandler(int timeout) {
		this.timeout = timeout;
	}

	@Override
	public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {

		//判断evt是否是IdleStateEvent(用于触发用户事件，包含读空闲/写空闲/读写空闲)
		if (evt instanceof IdleStateEvent) {
			Channel channel = ctx.channel();
			Session session = sessionManager.findBySessionId(Session.buildId(channel));
			if (Func.isEmpty(session)) {
				return;
			}

			IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
			if (idleStateEvent.state() == IdleState.READER_IDLE) { // 读空闲

			} else if (idleStateEvent.state() == IdleState.WRITER_IDLE) { // 写空闲

			} else if (idleStateEvent.state() == IdleState.ALL_IDLE) { // 读写空闲
				log.info("WS Server，Client[{}]，超时检测，租户[{}]，用户[{}]，读写超时，超时时间{}秒，断开服务器连接！",
						session.getId(), session.getTenantId(), session.getUserId(), (DateUtil.now().getTime() - session.getLastCommunicateTimeStamp()) / 1000);
				//关闭无用channel，避免浪费资源
				channel.close();
				ctx.close();
			}
		}
	}
}
