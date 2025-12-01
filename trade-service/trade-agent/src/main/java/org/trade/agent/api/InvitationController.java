package org.trade.agent.api;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.service.IInvitationService;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.vo.AgentAccountGroupVO;
import org.trade.agent.vo.InvitationAddVO;
import org.trade.agent.vo.InvitationVO;

import javax.validation.Valid;
import java.util.List;


@RestController
@AllArgsConstructor
@RequestMapping("agentApi/inviation")
@Api(value = "运营后台邀请链接", tags = "运营后台邀请链接")
public class InvitationController extends BladeController {

	private final IInvitationService invitationService;


	@GetMapping("/getAgentInviationLink")
	@ApiOperation(value = "代理商邀请链接", notes = "传入dto")
	public R<InvitationVO> getAgentInviationLink() {
		return R.data(invitationService.getAgentInviationLink());
	}


}
