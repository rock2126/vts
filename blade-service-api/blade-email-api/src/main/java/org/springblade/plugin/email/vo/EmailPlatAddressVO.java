package org.springblade.plugin.email.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.plugin.email.entity.EmailPlatAddress;

/**
 * 邮件收件人组配置视图实体类
 *
 * @author Ricky
 * @since 2020-02-28
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "EmailPlatAddressVO 对象", description = "邮件收件人组配置")
public class EmailPlatAddressVO extends EmailPlatAddress {
    private static final long serialVersionUID = 1L;

    /**
     * 是否系统数据
     */
    private String isSysName;

}
