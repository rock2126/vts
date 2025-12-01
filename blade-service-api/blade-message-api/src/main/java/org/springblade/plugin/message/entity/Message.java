package org.springblade.plugin.message.entity;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.plugin.message.enums.MessageGradeEnum;
import org.springblade.plugin.message.enums.MessageReadEnum;
import org.springblade.plugin.message.enums.MessageTypeEnum;

import java.time.LocalDateTime;

/**
 * 消息详情表实体类
 *
 * @author weikun
 * @since 2021-05-08
 */
@Data
@TableName("blade_message")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息详情表", description = "消息详情表")
public class Message extends BaseEntity {

	private static final long serialVersionUID = 1L;

	/**
	 * 消息发送记录id
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "消息发送记录id")
	private Long messageLogId;

	/**
	 * 类型
	 */
	@ApiModelProperty(value = "类型")
	private MessageTypeEnum type;

	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;

	/**
	 * 内容
	 */
	@ApiModelProperty(value = "内容")
	private String content;

	/**
	 * 消息等级
	 */
	@ApiModelProperty(value = "消息等级")
	private MessageGradeEnum grade;

	/**
	 * 接收人
	 */
	@ApiModelProperty(value = "接收人id")
	private Long receiveUser;


	/**
	 * 是否已读
	 */
	@ApiModelProperty(value = "是否已读")
	private MessageReadEnum isRead;

	/**
	 * 已读时间
	 */
	@ApiModelProperty(value = "已读时间")
	private LocalDateTime readTime;

	/**
	 * 接收群
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "接收群")
	private Long receiveGroup;

	/**
	 * 创建人姓名
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "创建人姓名")
	private String createUserName;

	public Message(){}

	public Message(MessageLog messageLog) {
		this.type=messageLog.getType();
		this.title= messageLog.getTitle();
		this.messageLogId=messageLog.getId();
		this.content= messageLog.getContent();
		this.grade= messageLog.getGrade();
		this.receiveUser=messageLog.getReceiveUser();
		super.setCreateTime(messageLog.getCreateTime());
		super.setCreateUser(messageLog.getCreateUser());
	}
}
