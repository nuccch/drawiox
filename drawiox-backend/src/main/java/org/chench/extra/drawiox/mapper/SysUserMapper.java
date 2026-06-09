package org.chench.extra.drawiox.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.chench.extra.drawiox.entity.SysUserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户管理
 * @author chench
 * @date 2025.04.14
 */
@Mapper
public interface SysUserMapper extends BaseMapper<SysUserEntity> {

    @Select("select user_id,user_name,nick_name from sys_user")
    List<SysUserEntity> getUserList();
}
