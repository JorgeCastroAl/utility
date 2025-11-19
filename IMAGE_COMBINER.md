# ImageCombiner - Utilidad para Combinar Imágenes

## Descripción

`ImageCombiner` es una utilidad que permite combinar dos imágenes en una sola, con diferentes opciones de posicionamiento. Las imágenes se pasan como `InputStream` y el resultado también se devuelve como `InputStream`, lo que permite una fácil integración con flujos de datos.

## Características

- ✅ Combinar imágenes lado a lado (izquierda/derecha)
- ✅ Combinar imágenes verticalmente (arriba/abajo)
- ✅ Superponer imágenes en diferentes posiciones
- ✅ Espaciado personalizable entre imágenes
- ✅ Color de fondo personalizable
- ✅ Redimensionar imágenes manteniendo proporciones
- ✅ Soporte para múltiples formatos (PNG, JPG, etc.)
- ✅ Alta calidad con antialiasing

## Posiciones Disponibles

### Posiciones de Combinación (lado a lado o vertical)

- **`LEFT`**: Coloca la imagen secundaria a la izquierda de la imagen principal
- **`RIGHT`**: Coloca la imagen secundaria a la derecha de la imagen principal
- **`TOP`**: Coloca la imagen secundaria arriba de la imagen principal
- **`BOTTOM`**: Coloca la imagen secundaria abajo de la imagen principal

### Posiciones de Superposición (overlay)

- **`CENTER`**: Superpone la imagen secundaria en el centro de la imagen principal
- **`TOP_LEFT`**: Superpone en la esquina superior izquierda
- **`TOP_RIGHT`**: Superpone en la esquina superior derecha
- **`BOTTOM_LEFT`**: Superpone en la esquina inferior izquierda
- **`BOTTOM_RIGHT`**: Superpone en la esquina inferior derecha

## Uso Básico

### Importar la clase

```java
import net.cylon.utility.ImageCombiner;
import net.cylon.utility.ImageCombiner.Position;
import java.io.InputStream;
```

### Combinar imágenes (método simple)

```java
// Cargar las imágenes
InputStream imagenPrincipal = new FileInputStream("documento.png");
InputStream imagenSecundaria = new FileInputStream("firma.png");

// Combinar con la firma abajo del documento
InputStream resultado = ImageCombiner.combineImages(
    imagenPrincipal,
    imagenSecundaria,
    Position.BOTTOM,
    "PNG"
);

// Guardar el resultado
Files.copy(resultado, Paths.get("documento_firmado.png"));
```

### Combinar imágenes con espaciado

```java
InputStream imagenPrincipal = new FileInputStream("logo1.png");
InputStream imagenSecundaria = new FileInputStream("logo2.png");

// Combinar con 20 píxeles de separación y fondo blanco
InputStream resultado = ImageCombiner.combineImages(
    imagenPrincipal,
    imagenSecundaria,
    Position.RIGHT,
    "PNG",
    20,           // espaciado en píxeles
    Color.WHITE   // color de fondo
);
```

### Superponer imagen (marca de agua)

```java
InputStream foto = new FileInputStream("foto.jpg");
InputStream marcaDeAgua = new FileInputStream("watermark.png");

// Superponer la marca de agua en la esquina inferior derecha
InputStream resultado = ImageCombiner.combineImages(
    foto,
    marcaDeAgua,
    Position.BOTTOM_RIGHT,
    "PNG"
);
```

### Redimensionar imagen

```java
InputStream imagenOriginal = new FileInputStream("imagen_grande.jpg");

// Redimensionar a máximo 800x600 manteniendo proporciones
InputStream imagenRedimensionada = ImageCombiner.resizeImage(
    imagenOriginal,
    800,  // ancho máximo
    600,  // alto máximo
    "JPG"
);
```

## Casos de Uso Comunes

### 1. Agregar firma a un documento

```java
public InputStream agregarFirmaADocumento(InputStream documento, InputStream firma) 
        throws IOException {
    return ImageCombiner.combineImages(
        documento,
        firma,
        Position.BOTTOM,
        "PNG",
        10,          // 10 píxeles de separación
        Color.WHITE  // fondo blanco
    );
}
```

### 2. Agregar código QR a un documento

```java
public InputStream agregarQRADocumento(InputStream documento, InputStream qr) 
        throws IOException {
    return ImageCombiner.combineImages(
        documento,
        qr,
        Position.BOTTOM_RIGHT,
        "PNG"
    );
}
```

### 3. Crear collage de imágenes

```java
public InputStream crearCollageHorizontal(InputStream img1, InputStream img2) 
        throws IOException {
    return ImageCombiner.combineImages(
        img1,
        img2,
        Position.RIGHT,
        "PNG",
        5,              // pequeña separación
        Color.LIGHT_GRAY // fondo gris claro
    );
}
```

