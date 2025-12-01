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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.plugin.message.dto.MessageSendRecordDTO;
import org.springblade.plugin.message.entity.MessageSendRecordsEntity;
import org.springblade.plugin.message.entity.MessageTemplateLanguageEntity;
import org.springblade.plugin.message.vo.MessageSendRecordsVO;

import java.util.Date;
import java.util.List;


public interface MessageSendRecordsMapper extends BaseMapper<MessageSendRecordsEntity> {

	List<MessageSendRecordsEntity> findImmediateSendRecords(@Param("status") int status);

	List<MessageSendRecordsEntity> findScheduledSendRecords(@Param("status") int status, @Param("currentTime") Date currentTime);
	List<MessageSendRecordsVO> selectMessageSendRecordsPage(IPage page,@Param("dto") MessageSendRecordDTO messageSendRecordDTO);
}
