package org.springblade.core.plugin.mqtt.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.handler.MqttConsumerMessageHandler;
import org.springblade.core.plugin.mqtt.handler.MqttConsumerServiceFactory;
import org.springblade.core.plugin.mqtt.handler.MqttUCLockHandle;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerCustomService;
import org.springblade.core.plugin.mqtt.service.IMqttConsumerService;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.annotation.MessagingGateway;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.DefaultMqttPahoClientFactory;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.outbound.MqttPahoMessageHandler;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.handler.annotation.Header;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.springblade.core.plugin.mqtt.constant.MqttConstant.TOPIC_SEPARATOR;


/**
 * spring mqtt 组件
 */
@Slf4j
@Data
@Configuration("mqttConfiguration")
@EnableScheduling
@RequiredArgsConstructor
@IntegrationComponentScan
@EnableConfigurationProperties(MqttProperties.class) //开启使用映射实体对象
@ConditionalOnProperty(value = MqttProperties.PROPERTIES_PREFIX + ".enabled", havingValue = "true")
public class MqttConfiguration {
	/**
	 * 应用上下文
	 */
	private final ApplicationContext applicationContext;

	/**
	 * mqtt配置
	 */
	private final MqttProperties props;

	/**
	 * 当前服务名
	 */
	@Value("${spring.application.name}")
	private String serverName;

	/**
	 * 当前服务端口
	 */
	@Value("${server.port}")
	private String port;


	/**
	 * 客户端名称
	 */
	private String clientId;

	/**
	 * 定义MQTT 监听的全局变量
	 */
	private MqttPahoMessageDrivenChannelAdapter adapter;


	/**
	 * 初始化 客户端ID
	 */
	@PostConstruct
	public void mqttInitClientId() {
		String ip = "0";
		try {
			ip = InetAddress.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			log.warn("MQTT插件模块，获取主机IP地址失败");
		}
		// 组装客户端ID,{自定义前缀}@@{服务名}@@{客户端ID，规则：Client_客户端IP_端口}@@{5位随机串}
		clientId = String.format("%s@@%s@@Client_%s_%s@@%s", props.getEnvPrefix(), serverName, ip, port, StringUtil.random(5));
		log.debug("MQTT插件，初始化，客户端ID={}", clientId);
	}

	/**
	 * 初始化，策略工厂
	 *
	 * @return
	 */
	@Bean
	public MqttConsumerServiceFactory mqttConsumerServiceFactory() {
		log.info("MQTT插件，初始化，加载消费者服务策略");
		Map<String, IMqttConsumerService> strategyMaps = new ConcurrentHashMap<>(3);
		strategyMaps.putAll(applicationContext.getBeansOfType(IMqttConsumerService.class));

		Map<String, IMqttConsumerCustomService> customStrategyMaps = new ConcurrentHashMap<>(3);
		customStrategyMaps.putAll(applicationContext.getBeansOfType(IMqttConsumerCustomService.class));

		return new MqttConsumerServiceFactory(strategyMaps, customStrategyMaps);
	}

	/**
	 * 创建MqttPahoClientFactory，设置MQTT Broker连接属性
	 * 注：如果使用SSL验证，也在这里设置
	 *
	 * @return
	 */
	@Bean
	public MqttPahoClientFactory mqttClientFactory() {
		return createClientFactory(props.getAutomaticReconnect());
	}

	private MqttPahoClientFactory createClientFactory(boolean automaticReconnect) {
		MqttConnectOptions options = new MqttConnectOptions();
		// 设置主机地址、用户名、密码
		options.setServerURIs(Func.toStrArray(props.getHost()));
		if (Func.isNotEmpty(props.getUser())) {
			options.setUserName(props.getUser());
			if (Func.isNotEmpty(props.getPasswd())) {
				options.setPassword(props.getPasswd().toCharArray());
			}
		}
		// 如要设置SSL证书，请在此处设置

		options.setKeepAliveInterval(props.getKeepAliveInterval());
		options.setAutomaticReconnect(automaticReconnect);
		options.setMaxInflight(props.getMaxInflight());

		DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
		factory.setConnectionOptions(options);
		return factory;
	}


	/**
	 * 生产者，出站通道
	 */
	@Bean(name = MqttConstant.OUTBOUND_CHANNEL)
	public MessageChannel mqttOutboundChannel() {
		return new DirectChannel();
	}

