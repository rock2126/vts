# `MQTT` 插件说明

依赖插件：`RabbitMQ`，启用 `MQTT` 协议；通过不同主题的定义与监听，进行消息的生产与消费。

使用者，不需要关注繁琐的配置、如何监听、如何消费，只需要定义主题名称与实现服务类即可。



## 插件配置

```yml
blade:
  plugin:
    mqtt:
      # 是否启用插件
      enabled: false
```





## 主题定义

1. 标准，根据用户定义的**服务类名称、业务主题**与默认的**环境前缀**，三者配合固定分隔符（@@）组合而成。
2. 自定义，指定全量主题地址，支持正则与非正则匹配，优先非正则匹配，插件不再拼接**环境前缀**参数。

**注意事项**：*自定义主题，请勿使用分隔符（@@）；*



## 消息生产

通过**@注解** 注入`IMqttProducerService` 实例，调用`sendToMqtt`方法进行消息发送，其中含有租户ID参数的会校验参数头中的租户ID与当前登录用户是否一致，仅管理租户可跨租户发送 ；

**注意事项**：

1. 标准方式，需要在发送前，调用`MqttUtil.getRealTopic(String serviceName, String topic)`获取真实主题进行发送；

   

## 消息消费

不同主题，通过不同的接口与实现类，配合 `@Service`、`@CustomServiceRule` 注解 进行消息的监听与消费。根据接收主题中是否包含指定的分隔符（@@），判断为是否为标准主题。

1. **标准主题**

服务类需实现 `IMqttConsumerService` 的 `handle` 方法，增加`@Service` 注解，并指定服务类的实例名称（<span style="color:red;">与**主题定义**中**服务类名称**保持一致，建议通过常量定义引用</span>），负责无法获取对应服务实例。

示例如下：

```java
@Service(TopicServiceConst.TOPIC_NOTICE)
public class NoticeService implements IMqttConsumerService {
    
    @Override
	public boolean handle(UUID uuid, String topic, TopicHeader topicHeader, Object topicBody) {
        return true;
    }
}
```



2. **自定义主题**

服务类需实现`IMqttConsumerCustomService` 的 `handle` 方法，并增加 `@CustomServiceRule` 注解，对`@Service` 注解的服务类名称不做限制。

示例如下：

```java
@Slf4j
@CustomServiceRule(isRegex = true, topic = {主题名称}) // isRegex 是否正则匹配，默认为false
@Service
public class DataReportEventService implements IMqttConsumerCustomService {

	@Override
	public boolean handle(UUID uuid, String topic, Object content) {
		return true;
	}
}
```



## 消息格式

```json
{
    // 消息头
    "header": {
        "flowId": "流水号，必填，字符串，长度32位以内，全局唯一，便于消息的查找",
        "msgId": "消息ID，必填，字符串，根据业务类型自行定义",
        "tenantId": "租户ID，必填，字符串",
        "userId": "用户ID，必填，系统表主键"
    },
  	// 消息体
    "body": {
        // 根据业务，自行定义；
    }
}
```





## 自定义注解

### `MqttUniqueConsumptionLock` 唯一消费锁
仅支持在 `IMqttConsumerCustomService`、` IMqttConsumerService` 的实现类中的 `handle` 方法上添加注解，其它地方无效；

**锁机制**：通过对接收的消息内容，转字符串求 `sha512Hex` 值做唯一KEY验证是否重复消费；

**参数说明**：

​	`timeout`，锁过期时间，默认5秒

### `CustomServiceRule` 自定义主题服务类

仅支持在 `IMqttConsumerCustomService`、` IMqttConsumerService` 的实现类中的 `class` 定义上添加注解，其它地方无效；

优先非正则匹配对应服务类。

**参数说明**：

​	`isRegex`，是否正则匹配，默认false；

​	`topic`，主题名称，正则匹配时，此处为正则表达式；



## `MqttUtil` 工具类

`addListenTopic` : 主题监听，支持单个和列表，注：标准方式时，为真实主题；

`removeListenTopic`：取消监听，支持单个和列表，注：标准方式时，为真实主题；

`getRealTopic`：获取真实主题，传入：服务类名称和业务主题；

`getBusinessServiceName`：根据真实主题，获取服务类名称；

`getBusinessTopic`：根据真实主题，获取业务主题；

