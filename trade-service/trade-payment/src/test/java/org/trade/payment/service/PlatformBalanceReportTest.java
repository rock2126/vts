package org.trade.payment.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.Test;
import org.apache.commons.lang3.reflect.FieldUtils;
import org.trade.payment.dto.PlatformDwReportDTO;
import org.trade.payment.mapper.WithdrawalOrderMapper;
import org.trade.payment.service.impl.PaymentReportServiceImpl;
import org.trade.payment.vo.PlatformDwReportPageVO;
import org.trade.payment.vo.PlatformDwReportVO;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PlatformBalanceReportTest {
    @Test
    void pageExportAndTotalsUseTheSameRounding() throws IllegalAccessException {
        var mapper = mock(WithdrawalOrderMapper.class);
        var service = new PaymentReportServiceImpl();
        FieldUtils.writeField(service, "withdrawalOrderMapper", mapper, true);
        var filter = new PlatformDwReportDTO();
        when(mapper.selectPlatformDwReportPage(any(), same(filter))).thenAnswer(invocation -> List.of(row()));
        when(mapper.selectPlatformDwReportCount(any())).thenReturn(row());

        var expected = new BigDecimal("-1.23");
        assertEquals(expected, service.selectPlatformDwReportPage(new Page<>(), filter).getRecords().get(0).getPlatformBalance());
        assertEquals(expected, service.exportPlatformReportList(filter).get(0).getPlatformBalance());
        assertEquals(expected, service.platformReportCount(new PlatformDwReportVO()).getPlatformBalance());
    }

    private PlatformDwReportPageVO row() {
        var row = new PlatformDwReportPageVO();
        row.setCustomerDepositAmount(new BigDecimal("10.00"));
        row.setCustomrReceiptAmount(new BigDecimal("10.12"));
        row.setPlatformTotalFee(new BigDecimal("1.119"));
        return row;
    }
}
