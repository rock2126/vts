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
package org.trade.agent.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.agent.entity.AgentAccountGroupEntity;
import org.trade.agent.entity.InvitationEntity;
import org.trade.agent.excel.AccountGroupExcel;
import org.trade.agent.vo.AgentAccountGroupVO;
import org.trade.agent.vo.InvitationAddVO;
import org.trade.agent.vo.InvitationVO;

import java.util.List;

public interface IInvitationService extends IService<InvitationEntity> {


	List<InvitationVO> invitationList();

	Boolean saveInvitation(InvitationAddVO invitationAddVO);

	InvitationVO getAgentInviationLink();
}
