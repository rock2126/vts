package org.trade.agent.client;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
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
@RequestMapping("agent/inviation")
@Tag(name = "代理商后台邀请", name = "代理商后台邀请")
public class ClientInvitationController extends BladeController {

	private final IInvitationService invitationService;


	@GetMapping("/invitationList")
	@Operation(summary = "代理商邀请列表", description = "传入dto")
	public R<List<InvitationVO>> invitationList() {
		return R.data(invitationService.invitationList());
	}



}
