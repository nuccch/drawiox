package org.chench.extra.drawiox.controller;

import lombok.extern.slf4j.Slf4j;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.chench.extra.drawiox.core.RequestAttribute;
import org.chench.extra.drawiox.entity.DrawFileEntity;
import org.chench.extra.drawiox.exception.DrawException;
import org.chench.extra.drawiox.service.DrawFileService;
import org.chench.extra.drawiox.service.SysUserService;
import org.chench.extra.drawiox.util.ParamChecker;
import org.chench.extra.drawiox.util.IdWorker;
import org.chench.extra.drawiox.vo.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 绘图文件管理控制器
 * 提供绘图文件的创建、查询、更新、删除等RESTful API接口
 * @author chench
 * @date 2025.04.14
 */
@Slf4j
@RestController
@RequestMapping("/draw")
public class DrawFileController {

    @Autowired
    private DrawFileService drawFileService;

    @Autowired
    private SysUserService sysUserService;

    /**
     * 生成新的文档ID
     * @return 包含生成ID的结果对象
     */
    @GetMapping("/createId")
    public R createId() {
        return R.success("生成id成功", String.valueOf(IdWorker.getId()));
    }

    /**
     * 查询指定绘图文件信息
     * @param drawId 绘图文件ID
     * @return 包含绘图文件信息的结果对象
     */
    @GetMapping("/get")
    public R get(@RequestParam("drawId") Long drawId) {
        DrawFileEntity entity = drawFileService.get(drawId, true);
        if (entity != null && !RequestAttribute.getUser().getUserId().equals(entity.getUserId())) {
            try {
                // 当非文件所有者查看文件时，访问数+1
                DrawFileEntity updateEntity = new DrawFileEntity();
                updateEntity.setWatchTotal(entity.getWatchTotal() == null ? 1 : entity.getWatchTotal() + 1);
                updateEntity.setDrawId(drawId);
                drawFileService.updateById(updateEntity);
            } catch (Exception e) {
                log.error("更新文件查看次数失败", e);
            }
        }
        return R.success("查询成功", entity);
    }

    /**
     * 保存或更新绘图文件信息
     * @param drawFile 绘图文件实体
     * @return 包含操作结果的结果对象
     */
    @PostMapping("/save")
    public R save(@RequestBody DrawFileEntity drawFile) {
        Long drawId = drawFileService.saveOrUpdate(drawFile);
        return R.success("更新成功", drawId.toString());
    }

    /**
     * 更新绘图文件信息（不更新文件内容）
     * 仅更新文件元信息，如名称、描述等
     * @param drawFile 绘图文件实体
     * @return 包含操作结果的结果对象
     */
    @PostMapping("/update")
    public R updateInfo(@RequestBody DrawFileEntity drawFile) {
        DrawFileEntity entity = drawFileService.get(drawFile.getDrawId(), false);
        if (entity == null) {
            throw new DrawException("文件不存在");
        }
        if (RequestAttribute.getUser().getUserId().equals(entity.getUserId())) {
            drawFile.setUserId(entity.getUserId());
            drawFile.setModifyTime(new Date());
            drawFileService.updateById(drawFile);
        } else {
            throw new DrawException("不能修改其他人的信息");
        }
        return R.success("更新成功");
    }

    /**
     * 分页查询当前用户的绘图文件列表
     * @param params 查询参数，包含分页信息和筛选条件
     * @return 包含分页绘图文件列表的结果对象
     */
    @RequestMapping("/list")
    public R list(@RequestBody Map<String, Object> params) {
        log.info("list, params:{}", params);
        params.put("userId", RequestAttribute.getUser().getUserId());
        if (!params.containsKey("isDelete")) {
            params.put("isDelete", 0);
        }
        IPage<DrawFileEntity> page = drawFileService.getDrawPageList(params);

        List<DrawFileEntity> data = page.getRecords();
        for (DrawFileEntity entity : data) {
            entity.setFileAddr(null);
        }
        return R.success("查询成功", page);
    }

    /**
     * 删除指定绘图文件或目录（软删除）
     * @param drawId 绘图文件ID
     * @param delFile 是否同时删除物理文件，0-否，1-是
     * @return 包含操作结果的结果对象
     */
    @DeleteMapping("/del/{drawId}")
    public R del(@PathVariable("drawId") Long drawId, int delFile) {
        List<Long> ids = drawFileService.getChildrenIds(drawId);
        ids.add(drawId);
        drawFileService.deleteDraw(ids, delFile == 0, RequestAttribute.getUser().getUserId());
        return R.success("删除成功");
    }

    /**
     * 清空已删除的绘图文件（物理删除）
     * @param drawId 绘图文件ID
     * @return 包含操作结果的结果对象
     */
    @DeleteMapping("/clean/{drawId}")
    public R clean(@PathVariable("drawId") Long drawId) {
        List<Long> ids = drawFileService.getChildrenIds(drawId);
        ids.add(drawId);
        drawFileService.deleteDraw(ids, true, RequestAttribute.getUser().getUserId());
        return R.success("清空成功");
    }

