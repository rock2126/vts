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
package org.trade.core.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.I18nUtil;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import org.trade.core.entity.AccountGroupEntity;
import org.trade.core.entity.AccountGroupSymbolsEntity;
import org.trade.core.entity.SymbolConfEntity;
import org.trade.core.enums.OrderMode;
import org.trade.core.enums.UsableStatus;
import org.trade.core.service.IAccountGroupService;
import org.trade.core.service.IAccountGroupSymbolsService;
import org.trade.core.service.ISymbolConfService;
import org.trade.core.serviceUtils.ICacheService;
import org.trade.core.vo.AccountGroupSymbolsVO;
import org.trade.core.vo.AccountGroupVO;
import org.trade.core.vo.SymbolConfVO;
import org.trade.core.vo.save.AccountGroupCloneVO;
import org.trade.core.vo.save.AccountGroupSaveVO;
import org.trade.core.vo.save.AccountGroupSymbolConfSaveVO;
import org.trade.core.wrapper.AccountGroupWrapper;
import org.trade.core.wrapper.SymbolConfWrapper;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.Map;

/**
 * 交易账户组 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("coreApi/accountGroup")
@Api(value = "交易账户组", tags = "交易账户组接口")
public class AccountGroupApiController extends BladeController {

	private final ICacheService cacheService;
	private final IAccountGroupService accountGroupService;
	private final ISymbolConfService symbolConfService;
	private final IAccountGroupSymbolsService accountGroupSymbolsService;

	/**
	 * 交易账户组 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 10)
	@PreAuth("hasPermission('core:accountGroup:detail')")
	@ApiOperation(value = "交易账户组-详情", notes = "传入id")
	public R<AccountGroupVO> detail(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		AccountGroupEntity detail = accountGroupService.getAccountGroup(id);
		Assert.notNull(detail, I18nUtil.language("validate.not_null", "accountGroup"));
		return R.data(AccountGroupWrapper.build().entityVO(detail));
	}

	/**
	 * 交易账户组 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 20)
	@PreAuth("hasPermission('core:accountGroup:list')")
	@ApiOperation(value = "交易账户组-分页", notes = "传入accountGroup")
	public R<IPage<AccountGroupVO>> list(@ApiIgnore @RequestParam Map<String, Object> accountGroup, Query query) {
		if (accountGroup.containsKey("isSimulate"))
			accountGroup.put("isSimulate", accountGroup.get("isSimulate").toString().equals("true") ? 1 : 0);
		if (accountGroup.containsKey("orderMode"))
			accountGroup.put("orderMode", OrderMode.valueOf((String) accountGroup.get("orderMode")).getCode());
		accountGroup.put("isDeleted", 0);
		IPage<AccountGroupEntity> pages = accountGroupService.page(Condition.getPage(query), Condition.getQueryWrapper(accountGroup, AccountGroupEntity.class));
		return R.data(AccountGroupWrapper.build().pageVO(pages));
	}

	/**
	 * 交易账户组 新增
	 */
	@ApiLog(value = "交易账户组-新增")
	@PostMapping("/add")
	@ApiOperationSupport(order = 30)
	@PreAuth("hasPermission('core:accountGroup:add')")
	@ApiOperation(value = "交易账户组-新增", notes = "传入accountGroup")
	public R add(@Valid @RequestBody AccountGroupSaveVO accountGroupSave) {
		validateRepeat(accountGroupSave.getGroupCode(), accountGroupSave.getId());

		AccountGroupEntity accountGroup = new AccountGroupEntity();
		BeanUtils.copyProperties(accountGroupSave, accountGroup);
		accountGroup.setStatus(UsableStatus.ENABLE);
		return R.status(accountGroupService.saveOrUpdate(accountGroup));
	}

	/**
	 * 交易账户组 修改
	 */
	@ApiLog(value = "交易账户组-修改")
	@PostMapping("/update")
	@ApiOperationSupport(order = 35)
	@PreAuth("hasPermission('core:accountGroup:update')")
	@ApiOperation(value = "交易账户组-修改", notes = "传入accountGroup")
	public R update(@Valid @RequestBody AccountGroupSaveVO accountGroupSave) {
		AccountGroupEntity accountGroup = accountGroupService.getById(accountGroupSave.getId());
		Assert.notNull(accountGroup, I18nUtil.language("validate.not_null", "accountGroup"));
		validateRepeat(accountGroupSave.getGroupCode(), accountGroupSave.getId());
		BeanUtils.copyProperties(accountGroupSave, accountGroup);
		boolean update = accountGroupService.updateById(accountGroup);
		// 移除账户组缓存
		if (update) cacheService.clearAccountGroup(accountGroup.getId());
		return R.status(update);
	}

	/**
	 * 交易账户组 克隆
	 */
	@ApiLog(value = "交易账户组-克隆")
	@PostMapping("/clone")
	@ApiOperationSupport(order = 36)
	@PreAuth("hasPermission('core:accountGroup:clone')")
	@ApiOperation(value = "交易账户组-克隆", notes = "传入id")
	public R clone(@Valid @RequestBody AccountGroupCloneVO accountGroupClone) {
		validateRepeat(accountGroupClone.getGroupCode(), accountGroupClone.getId());
		Boolean clone = accountGroupService.accountGroupClone(accountGroupClone);
		return R.status(clone);
	}

	/**
	 * 交易品种组名重复校验
	 * @param groupCode
	 * @param accountGroupId
	 */
	private void validateRepeat(String groupCode, Long accountGroupId) {
		// 交易品种组名重复校验
		QueryWrapper<AccountGroupEntity> queryWrapper = new QueryWrapper<>();
		if (accountGroupId != null) queryWrapper.ne("id", accountGroupId);
		queryWrapper.eq("group_code", groupCode);
		queryWrapper.eq("is_deleted", 0);
		long count = accountGroupService.count(queryWrapper);
		Assert.isTrue(count == 0, I18nUtil.language("core.account_group_code_repeat"));
	}

	/**
	 * 交易账户组 删除
	 */
	@ApiLog(value = "交易账户组-删除")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 40)
	@PreAuth("hasPermission('core:accountGroup:remove')")
	@ApiOperation(value = "交易账户组-删除", notes = "传入id")
	public R remove(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		Boolean delete = accountGroupService.deleteGroupAndConf(id);
		// 移除账户组缓存
		if (delete) cacheService.clearAccountGroup(id);
		return R.status(delete);
	}

	/**
	 * 交易账户组关联产品 分页
	 */
	@GetMapping("/symbol/list")
	@ApiOperationSupport(order = 50)
	@PreAuth("hasPermission('core:accountGroup:symbol:list')")
	@ApiOperation(value = "交易账户组关联产品-分页", notes = "传入accountGroupSymbols")
	public R<IPage<AccountGroupSymbolsVO>> symbolList(@ApiParam(value = "账户组id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long accountGroupId, Query query) {
		AccountGroupSymbolsVO accountGroupSymbols = new AccountGroupSymbolsVO();
		accountGroupSymbols.setAccountGroupId(accountGroupId);
		IPage<AccountGroupSymbolsVO> pages = accountGroupSymbolsService.selectAccountGroupSymbolsPage(Condition.getPage(query), accountGroupSymbols);
		return R.data(pages);
	}

	/**
	 * 交易账户组关联产品 新增/修改
	 */
	@ApiLog(value = "交易账户组关联产品-新增/修改")
	@PostMapping("/symbol/save")
	@ApiOperationSupport(order = 60)
	@PreAuth("hasPermission('core:accountGroup:symbol:save')")
	@ApiOperation(value = "交易账户组关联产品-新增/修改", notes = "传入accountGroupSymbols")
	public R symbolSave(@Valid @RequestBody AccountGroupSymbolsEntity accountGroupSymbols) {
		boolean save = accountGroupSymbolsService.saveOrUpdate(accountGroupSymbols);
		// 更新交易品种点差
		if (save) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(save);
	}

	/**
	 * 交易账户组关联产品 默认/自定义开关
	 */
	@ApiLog(value = "交易账户组关联产品-默认/自定义开关")
	@GetMapping("/symbol/switch")
	@ApiOperationSupport(order = 70)
	@PreAuth("hasPermission('core:accountGroup:symbol:switch')")
	@ApiOperation(value = "交易账户组关联产品-默认/自定义开关", notes = "传入id和isDefault")
	public R symbolSwitch(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id,
						  @ApiParam(value = "是否默认配置", required = true) @NotNull(message = "{param.not_null}") @RequestParam Boolean isDefault) {
		AccountGroupSymbolsEntity accountGroupSymbols = accountGroupSymbolsService.getById(id);
		Assert.notNull(accountGroupSymbols, I18nUtil.language("validate.not_null", "accountGroupSymbols"));
		accountGroupSymbols.setIsDefault(isDefault);
		boolean save = accountGroupSymbolsService.saveOrUpdate(accountGroupSymbols);
		// 更新交易品种点差
		if (save) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(save);
	}

	/**
	 * 交易账户组关联产品 删除
	 */
	@ApiLog(value = "交易账户组关联产品-删除")
	@GetMapping("/symbol/delete")
	@ApiOperationSupport(order = 80)
	@PreAuth("hasPermission('core:accountGroup:symbol:delete')")
	@ApiOperation(value = "交易账户组关联产品-删除", notes = "传入id")
	public R symbolDelete(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		AccountGroupSymbolsEntity accountGroupSymbols = accountGroupSymbolsService.getById(id);
		Assert.notNull(accountGroupSymbols, I18nUtil.language("validate.not_null", "accountGroupSymbols"));
		accountGroupSymbols.setIsDeleted(true);
		boolean remove = accountGroupSymbolsService.saveOrUpdate(accountGroupSymbols);
		// 更新交易品种点差
		if (remove) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(remove);
	}

	/**
	 * 交易账户组关联产品配置 详情
	 */
	@GetMapping("/conf/detail")
	@ApiOperationSupport(order = 90)
	@PreAuth("hasPermission('core:accountGroup:symbol:detail')")
	@ApiOperation(value = "交易账户组关联产品配置-详情", notes = "传入id")
	public R<SymbolConfVO> confDetail(@ApiParam(value = "主键id", required = true) @NotNull(message = "{param.not_null}") @RequestParam Long id) {
		SymbolConfEntity detail = symbolConfService.getById(id);
		return R.data(SymbolConfWrapper.build().entityVO(detail));
	}

	/**
	 * 交易账户组关联产品配置 修改
	 */
	@ApiLog(value = "交易账户组关联产品配置-修改")
	@PostMapping("/conf/edit")
	@ApiOperationSupport(order = 100)
	@PreAuth("hasPermission('core:accountGroup:symbol:edit')")
	@ApiOperation(value = "交易账户组关联产品配置-修改", notes = "传入symbolConf")
	public R confEdit(@Valid @RequestBody AccountGroupSymbolConfSaveVO accountGroupSymbolConfSave) {
		Boolean save = accountGroupSymbolsService.confEdit(accountGroupSymbolConfSave);
		// 更新交易品种点差
		if (save) accountGroupSymbolsService.updateRedisSymbolConf();
		return R.status(save);
	}

}
