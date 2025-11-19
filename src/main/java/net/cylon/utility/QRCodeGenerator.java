package net.cylon.utility;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

import javax.imageio.ImageIO;

/**
 * Utilidad para generar códigos QR a partir de texto o URLs.
 * <p>
 * Utiliza la librería ZXing para generar códigos QR en formato JPG
 * con dimensiones de 300x300 píxeles.
 *
 * @since 1.0.0
 */
public class QRCodeGenerator {

    /**
     * Constructor privado para evitar instanciación de clase de utilidad.
     */
    private QRCodeGenerator() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Genera un código QR a partir de un enlace o texto.
     * <p>
     * El código QR se genera en formato JPG con dimensiones de 300x300 píxeles
     * y se devuelve como un InputStream para facilitar su uso en operaciones
     * de I/O o inserción en documentos.
     *
     * @param link el texto o URL a codificar en el código QR
     * @return byte[] con la imagen JPG del código QR
     * @throws WriterException si ocurre un error al generar el código QR
     * @throws IOException si ocurre un error de I/O al crear la imagen
     */
    public static byte[] generateQR(String link) throws WriterException, IOException {
        int width = 300;
        int height = 300;
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(link, BarcodeFormat.QR_CODE, width, height);
        BufferedImage bi = MatrixToImageWriter.toBufferedImage(bitMatrix);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bi, "jpg", baos);
        baos.flush();
        byte[] imageInByte = baos.toByteArray();
        baos.close();
        return imageInByte;
    }
}

