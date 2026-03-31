package org.trade.agent.client;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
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

import jakarta.validation.Valid;
import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("agent/user")
@Tag(name = "用户注册", name = "用户注册")
public class UserRegController extends BladeController {

	private final IUsersService usersService;

	private final ISysClient sysClient;


	@PostMapping("/agentReg")
	@Operation(summary = "代理商注册", description = "")
	public R agentReg(@Valid @RequestBody UserRegsiterDTO userRegsiterDTO) {
		Boolean result = usersService.agentReg(userRegsiterDTO);
		return R.status(result);
	}

	@PostMapping("/userReg")
	@Operation(summary = "用户注册", description = "")
	public R userReg(@Valid @RequestBody UserRegDTO userRegDTO) {
		Boolean result = usersService.userReg(userRegDTO);
		return R.status(result);
	}

	@GetMapping("/getRegType")
	@Operation(summary = "获取用户注册类型", description = "")
	public R<String> getRegType() {
		String regResult = usersService.getRegType();
		return R.data(regResult);
	}

	@PostMapping("/sendCheckCode")
	@Operation(summary = "发送验证码", description = "")
	@ApiLog(value = "发送验证码")
	public R sendCheckCode(@Valid @RequestBody SendCheckCodeDTO sendCheckCodeDTO) {
		Boolean result = usersService.sendCheckCode(sendCheckCodeDTO);
		return R.status(result);
	}

	@PostMapping("/modifyPwd")
	@Operation(summary = "修改密码", description = "")
	@ApiLog(value = "修改密码")
	public R modifyPwd(@Valid @RequestBody ModifyPwdDTO modifyPwdDTO) {
		Boolean result = usersService.modifyPwd(modifyPwdDTO);
		return R.status(result);
	}

	@GetMapping("/countryList")
	@Operation(summary = "获取国家信息", description = "传入")
	public R<List<CountryEntity>> countryList() {
		R<List<CountryEntity>> paramValue = sysClient.getCountryList();
		return paramValue;
	}


}
