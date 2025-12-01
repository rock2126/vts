package org.trade.crm.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.system.entity.User;
import org.trade.crm.entity.KycAuthEntity;

import java.util.List;


@Data
public class UserDetailVO {


	@ApiModelProperty(value = "实名认证集合")
	private List<KycAuthEntity> kycAuthEntityList;


	@ApiModelProperty(value = "用户信息集合")
	private List<User> userList;
}
