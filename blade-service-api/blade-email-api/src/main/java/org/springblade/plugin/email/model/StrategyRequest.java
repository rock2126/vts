package org.springblade.plugin.email.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.web.multipart.MultipartFile;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 模版邮件请求详情
 * @author Ricky
 * @since 2021/5/11 12:23
 */
@Data
@Accessors(chain = true)
public class StrategyRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 租户ID
	 */
	@Schema(description = "租户ID")
	private String tenantId;

	/**
	 * 策略Code
	 */
	@Schema(description = "策略Code")
	private String code;

	/**
	 * 模板需要的数据,发送模板邮件必填
	 */
	@Schema(description = "模板需要的数据,")
	private Map<String, Object> templateModel;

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
