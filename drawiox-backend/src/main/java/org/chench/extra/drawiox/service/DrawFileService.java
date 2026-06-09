package org.chench.extra.drawiox.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.chench.extra.drawiox.entity.DrawFileEntity;

import java.util.List;
import java.util.Map;

/**
 * 绘图文件管理服务接口
 * 定义绘图文件相关的业务操作方法
 * @author chench
 * @date 2025.08.09
 */
public interface DrawFileService {
    /**
     * 根据ID获取绘图文件信息
     * @param drawId 绘图文件ID
     * @param needContent 是否需要加载文件内容
     * @return 绘图文件实体对象
     */
    DrawFileEntity get(Long drawId, boolean needContent);

    /**
     * 保存或更新绘图文件信息
     * @param entity 绘图文件实体
     * @return 操作后文件的ID
     */
    Long saveOrUpdate(DrawFileEntity entity);

    /**
     * 分页查询绘图文件列表
     * @param params 查询参数，包含分页信息和筛选条件
     * @return 分页后的绘图文件列表
     */
    IPage<DrawFileEntity> getDrawPageList(Map<String, Object> params);

    /**
     * 获取指定文件的所有子文件ID列表
     * @param drawId 父文件ID
     * @return 子文件ID列表
     */
    List<Long> getChildrenIds(Long drawId);

    /**
     * 删除绘图文件（支持软删除和物理删除）
     * @param ids 要删除的文件ID列表
     * @param delFile true-物理删除，false-软删除
     * @param userId 当前操作用户ID
     */
    void deleteDraw(List<Long> ids, boolean delFile, Long userId);

    /**
     * 更新文件的共享状态
     * @param drawId 绘图文件ID
     * @param shared 共享状态（0-私有，1-共享）
     * @param userId 当前操作用户ID
     */
    void updateShared(Long drawId, int shared, Long userId);

    /**
     * 获取绘图文件的图片数据
     * @param drawId 绘图文件ID
     * @param imageType 图片类型（如png、svg）
     * @return 图片数据的字节数组
     */
    byte[] getImage(Long drawId, String imageType);

    /**
     * 更新绘图文件信息
     * @param entity 绘图文件实体
     */
    void updateById(DrawFileEntity entity);

    /**
     * 移动文件到指定目录
     * @param drawId 要移动的文件ID
     * @param targetDirId 目标目录ID
     * @param userId 当前操作用户ID
     */
    void moveFile(Long drawId, Long targetDirId, Long userId);

    /**
     * 恢复已删除的绘图文件
     * @param ids 要恢复的文件ID列表
     * @param userId 当前操作用户ID
     */
    void restoreDraw(List<Long> ids, Long userId);

    /**
     * 获取当前用户的完整目录树结构
     * @param userId 用户ID
     * @return 目录树结构列表
     */
    List<Map<String, Object>> getDirTree(Long userId);
}
