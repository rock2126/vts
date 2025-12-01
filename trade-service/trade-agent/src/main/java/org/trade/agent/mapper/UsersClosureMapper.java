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
package org.trade.agent.mapper;

import org.apache.ibatis.annotations.Select;
import org.trade.agent.count.AgentClosureRelation;
import org.trade.agent.dto.UsersDTO;
import org.trade.agent.entity.UsersClosureEntity;
import org.trade.agent.vo.UsersClosureVO;
import org.trade.agent.excel.UsersClosureExcel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 代理商闭包表 Mapper 接口
 *
 * @author BladeX
 * @since 2025-04-09
 */
public interface UsersClosureMapper extends BaseMapper<UsersClosureEntity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param usersClosure
	 * @return
	 */
	List<UsersClosureVO> selectUsersClosurePage(IPage page, UsersClosureVO usersClosure);


	/**
	 * 获取导出数据
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<UsersClosureExcel> exportUsersClosure(@Param("ew") Wrapper<UsersClosureEntity> queryWrapper);

	List<Long> findAncestors(@Param("descendant") Long descendant);

	Long findDirectSubAgent(@Param("ancestorId") Long ancestorId);

	Long findDirectSubAgentInPath(@Param("ancestorId") Long ancestorId,@Param("descendantId") Long descendantId);


	@Select("SELECT descendant FROM agent_users_closure " +
		"WHERE ancestor = #{agentId} AND depth = 1")
	List<Long> selectDirectChildren(@Param("agentId") Long agentId);


	/**
	 * 查询自己和当前登录上级的用户ID数据
	 * @param agentId
	 * @return
	 */
	@Select("SELECT a.ancestor AS user_id FROM agent_users_closure a WHERE a.descendant = #{agentId} AND a.ancestor IN (SELECT c.descendant FROM agent_users_closure c WHERE c.ancestor = #{userId}) ORDER BY a.depth")
	List<Long> selectTopUserId(@Param("agentId") Long agentId,@Param("userId") Long userId);

	@Select("SELECT ancestor AS user_id  FROM agent_users_closure WHERE descendant = #{agentId} ORDER BY depth")
	List<Long> selectAllTopUserId(@Param("agentId") Long agentId);

	/**
	 * 查询所有祖先+子节点+自己
	 * @param agentIds
	 * @return
	 */
	List<AgentClosureRelation> getDescendantsByAncestors(@Param("agentIds") List<Long> agentIds);


	List<Long> getChildByAncestors(@Param("agentId") Long agentId);

	List<Long> getChildOrMeByAncestors(@Param("agentId") Long agentId);


	/**
	 * 查询用户/代理商所有上级祖先
	 * @param id
	 * @return
	 */
    List<AgentClosureRelation> selectAncestors(@Param("agentId") Long id);


	Integer selectNextCount(@Param("dto")UsersDTO usersDTO);

}
