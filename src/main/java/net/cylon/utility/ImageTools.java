package net.cylon.utility;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Utilidad para combinar y redimensionar imágenes trabajando con byte[].
 */
public class ImageTools {

    public enum Position { LEFT, RIGHT, TOP, BOTTOM, CENTER, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }
    public enum ResizeMode { BY_HEIGHT, BY_WIDTH, NONE }

    /**
     * Lee un archivo de imagen desde un path y lo devuelve como byte[]
     * @param imagePath ruta del archivo de imagen
     * @return byte[] con los datos de la imagen
     * @throws IOException si hay error al leer el archivo
     */
    public static byte[] readImageFromFile(String imagePath) throws IOException {
        if (imagePath == null || imagePath.trim().isEmpty()) {
            throw new IllegalArgumentException("La ruta de la imagen no puede ser nula o vacía");
        }

        File imageFile = new File(imagePath);
        if (!imageFile.exists()) {
            throw new IOException("El archivo de imagen no existe: " + imagePath);
        }

        if (!imageFile.isFile()) {
            throw new IOException("La ruta no corresponde a un archivo: " + imagePath);
        }

        try (FileInputStream fis = new FileInputStream(imageFile);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
            return baos.toByteArray();
        }
    }

    /** Combina dos imágenes sin redimensionar, con posicionamiento y espaciado opcional. */
    public static byte[] combineImages(byte[] mainImageBytes,
                                       byte[] secondaryImageBytes,
                                       Position position,
                                       String format,
                                       int spacing,
                                       Color backgroundColor) throws IOException {
        BufferedImage main = read(mainImageBytes);
        BufferedImage sec = read(secondaryImageBytes);
        if (main == null) throw new IOException("Imagen principal inválida");
        if (sec == null) throw new IOException("Imagen secundaria inválida");
        BufferedImage combined = compose(main, sec, position, spacing, backgroundColor);
        return write(combined, format);
    }

    /** Overload sin espaciado explícito (spacing=0, fondo transparente). */
    public static byte[] combineImages(byte[] mainImageBytes,
                                       byte[] secondaryImageBytes,
                                       Position position,
                                       String format) throws IOException {
        return combineImages(mainImageBytes, secondaryImageBytes, position, format, 0, new Color(0,0,0,0));
    }

    /** Combina con redimensionamiento según modo y tamaño objetivo en cm. */
    public static byte[] combineImagesWithResize(byte[] mainImageBytes,
                                                 byte[] secondaryImageBytes,
                                                 Position position,
                                                 String format,
                                                 ResizeMode resizeMode,
                                                 double targetSizeCm,
                                                 int dpi,
                                                 int spacing,
                                                 Color backgroundColor) throws IOException {
        BufferedImage main = read(mainImageBytes);
        BufferedImage sec = read(secondaryImageBytes);
        if (main == null) throw new IOException("Imagen principal inválida");
        if (sec == null) throw new IOException("Imagen secundaria inválida");

        if (resizeMode != ResizeMode.NONE) {
            int targetPx = cmToPx(targetSizeCm, dpi);
            switch (resizeMode) {
                case BY_HEIGHT:
                    main = resizeToHeight(main, targetPx);
                    sec = resizeToHeight(sec, targetPx);
                    break;
                case BY_WIDTH:
                    main = resizeToWidth(main, targetPx);
                    sec = resizeToWidth(sec, targetPx);
                    break;
                default: // NONE
                    break;
            }
        }
        BufferedImage combined = compose(main, sec, position, spacing, backgroundColor);
        return write(combined, format);
    }

    /** Overload sin espaciado (spacing=0, fondo transparente). */
    public static byte[] combineImagesWithResize(byte[] mainImageBytes,
                                                 byte[] secondaryImageBytes,
                                                 Position position,
                                                 String format,
                                                 ResizeMode resizeMode,
                                                 double targetSizeCm,
                                                 int dpi) throws IOException {
        return combineImagesWithResize(mainImageBytes, secondaryImageBytes, position, format, resizeMode, targetSizeCm, dpi, 0, new Color(0,0,0,0));
    }

