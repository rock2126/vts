package org.trade.social.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.social.entity.LeadRatingEntity;
import org.trade.social.vo.detail.LeadKeyMetricsVO;

/**
 * 带单人评级统计 服务接口
 */
public interface ILeadRatingService extends IService<LeadRatingEntity> {

    /**
     * 获取带单人关键指标（从最新一条 follow_lead_rating 记录）
     */
    LeadKeyMetricsVO getKeyMetrics(Long leadId);

    /**
     * 计算并更新所有带单人的评级指标（供定时任务调用）
     */
    void computeAndSaveAllRatings();
}
