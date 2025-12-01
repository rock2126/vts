/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.trade.crm.api;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.RedisLockConstant;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.system.feign.IRoleClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.dto.ManagerDTO;
import org.trade.crm.dto.VerifyGoogleCodeDTO;
import org.trade.crm.dto.VerifySecretDTO;
import org.trade.crm.service.IManagerService;
import org.trade.crm.vo.GoogleSecretVo;
import org.trade.crm.vo.ResetGoogleDTO;
import org.trade.crm.vo.save.ManagerSaveVO;
import org.trade.crm.vo.search.ManagerSearchVO;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Iterator;

/**
 * 系统用户 控制器
 *
 * @author trade
 * @since 2024-05-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("crmApi/manager")
@Api(value = "系统用户", tags = "系统用户接口")
public class ManagerApiController extends BladeController {

	private final IManagerService managerService;
	private final IRoleClient roleClient;

	/**
	 * 系统用户-详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('crm:manager:detail')")
	@ApiOperation(value = "系统用户-详情", notes = "传入manager")
	public R<ManagerDTO> detail(@ApiParam(value = "主键id", required = true) @NotNull @RequestParam Long id) {
		ManagerSearchVO managerSearch = new ManagerSearchVO();
		managerSearch.setManagerId(id);
		Query query = new Query();
		query.setCurrent(1);
		query.setSize(10);
		IPage<ManagerDTO> pages = managerService.selectManagerPage(Condition.getPage(query), managerSearch);
		Assert.isTrue(pages.getTotal() > 0, I18nUtil.language("validate.not_null", "managerSearch"));
		return R.data(pages.getRecords().get(0));
	}

	/**
	 * 系统用户-自定义分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('crm:manager:list')")
	@ApiOperation(value = "系统用户-分页", notes = "传入manager")
	public R<IPage<ManagerDTO>> page(ManagerSearchVO managerSearch, Query query) {
		IPage<ManagerDTO> pages = managerService.selectManagerPage(Condition.getPage(query), managerSearch);
		return R.data(pages);
	}

	/**
	 * 系统用户-新增
	 */
	@ApiLog(value = "系统用户-新增")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('crm:manager:submit')")
	@ApiOperation(value = "系统用户-新增", notes = "传入manager")
	public R submit(@Valid @RequestBody ManagerSaveVO managerSaveVO) {
		return R.status(managerService.managerSave(managerSaveVO));
	}

	/**
	 * 系统用户-修改
	 */
	@ApiLog(value = "系统用户-修改")
	@PostMapping("/update")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('crm:manager:update')")
	@ApiOperation(value = "系统用户-修改", notes = "传入manager")
	public R update(@Valid @RequestBody ManagerSaveVO managerSaveVO) {
		Assert.notNull(managerSaveVO.getId(), I18nUtil.language("validate.not_null", "id"));
		return R.status(managerService.managerUpdate(managerSaveVO));
	}

	/**
	 * 系统用户-删除
	 */
	@ApiLog(value = "系统用户-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 50)
	@PreAuth("hasPermission('crm:manager:remove')")
	@ApiOperation(value = "系统用户-逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @NotNull @RequestParam String ids) {
		R<Boolean> returnR = managerService.managerDelete(ids);
		return R.status(returnR.isSuccess() && returnR.getData());
	}

	/**
	 * 获取角色树
	 */
	@GetMapping("/role-function")
	@ApiOperationSupport(order = 60)
	@PreAuth("hasPermission('crm:manager:role-function')")
	@ApiOperation(value = "获取角色树", notes = "获取角色树")
	public R<JSONArray> roleFunction() {
		R<String> roleFunctionR = roleClient.getRoleFunction();
		if (JSON.isValidArray(roleFunctionR.getData())) {
			JSONArray treeJSON = JSON.parseArray(roleFunctionR.getData());

			// 剔除客户用户角色
			Iterator treeIterator = treeJSON.iterator();
			while (treeIterator.hasNext()) {
				JSONObject roleJson = (JSONObject) treeIterator.next();
//				if (!roleJson.getString("id").equals("1817866274377117697")) {
//					treeIterator.remove();
//				}
				if (roleJson.getString("id").equals("1816726916483854337")
					&& roleJson.containsKey("hasChildren") && roleJson.getBoolean("hasChildren")
					&& roleJson.containsKey("children") && roleJson.getJSONArray("children").size() > 0) {
					Iterator childrenIterator = roleJson.getJSONArray("children").iterator();
					while (childrenIterator.hasNext()) {
						JSONObject roleChildren = (JSONObject) childrenIterator.next();
						if (roleChildren.getString("id").equals("1792377441658871810")) {
							childrenIterator.remove();
							break;
						}
					}
				}
			}
			return R.data(treeJSON);
		}
		return R.data(null);
	}

	@ApiLog(value = "创建/获取谷歌验证秘钥")
	@PostMapping("/createGoogleScret")
	@ApiOperationSupport(order = 70)
	//@PreAuth("hasPermission('crm:manager:create-googlescret')")
	@ApiOperation(value = "创建/获取谷歌验证秘钥", notes = "用户ID")
	//@RedisLock(value = RedisLockConstant.GOOGLE_BIND_CREATE, param = "#userId")
	public R<GoogleSecretVo> createGoogleScret(@ApiParam(value = "用户ID", required = true) @NotNull @RequestParam Long userId) {
		R<GoogleSecretVo> googleSecretVoR = managerService.createGoogleScret(userId);
		return googleSecretVoR;
	}

	@ApiLog(value = "绑定谷歌验证码")
	@PostMapping("/verifyGoogleScret")
	@ApiOperationSupport(order = 80)
	@ApiOperation(value = "绑定谷歌验证码", notes = "")
	//@PreAuth("hasPermission('crm:manager:verify-googlescret')")
	public R verifyGoogleScret(@Valid @RequestBody VerifySecretDTO verifySecretDTO) {
		return R.data(managerService.verifyGoogleScret(verifySecretDTO));
	}


	@ApiLog(value = "重置谷歌验证码")
	@PostMapping("/resetMchGoogle")
	@ApiOperationSupport(order = 90)
	@ApiOperation(value = "重置谷歌验证码", notes = "")
	//@PreAuth("hasPermission('crm:manager:resetgoogle')")
	public R<Boolean> resetMchGoogle(@Valid @RequestBody ResetGoogleDTO resetGoogleDTO){
		return  R.data(managerService.resetGoogle(resetGoogleDTO));
	}


	@ApiLog(value = "登录成功验证谷歌验证码")
	@GetMapping("/checkGoogleCode")
	@ApiOperationSupport(order = 90)
	//@PreAuth("hasPermission('crm:manager:check')")
	@ApiOperation(value = "登录成功验证谷歌验证码", notes = "")
	public R<Boolean> checkGoogleCode(VerifyGoogleCodeDTO resetGoogleDTO){
		return  R.data(managerService.checkGoogleCode(resetGoogleDTO));
	}


//	@ApiLog(value = "是否绑定")
	@GetMapping("/isBind")
	@ApiOperationSupport(order = 90)
	//@PreAuth("hasPermission('crm:manager:isbind')")
	@ApiOperation(value = "是否已绑定谷歌验证码", notes = "")
	public R<Boolean> isBind(@ApiParam(value = "用户ID", required = true) @NotNull @RequestParam Long userId){
		return  R.data(managerService.userId(userId));
	}



}
