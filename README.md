# ProcessMirror

Monitor de procesos y subprocesos en segundo plano para Android con motor nativo en **Rust** (`proc_guard`) e interfaz en Jetpack Compose.

## Características
- **Motor en Rust (`/proc` + `/proc/<pid>/task/*`)**: Escanea procesos y subprocesos (hilos) en tiempo real y los combina con `AudioManager`, `ActivityManager` y `UsageStatsManager`.
- **Detector de audio en segundo plano**: Identifica procesos y subprocesos multimedia sospechosos de reproducción en bucle.
- **Cierre individual y por categoría**: Permite detener procesos o subprocesos de forma individual o por lote según su categoría (`Audio y Media`, `Apps`, `Servicios`, `Sistema`).
- **Interfaz limpia**:
  - Navegación dedicada (`Monitor`, `Procesos`, `Subprocesos`, `Ajustes`)
  - Menús desplegables de categoría, ordenamiento y estado
  - Tema claro suave, tema oscuro suave y modo sistema
  - Iconos vectoriales detallados, sin bordes, sin degradados, sin morados y sin neón

## Compilación
1. Compilar las librerías Rust para Android (`arm64-v8a`, `armeabi-v7a`, `x86_64`) desde `rust-core/`:
   ```bash
   cargo build --release --target aarch64-linux-android
   cargo build --release --target armv7-linux-androideabi
   cargo build --release --target x86_64-linux-android
   ```
2. Copiar los `.so` a `app/src/main/jniLibs/<abi>/libproc_guard.so`.
3. Generar el APK:
   ```bash
   ./gradlew assembleDebug
   ```
