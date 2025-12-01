package org.springblade.plugin.email.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.base.BaseServiceImpl;
import org.springblade.plugin.email.entity.EmailTemplate;
import org.springblade.plugin.email.entity.EmailTemplateLanguageEntity;
import org.springblade.plugin.email.mapper.EmailTemplateLanguageMapper;
import org.springblade.plugin.email.mapper.EmailTemplateMapper;
import org.springblade.plugin.email.service.IEmailTemplateLanguageService;
import org.springblade.plugin.email.service.IEmailTemplateService;
import org.springframework.stereotype.Service;


@Slf4j
@Service
public class EmailTemplateLanguageServiceImpl extends BaseServiceImpl<EmailTemplateLanguageMapper, EmailTemplateLanguageEntity> implements IEmailTemplateLanguageService {


}
