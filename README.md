# Pixel Blocks

Un juego de bloques estilo pixel art, disponible para navegador y como aplicación Android **nativa en Kotlin** (dibujo con Canvas, sin WebView). Compatible con Android 6.0 / API 23 o superior. No necesita conexión para jugar.

## Cómo jugar

Arrastra una de las tres piezas al tablero de 8 × 8, o toca una pieza y después una casilla. Las piezas no caen ni giran. Se despejan simultáneamente las filas y columnas completas; las demás casillas no se mueven. Cada casilla colocada suma 1 punto y cada línea despejada suma 10. Solo aparecen tres piezas nuevas cuando se han colocado las tres anteriores. La partida termina cuando ninguna de las piezas disponibles cabe en el tablero. La mejor puntuación se guarda en el dispositivo.

Las mecánicas se inspiraron en juegos de colocación como [Block Fit](https://www.agamebox.com/games/block-fit/) y [Block Fit 8×8](https://evonx.ai/games/block-fit): tablero sin gravedad, lotes de tres, despeje de líneas y final al agotarse los movimientos. Las formas se eligen al azar, sin garantizar que el siguiente lote tenga una jugada posible.

## Jugar en web

Abre `web/index.html` en un navegador moderno. Se puede publicar el contenido de `web/` en cualquier hosting estático. El juego funciona sin conexión; la fuente web es opcional y tiene alternativa local.

## Compilar Android

Abre `android/` en Android Studio con JDK 17 y SDK 35, o ejecuta `gradle -p android assembleDebug` con Gradle 8.9. El resultado está en `android/app/build/outputs/apk/debug/app-debug.apk`. Es una APK de depuración firmada automáticamente, instalable para pruebas; para publicar en una tienda hay que configurar y proteger una firma de lanzamiento propia.

## GitHub Actions

El workflow `.github/workflows/build.yml` se ejecuta en cada push, pull request y manualmente. En la pestaña **Actions**, abre una ejecución completada y descarga los artefactos `pixel-blocks-android-apk` y `pixel-blocks-web`. El segundo contiene un ZIP con la versión HTML. No publica automáticamente una web ni genera una APK de producción firmada.
