//package org.trade.agent.common;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//import org.trade.agent.entity.SettingsEntity;
//import org.trade.agent.enums.LevelTypeEnum;
//import org.trade.agent.job.RebateJobService;
//import org.trade.agent.mapper.SettingsMapper;
//
//@Component
//public class RebateTest {
//	@Autowired
//	private RebateJobService rebateJobService;
//	@Autowired
//	private SettingsMapper settingsMapper;
//
//	public void testMultiLevelMode() {
//		// 设置全局为多层级
//		SettingsEntity settings = new SettingsEntity();
//		settings.setLevelMode(LevelTypeEnum.MULTIPLE);
//		settingsMapper.insert(settings);
//		rebateJobService.processRebateJob(false);
//		// 验证所有上级生成返佣记录
//	}
//}
