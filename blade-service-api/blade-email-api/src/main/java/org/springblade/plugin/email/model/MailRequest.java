package org.springblade.plugin.email.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;

/**
 * 邮件请求详情
 *
 * @author Ricky
 * @since 2021/5/11 10:21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MailRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 邮件主题
	 */
	@Schema(description = "邮件主题")
	private String subject;

	/**
	 * 发件人
	 */
	@Schema(description = "发件人")
	private String from;

	/**
	 * 收件人，多个收件人用逗号分隔，最多100个
	 */
	@Schema(description = "收件人，多个收件人用逗号分隔，最多100个")
	private String to;

	/**
	 * 抄送人
	 */
	@Schema(description = "抄送人")
	private String cc;

	/**
	 * 密送人
	 */
	@Schema(description = "密送人")
	private String bcc;

	/**
	 * html邮件内容
	 */
	private String htmlContent;

	/**
	 * text邮件内容
	 */
	private String textContent;

	/**
	 * 邮件附件
	 */
	@JsonIgnore
	@Schema(description = "邮件附件")
	private MultipartFile[] multipartFiles;

	/**
	 * 附件地址
	 */
	@JsonIgnore
	@Schema(description = "附件地址")
	List<ComAttach> attaches;
}