	/**
	 * 生产者，消息处理器
	 *
	 * @return
	 */
	@Bean
	@ServiceActivator(inputChannel = MqttConstant.OUTBOUND_CHANNEL)
	public MessageHandler mqttOutbound() {
		String realClientId = String.format("%s_producer", clientId);
		// 在这里进行mqttOutboundChannel的相关设置
		// 出站处理器会在下一次发送时自行检查并重建连接。关闭 Paho 自动重连，避免两套重连机制使用同一 Client ID 互相踢连接。
		MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler(realClientId, createClientFactory(false));
		// 默认推送主题
		if (Func.isNotEmpty(props.getOutboundDefaultTopic())) {
			// 获取默认消费的真实地址后，进行设置
			messageHandler.setDefaultTopic(String.format("%s%s%s", props.getEnvPrefix(), TOPIC_SEPARATOR, props.getOutboundDefaultTopic()));
		}
		log.info("MQTT插件，生产者[{}]，默认推送主题[{}]", realClientId, props.getOutboundDefaultTopic());
		// 如果设置成true，发送消息时将不会阻塞。
		messageHandler.setAsync(true);
		messageHandler.setAsyncEvents(false);
		messageHandler.setCompletionTimeout(props.getOutboundCompletionTimeout());
		return messageHandler;
	}

	/**
	 * 生产者，接口定义
	 */
	@MessagingGateway(defaultRequestChannel = MqttConstant.OUTBOUND_CHANNEL)
	public interface MqttProducer {

		/**
		 * 指定topic进行消息发送
		 *
		 * @param topic   消息发送的主题
		 * @param qos     0:表示的是订阅者没收到消息不会再次发送,消息会丢失;
		 *                1:表示的是会尝试重试,一直到接收到消息,但这种情况可能导致订阅者收到多次重复消息;
		 *                2:相比多了一次去重的动作,确保订阅者收到的消息有一次
		 * @param payload
		 */
		void sendToMqtt(@Header(MqttHeaders.TOPIC) String topic, @Header(MqttHeaders.QOS) int qos, String payload);
	}


	/**
	 * 消费者，进站通道
	 */
	@Bean(name = MqttConstant.INPUT_CHANNEL)
	public MessageChannel mqttInboundChannel() {
		return new DirectChannel();
	}

	/**
	 * 消费者，消息订阅
	 *
	 * @return
	 */
	@Bean
	public MessageProducer mqttInbound() {
		String realClient = String.format("%s_consumer", clientId);
		String[] topicArray = new String[]{};
		if (Func.isNotEmpty(props.getInboundTopic())) {
			// 从配置文件获取默认绑定的主题（不带前缀），转化为真实的注册监听地址
			topicArray = Func.toStrList(props.getInboundTopic()).stream().map(topic -> String.format("%s%s%s", props.getEnvPrefix(), TOPIC_SEPARATOR, topic)).toArray(String[]::new);
		}
		log.info("MQTT插件，消费者[{}]，默认订阅主题[{}]", realClient, props.getInboundTopic());
		// adapter为全局变量，使用addTopic添加主题
		adapter = new MqttPahoMessageDrivenChannelAdapter(realClient, mqttClientFactory(), topicArray);

		// 连接超时时间
		adapter.setCompletionTimeout(props.getInboundCompletionTimeout());
		adapter.setConverter(new DefaultPahoMessageConverter());
		adapter.setQos(props.getQos());

		// 设置订阅通道
		adapter.setOutputChannel(mqttInboundChannel());
		return adapter;
	}

	/**
	 * 消费者，消息处理器
	 * @return
	 */
	@Bean
	@ServiceActivator(inputChannel = MqttConstant.INPUT_CHANNEL)
	public MessageHandler mqttInboundHandle(MqttConsumerServiceFactory mqttConsumerServiceFactory, MqttUCLockHandle lockHandle){
		return new MqttConsumerMessageHandler(mqttConsumerServiceFactory, lockHandle);
	}

	/**
	 * 唯一消费锁 实例
	 *
//	 * @param redis
	 * @return
	 */
	@Bean
	public MqttUCLockHandle uniqueConsumptionLock(BladeRedis redis) {
		return new MqttUCLockHandle(redis);
	}

	/**
	 * 定时检测 MQTT 消费者连接状态，断线时自动重启 adapter
	 */
	@Scheduled(fixedDelayString = "${blade.plugin.mqtt.healthCheckInterval:30000}")
	public void mqttConsumerHealthCheck() {
		if (adapter == null) {
			return;
		}
		if (!adapter.isRunning()) {
			log.warn("MQTT 消费者 adapter 已断开，尝试自动重连...");
			try {
				adapter.stop();
				adapter.start();
				log.info("MQTT 消费者 adapter 重连成功");
			} catch (Exception e) {
				log.error("MQTT 消费者 adapter 重连失败: {}", e.getMessage());
			}
		}
	}
}
