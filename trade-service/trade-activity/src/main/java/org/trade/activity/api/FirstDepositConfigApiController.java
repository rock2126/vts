
package org.trade.activity.api;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.activity.dto.FirstDepositConfigDTO;
import org.trade.activity.service.IFirstDepositConfigService;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.FirstDepositConfigVO;

import javax.validation.Valid;


@RestController
@AllArgsConstructor
@RequestMapping("activityApi/config")
@Api(value = "首充活动配置", tags = "首充活动配置")
public class FirstDepositConfigApiController extends BladeController {

	private final IFirstDepositConfigService firstDepositConfigService;

	@GetMapping("/firstDepositConfigQuery")
	@ApiOperation(value = "活动配置查询", notes = "")
	public R<FirstDepositConfigVO> firstDepositConfigQuery() {
		FirstDepositConfigVO rirstDepositConfigVO = firstDepositConfigService.firstDepositConfigQuery();
		return R.data(rirstDepositConfigVO);
	}

	@PostMapping("/saveOrUpdate")
	@ApiOperation(value = "活动配置保存/更新", notes = "")
	public R saveOrUpdate(@Valid @RequestBody FirstDepositConfigDTO firstDepositConfigDTO) {
		return R.status(firstDepositConfigService.saveOrUpdate(firstDepositConfigDTO));
	}





}