    /**
     * 恢复已删除的绘图文件
     * @param drawId 绘图文件ID
     * @return 包含操作结果的结果对象
     */
    @DeleteMapping("/restore/{drawId}")
    public R restore(@PathVariable("drawId") Long drawId) {
        List<Long> ids = drawFileService.getChildrenIds(drawId);
        ids.add(drawId);
        drawFileService.restoreDraw(ids, RequestAttribute.getUser().getUserId());
        return R.success("找回成功");
    }

    /**
     * 批量物理删除绘图文件
     * @param ids 要删除的绘图文件ID列表
     * @return 包含操作结果的结果对象
     */
    @DeleteMapping("delFiles")
    public R delFiles(@RequestBody List<Long> ids) {
        drawFileService.deleteDraw(ids, true, RequestAttribute.getUser().getUserId());
        return R.success("删除成功");
    }

    /**
     * 更新绘图文件的共享状态
     * @param params 包含drawId和shared状态的参数
     * @return 包含操作结果的结果对象
     */
    @PostMapping("/updateShared")
    public R updateShared(@RequestBody Map<String, Object> params) {
        ParamChecker.blank(params, "drawId", "drawId不能为空");
        ParamChecker.blank(params, "shared", "shared不能为空");
        drawFileService.updateShared(Long.parseLong(params.get("drawId").toString()), Integer.parseInt(params.get("shared").toString()), RequestAttribute.getUser().getUserId());
        return R.success("更新成功");
    }

    /**
     * 获取绘图文件的图片预览
     * 支持PNG、SVG等图片格式
     * @param resp HTTP响应对象
     * @param drawId 绘图文件ID
     * @param imageType 图片类型（如png、svg）
     */
    @GetMapping("/image/{drawId}/{imageType}")
    public void image(HttpServletResponse resp, @PathVariable("drawId") Long drawId, @PathVariable("imageType") String imageType) {
        resp.setContentType("image/" + imageType);
        if ("png".equals(imageType)) {
            //记录查看次数
            synchronized (this) {
               try {
                   DrawFileEntity entity = drawFileService.get(drawId, false);
                   if (!RequestAttribute.getUser().getUserId().equals(entity.getUserId())) {
                       DrawFileEntity updateEntity = new DrawFileEntity();
                       updateEntity.setWatchTotal(entity.getWatchTotal() == null ? 1 : entity.getWatchTotal() + 1);
                       updateEntity.setDrawId(drawId);
                       drawFileService.updateById(updateEntity);
                   }
               } catch (Exception e){
                   log.error("更新文件查看次数失败", e);
               }
            }
        }
        byte[] image = drawFileService.getImage(drawId, imageType);
        try {
            resp.getOutputStream().write(image);
        } catch (IOException e) {
            throw new DrawException("写图片文件流失败");
        }
    }

    /**
     * 移动文件到指定目录
     * @param params 参数
     * @return 移动结果
     */
    @PostMapping("/move")
    public R move(@RequestBody Map<String, Object> params) {
        ParamChecker.blank(params, "drawId", "drawId不能为空");
        ParamChecker.blank(params, "targetDirId", "targetDirId不能为空");
        // 正确解析长整数ID，避免精度问题
        Long drawId = parseLong(params.get("drawId"));
        Long targetDirId = parseLong(params.get("targetDirId"));
        drawFileService.moveFile(drawId, targetDirId, RequestAttribute.getUser().getUserId());
        return R.success("移动成功");
    }

    /**
     * 安全解析长整数ID
     * @param value 待解析的值
     * @return 解析后的长整数ID
     */
    private Long parseLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof String) {
            return Long.parseLong((String) value);
        } else if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }

    /**
     * 获取完整的目录树
     * @return 目录树
     */
    @GetMapping("/dirTree")
    public R getDirTree() {
        List<Map<String, Object>> dirTree = drawFileService.getDirTree(RequestAttribute.getUser().getUserId());
        return R.success("获取目录树成功", dirTree);
    }

    @RequestMapping("/getSharedList")
    public R getSharedList(@RequestBody Map<String, Object> params) {
        params.put("shared", 1);
        params.put("isDelete", 0);
        IPage<DrawFileEntity> page = drawFileService.getDrawPageList(params);

        List<DrawFileEntity> data = page.getRecords();
        for (DrawFileEntity entity : data) {
            entity.setFileAddr(null);
            entity.setSubmitNickName(sysUserService.getNickName(entity.getUserId()));
        }
        return R.success("查询成功", page);
    }

    /**
     * 导出图表（drawio 服务端导出代理）
     * @param resp HTTP响应对象
     */
    @PostMapping("/export")
    public void export(HttpServletResponse resp) {
        // drawio服务端导出需要通过canvas2svg或外部导出服务实现
        // 当前版本通过postMessage协议在客户端完成导出（proto=json模式）
        resp.setStatus(HttpServletResponse.SC_NOT_IMPLEMENTED);
        try {
            resp.setContentType("application/json;charset=UTF-8");
            resp.getWriter().write("{\"error\":\"服务端导出尚未实现，请使用客户端导出（SVG/PNG）\"}");
        } catch (IOException e) {
            throw new DrawException("响应写入失败");
        }
    }
}
