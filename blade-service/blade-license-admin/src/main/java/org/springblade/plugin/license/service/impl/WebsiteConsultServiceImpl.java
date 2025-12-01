/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.plugin.license.service.impl;

import org.springblade.plugin.license.entity.WebsiteConsultEntity;
import org.springblade.plugin.license.vo.WebsiteConsultVO;
import org.springblade.plugin.license.excel.WebsiteConsultExcel;
import org.springblade.plugin.license.mapper.WebsiteConsultMapper;
import org.springblade.plugin.license.service.IWebsiteConsultService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.List;

/**
 * 官网留言咨询 服务实现类
 *
 * @author BladeX
 * @since 2025-05-22
 */
@Service
public class WebsiteConsultServiceImpl extends ServiceImpl<WebsiteConsultMapper, WebsiteConsultEntity> implements IWebsiteConsultService {

	@Override
	public IPage<WebsiteConsultVO> selectWebsiteConsultPage(IPage<WebsiteConsultVO> page, WebsiteConsultVO websiteConsult) {
		return page.setRecords(baseMapper.selectWebsiteConsultPage(page, websiteConsult));
	}


	@Override
	public List<WebsiteConsultExcel> exportWebsiteConsult(Wrapper<WebsiteConsultEntity> queryWrapper) {
		List<WebsiteConsultExcel> websiteConsultList = baseMapper.exportWebsiteConsult(queryWrapper);
		//websiteConsultList.forEach(websiteConsult -> {
		//	websiteConsult.setTypeName(DictCache.getValue(DictEnum.YES_NO, WebsiteConsult.getType()));
		//});
		return websiteConsultList;
	}

}
