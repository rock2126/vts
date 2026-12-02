package org.trade.websocket.server.handler;

import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.jackson.JsonUtil;
import org.springblade.core.tool.utils.SpringUtil;
import org.trade.websocket.bo.ServerRespVO;
import org.trade.websocket.bo.SocketData;
import org.trade.websocket.bo.SocketHeader;
import org.trade.websocket.constant.AppConst;
import org.trade.websocket.server.service.SocketServiceFactoryForStrategy;
import org.trade.websocket.server.session.Session;
import org.trade.websocket.server.utils.SocketUtil;
import org.springframework.stereotype.Component;

/**
 * 文本消息处理器
 */
@Slf4j
@Component
public class WebSocketTextMessageHandler extends SimpleChannelInboundHandler<TextWebSocketFrame> {

	private SocketServiceFactoryForStrategy factoryForStrategy;

	public SocketServiceFactoryForStrategy getFactoryForStrategy() {
		if (factoryForStrategy == null) {
			factoryForStrategy = SpringUtil.getBean(SocketServiceFactoryForStrategy.class);
		}
		return factoryForStrategy;
	}

	/**
	 * 建立连接
	 *
	 * @param ctx
	 * @throws Exception
	 */
	@Override
	public void userEventTriggered(ChannelHandlerContext ctx, Object event) throws Exception {
		if (event instanceof WebSocketServerProtocolHandler.HandshakeComplete) {
			SocketUtil.clientConnection(ctx.channel());
		}
		super.userEventTriggered(ctx, event);
	}

	/**
	 * 断开连接
	 *
	 * @param ctx
	 * @throws Exception
	 */
	@Override
	public void channelInactive(ChannelHandlerContext ctx) throws Exception {
		try {
			SocketUtil.clientDisConnection(Session.buildId(ctx.channel()));
		} finally {
			super.channelInactive(ctx);
		}
	}

	/**
	 * 发生异常触发
	 */
	@Override
	public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
		log.warn("WebSocket 连接异常 session={}", Session.buildId(ctx.channel()), cause);
		SocketUtil.clientDisConnection(Session.buildId(ctx.channel()));
		ctx.close();
	}

	/**
	 * 收到客户端数据
	 * 消息类型 JSON字符串 PackageData
	 *
	 * @param ctx
	 * @param msg
	 * @throws Exception
	 */
	@Override
	protected void channelRead0(ChannelHandlerContext ctx, TextWebSocketFrame msg) throws Exception {
		//接收的消息
		String dataStr = msg.text();
		try {
			// 数据格式转化
			SocketData socketData = JsonUtil.parseArray(dataStr, SocketData.class).get(0);
			socketData.setChannel(ctx.channel());
			// 消息处理
			handleMessageService(socketData);
		} catch (Exception e) {
			// 异常时，跟客户端进行回复，消息处理异常
			SocketUtil.sendMessage(ctx.channel(), new ServerRespVO("-1", "-1", ServerRespVO.parse_error));
			log.error("WS Server，Client[{}]，消息接收，内容解析错误，原因：", ctx.channel().id().asLongText(), e);
		}
	}

	/**
	 * 异步处理业务消息
	 *
	 * @param vo
	 */
	public void handleMessageService(SocketData vo) {
		SocketHeader header = vo.getHeader();
		Session session = SocketUtil.getTenantIdByChannel(vo.getChannel());
		if (session == null || header == null) {
			SocketUtil.sendMessage(vo.getChannel(), new ServerRespVO("-1", "-1", ServerRespVO.msg_error));
			return;
		}
		header.setUserId(session.getUserId());
		boolean adminCommand = AppConst.MESSAGE_ID_MONITOR.equals(header.getMsgId()) || AppConst.MESSAGE_ID_BIG_SCREEN.equals(header.getMsgId());
		boolean guestCommand = AppConst.MESSAGE_ID_HEARTBEAT.equals(header.getMsgId()) || AppConst.MESSAGE_ID_SUBSCRIBE.equals(header.getMsgId());
		if ((!session.isAuthenticated() && !guestCommand) || (adminCommand && !session.canMonitorTenant())) {
			SocketUtil.sendMessage(vo.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.msg_error));
			return;
		}

		try {
			// 验证用户与消息租户是否一致
			if (!session.getTenantId().equals(header.getTenantId())) {
				log.debug("WS Server，Client[{}]，消息接收，用户[{}-{}]，消息流水号[{}]，消息租户[{}]与当前用户不一致",
						session.getId(), session.getTenantId(), session.getUserId(), header.getFlowId(), header.getTenantId());
				// 回复客户端消息处理错误
				SocketUtil.sendMessage(vo.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.msg_error));
				return;
			}

			// 获取业务处理句柄，调用 handle
			getFactoryForStrategy().getStrategy(header.getMsgId()).handle("1", vo);

		} catch (Exception e) {
			// 异常时，跟客户端进行回复，消息处理异常（业务处理失败）
			log.debug("WS Server，Client[{}]，消息接收，用户ID[{}-{}]，消息流水号[{}]，处理异常，异常信息",
				session==null ? null:session.getId(),
				session==null ? null:session.getTenantId(),
				session==null ? null:session.getUserId(),
				header.getFlowId(), e);
			SocketUtil.sendMessage(vo.getChannel(), new ServerRespVO(header.getMsgId(), header.getFlowId(), ServerRespVO.business_error));
		}
	}


}
