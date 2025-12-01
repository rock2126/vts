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
package org.springblade.plugin.email.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.plugin.email.dto.EmailSendRecordDTO;
import org.springblade.plugin.email.entity.EmailSendRecordsEntity;
import org.springblade.plugin.email.vo.EmailSendRecordsVO;

import java.util.Date;
import java.util.List;


public interface EmailSendRecordsMapper extends BaseMapper<EmailSendRecordsEntity> {


	List<EmailSendRecordsVO> selectEmailSendRecordsPage(IPage page, @Param("dto") EmailSendRecordDTO emailSendRecordDTO);

    List<EmailSendRecordsEntity> findImmediateSendRecords(@Param("status") int status);

	List<EmailSendRecordsEntity> findScheduledSendRecords(@Param("status") int status, @Param("currentTime")  Date currentTime);
}
