package org.springblade.plugin.email.api;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.cache.utils.CacheUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.plugin.email.dto.EmailChannelUpdateDTO;
import org.springblade.plugin.email.dto.EmailTemplateDTO;
import org.springblade.plugin.email.dto.EmailTemplateQueryDTO;
import org.springblade.plugin.email.dto.EmailTemplateUpdateDTO;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.entity.EmailTemplateLanguageEntity;
import org.springblade.plugin.email.mapper.EmailTemplateLanguageMapper;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springblade.plugin.email.service.ISendFeignService;
import org.springblade.plugin.email.vo.EmailTemplateVO;
import org.springblade.plugin.email.vo.TemplateLanguageVO;
import org.springframework.beans.BeanUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

import java.util.ArrayList;
import java.util.Base64;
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
@RequestMapping("/emailApi/template")
@Api(value = "邮件内容模版", tags = "邮件内容模版接口")
public class EmailTemplateApiController extends BladeController {

	private final IEmailTemplateService templateService;

	private final EmailTemplateLanguageMapper emailTemplateLanguageMapper;


	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入template")
	public R<EmailTemplateVO> detail(@ApiParam(value = "邮箱模板ID", required = true) @RequestParam String id) {
		QueryWrapper<EmailTemplate> queryOneWrapper = new QueryWrapper<>();
		queryOneWrapper.eq("id", Long.parseLong(id));
		EmailTemplate detail = templateService.getOne(queryOneWrapper);
		EmailTemplateVO emailTemplateVO = new EmailTemplateVO();
		BeanUtils.copyProperties(detail, emailTemplateVO);
		QueryWrapper<EmailTemplateLanguageEntity> queryWrapper = new QueryWrapper<>();
		queryWrapper.in("template_id", detail.getId());
		List<TemplateLanguageVO> templateLanguageVOList = new ArrayList<>();
		List<EmailTemplateLanguageEntity> messageTemplateLanguageEntityList = emailTemplateLanguageMapper.selectList(queryWrapper);
		if (!CollectionUtils.isEmpty(messageTemplateLanguageEntityList)) {
			messageTemplateLanguageEntityList.forEach(messageTemplateLanguageEntity -> {
				TemplateLanguageVO emailTemplateLanguageVO = new TemplateLanguageVO();
				BeanUtils.copyProperties(messageTemplateLanguageEntity, emailTemplateLanguageVO);
				templateLanguageVOList.add(emailTemplateLanguageVO);
			});
			emailTemplateVO.setTemplateLanguageVOList(templateLanguageVOList);
		}
		return R.data(emailTemplateVO);
	}

	/**
	 * 分页 邮件内容模版
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入template")
	public R<IPage<EmailTemplate>> list(EmailTemplate emailTemplate, Query query) {
		QueryWrapper<EmailTemplate> queryWrapper = Condition.getQueryWrapper(emailTemplate);
		queryWrapper.orderByAsc("code");
		IPage<EmailTemplate> pages = templateService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

	/**
	 * 新增或修改 邮件内容模版
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入template")
	public R submit(@Valid @RequestBody EmailTemplateDTO emailTemplateDTO) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(templateService.updateTemplate(emailTemplateDTO));
	}

	/**
	 * 删除 邮件内容模版
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		CacheUtil.clear(EMAIL_CACHE);
		CacheUtil.clear(EMAIL_CACHE, Boolean.FALSE);
		return R.status(templateService.removeUser(ids));
	}

	@PostMapping("/updateSwitch")
	@ApiOperation(value = "发送开关", notes = "传入开关状态true false")
	public R updateSwitch(@Valid @RequestBody EmailTemplateUpdateDTO emailTemplateUpdateDTO) {
		return R.status(templateService.updateSwitch(emailTemplateUpdateDTO));
	}


}
