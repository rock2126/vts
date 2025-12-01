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
package org.trade.core.wrapper;

import org.springblade.core.mp.support.BaseEntityWrapper;
import org.springblade.core.tool.utils.BeanUtil;
import org.trade.core.entity.SymbolGroupEntity;
import org.trade.core.vo.SymbolGroupVO;
import java.util.Objects;
import org.springblade.core.tool.node.ForestNodeMerger;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 交易品种组 包装类,返回视图层所需的字段
 *
 * @author trade
 * @since 2024-04-24
 */
public class SymbolGroupWrapper extends BaseEntityWrapper<SymbolGroupEntity, SymbolGroupVO>  {

	public static SymbolGroupWrapper build() {
		return new SymbolGroupWrapper();
 	}

	@Override
	public SymbolGroupVO entityVO(SymbolGroupEntity symbolGroup) {
		SymbolGroupVO symbolGroupVO = Objects.requireNonNull(BeanUtil.copy(symbolGroup, SymbolGroupVO.class));

		//User createUser = UserCache.getUser(symbolGroup.getCreateUser());
		//User updateUser = UserCache.getUser(symbolGroup.getUpdateUser());
		//symbolGroupVO.setCreateUserName(createUser.getName());
		//symbolGroupVO.setUpdateUserName(updateUser.getName());

		return symbolGroupVO;
	}

	public List<SymbolGroupVO> treeNodeVO(List<SymbolGroupEntity> list) {
		List<SymbolGroupVO> collect = list.stream().map(symbolGroup -> BeanUtil.copy(symbolGroup, SymbolGroupVO.class)).collect(Collectors.toList());
		return ForestNodeMerger.merge(collect);
	}

}
