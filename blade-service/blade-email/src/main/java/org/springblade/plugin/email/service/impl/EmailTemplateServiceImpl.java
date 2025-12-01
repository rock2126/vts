package org.springblade.plugin.email.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import freemarker.template.Configuration;
import io.jsonwebtoken.lang.Assert;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.core.tool.utils.FileUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringPool;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.plugin.email.dto.EmailTemplateDTO;
import org.springblade.plugin.email.dto.EmailTemplateQueryDTO;
import org.springblade.plugin.email.dto.EmailTemplateUpdateDTO;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.entity.EmailTemplateLanguageEntity;
import org.springblade.plugin.email.mapper.EmailTemplateMapper;
import org.springblade.plugin.email.service.IEmailTemplateLanguageService;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springblade.plugin.email.vo.EmailTemplateVO;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import javax.annotation.Resource;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.springblade.plugin.email.constant.EmailConstant.*;

/**
 * 邮件内容模版 服务实现类
 *
 * @author Ricky
 * @since 2020-02-24
 */
@Slf4j
@Service
public class EmailTemplateServiceImpl extends BaseServiceImpl<EmailTemplateMapper, EmailTemplate> implements IEmailTemplateService {

	@Resource
	private IEmailTemplateLanguageService emailTemplateLanguageService;

	/**
	 * temp路径
	 */
	private static String TEMP = "/templates";

	/**
	 * 模版名称
	 */
	private static String TEMP_NAME = "mail-temp.ftl";

	@Override
	public IPage<EmailTemplateVO> selectTemplatePage(IPage<EmailTemplateVO> page, EmailTemplateQueryDTO emailTemplateQueryDTO) {
		return page.setRecords(baseMapper.selectTemplatePage(page, emailTemplateQueryDTO));
	}

	@Override
	public EmailTemplate getTemplate(String code, String language) {
		QueryWrapper<EmailTemplate> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq("is_deleted", 0);
		queryWrapper.eq("code", code);
		queryWrapper.eq("language", language);
		EmailTemplate emailTemplate = super.getOne(queryWrapper);

		Assert.notNull(emailTemplate, "没有找到邮件模版");
		return emailTemplate;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean submit(EmailTemplateDTO emailTemplateDTO) {
		EmailTemplate emailTemplate = new EmailTemplate();
		BeanUtils.copyProperties(emailTemplateDTO, emailTemplate);
		//设置默认语言
		emailTemplate.setLanguage(emailTemplateDTO.getTemplateLanguageAddDTOList().get(0).getLanguage());
		emailTemplate.setContent(emailTemplateDTO.getTemplateLanguageAddDTOList().get(0).getContent());
		boolean result = save(emailTemplate);
		createFile(emailTemplate);
		return result;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateTemplate(EmailTemplateDTO emailTemplateDTO) {
		if (emailTemplateDTO.getId() == null) {
			// 根据 code 查询记录
			List<EmailTemplate> existingTemplates = super.getBaseMapper().selectList(
				Wrappers.<EmailTemplate>lambdaQuery()
					.eq(EmailTemplate::getCode, emailTemplateDTO.getCode())
			);
			// 如果存在记录，抛出异常
			if (!existingTemplates.isEmpty()) {
				throw new RuntimeException("邮箱模板已存在");
			}
		}
		EmailTemplate emailTemplate = new EmailTemplate();
		BeanUtils.copyProperties(emailTemplateDTO, emailTemplate);
		emailTemplate.setType(emailTemplateDTO.getType());
		emailTemplate.setTitle(emailTemplateDTO.getTemplateLanguageAddDTOList().get(0).getTitle());
		emailTemplate.setContent(emailTemplateDTO.getTemplateLanguageAddDTOList().get(0).getContent());
		emailTemplate.setLanguage(emailTemplateDTO.getTemplateLanguageAddDTOList().get(0).getLanguage());
		super.saveOrUpdate(emailTemplate);
		//删除多语言
		if (null != emailTemplateDTO.getId()) {
			QueryWrapper<EmailTemplateLanguageEntity> queryWrapper = new QueryWrapper<>();
			queryWrapper.eq("template_id", emailTemplateDTO.getId());
			emailTemplateLanguageService.getBaseMapper().delete(queryWrapper);
		}
		emailTemplateDTO.getTemplateLanguageAddDTOList().forEach(emailTemplateLanguageAddDTO -> {
			EmailTemplateLanguageEntity emailTemplateLanguageEntity = new EmailTemplateLanguageEntity();
			emailTemplateLanguageEntity.setContent(emailTemplateLanguageAddDTO.getContent());
			emailTemplateLanguageEntity.setTitle(emailTemplateLanguageAddDTO.getTitle());
			emailTemplateLanguageEntity.setLanguage(emailTemplateLanguageAddDTO.getLanguage());
			emailTemplateLanguageEntity.setTemplateId(emailTemplate.getId());
			emailTemplateLanguageEntity.setCreateTime(new Date());
			emailTemplateLanguageService.saveOrUpdate(emailTemplateLanguageEntity);
		});
		return Boolean.TRUE;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean removeUser(String templateIds) {
		boolean result = deleteLogic(Func.toLongList(templateIds));
		deleteFile(templateIds);
		return result;
	}

	@Override
	public Boolean updateSwitch(EmailTemplateUpdateDTO emailTemplateUpdateDTO) {
		EmailTemplate emailTemplate=super.getById(emailTemplateUpdateDTO.getId());
		emailTemplate.setSendSwitch(emailTemplateUpdateDTO.getSendSwitch());
		return super.saveOrUpdate(emailTemplate);
	}

	@SneakyThrows
	private void createFile(EmailTemplate emailTemplate) {
		//模版路径
		String path = Func.toStr(ParamCache.getValue(MAIL_POLICY_PATH), MAIL_DEFAULT_PATH);
		File folder = new File(path);
		if (!folder.exists() && !folder.isDirectory()) {
			folder.mkdirs();
		}

		String fileName = StringUtil.builder(emailTemplate.getId().toString(), StringPool.DOT, FTL_FILE_TYPE).toString();
		File htmlFile = new File(path, fileName);

		Map<String, Object> data = new HashMap<>();
		data.put("content", emailTemplate.getContent());

		Configuration configuration = new Configuration(Configuration.VERSION_2_3_28);
		configuration.setClassForTemplateLoading(this.getClass(), TEMP);
		String output = FreeMarkerTemplateUtils.processTemplateIntoString(configuration.getTemplate(TEMP_NAME), data);

		FileUtil.writeToFile(htmlFile, output);
	}

	private void deleteFile(String templateIds) {
		//模版路径
		String path = Func.toStr(ParamCache.getValue(MAIL_POLICY_PATH), MAIL_DEFAULT_PATH);
		String[] ids = Func.toStrArray(templateIds);
		for (String id : ids) {
			String fileName = StringUtil.builder(id, StringPool.DOT, FTL_FILE_TYPE).toString();
			File htmlFile = new File(path, fileName);
			FileUtil.deleteQuietly(htmlFile);
		}

	}

}
