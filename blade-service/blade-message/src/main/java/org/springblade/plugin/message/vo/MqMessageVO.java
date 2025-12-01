package org.springblade.plugin.message.vo;

import lombok.Data;
import org.springblade.plugin.message.entity.MessageLog;
import org.springblade.plugin.message.enums.MessageGradeEnum;
import org.springblade.plugin.message.enums.MessageTypeEnum;

/**
 * mq推送消息模板
 * @author weikun
 */
/**
 * mq推送消息模板
 * @author weikun
 */
@Data
public class MqMessageVO {

	/**
	 * 接收人id
	 */
	private Long receiveUser;

	/**
	 * 类型
	 */
	private MessageTypeEnum type;

	/**
	 * 消息等级
	 */
	private MessageGradeEnum grade;

	/**
	 * 标题
	 */
	private String title;

	/**
	 * 发送内容
	 */
	private String content;

	/**
	 * 发送日志id
	 */
	private Long messageLogId;


	public MqMessageVO(String title,String content,MessageTypeEnum type, MessageGradeEnum grade) {
		this.title=title;
		this.content=content;
		this.type=type;
		this.grade=grade;
	}

	public MqMessageVO(MessageLog messageLog) {
		this.title=messageLog.getTitle();
		this.content=messageLog.getContent();
		this.type=messageLog.getType();
		this.grade=messageLog.getGrade();
		this.messageLogId=messageLog.getId();
	}
}
