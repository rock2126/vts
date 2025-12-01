package org.trade.agent.client;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.tool.api.R;
import org.springblade.system.entity.CountryEntity;
import org.springblade.system.feign.ISysClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.dto.ModifyPwdDTO;
import org.trade.agent.dto.SendCheckCodeDTO;
import org.trade.agent.dto.UserRegDTO;
import org.trade.agent.dto.UserRegsiterDTO;
import org.trade.agent.service.IUsersService;

import javax.validation.Valid;
import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("agent/user")
@Api(value = "用户注册", tags = "用户注册")
public class UserRegController extends BladeController {

	private final IUsersService usersService;

	private final ISysClient sysClient;


	@PostMapping("/agentReg")
	@ApiOperation(value = "代理商注册", notes = "")
	public R agentReg(@Valid @RequestBody UserRegsiterDTO userRegsiterDTO) {
		Boolean result = usersService.agentReg(userRegsiterDTO);
		return R.status(result);
	}

	@PostMapping("/userReg")
	@ApiOperation(value = "用户注册", notes = "")
	public R userReg(@Valid @RequestBody UserRegDTO userRegDTO) {
		Boolean result = usersService.userReg(userRegDTO);
		return R.status(result);
	}

	@GetMapping("/getRegType")
	@ApiOperation(value = "获取用户注册类型", notes = "")
	public R<String> getRegType() {
		String regResult = usersService.getRegType();
		return R.data(regResult);
	}

	@PostMapping("/sendCheckCode")
	@ApiOperation(value = "发送验证码", notes = "")
	@ApiLog(value = "发送验证码")
	public R sendCheckCode(@Valid @RequestBody SendCheckCodeDTO sendCheckCodeDTO) {
		Boolean result = usersService.sendCheckCode(sendCheckCodeDTO);
		return R.status(result);
	}

	@PostMapping("/modifyPwd")
	@ApiOperation(value = "修改密码", notes = "")
	@ApiLog(value = "修改密码")
	public R modifyPwd(@Valid @RequestBody ModifyPwdDTO modifyPwdDTO) {
		Boolean result = usersService.modifyPwd(modifyPwdDTO);
		return R.status(result);
	}

	@GetMapping("/countryList")
	@ApiOperation(value = "获取国家信息", notes = "传入")
	public R<List<CountryEntity>> countryList() {
		R<List<CountryEntity>> paramValue = sysClient.getCountryList();
		return paramValue;
	}


}
