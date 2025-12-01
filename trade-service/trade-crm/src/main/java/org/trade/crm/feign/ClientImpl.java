package org.trade.crm.feign;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.jsonwebtoken.lang.Assert;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.system.entity.User;
import org.springblade.system.feign.IUserClient;
import org.springblade.system.feign.IUserSearchClient;
import org.springblade.system.vo.PasswordSubmitVO;
import org.springblade.system.vo.SelectUserAccountVO;
import org.springframework.beans.BeanUtils;
import org.trade.crm.entity.ClientGroupEntity;
import org.trade.crm.service.IClientGroupService;
import org.trade.crm.service.IClientService;
import org.springblade.core.tool.api.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import org.trade.crm.entity.ClientEntity;
import org.trade.crm.vo.ClientSaveReqVO;
import org.trade.crm.vo.UserDetailVO;
import org.trade.crm.vo.save.ClientSaveVO;

import javax.annotation.Resource;
import java.util.List;

@RestController
@AllArgsConstructor
public class ClientImpl implements IClient {

	@Autowired
	private IClientService clientService;

	@Autowired
	private IUserClient userClient;

	@Autowired
	private IUserSearchClient userSearchClient;

	@Resource
	private IClientGroupService clientGroupService;


	@Override
	public R<ClientEntity> getClientInfo(Long clientId) {
		ClientEntity clientEntity = clientService.getClientInfo(clientId);
		return R.data(clientEntity);
	}


	@Override
	public R<UserDetailVO> getUserDetailList(List<Long> userIdList) {
		return clientService.getUserDetailList(userIdList);
	}

	@Override
	public R<String> register(ClientSaveReqVO clientSaveReqVO) {
		// 根据识别码查询客户组
		QueryWrapper<ClientGroupEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("code", clientSaveReqVO.getCode());
		ClientGroupEntity clientGroup = clientGroupService.getOne(queryWrapper);
		Assert.notNull(clientGroup, I18nUtil.language("validate.not_null", "clientGroup"));
		clientSaveReqVO.setClientGroupId(clientGroup.getId());
		clientSaveReqVO.setPhoneAreaCode(clientSaveReqVO.getPhoneAreaCode());
		clientSaveReqVO.setPhone(clientSaveReqVO.getPhone());
		clientSaveReqVO.setEmail(clientSaveReqVO.getEmail());
		clientSaveReqVO.setPassword(clientSaveReqVO.getPassword());
		clientSaveReqVO.setCountry(clientSaveReqVO.getCountry());
		ClientSaveVO clientSaveVO = new ClientSaveVO();
		BeanUtils.copyProperties(clientSaveReqVO, clientSaveVO);
		try {
			String uid = clientService.clientSave(clientSaveVO);
			return R.data(uid);
		} catch (Exception e) {
			return R.fail(e.getMessage());
		}
	}

	@Override
	public R modifyPwd(ClientSaveReqVO clientSaveReqVO) {
		R<List<String>> accountListR = userSearchClient.selectUserAccount(new SelectUserAccountVO(clientSaveReqVO.getPhone(), null));
		if (!accountListR.isSuccess()) {
			return R.status(accountListR.isSuccess());
		}
		if (accountListR.getData() == null) {
			throw new IllegalArgumentException("账号不存在");
		}
		R<User> userR = userClient.userByAccount("000000", accountListR.getData().get(0));
		User user = userR.getData();
		PasswordSubmitVO passwordSubmitVO = new PasswordSubmitVO();
		passwordSubmitVO.setUserId(user.getId());
		passwordSubmitVO.setPassword(clientSaveReqVO.getPassword());
		return userClient.editPassword(passwordSubmitVO);
	}


}
