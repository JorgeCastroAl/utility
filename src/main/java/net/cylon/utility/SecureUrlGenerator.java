package net.cylon.utility;

/**
 * Utilidad para generar URLs seguras con nombres de archivo cifrados.
 * <p>
 * Genera enlaces de descarga donde el nombre del archivo está cifrado
 * usando {@link AESFileNameEncryptor}, manteniendo solo la extensión visible.
 * La URL base por defecto es "https://inbp.com/documento".
 *
 * @since 1.0.0
 */
public class SecureUrlGenerator {

    private static final String BASE_URL = "https://inbp.com/documento";

    /**
     * Constructor privado para evitar instanciación de clase de utilidad.
     */
    private SecureUrlGenerator() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Genera un enlace de descarga con el nombre de archivo cifrado.
     * <p>
     * El método separa el nombre y la extensión del archivo, cifra el nombre
     * usando {@link AESFileNameEncryptor#encrypt(String)} y construye una URL
     * con el formato: {@code https://inbp.com/documento?file=<encrypted><extension>}
     *
     * @param fileNameWithExtension nombre del archivo con extensión (ej: "documento.pdf")
     * @return URL segura con el nombre cifrado (ej: "https://inbp.com/documento?file=xyz123.pdf")
     * @throws Exception si ocurre un error durante el cifrado del nombre
     */
    public static String generateDownloadLink(String fileNameWithExtension) throws Exception {
        // Separar nombre y extensión
        int lastDot = fileNameWithExtension.lastIndexOf('.');
        String name = fileNameWithExtension.substring(0, lastDot);
        String extension = fileNameWithExtension.substring(lastDot);

        // Cifrar nombre
        String encrypted = AESFileNameEncryptor.encrypt(name);

        // Retornar URL segura
        return BASE_URL + "?file=" + encrypted + extension;
    }
}

