package org.chench.extra.drawiox.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.chench.extra.drawiox.config.DrawFileConfig;
import lombok.extern.slf4j.Slf4j;
import org.chench.extra.drawiox.util.IdWorker;
import org.chench.extra.drawiox.util.ImgCompressor;
import org.chench.extra.drawiox.util.PageUtil;
import org.chench.extra.drawiox.util.StrUtil;
import org.chench.extra.drawiox.mapper.DrawFileMapper;
import org.chench.extra.drawiox.exception.DrawException;
import org.chench.extra.drawiox.core.RequestAttribute;
import org.chench.extra.drawiox.wrapper.DrawFileWrapper;
import org.chench.extra.drawiox.entity.DrawFileEntity;
import org.chench.extra.drawiox.service.DrawFileService;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.util.*;

/**
 * 绘图文件管理服务实现类
 * 实现绘图文件相关的业务逻辑
 * @author chench
 * @date 2025.04.13
 */
@Slf4j
@Service
public class DrawFileServiceImpl implements DrawFileService {
    /** XML文件后缀 */
    private static final String FILE_SUFFIX = ".xml";

    /** 已删除文件的ID缓存，用于快速判断 */
    private Set<Long> cachedDrawIds = new HashSet<>();

    @Autowired
    private DrawFileConfig drawFileConfig;

    @Autowired
    private DrawFileMapper drawFileMapper;

    /**
     * 根据ID获取绘图文件信息
     * @param drawId 绘图文件ID
     * @param needContent 是否需要加载文件内容
     * @return 绘图文件实体对象
     */
    @Override
    public DrawFileEntity get(Long drawId, boolean needContent) {
        DrawFileEntity entity = drawFileMapper.selectById(drawId);
        if (entity == null) {
            return null;
        }
        if(needContent && entity.getIsDir() != 1 && StrUtil.isNotBlank(entity.getFileAddr())){
            File file = new File(drawFileConfig.getStoragePath() + File.separator + entity.getFileAddr() + FILE_SUFFIX);
            try (FileInputStream stream = new FileInputStream(file)) {
                String content = IOUtils.toString(stream, "UTF-8");
                entity.setContent(content);
            } catch (Exception e) {
                log.error("获取文件失败", e);
                throw new DrawException("获取文件失败");
            }
        }
        return entity;
    }

    @Override
    public Long saveOrUpdate(DrawFileEntity entity) {
        if (entity.getParentDirId() != null && entity.getParentDirId() != 0) {
            DrawFileEntity parent = drawFileMapper.selectById(entity.getParentDirId());
            parent.setModifyTime(new Date());
            drawFileMapper.updateById(parent);
        }
        Long drawId = entity.getDrawId();
        if (drawId == null) {
            drawId = IdWorker.getId();
        }
        if (StrUtil.isNotBlank(entity.getContent())) {
            try {
                String fileAddr = this.saveDrawFile(entity.getContent(), entity.getBase64(), drawId.toString());
                entity.setFileAddr(fileAddr);
            } catch (Exception e) {
                log.error("文件保存错误", e);
                throw new DrawException("文件保存错误");
            }
        }

        if (!existsDrawFile(drawId)) {
            entity.setDrawId(drawId);
            entity.setIsDelete(0);
            if (entity.getIsDir() == null) {
                entity.setIsDir(0);
            }
            entity.setUserId(RequestAttribute.getUser().getUserId());
            entity.setCreateTime(new Date());
            entity.setModifyTime(new Date());
            drawFileMapper.insert(entity);
        } else {
            entity.setModifyTime(new Date());
            // 保留原始 parentDirId，防止保存时意外移动到其他目录
            DrawFileEntity existing = drawFileMapper.selectById(entity.getDrawId());
            entity.setParentDirId(existing.getParentDirId());
            drawFileMapper.updateById(entity);
        }
        return entity.getDrawId();
    }

    @Override
    public IPage<DrawFileEntity> getDrawPageList(Map<String, Object> params) {
        IPage<DrawFileEntity> page = PageUtil.getPage(params);

        DrawFileWrapper wrapper = new DrawFileWrapper();
        wrapper.setParams(params);
        return drawFileMapper.selectPage(page, wrapper);
    }

    /**
     * 获取所有子文件及目录
     * @param drawId
     * @return
     */
    @Override
    public List<Long> getChildrenIds(Long drawId) {
        List<Long> ids = new ArrayList<>();
        getChildren(drawId, ids);
        return ids;
    }

