package net.cylon.utility.examples;

import net.cylon.utility.ImageCombiner;

import java.awt.Color;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;

/**
 * Ejemplos de uso de ImageCombiner.
 * Esta clase contiene ejemplos de cómo usar la utilidad para combinar imágenes.
 */
public class ImageCombinerExample {

    public static void main(String[] args) {
        try {
            ejemploCombinarImagenesLadoDerecho();
            ejemploCombinarImagenesAbajo();
            ejemploCombinarImagenesConEspaciado();
            ejemploSuperponerImagenEnCentro();
            ejemploRedimensionarImagen();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Ejemplo: Colocar una imagen al lado derecho de otra.
     */
    public static void ejemploCombinarImagenesLadoDerecho() throws Exception {
        // Cargar las imágenes
        InputStream imagenPrincipal = new FileInputStream("imagen_principal.png");
        InputStream imagenSecundaria = new FileInputStream("imagen_secundaria.png");

        // Combinar con la imagen secundaria a la derecha
        InputStream resultado = ImageCombiner.combineImages(
            imagenPrincipal,
            imagenSecundaria,
            ImageCombiner.Position.RIGHT,
            "PNG"
        );

        // Guardar el resultado
        guardarImagen(resultado, "resultado_derecha.png");

        System.out.println("Imagen combinada guardada en: resultado_derecha.png");
    }

    /**
     * Ejemplo: Colocar una imagen abajo de otra.
     */
    public static void ejemploCombinarImagenesAbajo() throws Exception {
        InputStream imagenPrincipal = new FileInputStream("documento.png");
        InputStream imagenSecundaria = new FileInputStream("firma.png");

        // Combinar con la firma abajo del documento
        InputStream resultado = ImageCombiner.combineImages(
            imagenPrincipal,
            imagenSecundaria,
            ImageCombiner.Position.BOTTOM,
            "PNG"
        );

        guardarImagen(resultado, "documento_firmado.png");

        System.out.println("Documento con firma guardado en: documento_firmado.png");
    }

    /**
     * Ejemplo: Combinar imágenes con espaciado entre ellas.
     */
    public static void ejemploCombinarImagenesConEspaciado() throws Exception {
        InputStream imagenPrincipal = new FileInputStream("logo1.png");
        InputStream imagenSecundaria = new FileInputStream("logo2.png");

        // Combinar con 20 píxeles de separación y fondo blanco
        InputStream resultado = ImageCombiner.combineImages(
            imagenPrincipal,
            imagenSecundaria,
            ImageCombiner.Position.RIGHT,
            "PNG",
            20,  // 20 píxeles de espaciado
            Color.WHITE  // Color de fondo blanco
        );

        guardarImagen(resultado, "logos_con_espaciado.png");

        System.out.println("Logos combinados guardados en: logos_con_espaciado.png");
    }

    /**
     * Ejemplo: Superponer una imagen en el centro de otra (marca de agua).
     */
    public static void ejemploSuperponerImagenEnCentro() throws Exception {
        InputStream imagenPrincipal = new FileInputStream("foto.jpg");
        InputStream marcaDeAgua = new FileInputStream("watermark.png");

        // Superponer la marca de agua en el centro
        InputStream resultado = ImageCombiner.combineImages(
            imagenPrincipal,
            marcaDeAgua,
            ImageCombiner.Position.CENTER,
            "PNG"
        );

        guardarImagen(resultado, "foto_con_marca.png");

        System.out.println("Foto con marca de agua guardada en: foto_con_marca.png");
    }

    /**
     * Ejemplo: Redimensionar una imagen manteniendo la proporción.
     */
    public static void ejemploRedimensionarImagen() throws Exception {
        InputStream imagenOriginal = new FileInputStream("imagen_grande.jpg");

        // Redimensionar a máximo 800x600 manteniendo proporciones
        InputStream imagenRedimensionada = ImageCombiner.resizeImage(
            imagenOriginal,
            800,  // Ancho máximo
            600,  // Alto máximo
            "JPG"
        );

        guardarImagen(imagenRedimensionada, "imagen_redimensionada.jpg");

        System.out.println("Imagen redimensionada guardada en: imagen_redimensionada.jpg");
    }

    /**
     * Ejemplo: Combinar QR con un documento (caso de uso real).
     */
    public static InputStream ejemploAgregarQRAlDocumento(InputStream documentoStream,
                                                          InputStream qrStream) throws Exception {
        // Combinar el QR en la esquina inferior derecha del documento
        InputStream resultado = ImageCombiner.combineImages(
            documentoStream,
            qrStream,
            ImageCombiner.Position.BOTTOM_RIGHT,
            "PNG"
        );

        return resultado;
    }

    /**
     * Utilidad para guardar un InputStream como archivo.
     */
    private static void guardarImagen(InputStream inputStream, String nombreArchivo) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(nombreArchivo)) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fos.write(buffer, 0, bytesRead);
            }
        }
    }

    /**
     * Ejemplo de todas las posiciones disponibles.
     */
    public static void ejemploTodasLasPosiciones() throws Exception {
        InputStream imagenPrincipal;
        InputStream imagenSecundaria;

        // LEFT - Imagen secundaria a la izquierda
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.LEFT, "PNG"),
            "resultado_left.png"
        );

        // RIGHT - Imagen secundaria a la derecha
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.RIGHT, "PNG"),
            "resultado_right.png"
        );

        // TOP - Imagen secundaria arriba
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.TOP, "PNG"),
            "resultado_top.png"
        );

        // BOTTOM - Imagen secundaria abajo
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.BOTTOM, "PNG"),
            "resultado_bottom.png"
        );

        // CENTER - Superponer en el centro
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.CENTER, "PNG"),
            "resultado_center.png"
        );

        // TOP_LEFT - Superponer en esquina superior izquierda
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.TOP_LEFT, "PNG"),
            "resultado_top_left.png"
        );

        // TOP_RIGHT - Superponer en esquina superior derecha
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.TOP_RIGHT, "PNG"),
            "resultado_top_right.png"
        );

        // BOTTOM_LEFT - Superponer en esquina inferior izquierda
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.BOTTOM_LEFT, "PNG"),
            "resultado_bottom_left.png"
        );

        // BOTTOM_RIGHT - Superponer en esquina inferior derecha
        imagenPrincipal = new FileInputStream("main.png");
        imagenSecundaria = new FileInputStream("secondary.png");
        guardarImagen(
            ImageCombiner.combineImages(imagenPrincipal, imagenSecundaria,
                ImageCombiner.Position.BOTTOM_RIGHT, "PNG"),
            "resultado_bottom_right.png"
        );

        System.out.println("Todas las posiciones generadas exitosamente!");
    }
}

