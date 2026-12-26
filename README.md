# Sencillo Launcher

Un inicio de Android para adultos mayores que nunca aprendieron a usar un teléfono inteligente. Convierte el teléfono en un aparato para llamar, con unas pocas aplicaciones opcionales.

[![CI](https://github.com/Leoglez10/slate/actions/workflows/ci.yml/badge.svg)](https://github.com/Leoglez10/slate/actions/workflows/ci.yml)
[![Licencia: MIT](https://img.shields.io/badge/licencia-MIT-1b7a2f)](LICENSE)

<p align="center">
  <img src="docs/images/inicio.png" width="23%" alt="Pantalla de inicio con hora, fecha, batería y un botón verde LLAMAR">
  <img src="docs/images/llamar.png" width="23%" alt="Lista de contactos favoritos con botones grandes">
  <img src="docs/images/confirmar.png" width="23%" alt="Pregunta antes de llamar, con SÍ, LLAMAR y NO, VOLVER">
  <img src="docs/images/mas-opciones.png" width="23%" alt="Pantalla Más opciones con cámara y fotos">
</p>

> **Estado:** primera versión, probada en un emulador con Android 15. Todavía falta probarla en un Motorola Moto G06 físico: consulte [las pruebas pendientes](docs/PRUEBAS.md#pendiente-en-el-motorola-moto-g06).

## Qué hace

**Para quien usa el teléfono**

- Hora, fecha y batería en grande, y un botón verde **LLAMAR** que ocupa la mayor parte de la pantalla.
- Contactos favoritos con fotografía, un marcador de teclas grandes y las llamadas recientes.
- **Más opciones**: solo las aplicaciones que la familia autorizó.
- Un botón para volver al inicio en cada pantalla de Sencillo, sin deslizar. Para volver desde WhatsApp u otra aplicación se usa el botón de inicio de Android: conviene [activar los tres botones](docs/INSTALACION.md#4-usar-sencillo-como-inicio).
- Un segundo toque involuntario no presiona la pantalla siguiente.

**Para el familiar que lo configura** (con la autorización del dueño del teléfono)

- Contactos favoritos, aplicaciones visibles y pantalla «Más opciones».
- Tamaño de los textos, colores y alto contraste.
- Preguntar antes de llamar, vibrar al tocar y bloquear los cambios con un PIN.
- Restaurar la configuración original y abrir los ajustes de Android.

## Probarlo sin instalar nada

Abra la [demo interactiva](https://leoglez10.github.io/slate/). Es una simulación visual con contactos ficticios: no hace llamadas. Su PIN es `1234`.

Para modificarla, edite [`web-preview/`](web-preview) y ábrala en su equipo:

```bash
npx http-server web-preview
```

Para probar la aplicación real desde el navegador, consulte [Appetize](docs/INSTALACION.md#probar-el-apk-en-appetize).

## Instalarlo

Necesita Android 10 o posterior. Desde el teléfono, [descargue el APK](https://github.com/Leoglez10/slate/releases/latest/download/sencillo-launcher.apk) y ábralo; no hace falta un cable. La [guía de instalación](docs/INSTALACION.md) explica cómo obtener el APK, instalarlo con ADB, usarlo como inicio y volver al original.

Después de instalarlo:

1. Toque **Más opciones** y luego **Ajustes para familiares**.
2. Cree un PIN de 4 números.
3. Toque **Usar Sencillo como inicio** y **Permitir llamar con un toque**.
4. Agregue los contactos favoritos.

## Lo que conviene saber

- **Emergencias:** Android no deja que una aplicación llame directamente al 911. Sencillo abre el marcador del teléfono con el número escrito, y hay que tocar el botón verde una vez más.
- **Llamadas entrantes:** las muestra la aplicación Teléfono de Android. Con la pantalla encendida pueden aparecer como un aviso en la parte superior, no a pantalla completa.
- **Si olvida el PIN:** toque **Olvidé el PIN**. Desde ahí puede elegir otro inicio o borrar los datos de Sencillo. El PIN evita cambios accidentales, no bloquea al dueño.
- **Bloqueo de pantalla:** Sencillo no lo modifica. Se configura en los ajustes de Android.

## Privacidad

Sencillo no usa internet: ni siquiera pide el permiso. Los favoritos, sus fotografías y los ajustes se guardan solo dentro de la aplicación, no se copian a la nube y se pierden al desinstalarla.

| Permiso | Para qué |
|---|---|
| Hacer llamadas | Llamar con un toque. Es opcional: sin él, la llamada se termina en la aplicación Teléfono |
| Vibrar | Respuesta al tocar. Se puede desactivar |

No pide acceso a los contactos, al registro de llamadas ni a las fotografías. El selector de Android entrega únicamente lo que usted elige.

## Desarrollo

Kotlin, Jetpack Compose, Material 3 y DataStore, sin dependencias fuera de AndroidX. Necesita JDK 17 o posterior y el Android SDK 36.1; Gradle descarga el JDK 21 con el que compila.

```bash
./gradlew assembleDebug              # APK en app/build/outputs/apk/debug/
./gradlew lintDebug testDebugUnitTest
./gradlew connectedDebugAndroidTest  # necesita un emulador o un teléfono
```

`connectedDebugAndroidTest` se ejecuta en **todos** los dispositivos conectados y desinstala la aplicación al terminar, con sus favoritos. Elija uno con `ANDROID_SERIAL`.

```text
app/src/main/java/io/github/leoglez10/sencillo/
├── MainActivity.kt      pantalla actual, navegación y regreso al inicio
├── data/
│   ├── Settings.kt      configuración guardada con DataStore
│   ├── Calls.kt         llamadas, emergencias y recientes
│   ├── Pin.kt           PIN guardado como resumen con sal
│   ├── PhotoStore.kt    fotografías de los favoritos
│   ├── DefaultApps.kt   WhatsApp, cámara y galería iniciales
│   ├── PhoneStatus.kt   hora, fecha y batería
│   └── App*, Label*, Launcher*, Package*   heredados de Slate
└── ui/                  una pantalla o grupo de pantallas por archivo
```

Los textos están en `app/src/main/res/values/strings.xml`. GitHub Actions revisa y compila cada cambio, y publica el APK de depuración como artefacto. Para colaborar, consulte [CONTRIBUTING.md](CONTRIBUTING.md).

## Créditos

Sencillo Launcher es una bifurcación de [Slate](https://github.com/braniik/slate), de [braniik](https://github.com/braniik) (Branislav Matula). Conserva su historial y su licencia, y reutiliza la carga de aplicaciones, la caché de nombres, la detección de cambios de paquetes y la gestión del inicio predeterminado. Las pantallas, la configuración, las llamadas y la demo web son nuevas.

Distribuido con la [licencia MIT](LICENSE).
