package com.petshop.view;

import java.awt.Image;
import java.net.URL;
import javax.swing.ImageIcon;

public class ImageUtil {
    private ImageUtil() {}

    public static ImageIcon load(String path, int width, int height) {
        try {
            URL url = ImageUtil.class.getResource(path);
            if (url == null) return null;
            ImageIcon raw = new ImageIcon(url);
            Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        } catch (Exception e) {
            return null;
        }
    }

    // Method lama tetap ada agar MainFrame & LoginFrame tidak error
    public static ImageIcon icon(String fileName, int width, int height) {
        String path = fileName.startsWith("/") ? fileName : "/images/" + fileName;
        return load(path, width, height);
    }
}
