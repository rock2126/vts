package org.springblade.plugin.email.controller;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.dto.EmailTemplateDTO;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.vo.EmailTemplateVO;
import org.springblade.plugin.email.vo.TemplateEmailVO;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

import static org.springblade.plugin.email.constant.EmailConstant.EMAIL_CACHE;

/**
 * 邮件内容模版 控制器
 *
 * @author Ricky
 * @since 2020-02-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/template")
@Tag(name = "邮件内容模版", name = "邮件内容模版接口")
public class EmailTemplateController extends BladeController {

	private IEmailTemplateService templateService;

	private final ISendFeignService sendFeignService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@Operation(summary = "详情", description = "传入template")
	public R<EmailTemplate> detail(EmailTemplate emailTemplate) {
		EmailTemplate detail = templateService.getOne(Condition.getQueryWrapper(emailTemplate));
		return R.data(detail);
	}

	/**
	 * 分页 邮件内容模版
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@Operation(summary = "分页", description = "传入template")
	public R<IPage<EmailTemplate>> list(EmailTemplate emailTemplate, Query query) {
		QueryWrapper<EmailTemplate> queryWrapper = Condition.getQueryWrapper(emailTemplate);
		queryWrapper.orderByAsc("code");
		IPage<EmailTemplate> pages = templateService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

//	/**
//	 * 自定义分页 邮件内容模版
//	 */
//	@GetMapping("/page")
//	@ApiOperationSupport(order = 3)
//	@Operation(summary = "分页", description = "传入template")
//	public R<IPage<EmailTemplateVO>> page(EmailTemplateVO templateVO, Query query) {
//		IPage<EmailTemplateVO> pages = templateService.selectTemplatePage(Condition.getPage(query), templateVO);
//		return R.data(pages);
//	}

//	/**
//	 * 新增邮件内容模版
//	 */
//	@PostMapping("/save")
//	@ApiOperationSupport(order = 4)
//	@Operation(summary = "新增", description = "传入template")
//	public R save(@Valid @RequestBody EmailTemplateDTO emailTemplateDTO) {
//		CacheUtil.clear(EMAIL_CACHE);
//		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
//		return R.status(templateService.submit(emailTemplateDTO));
//	}
//
//	/**
//	 * 修改 邮件内容模版
//	 */
//	@PostMapping("/update")
//	@ApiOperationSupport(order = 5)
//	@Operation(summary = "修改", description = "传入template")
//	public R update(@Valid @RequestBody EmailTemplateDTO emailTemplateDTO) {
//		CacheUtil.clear(EMAIL_CACHE);
//		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
//		return R.status(templateService.updateTemplate(emailTemplateDTO));
//	}

	/**
	 * 新增或修改 邮件内容模版
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@Operation(summary = "新增或修改", description = "传入template")
	public R submit(@Valid @RequestBody EmailTemplateDTO emailTemplate) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(templateService.updateTemplate(emailTemplate));
	}


	/**
	 * 删除 邮件内容模版
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@Operation(summary = "逻辑删除", description = "传入ids")
	public R remove(@Parameter(description = "主键集合", required = true) @RequestParam String ids) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(templateService.removeUser(ids));
	}

//	/**
//	 * 下拉数据源
//	 */
//	@GetMapping("/select")
//	@ApiOperationSupport(order = 8)
//	@Operation(summary = "下拉数据源")
//	public R<List<EmailTemplate>> select() {
//		List<EmailTemplate> list = templateService.list();
//		return R.data(list);
//	}
//
//	/**
//	 * 复制
//	 */
//	@PostMapping("/copy")
//	@ApiOperationSupport(order = 9)
//	@Operation(summary = "复制", description = "传入id")
//	public R copy(@Parameter(description = "主键", required = true) @RequestParam Long id) {
//		EmailTemplate emailTemplate = templateService.getById(id);
//		emailTemplate.setId(null);
//		emailTemplate.setName(emailTemplate.getName() + "-copy");
//		return R.status(templateService.save(emailTemplate));
//	}
//
//	/**
//	 * 测试发送
//	 */
//	@GetMapping("/sendTest")
//	@ApiOperationSupport(order = 10)
//	@Operation(summary = "测试发送", description = "传入id")
//	public R sendTest(@RequestParam String toEmail, @RequestParam String validateCode, @RequestParam String language) {
//		JSONObject templateParam = new JSONObject();
//		templateParam.put("code", String.valueOf(validateCode));
//		TemplateEmailVO templateEmailVO = new TemplateEmailVO();
//		templateEmailVO.setToEmail(toEmail);
//		templateEmailVO.setTemplateCode("email-validate-code");
//		templateEmailVO.setTemplateParam(templateParam.toJSONString());
//		templateEmailVO.setLanguage(language);
//		sendFeignService.sendTemplateEmail(templateEmailVO);
//		return R.status(true);
//	}
}
