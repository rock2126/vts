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
package org.springblade.plugin.message.mapper;

import org.apache.ibatis.annotations.Param;
import org.springblade.plugin.message.dto.MessageTemplateQueryDTO;
import org.springblade.plugin.message.entity.MessageTemplateEntity;
import org.springblade.plugin.message.vo.MessageTemplateVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

/**
 * 消息模版 Mapper 接口
 *
 * @author trade
 * @since 2024-09-20
 */
public interface MessageTemplateMapper extends BaseMapper<MessageTemplateEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param messageTemplateQueryDTO
	 * @return
	 */
	List<MessageTemplateVO> selectMessageTemplatePage(IPage page,@Param("dto") MessageTemplateQueryDTO messageTemplateQueryDTO);

}
