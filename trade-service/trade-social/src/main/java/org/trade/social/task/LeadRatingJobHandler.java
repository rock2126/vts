package org.trade.social.task;

import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.trade.social.service.ILeadRatingService;

import jakarta.annotation.Resource;

/**
 * 带单人评级指标定时任务
 * 每日计算：夏普比率、恢复系数、收益波动率、最大回撤、分期收益率（近一周/月/季/半年/年）
 * XxlJob handler name: leadRatingJobHandler
 */
@Slf4j
@Component
public class LeadRatingJobHandler {

    @Resource
    private ILeadRatingService leadRatingService;

    @XxlJob("leadRatingJobHandler")
    public void leadRatingJobHandler() {
        log.info("[LeadRating] job started");
        leadRatingService.computeAndSaveAllRatings();
        log.info("[LeadRating] job finished");
    }
}
