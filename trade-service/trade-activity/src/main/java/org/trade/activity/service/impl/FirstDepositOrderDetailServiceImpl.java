
package org.trade.activity.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.trade.activity.dto.FirstDepositOrderDetailDTO;
import org.trade.activity.entity.FirstDepositOrderDetailEntity;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.mapper.FirstDepositOrderDetailMapper;
import org.trade.activity.mapper.FirstDepositOrderMapper;
import org.trade.activity.service.IFirstDepositOrderDetailService;
import org.trade.activity.vo.FirstDepositOrderDetailVO;

import javax.annotation.Resource;


@Service
@Slf4j
public class FirstDepositOrderDetailServiceImpl  extends ServiceImpl<FirstDepositOrderDetailMapper, FirstDepositOrderDetailEntity>  implements IFirstDepositOrderDetailService {

	@Resource
	private FirstDepositOrderDetailMapper firstDepositOrderDetailMapper;

	@Override
	public IPage<FirstDepositOrderDetailVO> selectOrderDetailPage(IPage<FirstDepositOrderDetailVO> page, FirstDepositOrderDetailDTO firstDepositOrderDetailDTO) {
		return firstDepositOrderDetailMapper.selectOrderDetailPage(page,firstDepositOrderDetailDTO);
	}
}
