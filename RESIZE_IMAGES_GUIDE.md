# Guía de Uso: Combinar Imágenes con Redimensionamiento

## Versión 1.0.4 - Nueva Funcionalidad

Esta versión incluye un método mejorado que permite **redimensionar las imágenes antes de combinarlas**, ajustándolas por altura o ancho según tus necesidades.

---

## Método: `combineImagesWithResize`

### Firma del Método

```java
public static InputStream combineImagesWithResize(
    InputStream mainImageStream,      // Imagen principal
    InputStream secondaryImageStream, // Imagen secundaria
    Position position,                // Posición (LEFT, RIGHT, TOP, BOTTOM, etc.)
    String format,                    // Formato de salida (PNG, JPG)
    ResizeMode resizeMode,           // Modo de redimensionamiento
    double targetSizeCm,             // Tamaño objetivo en centímetros
    int dpi                          // DPI para conversión cm a píxeles
) throws IOException
```

---

## Modos de Redimensionamiento (ResizeMode)

### 1. **BY_HEIGHT** - Ajustar por altura
Ambas imágenes se redimensionan para tener la **misma altura**, manteniendo sus proporciones originales.

**Ejemplo:**
```java
InputStream img1 = new FileInputStream("qr.png");
InputStream img2 = new FileInputStream("logo.png");

InputStream resultado = ImageCombiner.combineImagesWithResize(
    img1,
    img2,
    ImageCombiner.Position.RIGHT,
    "PNG",
    ImageCombiner.ResizeMode.BY_HEIGHT,
    3.0,  // Altura de 3 cm
    96    // 96 DPI
);
```

**Resultado:**
```
┌────────┐ ┌──────────────┐
│        │ │              │
│   QR   │ │     Logo     │  ← Ambas con 3 cm de altura
│        │ │              │
└────────┘ └──────────────┘
  Ancho      Ancho
  ajustado   ajustado
```

---

### 2. **BY_WIDTH** - Ajustar por ancho
Ambas imágenes se redimensionan para tener el **mismo ancho**, manteniendo sus proporciones originales.

**Ejemplo:**
```java
InputStream resultado = ImageCombiner.combineImagesWithResize(
    img1,
    img2,
    ImageCombiner.Position.BOTTOM,
    "PNG",
    ImageCombiner.ResizeMode.BY_WIDTH,
    5.0,  // Ancho de 5 cm
    96    // 96 DPI
);
```

**Resultado:**
```
┌──────────────────┐
│                  │
│       QR         │  ← 5 cm de ancho
│                  │
├──────────────────┤
│                  │
│      Logo        │  ← 5 cm de ancho
│                  │
└──────────────────┘
```

---

### 3. **NONE** - Sin redimensionamiento
Las imágenes se combinan con su tamaño original.

**Ejemplo:**
```java
InputStream resultado = ImageCombiner.combineImagesWithResize(
    img1,
    img2,
    ImageCombiner.Position.RIGHT,
    "PNG",
    ImageCombiner.ResizeMode.NONE,
    0,    // Ignorado
    96    // Ignorado
);
```

---

## Valores de DPI Recomendados

| DPI | Uso | Descripción |
|-----|-----|-------------|
| **96** | Pantalla | Resolución estándar para visualización en monitor |
| **150** | Impresión básica | Calidad aceptable para documentos internos |
| **300** | Impresión profesional | Alta calidad para documentos formales |
| **600** | Impresión de alta calidad | Para imprenta profesional |

---

## Conversión de cm a píxeles

La fórmula utilizada internamente es:

```
píxeles = (centímetros × DPI) / 2.54
```

**Ejemplos:**
- 3 cm a 96 DPI = **113 píxeles**
- 5 cm a 96 DPI = **189 píxeles**
- 3 cm a 300 DPI = **354 píxeles**
- 5 cm a 300 DPI = **591 píxeles**

---

## Ejemplos Prácticos

### Ejemplo 1: QR + Logo lado a lado (ajustados por altura)

```java
// Generar QR
InputStream qr = QRCodeGenerator.generateQR("https://ejemplo.com");

// Cargar logo
InputStream logo = new FileInputStream("/path/to/logo.png");

// Combinar con altura de 3 cm
InputStream resultado = ImageCombiner.combineImagesWithResize(
    qr,
    logo,
    ImageCombiner.Position.RIGHT,  // Logo a la derecha del QR
    "PNG",
    ImageCombiner.ResizeMode.BY_HEIGHT,
    3.0,  // 3 cm de altura
    96    // 96 DPI
);

// Guardar resultado
Files.copy(resultado, Paths.get("qr_con_logo.png"));
```

