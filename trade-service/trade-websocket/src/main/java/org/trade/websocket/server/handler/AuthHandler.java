package org.trade.websocket.server.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.ChannelFutureListener;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.server.utils.SocketUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 鉴权
 */
public class AuthHandler extends SimpleChannelInboundHandler<FullHttpRequest> {

	@Override
	protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
		String token = tokenFrom(request);
		if (Func.isEmpty(token) || SocketUtil.loginAuth(ctx.channel(), token) == null) {
			ctx.writeAndFlush(new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED))
				.addListener(ChannelFutureListener.CLOSE);
			return;
		}
		ctx.pipeline().remove(this);
		ctx.fireChannelRead(request.retain());
	}

	private String tokenFrom(FullHttpRequest request) {
		Map<String, String> cookies = new HashMap<>();
		SocketUtil.translateParamsByCookie(request.headers().get("Cookie"), cookies);
		String token = getTokenByCookieMap(cookies);
		if (Func.isNotEmpty(token)) return token;
		token = request.headers().get("access-token");
		if (Func.isNotEmpty(token)) return token;
		Map<String, String> query = new HashMap<>();
		SocketUtil.translateParamsByUri(request.uri(), query);
		token = query.get("access-token");
		if (Func.isNotEmpty(token)) return token;
		String protocols = request.headers().get("Sec-WebSocket-Protocol");
		if (Func.isEmpty(protocols)) return null;
		String[] values = protocols.split(",");
		return values.length < 2 ? null : values[1].trim();
	}

	/**
	 * 从cookie找出唯一token属性
	 * 由于cookie会拼接客户端ID，所以根据结尾匹配方式获取唯一
	 *
	 * @param paramMap
	 * @return
	 */
	private String getTokenByCookieMap(Map<String, String> paramMap) {
		if (Func.isNotEmpty(paramMap)) {
			// 过滤KEY ，是否包括 以“access-token”结尾属性
			List<String> keyList = paramMap.keySet().stream().filter(item -> item.endsWith("access-token")).collect(Collectors.toList());
			if (Func.isNotEmpty(keyList) && keyList.size() == 1) {
				return paramMap.get(keyList.get(0));
			}
		}
		return "";
	}
}
