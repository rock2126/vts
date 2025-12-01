package org.springblade.plugin.email.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.plugin.email.entity.EmailStrategy;
import org.springblade.plugin.email.service.IEmailStrategyService;
import org.springblade.plugin.email.vo.EmailStrategyVO;
import org.springblade.plugin.email.wrapper.EmailStrategyWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 邮件发送策略 控制器
 *
 * @author Ricky
 * @since 2020-02-28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/strategy")
@Api(value = "邮件发送策略", tags = "邮件发送策略接口")
public class EmailStrategyController extends BladeController {

	private IEmailStrategyService strategyService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入strategy")
	public R<EmailStrategyVO> detail(EmailStrategy emailStrategy) {
		EmailStrategy detail = strategyService.getOne(Condition.getQueryWrapper(emailStrategy));
		return R.data(EmailStrategyWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 邮件发送策略
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入strategy")
	public R<IPage<EmailStrategyVO>> list(EmailStrategy emailStrategy, Query query) {
		IPage<EmailStrategy> pages = strategyService.page(Condition.getPage(query), Condition.getQueryWrapper(
				emailStrategy));
		return R.data(EmailStrategyWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 邮件发送策略
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入strategy")
	public R<IPage<EmailStrategyVO>> page(EmailStrategyVO strategyVO, Query query) {
		IPage<EmailStrategyVO> pages = strategyService.selectStrategyPage(Condition.getPage(query), strategyVO);
		return R.data(pages);
	}

	/**
	 * 新增 邮件发送策略
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入strategy")
	public R save(@Valid @RequestBody EmailStrategy emailStrategy) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(strategyService.save(emailStrategy));
	}

	/**
	 * 修改 邮件发送策略
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入strategy")
	public R update(@Valid @RequestBody EmailStrategy emailStrategy) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(strategyService.updateById(emailStrategy));
	}

	/**
	 * 新增或修改 邮件发送策略
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入strategy")
	public R submit(@Valid @RequestBody EmailStrategy emailStrategy) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(strategyService.saveOrUpdate(emailStrategy));
	}


	/**
	 * 删除 邮件发送策略
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(strategyService.deleteLogic(Func.toLongList(ids)));
	}
	/**
	 * 下拉数据源
	 */
	@GetMapping("/select")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "下拉数据源")
	public R<List<EmailStrategy>> select() {
		List<EmailStrategy> list = strategyService.list();
		return R.data(list);
	}

}