---

### Ejemplo 2: Documento + Firma (ajustados por ancho)

```java
InputStream documento = new FileInputStream("documento.png");
InputStream firma = new FileInputStream("firma.png");

// Combinar con ancho de 15 cm para impresión
InputStream resultado = ImageCombiner.combineImagesWithResize(
    documento,
    firma,
    ImageCombiner.Position.BOTTOM,  // Firma debajo del documento
    "PNG",
    ImageCombiner.ResizeMode.BY_WIDTH,
    15.0,  // 15 cm de ancho
    300    // 300 DPI para impresión
);

Files.copy(resultado, Paths.get("documento_firmado.png"));
```

---

### Ejemplo 3: Con espaciado y color de fondo

```java
InputStream img1 = new FileInputStream("imagen1.png");
InputStream img2 = new FileInputStream("imagen2.png");

// Combinar con espaciado de 10 píxeles y fondo blanco
InputStream resultado = ImageCombiner.combineImagesWithResize(
    img1,
    img2,
    ImageCombiner.Position.RIGHT,
    "PNG",
    ImageCombiner.ResizeMode.BY_HEIGHT,
    4.0,     // 4 cm de altura
    96,      // 96 DPI
    10,      // 10 píxeles de espaciado
    Color.WHITE  // Fondo blanco
);
```

---

## Posiciones Disponibles

### Combinación (lado a lado o vertical)
- **LEFT** - Secundaria a la izquierda
- **RIGHT** - Secundaria a la derecha ✅ *(Recomendado para QR + Logo)*
- **TOP** - Secundaria arriba
- **BOTTOM** - Secundaria abajo

### Superposición (overlay)
- **CENTER** - Superpuesta en el centro
- **TOP_LEFT** - Esquina superior izquierda
- **TOP_RIGHT** - Esquina superior derecha
- **BOTTOM_LEFT** - Esquina inferior izquierda
- **BOTTOM_RIGHT** - Esquina inferior derecha

---

## Caso de Uso Real: DocumentaryImpl

```java
// Generar QR
InputStream qr = QRCodeGenerator.generateQR(url);

// Cargar logo institucional
InputStream logo = new FileInputStream(storageFolder + "/img/puncheperu.png");

// Combinar con altura de 3 cm (perfecto para documentos A4)
InputStream imagenCombinada = ImageCombiner.combineImagesWithResize(
    qr,
    logo,
    ImageCombiner.Position.RIGHT,
    "PNG",
    ImageCombiner.ResizeMode.BY_HEIGHT,
    3.0,  // 3 cm de altura
    96    // 96 DPI
);

// Guardar resultado
try (FileOutputStream fos = new FileOutputStream(storageFolder + "/img/qr_final.png")) {
    byte[] buffer = new byte[1024];
    int bytesRead;
    while ((bytesRead = imagenCombinada.read(buffer)) != -1) {
        fos.write(buffer, 0, bytesRead);
    }
}
```

---

## Ventajas del Redimensionamiento

✅ **Consistencia visual**: Ambas imágenes tienen el mismo tamaño base  
✅ **Control preciso**: Especificas el tamaño exacto en centímetros  
✅ **Calidad profesional**: Ajuste automático manteniendo proporciones  
✅ **Flexibilidad**: Elige ajustar por altura o ancho según tu necesidad  
✅ **Preparado para impresión**: Soporte para diferentes DPI  

---

## Notas Importantes

1. **Transparencia**: El método mantiene la transparencia de las imágenes originales (usando formato PNG)
2. **Proporciones**: Las imágenes se redimensionan manteniendo su relación de aspecto original
3. **Calidad**: Se usa interpolación bicúbica para obtener la mejor calidad posible
4. **Memoria**: Las imágenes se cargan en memoria, considera el tamaño para imágenes muy grandes

---

## Testing

Todos los modos de redimensionamiento están cubiertos por tests unitarios:

```bash
./gradlew test --tests ImageCombinerTest
```

---

## Versión

- **Librería**: `cylon.net:utility:1.0.4`
- **Fecha**: Noviembre 2025
- **Cambios**: Agregado método `combineImagesWithResize` con enum `ResizeMode`

