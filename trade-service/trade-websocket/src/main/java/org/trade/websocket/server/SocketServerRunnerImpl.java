package org.trade.websocket.server;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.util.concurrent.DefaultEventExecutorGroup;
import io.netty.util.concurrent.DefaultThreadFactory;
import io.netty.util.concurrent.RejectedExecutionHandlers;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.stream.ChunkedWriteHandler;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.utils.Func;
import org.trade.websocket.server.handler.AuthHandler;
import org.trade.websocket.server.handler.FullHttpRequestHandler;
import org.trade.websocket.server.handler.SessionIdleStateHandler;
import org.trade.websocket.server.handler.WebSocketTextMessageHandler;
import org.trade.websocket.server.props.SocksProperties;
import org.springframework.beans.BeansException;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.net.InetSocketAddress;

/**
 * Socket 服务 启动类，根据springboot启动
 */
@Slf4j
@Component
public class SocketServerRunnerImpl
		implements ApplicationRunner, ApplicationListener<ContextClosedEvent>, ApplicationContextAware {
	/**
	 * socks配置
	 */
	@Resource
	SocksProperties prop;

	private ApplicationContext applicationContext;

	private Channel serverChannel;

	@Override
	public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}

	/**
	 * 启动 websocket 服务
	 *
	 * @throws Exception
	 */
	public void startWebsocketServer() throws Exception {
		EventLoopGroup bossGroup = new NioEventLoopGroup(Func.toInt(prop.getBossGroupNum(), 1));
		EventLoopGroup workGroup = new NioEventLoopGroup(Func.toInt(prop.getWorkGroupNum(), 200));
		var handlers = new DefaultEventExecutorGroup(prop.getHandlerThreads(), new DefaultThreadFactory("ws-handler"),
			prop.getHandlerQueueCapacity(), RejectedExecutionHandlers.reject());
		try {
			ServerBootstrap sb = new ServerBootstrap();
			sb.option(ChannelOption.SO_BACKLOG, 1024);
			sb.group(bossGroup, workGroup) // 绑定线程池
					.channel(NioServerSocketChannel.class) // 指定使用的channel
					.localAddress(new InetSocketAddress(prop.getIp(), prop.getPort()))// 绑定监听端口
					.childHandler(new ChannelInitializer<SocketChannel>() { // 绑定客户端连接时候触发操作
						@Override
						protected void initChannel(SocketChannel ch) throws Exception {
							//websocket协议本身是基于http协议的，所以这边也要使用http解编码器
							ch.pipeline().addLast(new HttpServerCodec());
							// 支持异步发送大的码流(大的文件传输),但不占用过多的内存，防止java内存溢出
							ch.pipeline().addLast(new ChunkedWriteHandler());
							// http 消息聚合器  512*1024为接收的最大content-length
							ch.pipeline().addLast(new HttpObjectAggregator(65536));

							// 鉴权操作，必须携带请求token才能通过
							ch.pipeline().addLast(new AuthHandler());

							//三个参数分别为读/写/读写的空闲，我们只针对读写空闲检测
							ch.pipeline().addLast(new IdleStateHandler(2, 4, prop.getAllIdleTimeSeconds()));
							ch.pipeline().addLast(new SessionIdleStateHandler());

							// 链接URI合法性检测
							ch.pipeline().addLast(new FullHttpRequestHandler(prop.getPath()));
							ch.pipeline().addLast(new WebSocketServerProtocolHandler(prop.getPath(), "WebSocket", true, 65536 * 10));

							// 自定义文本消息处理类
							ch.pipeline().addLast(handlers, new WebSocketTextMessageHandler());
						}
					});
			// 服务器异步创建绑定
			Channel channel = sb.bind().sync().channel();
			this.serverChannel = channel;
			log.info("WS Server，服务器已启动，监听主机[{}]，URI[{}]", channel.localAddress(), prop.getPath());
			// 关闭服务器通道
			channel.closeFuture().sync();
		} finally {
			// 释放线程池资源
			handlers.shutdownGracefully();
			workGroup.shutdownGracefully().sync();
			bossGroup.shutdownGracefully().sync();
		}
	}


	@Async
	@Override
	public void run(ApplicationArguments args) throws Exception {
		startWebsocketServer();
	}


	@Override
	public void onApplicationEvent(ContextClosedEvent contextClosedEvent) {
		if (this.serverChannel != null) {
			this.serverChannel.close();
		}
	}
}
