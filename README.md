# Cylon Utility Library

Librería de utilidades comunes para proyectos Cylon.net

## Versión

1.0.0

## Contenido

Esta librería proporciona utilidades para:

- **Cifrado de nombres de archivo** (`AESFileNameEncryptor`): Cifrado AES-GCM para ofuscar nombres de archivo
- **Generación de códigos QR** (`QRCodeGenerator`): Generación de códigos QR como InputStream
- **Compresión ZIP** (`ManagerZip`): Utilidades para comprimir directorios en archivos ZIP
- **URLs seguras** (`SecureUrlGenerator`): Generación de URLs con nombres de archivo cifrados

## Instalación

### Maven Local

```bash
./gradlew clean build publishToMavenLocal
```

### Como dependencia en Gradle

```gradle
dependencies {
    implementation 'cylon.net:utility:1.0.0'
}
```

### Como dependencia en Maven

```xml
<dependency>
    <groupId>cylon.net</groupId>
    <artifactId>utility</artifactId>
    <version>1.0.0</version>
</dependency>
```

## Uso

### AESFileNameEncryptor

Cifra y descifra nombres de archivo usando AES-GCM:

```java
import net.cylon.utility.AESFileNameEncryptor;

// Cifrar
String encrypted = AESFileNameEncryptor.encrypt("mi-documento");
// Resultado: cadena Base64 URL-safe

// Descifrar
String decrypted = AESFileNameEncryptor.decrypt(encrypted);
// Resultado: "mi-documento"
```

### QRCodeGenerator

Genera códigos QR como InputStream:

```java
import net.cylon.utility.QRCodeGenerator;
import java.io.InputStream;

InputStream qrCode = QRCodeGenerator.generateQR("https://ejemplo.com");
// El InputStream contiene la imagen JPG del código QR (300x300 px)
```

### ManagerZip

Comprime directorios en archivos ZIP:

```java
import net.cylon.utility.ManagerZip;

ManagerZip.zipDirectory("/ruta/origen", "/ruta/destino/archivo.zip");
```

### SecureUrlGenerator

Genera URLs con nombres de archivo cifrados:

```java
import net.cylon.utility.SecureUrlGenerator;

String url = SecureUrlGenerator.generateDownloadLink("documento.pdf");
// Resultado: "https://inbp.com/documento?file=<encrypted>.pdf"
```

## Dependencias

- ZXing 3.5.1 (para códigos QR)
- SLF4J 1.7.36 (para logging)

## Construcción

```bash
./gradlew clean build
```

## Tests

```bash
./gradlew test
```

## Notas de Seguridad

⚠️ **IMPORTANTE**: La clase `AESFileNameEncryptor` actualmente usa una clave fija codificada. 
Para uso en producción, se recomienda:

1. Cargar la clave desde un almacén seguro (KeyStore, Vault, etc.)
2. No almacenar claves en el código fuente
3. Implementar rotación de claves si es necesario

## Licencia

Cylon.net - Uso interno

