package org.springblade.plugin.license.api;

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.jsonwebtoken.lang.Assert;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.WebUtil;
import org.springblade.plugin.license.entity.WebsiteConsultEntity;
import org.springblade.plugin.license.service.IWebsiteConsultService;
import org.springblade.plugin.license.vo.WebsiteConsultSubmitVO;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

/**
 * 官网咨询 控制器
 *
 * @author trade
 * @since 2024-04-24
 */
@RestController
@AllArgsConstructor
@Tag(name = "官网咨询", name = "官网咨询接口")
@RequestMapping("licenseApi/public")
public class WebsitePublicApiController {

	private final BladeRedis bladeRedis;
	private final IWebsiteConsultService websiteConsultService;

	public static final String TMP_WEBSITE_CONSULT_IP = "tmp:website:consult:ip";

	/**
	 * 官网咨询
	 */
	@PostMapping("/websiteConsult")
	@ApiOperationSupport(order = 20)
	@Operation(summary = "官网咨询", description = "传入")
	public R consult(@Valid @RequestBody WebsiteConsultSubmitVO websiteConsultSubmit) {
		// IP 过滤 [同IP 3分钟内不能重复发送]
		String ip = WebUtil.getIP();
//		Assert.notNull(ip, "没有获取到IP");
//		Object obj = bladeRedis.get(TMP_WEBSITE_CONSULT_IP + "::" + ip);
//		Assert.isNull(obj, "同IP 3分钟内不能重复发送");

		// 保存咨询信息
		WebsiteConsultEntity websiteConsult = new WebsiteConsultEntity();
		BeanUtils.copyProperties(websiteConsultSubmit, websiteConsult);
		websiteConsult.setIp(ip);
		boolean saveOrUpdate = websiteConsultService.saveOrUpdate(websiteConsult);

//		if (saveOrUpdate) CacheUtil.put(TMP_WEBSITE_CONSULT_IP + "#180", "", ip, ip);
		return R.status(saveOrUpdate);
	}
}
