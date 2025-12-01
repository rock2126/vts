package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.OperationActiveUserReportMonthEntity;
import org.trade.operation.entity.OperationUserDaymoneyEntity;
import org.trade.operation.vo.AccountDayMoneyVO;
import org.trade.payment.dto.DwReportReqDTO;

import java.util.List;
import java.util.Map;

public interface OperationActiveUserReportMonthMapper extends BaseMapper<OperationActiveUserReportMonthEntity> {

	List<OperationActiveUserReportMonthEntity> getUserTableList(@Param("dto") DwReportReqDTO dwReportReqDTO);

}
