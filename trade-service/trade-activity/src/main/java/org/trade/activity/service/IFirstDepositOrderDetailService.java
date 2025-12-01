
package org.trade.activity.service;


import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.trade.activity.dto.FirstDepositOrderDetailDTO;
import org.trade.activity.entity.FirstDepositOrderDetailEntity;
import org.trade.activity.entity.FirstDepositOrderEntity;
import org.trade.activity.vo.FirstDepositOrderDetailVO;

public interface IFirstDepositOrderDetailService  extends IService<FirstDepositOrderDetailEntity> {

    IPage<FirstDepositOrderDetailVO> selectOrderDetailPage(IPage<FirstDepositOrderDetailVO> page, FirstDepositOrderDetailDTO firstDepositOrderDetailDTO);
}
