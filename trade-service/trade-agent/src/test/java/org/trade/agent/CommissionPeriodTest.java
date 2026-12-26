package org.trade.agent;

import org.junit.jupiter.api.Test;
import org.trade.agent.client.UserStatisticsController;
import org.trade.agent.dto.InvitesCountDTO;
import org.trade.agent.enums.CountTimeTypeEnum;
import org.trade.agent.service.IUserStatisticsService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommissionPeriodTest {
    @Test void rejectsMissingPeriodBeforeTheMapperCanProduceEmptySql() {
        var stats = mock(IUserStatisticsService.class);
        var controller = new UserStatisticsController(stats);
        assertThrows(IllegalArgumentException.class, () -> controller.commissionCount(new InvitesCountDTO()));
        verifyNoInteractions(stats);
    }

    @Test void forwardsEverySupportedPeriodUnchanged() {
        var stats = mock(IUserStatisticsService.class);
        var controller = new UserStatisticsController(stats);
        for (var period : CountTimeTypeEnum.values()) {
            var query = new InvitesCountDTO();
            query.setCountTimeType(period);
            assertTrue(controller.commissionCount(query).isSuccess());
            verify(stats).commissionLineCount(query);
        }
    }
}
