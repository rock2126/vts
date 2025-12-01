package org.springblade.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.system.dto.AppVersionManagementSearchDTO;
import org.springblade.system.entity.AppVersionManagement;
import org.springblade.system.vo.AppVersionManagementVO;

public interface AppVersionManagementMapper extends BaseMapper<AppVersionManagement> {
    IPage<AppVersionManagementVO> selectPages(IPage page, @Param("dto") AppVersionManagementSearchDTO dto);
}
