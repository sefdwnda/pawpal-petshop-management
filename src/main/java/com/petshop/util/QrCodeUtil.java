package com.petshop.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/** Utilitas membuat QR Code untuk verifikasi struk, tag hewan, dan simulasi QRIS. */
public class QrCodeUtil {

    private QrCodeUtil() {}

    public static BufferedImage generateImage(String text, int size) throws WriterException {
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size);
        return MatrixToImageWriter.toBufferedImage(matrix);
    }

    public static ImageIcon generateIcon(String text, int size) throws WriterException {
        return new ImageIcon(generateImage(text, size));
    }

    public static byte[] generatePngBytes(String text, int size) throws WriterException, IOException {
        BufferedImage image = generateImage(text, size);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", out);
        return out.toByteArray();
    }
}