package org.springblade.core.plugin.mqtt.config;

import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.springblade.core.plugin.mqtt.constant.MqttConstant;
import org.springblade.core.plugin.mqtt.props.MqttProperties;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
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

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.net.Inet4Address;
import java.net.UnknownHostException;

import static org.springblade.core.plugin.mqtt.constant.MqttConstant.DEFAULT_QOS;
import static org.springblade.core.plugin.mqtt.constant.MqttConstant.TOPIC_SEPARATOR;


/**
 * spring mqtt 组件
 */
@Slf4j
@Configuration
@IntegrationComponentScan
// 控制是否开启加载，只有属性值为true才加载
@ConditionalOnProperty(value = MqttProperties.PROPERTIES_PREFIX + ".enabled", havingValue = "true")
public class MqttConfiguration {
	/**
	 * mqtt属性
	 */
	@Resource
	private MqttProperties props;

	@Resource
	private Environment environment;

	/**
	 * 客户端名称，拼接随机数
	 */
	private String clientId;

	public String getClientId() {
		return clientId;
	}

	/**
	 * 定义MQTT 监听的全局变量
	 */
	private MqttPahoMessageDrivenChannelAdapter adapter;

	public MqttPahoMessageDrivenChannelAdapter getAdapter() {
		return adapter;
	}

	/**
	 * mqtt初始化
	 */
	@PostConstruct
	public void mqttInit() {
		// 服务名称
		String serverName = environment.getProperty("spring.application.name");
		String port = environment.getProperty("server.port");
		String ip = "0";
		try {
			ip = Inet4Address.getLocalHost().getHostAddress();
		} catch (UnknownHostException e) {
			e.printStackTrace();
		}
		// 组装客户端ID,前缀@@服务名@@客户端ID@@客户端IP_端口@@随机串
		if (Func.isEmpty(props.getClientId())) {
			clientId = String.format("%s@@%s@@Client@@%s_%s@@%s",
					props.getEnvPrefix(), serverName, ip, port, StringUtil.random(5));
		} else {
			clientId = String.format("%s@@%s@@%s@@%s_%s@@%s",
					props.getEnvPrefix(), serverName, props.getClientId(), ip, port, StringUtil.random(5));
		}
		log.debug("MQTT插件模块，客户端[{}]初始化，属性信息={}", clientId, props);
	}

	/**
	 * 创建MqttPahoClientFactory，设置MQTT Broker连接属性，如果使用SSL验证，也在这里设置
	 *
	 * @return
	 */
	@Bean
	public MqttPahoClientFactory mqttClientFactory() {
		// 获取连接信息
		MqttConnectOptions options = new MqttConnectOptions();
		// 设置主机地址
		options.setServerURIs(Func.toStrArray(props.getHost()));
		if (Func.isNotEmpty(props.getUser())) {
			// 设置用户名
			options.setUserName(props.getUser());
			// 用户名非空时，密码不为空时，设置密码
			if (Func.isNotEmpty(props.getPasswd())) {
				// 设置密码
				options.setPassword(props.getPasswd().toCharArray());
			}
		}

		options.setKeepAliveInterval(Func.toInt(props.getKeepAliveInterval(), 60));
		// 自动重连，默认否
		options.setAutomaticReconnect(Func.toBoolean(props.getAutomaticReconnect(), Boolean.FALSE));
		log.info("MQTT插件模块，客户端[{}]，MqttConnectOptions参数={}", clientId, options);
		DefaultMqttPahoClientFactory factory = new DefaultMqttPahoClientFactory();
		factory.setConnectionOptions(options);
		return factory;
	}


	/**
	 * MQTT 信息通道（生产者）
	 */
	@Bean(name = MqttConstant.OUTBOUND_CHANNEL)
	public MessageChannel mqttOutboundChannel() {
		return new DirectChannel();
	}

	/**
	 * MQTT 消息处理器 （生产者）
	 * 通过 ServiceActivator 匹配
	 *
	 * @return
	 */
	@Bean
	@ServiceActivator(inputChannel = MqttConstant.OUTBOUND_CHANNEL)
	public MessageHandler mqttOutbound() {
		// 在这里进行mqttOutboundChannel的相关设置
		MqttPahoMessageHandler messageHandler = new MqttPahoMessageHandler(String.format("%s_producer", clientId), mqttClientFactory());
		// 默认推送主题
		if (Func.isNotEmpty(props.getOutboundDefaultTopic())) {
			// 获取默认消费的真实地址后，进行设置
			messageHandler.setDefaultTopic(String.format("%s%s%s", props.getEnvPrefix(), TOPIC_SEPARATOR, props.getOutboundDefaultTopic()));
			log.info("MQTT插件模块，客户端[{}]，生产者，默认推送主题[{}]", clientId, props.getOutboundDefaultTopic());
		} else {
			log.info("MQTT插件模块，客户端[{}]，生产者，默认推送为空", clientId);
		}
		// 如果设置成true，发送消息时将不会阻塞。
		messageHandler.setAsync(true);
		messageHandler.setAsyncEvents(false);
		messageHandler.setCompletionTimeout(Func.toLong(props.getOutboundCompletionTimeout(), 3000));
		return messageHandler;
	}


	/**
	 * MQTT 信息通道（消费者）
	 */
	@Bean(name = MqttConstant.INPUT_CHANNEL)
	public MessageChannel mqttInboundChannel() {
		return new DirectChannel();
	}

	/**
	 * MQTT 消息订阅绑定（消费者）
	 *
	 * @return
	 */
	@Bean
	public MessageProducer mqttInbound() {
		String[] topicArray = new String[]{};
		if (Func.isNotEmpty(props.getInboundTopic())) {
			// 从配置文件获取默认绑定的主题（不带前缀），转化为真实的注册监听地址
			topicArray = Func.toStrList(props.getInboundTopic()).stream().map(topic -> String.format("%s%s%s", props.getEnvPrefix(), TOPIC_SEPARATOR, topic)).toArray(String[]::new);
			log.info("MQTT插件模块，客户端[{}]，消费者，默认订阅主题[{}]", clientId, props.getInboundTopic());
		} else {
			log.info("MQTT插件模块，客户端[{}]，消费者，默认订阅为空", clientId);
		}
		// adapter为全局变量，使用addTopic添加主题
		adapter = new MqttPahoMessageDrivenChannelAdapter(String.format("%s_consumer", clientId), mqttClientFactory(), topicArray);

		// 连接超时时间
		adapter.setCompletionTimeout(Func.toLong(props.getInboundCompletionTimeout(), 5000));
		adapter.setConverter(new DefaultPahoMessageConverter());
		adapter.setQos(Func.toInt(props.getQos(), DEFAULT_QOS));

		// 设置订阅通道
		adapter.setOutputChannel(mqttInboundChannel());
		return adapter;
	}

	/**
	 * MQTT 消息处理器（消费者）
	 * @return
	 */
//	@Bean
//	@ServiceActivator(inputChannel = MqttConst.INPUT_CHANNEL)
//	public MessageHandler mqttInboundHandle(){
//		return new MqttConsumer();
//	}

	/**
	 * 生产者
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

}
