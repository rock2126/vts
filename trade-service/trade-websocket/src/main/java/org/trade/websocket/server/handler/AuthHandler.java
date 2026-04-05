package org.trade.websocket.server.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpVersion;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.secure.BladeUser;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.server.utils.SocketUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 鉴权
 */
@Slf4j
public class AuthHandler extends ChannelInboundHandlerAdapter {

	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		if (msg instanceof FullHttpRequest) {
			FullHttpRequest request = (FullHttpRequest) msg;
			Map<String, String> paramMap = new HashMap<>();
			// 转换 cookie 参数
			SocketUtil.translateParamsByCookie(request.headers().get("Cookie"), paramMap);
			//  判断cookie是否携带 token，由于cookie中token携带了请求客户端ID，所以无法直接根据属性获取需要遍历KEY，根据结束进行唯一匹配
			String token = getTokenByCookieMap(paramMap);
			if (Func.isEmpty(token)) {
				// 从header中再次获取token
				token = request.headers().get("access-token");
				if (Func.isEmpty(token)) {
					// 转换 URI 参数，判断是否携带 token
					SocketUtil.translateParamsByUri(request.uri(), paramMap);
					token = paramMap.get("access-token");
				}
				if (Func.isEmpty(token)) {
					// 从协议头中获取，取数组第二位
					String secWebsocketProtocol = request.headers().get("Sec-WebSocket-Protocol");
					if (Func.isNotEmpty(secWebsocketProtocol) && Func.toStrArray(secWebsocketProtocol).length >= 2) {
						token = Func.toStrArray(secWebsocketProtocol)[1].trim();
					}
				}
			}

			if (Func.isEmpty(token)) {
				// 所有方式均无法获取token，拒绝连接
				log.debug("WS Server，Client[{}]，连接鉴权，鉴权失败，原因：token为空！", ctx.channel().id().asLongText());
				refuseChannel(ctx);
				return;
			} else {
				// 获取token成功，进行 token 登录鉴权
				BladeUser user = SocketUtil.loginAuth(ctx.channel(), token);

				if (Func.isEmpty(user)) {
					// 根据 token 未解析到有效用户，拒绝连接
					log.debug("WS Server，Client[{}]，连接鉴权，鉴权失败，原因：token无效！", ctx.channel().id().asLongText());
					refuseChannel(ctx);
					return;
				} else {
					// 根据 token 解析到用户，登录成功，删除当前handler的验证
					log.info("WS Server，Client[{}]，用户[{}{}]，鉴权成功", ctx.channel().id().asLongText(), user.getTenantId(), user.getUserId());
					ctx.pipeline().remove(this);
					// 跳转到下一个handler
					ctx.fireChannelActive();
				}
			}
		} else {
			// 跳转到下一个handler
			ctx.fireChannelActive();
		}
		ctx.fireChannelRead(msg);
//		super.channelRead(ctx, msg);
	}

	/**
	 * 拒绝连接
	 *
	 * @param ctx
	 */
	private void refuseChannel(ChannelHandlerContext ctx) {
		ctx.channel().writeAndFlush(new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.UNAUTHORIZED));
		ctx.channel().close();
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
