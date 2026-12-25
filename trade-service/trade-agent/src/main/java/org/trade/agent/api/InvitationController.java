package org.trade.agent.api;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springframework.web.bind.annotation.*;
import org.trade.agent.service.IInvitationService;
import org.trade.agent.service.ISettingsService;
import org.trade.agent.vo.AgentAccountGroupVO;
import org.trade.agent.vo.InvitationAddVO;
import org.trade.agent.vo.InvitationVO;

import jakarta.validation.Valid;
import java.util.List;


@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@RequestMapping("agentApi/inviation")
@Tag(name = "运营后台邀请链接")
public class InvitationController extends BladeController {

	private final IInvitationService invitationService;


	@GetMapping("/getAgentInviationLink")
	@Operation(summary = "代理商邀请链接", description = "传入dto")
	public R<InvitationVO> getAgentInviationLink() {
		return R.data(invitationService.getAgentInviationLink());
	}


}
