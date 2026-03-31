
package org.trade.activity.client;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.trade.activity.dto.FirstDepositOrderDTO;
import org.trade.activity.dto.MyActivityListDTO;
import org.trade.activity.service.IFirstDepositOrderService;
import org.trade.activity.vo.FirstDepositOrderVO;
import org.trade.activity.vo.MyActivityListVO;

@RestController
@AllArgsConstructor
@RequestMapping("activityClient/order")
@Tag(name = "客户端活动", name = "客户端活动")
public class ClientDepositOrderApiController extends BladeController {

	private final IFirstDepositOrderService firstDepositOrderService;

	@GetMapping("/getMyActivityList")
	@Operation(summary = "我的活动列表", description = "")
	public R<IPage<MyActivityListVO>> getMyActivityList(Query query, MyActivityListDTO myActivityListDTO) {
		IPage<MyActivityListVO> pages = firstDepositOrderService.myActivityPage(Condition.getPage(query),myActivityListDTO);
		return R.data(pages);
	}



}