### 4. Agregar logo como marca de agua

```java
public InputStream agregarMarcaDeAgua(InputStream imagen, InputStream logo) 
        throws IOException {
    // Primero redimensionar el logo si es necesario
    InputStream logoRedimensionado = ImageCombiner.resizeImage(
        logo,
        100,  // máximo 100px de ancho
        100,  // máximo 100px de alto
        "PNG"
    );
    
    // Luego superponer en el centro
    return ImageCombiner.combineImages(
        imagen,
        logoRedimensionado,
        Position.CENTER,
        "PNG"
    );
}
```

## API Completa

### combineImages (método simple)

```java
public static InputStream combineImages(
    InputStream mainImageStream,      // Imagen principal
    InputStream secondaryImageStream, // Imagen secundaria
    Position position,                // Posición de la imagen secundaria
    String format                     // Formato de salida: "PNG", "JPG", etc.
) throws IOException
```

### combineImages (método con opciones)

```java
public static InputStream combineImages(
    InputStream mainImageStream,      // Imagen principal
    InputStream secondaryImageStream, // Imagen secundaria
    Position position,                // Posición de la imagen secundaria
    String format,                    // Formato de salida
    int spacing,                      // Espaciado en píxeles (0 = sin espaciado)
    Color backgroundColor             // Color de fondo para el espaciado
) throws IOException
```

### resizeImage

```java
public static InputStream resizeImage(
    InputStream inputStream,  // Imagen a redimensionar
    int maxWidth,            // Ancho máximo
    int maxHeight,           // Alto máximo
    String format            // Formato de salida
) throws IOException
```

## Formatos Soportados

La clase soporta todos los formatos de imagen que Java puede leer/escribir:

- **PNG** - Recomendado para imágenes con transparencia
- **JPG/JPEG** - Recomendado para fotografías
- **GIF** - Soportado
- **BMP** - Soportado
- **WBMP** - Soportado

## Notas Técnicas

### Calidad de Imagen

La clase utiliza configuraciones de alta calidad:
- **Antialiasing**: Activado para bordes suaves
- **Interpolación**: Bicubic para redimensionamiento
- **Rendering**: Calidad sobre velocidad

### Transparencia

Las imágenes se procesan con soporte para transparencia (tipo `TYPE_INT_ARGB`), lo que permite:
- Usar imágenes PNG con transparencia
- Superponer imágenes sin fondo blanco
- Mantener la transparencia en el resultado final

### Memoria

La clase carga las imágenes en memoria para procesarlas. Para imágenes muy grandes, considere:
- Redimensionar las imágenes antes de combinarlas
- Usar formatos comprimidos (JPG) cuando sea apropiado
- Procesar las imágenes en lotes si son muchas

## Ejemplos de Integración

### Con Spring Boot

```java
@Service
public class DocumentService {
    
    public InputStream crearDocumentoConQR(Integer docId) throws IOException {
        // Obtener el documento como imagen
        InputStream documento = obtenerDocumentoComoImagen(docId);
        
        // Generar el QR
        String url = "https://ejemplo.com/documento/" + docId;
        InputStream qr = QRCodeGenerator.generateQR(url);
        
        // Combinar
        return ImageCombiner.combineImages(
            documento,
            qr,
            Position.BOTTOM_RIGHT,
            "PNG"
        );
    }
}
```

### Con Apache POI (convertir DOCX a imagen primero)

```java
public InputStream agregarFirmaADocx(InputStream docxStream, InputStream firmaStream) 
        throws IOException {
    // 1. Convertir DOCX a imagen (requiere librería adicional como Apache POI + conversión)
    InputStream documentoImg = convertirDocxAImagen(docxStream);
    
    // 2. Combinar con la firma
    return ImageCombiner.combineImages(
        documentoImg,
        firmaStream,
        Position.BOTTOM,
        "PNG"
    );
}
```

## Testing

La clase incluye tests completos que verifican:
- ✅ Todas las posiciones de combinación
- ✅ Dimensiones correctas de las imágenes resultantes
- ✅ Espaciado entre imágenes
- ✅ Redimensionamiento con mantención de proporción
- ✅ Manejo de errores con imágenes inválidas

Ejecutar tests:
```bash
./gradlew test --tests ImageCombinerTest
```

## Dependencias

La clase solo requiere las bibliotecas estándar de Java:
- `java.awt.*` - Para manipulación de imágenes
- `javax.imageio.*` - Para lectura/escritura de imágenes
- `java.io.*` - Para streams

No requiere dependencias externas adicionales.

## Licencia

Parte de la librería `cylon.net:utility`

## Versión

Disponible desde la versión **1.0.2** de la librería utility.

