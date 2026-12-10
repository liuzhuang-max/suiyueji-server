package com.suiyueji.service;

import com.suiyueji.common.BusinessException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImageProcessorTest {

    private final ImageProcessor processor = new ImageProcessor();

    private static byte[] image(int width, int height, String format) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setColor(Color.ORANGE);
        graphics.fillRect(0, 0, width, height);
        graphics.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, format, out);
        return out.toByteArray();
    }

    @Test
    void shrinksBigPhotosAndReturnsAJpeg() throws IOException {
        ImageProcessor.CleanImage clean = processor.toCleanJpeg(image(3000, 2000, "png"));

        assertEquals(1600, clean.width());
        assertEquals(1067, clean.height());
        assertEquals((byte) 0xFF, clean.bytes()[0]);
        assertEquals((byte) 0xD8, clean.bytes()[1]);
    }

    @Test
    void keepsSmallPhotosTheirSize() throws IOException {
        ImageProcessor.CleanImage clean = processor.toCleanJpeg(image(400, 300, "jpg"));

        assertEquals(400, clean.width());
        assertEquals(300, clean.height());
    }

    @Test
    void rejectsFilesThatAreNotImages() {
        byte[] text = "hello, this is not a photo".getBytes(StandardCharsets.UTF_8);
        assertEquals(1041, assertThrows(BusinessException.class, () -> processor.toCleanJpeg(text)).getCode());
        assertEquals(1041, assertThrows(BusinessException.class, () -> processor.toCleanJpeg(new byte[0])).getCode());
    }

    @Test
    void rejectsOtherImageFormats() throws IOException {
        byte[] gif = image(50, 50, "gif");
        assertEquals(1041, assertThrows(BusinessException.class, () -> processor.toCleanJpeg(gif)).getCode());
    }
}