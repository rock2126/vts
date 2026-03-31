package org.trade.crm.client;

import com.tencentcloudapi.faceid.v20180301.models.DetectAuthResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springframework.web.bind.annotation.*;
import org.trade.crm.constant.TencentFaceidProperties;
import org.trade.crm.dto.FaceAuthDTO;
import org.trade.crm.dto.FaceAuthUpdateDTO;
import org.trade.crm.service.IKycAuthService;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;

@RestController
@AllArgsConstructor
@RequestMapping("crmClient/face")
@PreAuth("hasAnyRole('client')")
@Tag(name = "人脸核身", name = "人脸核身接口")
public class FaceAuthController extends BladeController {

	private final IKycAuthService kycAuthService;

	@Resource
	private TencentFaceidProperties tencentFaceidProperties;

	@PostMapping("/getFaceAuthUrl")
	@Operation(summary = "获取人脸核身URL", description = "传入")
	public R<DetectAuthResponse> getFaceAuthUrl(@Valid  @RequestBody FaceAuthDTO faceAuthDTO) {
		return R.data(kycAuthService.getFaceAuthUrl(faceAuthDTO));
	}

	@PostMapping("/updateFaceResult")
	@Operation(summary = "触发跳传后调的接口", description = "传入")
	public R updateFaceResult(@Valid @RequestBody FaceAuthUpdateDTO faceAuthUpdateDTO) {
		return R.status(kycAuthService.updateFaceResult(faceAuthUpdateDTO));
	}

}