    private void getChildren(Long drawId, List<Long> result) {
        Map<String, Object> query = new HashMap<>();
        query.put("parent_dir_id", drawId);
        List<DrawFileEntity> list = drawFileMapper.selectByMap(query);
        for (DrawFileEntity entity : list) {
            if (entity.getIsDir() == 1) {
                getChildren(entity.getDrawId(), result);
            }
            result.add(entity.getDrawId());
        }
    }

    /**
     * 删除
     * @param ids
     * @param delFile
     * @param userId
     */
    @Override
    public void deleteDraw(List<Long> ids, boolean delFile, Long userId) {
        log.info("deleteDraw ids:{}, size:{}", ids, ids.size());
        if (delFile) {
            // 删除数据库记录
            this.drawFileMapper.deleteByDrawId(ids);

            // 物理删除文件
            ids.forEach( id -> {
                List<File> files = buildDrawFiles(userId, id);
                files.forEach(f -> {
                    System.out.println("删除文件: " + f.getPath());
                    f.delete();
                });
            });
        } else {
            log.info("deleteDraw ids:{}", ids);
            drawFileMapper.updateDelete(1, ids, userId);
        }
    }

    private List<File> buildDrawFiles(Long userId, Long drawId) {
        List<File> fileList = new ArrayList<>();
        String filePath = this.drawFileConfig.getStoragePath() + "/" + userId + "/";
        File xmlFile = new File(filePath, drawId + ".xml");
        if (xmlFile.isFile() && xmlFile.exists()) {
            fileList.add(xmlFile);
        }
        File pngFile = new File(filePath, drawId + ".png");
        if (pngFile.isFile() && pngFile.exists()) {
            fileList.add(pngFile);
        }
        File jpgFile = new File(filePath, drawId + ".jpg");
        if (jpgFile.isFile() && jpgFile.exists()) {
            fileList.add(jpgFile);
        }
        return fileList;
    }

    /**
     * 更新共享状态
     * @param drawId
     * @param shared
     * @param userId
     */
    @Override
    public void updateShared(Long drawId, int shared, Long userId) {
        DrawFileEntity entity = new DrawFileEntity();
        entity.setDrawId(drawId);
        entity.setShared(shared);
        DrawFileEntity drawFile = drawFileMapper.selectById(drawId);
        if(userId.equals(drawFile.getUserId())){
            drawFileMapper.updateById(entity);
        }else{
            throw new DrawException("只能修改自己创建的文件");
        }
    }

    @Override
    public byte[] getImage(Long drawId, String imageType) {
        DrawFileEntity entity = drawFileMapper.selectById(drawId);
        try {
            // 读取图片字节数组
            InputStream in = Files.newInputStream(new File(drawFileConfig.getStoragePath() + File.separator + entity.getFileAddr() + "." + imageType).toPath());
            byte[] data = new byte[in.available()];
            in.read(data);
            in.close();
            return data;
        } catch (IOException e) {
            log.error("获取文件失败", e);
            throw new DrawException("获取文件失败");
        }
    }

    @Override
    public void updateById(DrawFileEntity entity) {
        drawFileMapper.updateById(entity);
    }

    @Override
    public void restoreDraw(List<Long> ids, Long userId) {
        log.info("restoreDraw ids:{}, size:{}", ids, ids.size());
        drawFileMapper.updateDelete(0, ids, userId);
    }

    @Override
    public void moveFile(Long drawId, Long targetDirId, Long userId) {
        // 检查文件是否存在
        DrawFileEntity fileEntity = drawFileMapper.selectById(drawId);
        if (fileEntity == null) {
            throw new DrawException("文件不存在");
        }
        
        // 检查用户是否有权限
        if (!userId.equals(fileEntity.getUserId())) {
            throw new DrawException("只能移动自己的文件");
        }

        // 检查不能把自己移动到自己下
        if (fileEntity.getDrawId().equals(targetDirId)) {
            throw new DrawException("不能将目录移动到自身下");
        }

        // 检查目标目录是否存在
        if (targetDirId != 0) {
            DrawFileEntity targetDir = drawFileMapper.selectById(targetDirId);
            if (targetDir == null) {
                throw new DrawException("目标目录不存在");
            }
            if (targetDir.getIsDir() != 1) {
                throw new DrawException("目标不是目录");
            }
            if (!userId.equals(targetDir.getUserId())) {
                throw new DrawException("只能移动到自己的目录");
            }
            // 检查目标目录不能是当前目录的子目录（防止循环引用）
            if (isDescendantOf(targetDir.getDrawId(), drawId)) {
                throw new DrawException("不能移动到自己的子目录下");
            }
        }
        
        // 更新文件的父目录ID
        DrawFileEntity updateEntity = new DrawFileEntity();
        updateEntity.setDrawId(drawId);
        updateEntity.setParentDirId(targetDirId);
        updateEntity.setModifyTime(new Date());
        drawFileMapper.updateById(updateEntity);
        
        // 更新目标目录的修改时间
        if (targetDirId != 0) {
            DrawFileEntity targetUpdate = new DrawFileEntity();
            targetUpdate.setDrawId(targetDirId);
            targetUpdate.setModifyTime(new Date());
            drawFileMapper.updateById(targetUpdate);
        }
    }

