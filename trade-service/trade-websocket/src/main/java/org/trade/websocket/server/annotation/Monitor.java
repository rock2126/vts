package org.trade.websocket.server.annotation;

import java.lang.annotation.*;


/**
 * 数据监控
 */
@Inherited
@Documented
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Monitor {
	/**
	 * 来源类型，关系到取参数， 目前仅支持 topic/websocket
	 * @return
	 */
	String source() default "topic";

}
