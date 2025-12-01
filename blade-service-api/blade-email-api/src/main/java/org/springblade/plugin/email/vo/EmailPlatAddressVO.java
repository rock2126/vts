package org.springblade.plugin.email.vo;

import io.swagger.annotations.ApiModel;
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
@ApiModel(value = "EmailPlatAddressVO 对象", description = "邮件收件人组配置")
public class EmailPlatAddressVO extends EmailPlatAddress {
    private static final long serialVersionUID = 1L;

    /**
     * 是否系统数据
     */
    private String isSysName;

}
