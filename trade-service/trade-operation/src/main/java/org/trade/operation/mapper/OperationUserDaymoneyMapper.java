package org.trade.operation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.trade.operation.entity.OperationUserDaymoneyEntity;
import org.trade.operation.vo.AccountDayMoneyVO;
import org.trade.operation.vo.ChannelUserVO;

import java.util.List;
import java.util.Map;

public interface OperationUserDaymoneyMapper extends BaseMapper<OperationUserDaymoneyEntity> {

	/**
	 * 批量插入账户余额，每天执行一次
	 * @return
	 */
	int insertByDay();


	List<AccountDayMoneyVO> accountDayMoney(@Param("page") IPage page, @Param("map") Map map);


}
