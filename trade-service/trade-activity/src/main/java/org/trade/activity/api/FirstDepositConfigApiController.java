
package org.trade.activity.api;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.activity.dto.FirstDepositConfigDTO;
import org.trade.activity.service.IFirstDepositConfigService;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.FirstDepositConfigVO;

import jakarta.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("activityApi/config")
@Tag(name = "首充活动配置", name = "首充活动配置")
public class FirstDepositConfigApiController extends BladeController {

	private final IFirstDepositConfigService firstDepositConfigService;

	@GetMapping("/firstDepositConfigQuery")
	@Operation(summary = "活动配置查询", description = "")
	public R<FirstDepositConfigVO> firstDepositConfigQuery() {
		FirstDepositConfigVO rirstDepositConfigVO = firstDepositConfigService.firstDepositConfigQuery();
		return R.data(rirstDepositConfigVO);
	}

	@PostMapping("/saveOrUpdate")
	@Operation(summary = "活动配置保存/更新", description = "")
	public R saveOrUpdate(@Valid @RequestBody FirstDepositConfigDTO firstDepositConfigDTO) {
		return R.status(firstDepositConfigService.saveOrUpdate(firstDepositConfigDTO));
	}





}
