package org.chench.extra.drawiox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.chench.extra.drawiox.entity.DrawFileEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 绘图
 * @author chench
 * @date 2025.08.09
 */
@Mapper
public interface DrawFileMapper extends BaseMapper<DrawFileEntity> {
    /**
     * 更新删除状态字段
     * @param isDel
     * @param ids
     * @param userId
     */
    void updateDelete(@Param("isDelete") Integer isDel,@Param("ids") List<Long> ids, @Param("userId") Long userId);

    /**
     * 删除记录
     * @param ids
     * @return
     */
    int deleteByDrawId(@Param("ids") List<Long> ids);
}
