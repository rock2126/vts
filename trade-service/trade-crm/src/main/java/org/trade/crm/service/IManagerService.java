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
package org.trade.crm.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.trade.crm.dto.ManagerDTO;
import org.trade.crm.dto.VerifyGoogleCodeDTO;
import org.trade.crm.dto.VerifySecretDTO;
import org.trade.crm.entity.ManagerEntity;
import org.trade.crm.vo.GoogleSecretVo;
import org.trade.crm.vo.ResetGoogleDTO;
import org.trade.crm.vo.save.ManagerSaveVO;
import org.trade.crm.vo.search.ManagerSearchVO;

/**
 * 经理用户 服务类
 *
 * @author trade
 * @since 2024-05-19
 */
public interface IManagerService extends IService<ManagerEntity> {

	/**
	 * 保存
	 * @param managerSaveVO
	 * @return
	 */
	Boolean managerSave(ManagerSaveVO managerSaveVO);

	/**
	 * 修改
	 * @param managerSaveVO
	 * @return
	 */
	Boolean managerUpdate(ManagerSaveVO managerSaveVO);

	/**
	 * 删除
	 * @param ids
	 * @return
	 */
	R<Boolean> managerDelete(String ids);

	/**
	 * managerId 是否有操作 clientId 的权限
	 * @param clientId
	 * @param managerId
	 * @return
	 */
	Boolean operateAuth(Long clientId, Long managerId);

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param managerSearch
	 * @return
	 */
	IPage<ManagerDTO> selectManagerPage(IPage<ManagerDTO> page, ManagerSearchVO managerSearch);

	R<GoogleSecretVo> createGoogleScret(Long userId);

	Boolean verifyGoogleScret(VerifySecretDTO verifySecretDTO);

	Boolean resetGoogle(ResetGoogleDTO resetGoogleDTO);

	Boolean checkGoogleCode(VerifyGoogleCodeDTO resetGoogleDTO);

	Boolean userId(Long userId);
}
