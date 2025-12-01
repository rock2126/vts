package org.springblade.plugin.message.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.core.mp.base.BaseEntity;
import org.springblade.plugin.message.enums.MessageGradeEnum;
import org.springblade.plugin.message.enums.MessageTypeEnum;
import org.springblade.plugin.message.params.MessageParams;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;


/**
 * 消息详情表实体类
 *
 * @author weikun
 * @since 2021-05-08
 */
@Data
@TableName("blade_message_log")
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "消息记录表", description = "消息记录表")
public class MessageLog extends BaseEntity {

	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value =  "主键id")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private Long id;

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
	 * 类型
	 */
	@ApiModelProperty(value = "类型")
	private MessageTypeEnum type;

	/**
	 * 消息等级
	 */
	@ApiModelProperty(value = "消息等级")
	private MessageGradeEnum grade;

	/**
	 * 接收人id
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "接收人id")
	private Long receiveUser;

	/**
	 * 接收群id
	 */
	@ApiModelProperty(value = "接收群id 逗号分隔数组")
	private String receiveGroup;


	/**
	 * 接收人名称
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "接收人名称")
	private String receiveUserName;

	/**
	 * 接收部门名称
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "接收部门/角色 名称")
	private List<String> receiveGroupName;


	/**
	 * 接收部门id集合
	 */
	@TableField(exist = false)
	@ApiModelProperty(value = "接收部门/角色 id集合")
	private List<Long> receiveGroupList;

	public MessageLog(){}


	public MessageLog(MessageParams messageParams) {
		this.title = messageParams.getTitle();
		//群消息记录数据库寸逗号分隔字符串
//		if (messageParams.getType().equals(MessageTypeEnum.GROUP.getCode())||messageParams.getType().equals(MessageTypeEnum.ROLE.getCode())) {
//			this.receiveGroup = StringUtils.arrayToDelimitedString(messageParams.getReceiveGroupList().toArray(), ",");
//			this.receiveGroupList = messageParams.getReceiveGroupList();
//		}
		this.content = messageParams.getContent();
		this.type = messageParams.getType();
		this.grade = messageParams.getGrade();
		this.receiveUser = messageParams.getReceiveUser();
		super.setCreateTime(new Date());
	}
}
