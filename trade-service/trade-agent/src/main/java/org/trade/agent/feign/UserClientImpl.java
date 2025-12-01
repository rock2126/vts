package org.trade.agent.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.CollectionUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.RestController;
import org.trade.agent.entity.UsersEntity;
import org.trade.agent.mapper.UsersMapper;
import org.trade.payment.LoginUserVO;
import org.trade.payment.dto.RegNotificationReqDTO;
import org.trade.payment.dto.UserInfoReqDTO;
import org.trade.payment.feign.IUserInfoClient;
import org.trade.payment.vo.UserInfoVO;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * 对外feign接口实现
 */
@RestController
@AllArgsConstructor
public class UserClientImpl implements IUserInfoClient {

	@Resource
	private UsersMapper usersMapper;

	@Override
	public R<UserInfoVO> getUserInfo(UserInfoReqDTO userInfoReqDTO) {
		UserInfoVO userInfoVO=new UserInfoVO();
		UsersEntity usersEntity=usersMapper.getUserInfo(userInfoReqDTO.getUserName());
		if(null == usersEntity){
			return  R.data(userInfoVO);
		}
		BeanUtils.copyProperties(usersEntity,userInfoVO);
		return R.data(userInfoVO);
	}

	@Override
	public R<LoginUserVO> getUserAccount(UserInfoReqDTO userInfoReqDTO) {
		LoginUserVO loginUserVO=new LoginUserVO();
		List<LoginUserVO> usersEntitys = usersMapper.selectUserAccount(userInfoReqDTO.getUserName(), null);
		if(CollectionUtil.isEmpty(usersEntitys)){
			return R.data(loginUserVO);
		}
		return R.data(usersEntitys.get(0));
	}

	@Override
	public R regNotification(RegNotificationReqDTO regNotificationReqDTO) {
		return null;
	}
}