    @Override
    public List<Map<String, Object>> getDirTree(Long userId) {
        // 构建目录树
        List<Map<String, Object>> dirTree = new ArrayList<>();
        
        // 添加根目录
        Map<String, Object> rootNode = new HashMap<>();
        rootNode.put("title", "根目录");
        rootNode.put("key", "0");
        rootNode.put("children", new ArrayList<>());
        dirTree.add(rootNode);
        
        // 递归构建目录树
        buildDirTree(0L, (List<Map<String, Object>>) rootNode.get("children"), userId);
        
        return dirTree;
    }

    private void buildDirTree(Long parentDirId, List<Map<String, Object>> children, Long userId) {
        // 查询该目录下的所有子目录
        Map<String, Object> query = new HashMap<>();
        query.put("parent_dir_id", parentDirId);
        query.put("user_id", userId);
        query.put("is_dir", 1);
        query.put("is_delete", 0);
        
        List<DrawFileEntity> dirs = drawFileMapper.selectByMap(query);
        
        for (DrawFileEntity dir : dirs) {
            Map<String, Object> dirNode = new HashMap<>();
            dirNode.put("title", dir.getName());
            dirNode.put("key", dir.getDrawId().toString());
            dirNode.put("children", new ArrayList<>());
            children.add(dirNode);
            
            // 递归构建子目录
            buildDirTree(dir.getDrawId(), (List<Map<String, Object>>) dirNode.get("children"), userId);
        }
    }

    /**
     * 保存流程图xml文件
     * @param content
     * @param base64
     * @param fileName
     * @return
     * @throws Exception
     */
    private String saveDrawFile(String content, String base64, String fileName) throws Exception {
        String filePath = RequestAttribute.getUser().getUserId() + File.separator + fileName;
        String xmlPath = drawFileConfig.getStoragePath() + File.separator + filePath + FILE_SUFFIX;
        String originalImagePath = drawFileConfig.getStoragePath() + File.separator + filePath + ".png";
        String smallImagePath = drawFileConfig.getStoragePath() + File.separator + filePath + ".jpg";
        File file = new File(xmlPath);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        // file.deleteOnExit();
        List<String> lines = new ArrayList<>();
        lines.add(content);
        FileOutputStream out = new FileOutputStream(file);
        IOUtils.writeLines(lines, IOUtils.LINE_SEPARATOR, out, "UTF-8");
        IOUtils.closeQuietly(out);

        // 保存原始png缩略图
        if (StrUtil.isNotBlank(base64)) {
            FileOutputStream imageOut = new FileOutputStream(originalImagePath);
            Base64.Decoder decoder = Base64.getDecoder();
            imageOut.write(decoder.decode(base64));
            imageOut.flush();
            IOUtils.closeQuietly(imageOut);

            // 压缩png
            ImgCompressor imgCom = new ImgCompressor(originalImagePath, smallImagePath);
            imgCom.resizeFix(300, 300);
        }
        return filePath;
    }

    /**
     * 判断数据库是否存在这条记录（因页面存在频繁请求，加入了缓存处理）
     * @param drawId
     * @return
     */
    private boolean existsDrawFile(Long drawId) {
        if (cachedDrawIds.contains(drawId)) {
            return true;
        }
        DrawFileEntity entity = drawFileMapper.selectById(drawId);
        if (entity != null) {
            cachedDrawIds.add(drawId);
            return true;
        }
        return false;
    }

    /**
     * 检查 targetDrawId 是否是 ancestorDrawId 的后代（子目录/子孙目录）
     */
    private boolean isDescendantOf(Long targetDrawId, Long ancestorDrawId) {
        if (targetDrawId == null || ancestorDrawId == null || targetDrawId.equals(ancestorDrawId)) {
            return true;
        }
        int maxDepth = 50;
        Long currentId = targetDrawId;
        for (int i = 0; i < maxDepth; i++) {
            if (currentId == 0L) break;
            if (currentId.equals(ancestorDrawId)) return true;
            DrawFileEntity entity = drawFileMapper.selectById(currentId);
            if (entity == null) break;
            currentId = entity.getParentDirId();
        }
        return false;
    }
}