    /** Redimensiona una imagen manteniendo proporción al máximo ancho/alto indicado. */
    public static byte[] resizeImage(byte[] imageBytes, int maxWidth, int maxHeight, String format) throws IOException {
        BufferedImage img = read(imageBytes);
        if (img == null) throw new IOException("Imagen inválida");
        int ow = img.getWidth();
        int oh = img.getHeight();
        double ratio = Math.min((double)maxWidth/ow, (double)maxHeight/oh);
        if (ratio >= 1.0) return imageBytes; // No necesita cambio
        int nw = (int)Math.round(ow * ratio);
        int nh = (int)Math.round(oh * ratio);
        BufferedImage resized = resize(img, nw, nh);
        return write(resized, format);
    }

    // =============== Helpers internos ===============

    private static BufferedImage read(byte[] data) throws IOException { return ImageIO.read(new ByteArrayInputStream(data)); }
    private static byte[] write(BufferedImage img, String format) throws IOException { ByteArrayOutputStream baos = new ByteArrayOutputStream(); ImageIO.write(img, format, baos); return baos.toByteArray(); }
    private static int cmToPx(double cm, int dpi) { return (int)Math.round((cm * dpi) / 2.54); }

    private static BufferedImage resizeToHeight(BufferedImage img, int h) { double ratio = (double)h / img.getHeight(); int w = (int)Math.round(img.getWidth() * ratio); return resize(img, w, h); }
    private static BufferedImage resizeToWidth(BufferedImage img, int w) { double ratio = (double)w / img.getWidth(); int h = (int)Math.round(img.getHeight() * ratio); return resize(img, w, h); }
    private static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.drawImage(src, 0, 0, w, h, null); g.dispose(); return out;
    }

    private static BufferedImage compose(BufferedImage main, BufferedImage sec, Position position, int spacing, Color bg) {
        switch (position) {
            case LEFT:  return combineHorizontal(sec, main, spacing, bg);
            case RIGHT: return combineHorizontal(main, sec, spacing, bg);
            case TOP:   return combineVertical(sec, main, spacing, bg);
            case BOTTOM:return combineVertical(main, sec, spacing, bg);
            case CENTER:return overlay(main, sec, (main.getWidth()-sec.getWidth())/2, (main.getHeight()-sec.getHeight())/2);
            case TOP_LEFT: return overlay(main, sec, 0, 0);
            case TOP_RIGHT: return overlay(main, sec, main.getWidth()-sec.getWidth(), 0);
            case BOTTOM_LEFT: return overlay(main, sec, 0, main.getHeight()-sec.getHeight());
            case BOTTOM_RIGHT: return overlay(main, sec, main.getWidth()-sec.getWidth(), main.getHeight()-sec.getHeight());
            default: throw new IllegalArgumentException("Posición no soportada: " + position);
        }
    }

    private static BufferedImage combineHorizontal(BufferedImage left, BufferedImage right, int spacing, Color bg) {
        int w = left.getWidth() + right.getWidth() + spacing; int h = Math.max(left.getHeight(), right.getHeight());
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); Graphics2D g = out.createGraphics(); prepGraphics(g); g.setColor(bg); g.fillRect(0,0,w,h);
        g.drawImage(left, 0, (h - left.getHeight())/2, null); g.drawImage(right, left.getWidth()+spacing, (h - right.getHeight())/2, null); g.dispose(); return out;
    }
    private static BufferedImage combineVertical(BufferedImage top, BufferedImage bottom, int spacing, Color bg) {
        int w = Math.max(top.getWidth(), bottom.getWidth()); int h = top.getHeight() + bottom.getHeight() + spacing;
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB); Graphics2D g = out.createGraphics(); prepGraphics(g); g.setColor(bg); g.fillRect(0,0,w,h);
        g.drawImage(top, (w - top.getWidth())/2, 0, null); g.drawImage(bottom, (w - bottom.getWidth())/2, top.getHeight()+spacing, null); g.dispose(); return out;
    }
    private static BufferedImage overlay(BufferedImage base, BufferedImage overlay, int x, int y) {
        BufferedImage out = new BufferedImage(base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB); Graphics2D g = out.createGraphics(); prepGraphics(g);
        g.setComposite(AlphaComposite.SrcOver); g.drawImage(base,0,0,null); g.drawImage(overlay,x,y,null); g.dispose(); return out;
    }
    private static void prepGraphics(Graphics2D g){
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
