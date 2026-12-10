package org.trade.core.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.core.service.CorporateActionService;

import java.util.List;
import java.util.Map;

/**
 * 公司行动（现金分红）CRM 接口
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("coreApi/corporate-action")
@Tag(name = "公司行动接口")
@PreAuth("hasAnyRole('administrator') or hasPermission('corporate-action')")
public class CorporateActionApiController extends BladeController {

	private final CorporateActionService corporateActionService;

	@GetMapping("/symbols")
	@Operation(summary = "公司行动-可选交易品种列表")
	public R<List<Map<String, Object>>> symbols(@RequestParam(required = false) String symbolType) {
		return R.data(corporateActionService.listSymbols(symbolType));
	}

	@GetMapping("/events")
	@Operation(summary = "公司行动-事件分页列表")
	public R<CorporateActionService.PageResult> events(
		@RequestParam(required = false) String eventName,
		@RequestParam(required = false) String symbolType,
		@RequestParam(required = false) String status,
		@RequestParam(defaultValue = "1") long current,
		@RequestParam(defaultValue = "20") long size
	) {
		return R.data(corporateActionService.pageEvents(eventName, symbolType, status, current, size));
	}

	@ApiLog(value = "公司行动-保存事件")
	@PostMapping("/events/save")
	@Operation(summary = "公司行动-创建或编辑事件")
	public R<Map<String, Object>> saveEvent(@RequestBody CorporateActionService.EventRequest req) {
		return R.data(corporateActionService.saveEvent(req, currentOperator()));
	}

	@ApiLog(value = "公司行动-生成持仓快照")
	@PostMapping("/events/{id}/snapshot")
	@Operation(summary = "公司行动-生成持仓快照")
	public R<Map<String, Object>> snapshot(@PathVariable Long id) {
		return R.data(corporateActionService.generateSnapshot(id));
	}

	@ApiLog(value = "公司行动-提交审核")
	@PostMapping("/events/{id}/submit")
	@Operation(summary = "公司行动-提交审核")
	public R<Boolean> submit(@PathVariable Long id) {
		corporateActionService.submitForReview(id);
		return R.data(true);
	}

	@ApiLog(value = "公司行动-审核通过")
	@PostMapping("/events/{id}/approve")
	@Operation(summary = "公司行动-审核通过")
	public R<Boolean> approve(
		@PathVariable Long id,
		@RequestBody(required = false) CorporateActionService.ReviewRequest req
	) {
		corporateActionService.approveEvent(id, req == null ? null : req.remark(), currentOperator());
		return R.data(true);
	}

	@ApiLog(value = "公司行动-审核驳回")
	@PostMapping("/events/{id}/reject")
	@Operation(summary = "公司行动-审核驳回")
	public R<Boolean> reject(
		@PathVariable Long id,
		@RequestBody(required = false) CorporateActionService.ReviewRequest req
	) {
		corporateActionService.rejectEvent(id, req == null ? null : req.remark(), currentOperator());
		return R.data(true);
	}

	@ApiLog(value = "公司行动-删除事件")
	@PostMapping("/events/{id}/delete")
	@Operation(summary = "公司行动-删除草稿事件")
	public R<Boolean> delete(@PathVariable Long id) {
		corporateActionService.deleteEvent(id);
		return R.data(true);
	}

	@GetMapping("/adjustments")
	@Operation(summary = "公司行动-现金调整明细分页列表")
	public R<CorporateActionService.PageResult> adjustments(
		@RequestParam(required = false) String tradeAccountId,
		@RequestParam(required = false) String eventName,
		@RequestParam(required = false) String symbol,
		@RequestParam(required = false) String buySell,
		@RequestParam(required = false) String status,
		@RequestParam(required = false) String startTime,
		@RequestParam(required = false) String endTime,
		@RequestParam(required = false) Long eventId,
		@RequestParam(defaultValue = "1") long current,
		@RequestParam(defaultValue = "20") long size
	) {
		return R.data(corporateActionService.pageAdjustments(
			tradeAccountId, eventName, symbol, buySell, status, startTime, endTime, eventId, current, size
		));
	}

	@ApiLog(value = "公司行动-执行余额调整")
	@PostMapping("/adjustments/execute")
	@Operation(summary = "公司行动-批量或按事件执行余额调整")
	public R<CorporateActionService.ExecuteSummary> execute(@RequestBody CorporateActionService.ExecuteRequest req) {
		return R.data(corporateActionService.executeAdjustments(req, currentOperator()));
	}

	@ApiLog(value = "公司行动-跳过调整明细")
	@PostMapping("/adjustments/{id}/skip")
	@Operation(summary = "公司行动-跳过单条现金调整明细")
	public R<Boolean> skip(@PathVariable Long id) {
		corporateActionService.skipAdjustment(id, currentOperator());
		return R.data(true);
	}

	private String currentOperator() {
		String account = AuthUtil.getUserAccount();
		return account != null && !account.isBlank() ? account : "admin";
	}
}
