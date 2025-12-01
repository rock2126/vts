package org.springblade.plugin.email.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.email.entity.EmailPlatFrom;

/**
 * 邮件发送者配置视图实体类
 *
 * @author Ricky
 * @since 2020-02-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "EmailPlatFromVO 对象", description = "邮件发送者配置")
public class EmailPlatFromVO extends EmailPlatFrom {
    private static final long serialVersionUID = 1L;
    /**
     * 是否启用
     */
    private String statusName;

}
