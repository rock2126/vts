package org.trade.crm.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springblade.system.entity.User;
import org.trade.crm.entity.KycAuthEntity;

import java.util.List;


@Data
public class UserDetailVO {


	@Schema(description = "实名认证集合")
	private List<KycAuthEntity> kycAuthEntityList;


	@Schema(description = "用户信息集合")
	private List<User> userList;
}
