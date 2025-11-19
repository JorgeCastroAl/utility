package net.cylon.utility;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Utilidad para cifrar y descifrar cadenas de texto usando AES-GCM.
 * Útil para ofuscar nombres de archivo en URLs y almacenamiento.
 * <p>
 * El resultado del cifrado es una cadena Base64 URL-safe sin padding,
 * adecuada para usar como nombre de archivo o parámetro de URL.
 * <p>
 * <b>ADVERTENCIA:</b> La clave está codificada en el código. Para uso en producción,
 * cargar la clave desde un almacén seguro (KeyStore, Vault, variables de entorno).
 *
 * @since 1.0.0
 */
public class AESFileNameEncryptor {

    private static final String ALGORITHM = "AES/GCM/NoPadding";
    private static final byte[] keyValue = "1234567891234567".getBytes(StandardCharsets.UTF_8); // 16 bytes = 128 bits
    private static final int IV_LENGTH = 12; // recomendado para GCM
    private static final int TAG_LENGTH = 128; // en bits

    /**
     * Constructor privado para evitar instanciación de clase de utilidad.
     */
    private AESFileNameEncryptor() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Cifra un texto usando AES-GCM y devuelve una cadena Base64 URL-safe.
     * <p>
     * El resultado incluye el IV aleatorio concatenado con el texto cifrado,
     * codificado en Base64 URL-safe sin padding.
     *
     * @param text el texto a cifrar
     * @return cadena Base64 URL-safe con el texto cifrado (IV + ciphertext)
     * @throws Exception si ocurre un error durante el cifrado
     */
    public static String encrypt(String text) throws Exception {
        SecretKeySpec key = new SecretKeySpec(keyValue, "AES");

        // IV aleatorio de 12 bytes (96 bits)
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH, iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec);
        byte[] encrypted = cipher.doFinal(text.getBytes(StandardCharsets.UTF_8));

        // Concatenar IV + Encrypted
        byte[] combined = new byte[iv.length + encrypted.length];
        System.arraycopy(iv, 0, combined, 0, iv.length);
        System.arraycopy(encrypted, 0, combined, iv.length, encrypted.length);

        // Codificar en Base64 URL-safe
        return Base64.getUrlEncoder().withoutPadding().encodeToString(combined);
    }

    /**
     * Descifra una cadena Base64 URL-safe cifrada con AES-GCM.
     * <p>
     * La cadena debe haber sido generada por el método {@link #encrypt(String)}.
     * Si la cadena ha sido manipulada o la clave es incorrecta, lanzará una excepción.
     *
     * @param encryptedBase64 cadena Base64 URL-safe con el texto cifrado (IV + ciphertext)
     * @return el texto original descifrado
     * @throws Exception si ocurre un error durante el descifrado o si la integridad falló
     */
    public static String decrypt(String encryptedBase64) throws Exception {
        byte[] combined = Base64.getUrlDecoder().decode(encryptedBase64);

        // Extraer IV y datos cifrados
        byte[] iv = new byte[IV_LENGTH];
        byte[] encrypted = new byte[combined.length - IV_LENGTH];
        System.arraycopy(combined, 0, iv, 0, IV_LENGTH);
        System.arraycopy(combined, IV_LENGTH, encrypted, 0, encrypted.length);

        SecretKeySpec key = new SecretKeySpec(keyValue, "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH, iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key, gcmSpec);
        byte[] decrypted = cipher.doFinal(encrypted);

        return new String(decrypted, StandardCharsets.UTF_8);
    }
}

