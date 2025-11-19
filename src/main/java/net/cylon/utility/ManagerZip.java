package net.cylon.utility;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Utilidad para comprimir directorios y archivos en formato ZIP.
 * <p>
 * Proporciona métodos estáticos para crear archivos ZIP recursivamente
 * a partir de directorios, preservando la estructura de carpetas.
 *
 * @since 1.0.0
 */
public class ManagerZip {

    /**
     * Constructor privado para evitar instanciación de clase de utilidad.
     */
    private ManagerZip() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Comprime un directorio completo en un archivo ZIP.
     * <p>
     * El método recorre recursivamente todos los archivos y subdirectorios,
     * preservando la estructura de carpetas en el archivo ZIP resultante.
     * Los archivos ocultos son ignorados.
     *
     * @param sourceDirPath ruta del directorio a comprimir
     * @param zipFilePath ruta del archivo ZIP de salida
     * @throws IOException si ocurre un error de I/O durante la compresión
     */
    public static void zipDirectory(String sourceDirPath, String zipFilePath) throws IOException {
        File sourceDir = new File(sourceDirPath);
        try (FileOutputStream fos = new FileOutputStream(zipFilePath);
             ZipOutputStream zipOut = new ZipOutputStream(fos)) {

            zipFile(sourceDir, sourceDir.getName(), zipOut);
        }
    }

    private static void zipFile(File fileToZip, String fileName, ZipOutputStream zipOut) throws IOException {
        if (fileToZip.isHidden()) {
            return;
        }

        if (fileToZip.isDirectory()) {
            if (fileName.endsWith("/")) {
                zipOut.putNextEntry(new ZipEntry(fileName));
                zipOut.closeEntry();
            } else {
                zipOut.putNextEntry(new ZipEntry(fileName + "/"));
                zipOut.closeEntry();
            }
            File[] children = fileToZip.listFiles();
            if (children != null) {
                for (File childFile : children) {
                    zipFile(childFile, fileName + "/" + childFile.getName(), zipOut);
                }
            }
        } else {
            try (FileInputStream fis = new FileInputStream(fileToZip)) {
                ZipEntry zipEntry = new ZipEntry(fileName);
                zipOut.putNextEntry(zipEntry);
                byte[] bytes = new byte[1024];
                int length;
                while ((length = fis.read(bytes)) >= 0) {
                    zipOut.write(bytes, 0, length);
                }
            }
        }
    }
}

