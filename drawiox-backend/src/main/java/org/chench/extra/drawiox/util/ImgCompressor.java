package org.chench.extra.drawiox.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * 图像压缩器
 * @author chench
 * @date 2025.04.23
 */
public class ImgCompressor {
    private final Image img;
    private final String outPath;
    private final int width;
    private final int height;

    /**
     * 构造函数
     */
    public ImgCompressor(String fileName, String outPath) throws IOException {
        // 读入文件
        File file = new File(fileName);
        this.outPath = outPath;
        // 构造Image对象
        img = ImageIO.read(file);
        // 得到源图宽
        width = img.getWidth(null);
        // 得到源图长
        height = img.getHeight(null);
    }

    /**
     * 按照宽度还是高度进行压缩
     *
     * @param w int 最大宽度
     * @param h int 最大高度
     */
    public void resizeFix(int w, int h) throws IOException {
        if (width / height > w / h) {
            resizeByWidth(w);
        } else {
            resizeByHeight(h);
        }
    }

    /**
     * 以宽度为基准，等比例放缩图片
     *
     * @param w int 新宽度
     */
    public void resizeByWidth(int w) throws IOException {
        int h = (int) (height * w / width);
        resize(w, h);
    }

    /**
     * 以高度为基准，等比例缩放图片
     *
     * @param h int 新高度
     */
    public void resizeByHeight(int h) throws IOException {
        int w = (int) (width * h / height);
        resize(w, h);
    }

    /**
     * 强制压缩/放大图片到固定的大小
     *
     * @param w int 新宽度
     * @param h int 新高度
     */
    public void resize(int w, int h) throws IOException {
        // SCALE_SMOOTH 的缩略算法 生成缩略图片的平滑度的 优先级比速度高 生成的图片质量比较好 但速度慢  
        BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        // 绘制缩小后的图
        image.getGraphics().drawImage(img, 0, 0, w, h, null);
        File destFile = new File(outPath);
        // 输出到文件流
        FileOutputStream out = new FileOutputStream(destFile);
        // 使用ImageIO进行图片编码和保存
        ImageIO.write(image, "jpg", destFile);
        out.close();
    }
}