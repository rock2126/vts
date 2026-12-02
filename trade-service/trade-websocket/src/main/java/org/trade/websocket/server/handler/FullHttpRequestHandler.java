package org.trade.websocket.server.handler;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;

/**
 * 检测http访问地址是否正确（访问URI地址，是否是websocket端点地址，如果不是则响应404）
 */
@Slf4j
public class FullHttpRequestHandler extends ChannelInboundHandlerAdapter {

	private final String path;

	public FullHttpRequestHandler(String path) {
		this.path = path;
	}

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if (msg instanceof FullHttpRequest) {
			FullHttpRequest fullHttpRequest = (FullHttpRequest) msg;
			// 获取当前访问路径
			String uri = fullHttpRequest.uri();
			if (Func.isEmpty(uri) || !uri.split("\\?", 2)[0].equals(path)) {
				// 访问的路径不是 websocket的端点地址，响应404
				fullHttpRequest.release();
				log.debug("拒绝 WebSocket 握手路径 session={}", ctx.channel().id().asLongText());
				ctx.channel().writeAndFlush(new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.NOT_FOUND))
						.addListener(ChannelFutureListener.CLOSE);
				return;
			} else {
				// 防止uri参数导致的客户端回复握手包问题，校验成功后重置连接
				fullHttpRequest.setUri(path);
			}
		}
		super.channelRead(ctx, msg);
	}
}
