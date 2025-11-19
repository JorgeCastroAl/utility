package net.cylon.utility;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ImageToolsTest {

    @TempDir
    Path tempDir;

    /**
     * Crea una imagen de prueba con un color sólido.
     */
    private InputStream createTestImage(int width, int height, Color color) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, width, height);
        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(image, "PNG", baos);
        return new ByteArrayInputStream(baos.toByteArray());
    }

    @Test
    void testCombineImagesRight() throws IOException {
        // Crear imagen principal (azul) y secundaria (roja)
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(50, 50, Color.RED);

        // Combinar con la secundaria a la derecha
        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.RIGHT,
            "PNG"
        );

        // Verificar que el resultado no es nulo
        assertNotNull(result);

        // Leer la imagen resultante
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);

        // Verificar dimensiones (100 + 50 de ancho, 100 de alto)
        assertEquals(150, combined.getWidth());
        assertEquals(100, combined.getHeight());
    }

    @Test
    void testCombineImagesLeft() throws IOException {
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(50, 50, Color.RED);

        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.LEFT,
            "PNG"
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);
        assertEquals(150, combined.getWidth());
    }

    @Test
    void testCombineImagesBottom() throws IOException {
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(50, 50, Color.RED);

        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.BOTTOM,
            "PNG"
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);
        assertEquals(100, combined.getWidth());
        assertEquals(150, combined.getHeight());
    }

    @Test
    void testCombineImagesTop() throws IOException {
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(50, 50, Color.RED);

        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.TOP,
            "PNG"
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);
        assertEquals(150, combined.getHeight());
    }

    @Test
    void testCombineImagesCenter() throws IOException {
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(50, 50, Color.RED);

        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.CENTER,
            "PNG"
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);
        // En overlay, mantiene el tamaño de la imagen principal
        assertEquals(100, combined.getWidth());
        assertEquals(100, combined.getHeight());
    }

    @Test
    void testCombineImagesWithSpacing() throws IOException {
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(50, 50, Color.RED);

        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.RIGHT,
            "PNG",
            10, // spacing de 10 píxeles
            Color.WHITE
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);
        // Ancho debe ser 100 + 50 + 10 = 160
        assertEquals(160, combined.getWidth());
    }

    @Test
    void testResizeImage() throws IOException {
        // Crear una imagen de 200x200
        InputStream originalImage = createTestImage(200, 200, Color.GREEN);

        // Redimensionar a máximo 100x100
        InputStream resized = ImageTools.resizeImage(originalImage, 100, 100, "PNG");

        assertNotNull(resized);
        BufferedImage resizedImage = ImageIO.read(resized);
        assertNotNull(resizedImage);

        // La imagen redimensionada debe ser 100x100
        assertEquals(100, resizedImage.getWidth());
        assertEquals(100, resizedImage.getHeight());
    }

    @Test
    void testResizeImageMaintainsAspectRatio() throws IOException {
        // Crear una imagen rectangular de 200x100
        InputStream originalImage = createTestImage(200, 100, Color.GREEN);

        // Redimensionar a máximo 100x100
        InputStream resized = ImageTools.resizeImage(originalImage, 100, 100, "PNG");

        assertNotNull(resized);
        BufferedImage resizedImage = ImageIO.read(resized);
        assertNotNull(resizedImage);

        // La imagen debe ser 100x50 para mantener la proporción 2:1
        assertEquals(100, resizedImage.getWidth());
        assertEquals(50, resizedImage.getHeight());
    }

    @Test
    void testCombineImagesWithResizeByHeight() throws IOException {
        // Crear dos imágenes de diferentes tamaños
        InputStream img1 = createTestImage(200, 100, Color.BLUE);
        InputStream img2 = createTestImage(150, 200, Color.RED);

        // Combinar con redimensionamiento por altura de 3 cm a 96 DPI
        // 3 cm * 96 DPI / 2.54 = aprox 113 píxeles
        InputStream result = ImageTools.combineImagesWithResize(
            img1, img2,
            ImageTools.Position.RIGHT,
            "PNG",
            ImageTools.ResizeMode.BY_HEIGHT,
            3.0,  // 3 cm
            96    // 96 DPI
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);

        // Ambas imágenes deberían tener aproximadamente la misma altura (113 px)
        // y estar combinadas horizontalmente
        assertTrue(combined.getHeight() >= 110 && combined.getHeight() <= 115);
    }

    @Test
    void testCombineImagesWithResizeByWidth() throws IOException {
        // Crear dos imágenes de diferentes tamaños
        InputStream img1 = createTestImage(100, 200, Color.BLUE);
        InputStream img2 = createTestImage(200, 150, Color.RED);

        // Combinar con redimensionamiento por ancho de 5 cm a 96 DPI
        InputStream result = ImageTools.combineImagesWithResize(
            img1, img2,
            ImageTools.Position.BOTTOM,
            "PNG",
            ImageTools.ResizeMode.BY_WIDTH,
            5.0,  // 5 cm
            96    // 96 DPI
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);

        // Ambas imágenes deberían tener aproximadamente el mismo ancho (189 px)
        // y estar combinadas verticalmente
        assertTrue(combined.getWidth() >= 185 && combined.getWidth() <= 195);
    }

    @Test
    void testCombineImagesWithResizeNone() throws IOException {
        // Crear dos imágenes
        InputStream img1 = createTestImage(100, 100, Color.BLUE);
        InputStream img2 = createTestImage(50, 50, Color.RED);

        // Combinar sin redimensionamiento
        InputStream result = ImageTools.combineImagesWithResize(
            img1, img2,
            ImageTools.Position.RIGHT,
            "PNG",
            ImageTools.ResizeMode.NONE,
            0,    // ignorado cuando es NONE
            96    // ignorado cuando es NONE
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);

        // El ancho debería ser la suma de ambas imágenes originales
        assertEquals(150, combined.getWidth());
    }

    @Test
    void testCombineImagesTopRight() throws IOException {
        InputStream mainImage = createTestImage(100, 100, Color.BLUE);
        InputStream secondaryImage = createTestImage(30, 30, Color.RED);

        InputStream result = ImageTools.combineImages(
            mainImage, secondaryImage,
            ImageTools.Position.TOP_RIGHT,
            "PNG"
        );

        assertNotNull(result);
        BufferedImage combined = ImageIO.read(result);
        assertNotNull(combined);
        assertEquals(100, combined.getWidth());
        assertEquals(100, combined.getHeight());
    }

    @Test
    void testInvalidMainImage() {
        InputStream mainImage = new ByteArrayInputStream("not an image".getBytes());
        InputStream secondaryImage = createTestImageUnchecked(50, 50, Color.RED);

        assertThrows(IOException.class, () -> {
            ImageTools.combineImages(mainImage, secondaryImage,
                ImageTools.Position.RIGHT, "PNG");
        });
    }

    @Test
    void testInvalidSecondaryImage() {
        InputStream mainImage = createTestImageUnchecked(100, 100, Color.BLUE);
        InputStream secondaryImage = new ByteArrayInputStream("not an image".getBytes());

        assertThrows(IOException.class, () -> {
            ImageTools.combineImages(mainImage, secondaryImage,
                ImageTools.Position.RIGHT, "PNG");
        });
    }

    private InputStream createTestImageUnchecked(int width, int height, Color color) {
        try {
            return createTestImage(width, height, color);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}

