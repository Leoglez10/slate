# Instalación

## Lo más fácil: desde el teléfono, sin cable

1. Abra [este enlace de descarga](https://github.com/Leoglez10/slate/releases/latest/download/sencillo-launcher.apk) en el teléfono.
2. Abra el archivo descargado. Si Android lo pide, permita **instalar aplicaciones desconocidas** desde el navegador.
3. Toque **Instalar**. Play Protect puede avisar que no conoce la aplicación, porque no viene de Play Store.
4. Quite el permiso de instalar aplicaciones desconocidas y siga en [Usar Sencillo como inicio](#4-usar-sencillo-como-inicio).

Las versiones nuevas se instalan encima, desde el mismo enlace, sin perder los favoritos.

Los pasos 1 a 3 siguientes son para instalar con un cable o compilar su propia versión.

## 1. Obtener el APK

**Para probar:** descargue `sencillo-launcher-debug` desde la última ejecución correcta de [GitHub Actions](https://github.com/Leoglez10/slate/actions/workflows/ci.yml) y descomprímalo. Hay que iniciar sesión en GitHub.

**Para el uso diario:** compile una versión firmada con su propia clave. Pesa unos 3 MB en lugar de 32 MB y se puede actualizar sin perder los favoritos. El APK del enlace de descarga ya viene firmado; solo necesita compilar si quiere usar su propia clave. Cada APK de GitHub Actions lleva una firma distinta, así que uno no puede actualizar a otro sin desinstalar.

```bash
keytool -genkeypair -v -keystore sencillo.jks -alias sencillo -keyalg RSA -keysize 4096 -validity 10000
```

Cree `keystore.properties` en la raíz del proyecto. Git ignora este archivo y la clave.

```properties
storeFile=sencillo.jks
storePassword=SU_CONTRASEÑA
keyAlias=sencillo
keyPassword=SU_CONTRASEÑA
```

```bash
./gradlew assembleRelease   # app/build/outputs/apk/release/app-release.apk
```

Guarde una copia de `sencillo.jks` y de su contraseña. Sin ellas no podrá actualizar la aplicación instalada.

## 2. Activar la depuración USB

1. En el teléfono, abra **Ajustes → Acerca del teléfono** y toque siete veces **Número de compilación**.
2. Abra **Ajustes → Sistema → Opciones para desarrolladores** y active **Depuración por USB**.
3. Conecte el cable y acepte el mensaje que aparece en el teléfono.

Los nombres pueden variar un poco según la versión.

## 3. Instalar

```bash
adb devices
```

El teléfono debe aparecer como `device`. Si dice `unauthorized`, acepte el mensaje en la pantalla. Si aparece más de un equipo, indique cuál con `-s`:

```bash
adb -s NUMERO_DE_SERIE install -r app-release.apk
```

## 4. Usar Sencillo como inicio

En el teléfono: **Más opciones → Ajustes para familiares → Usar Sencillo como inicio**.

También funciona desde Android, en **Ajustes → Aplicaciones → Aplicaciones predeterminadas → Aplicación de inicio**.

Active también los tres botones de Android, en **Ajustes → Pantalla → Modo de navegación** o buscando «navegación» en los ajustes. Con los gestos, volver desde WhatsApp o la cámara exige deslizar desde el borde.

Si oculta «Más opciones», el botón del inicio pasa a llamarse **Ajustes**.

Antes de entregar el teléfono:

- [ ] Abra WhatsApp y vuelva con el botón de inicio.
- [ ] Haga una llamada a cada favorito.
- [ ] Reciba una llamada con la pantalla encendida y otra con la pantalla apagada.
- [ ] Reinicie el teléfono y compruebe que abre en Sencillo.
- [ ] Desactive la **Depuración por USB**.

## 5. Volver al inicio original

Cualquiera de estas opciones sirve. Ninguna necesita el PIN.

- En Sencillo: **Más opciones → Ajustes para familiares → Olvidé el PIN → Cambiar la aplicación de inicio**. Si desactivó el PIN, **Cambiar la aplicación de inicio** está directamente en los ajustes.
- En Android: **Ajustes → Aplicaciones → Aplicaciones predeterminadas → Aplicación de inicio**.
- Con ADB, desinstalando Sencillo. Se pierden los favoritos y Android vuelve a su inicio original:

  ```bash
  adb uninstall io.github.leoglez10.sencillo
  ```

No desinstale el inicio original ni otras aplicaciones del sistema: son las que permiten recuperar el teléfono.

## Probar el APK en Appetize

[Appetize](https://appetize.io/upload) ejecuta el APK en un emulador dentro del navegador. Necesita una cuenta, y el plan gratuito tiene límites de uso.

1. Descargue el APK de GitHub Actions y descomprímalo.
2. Súbalo en <https://appetize.io/upload> y elija la plataforma Android.
3. Abra el enlace que recibe y elija Android 15 si está disponible.

Use solo nombres y números inventados: el emulador es un equipo ajeno. Appetize no sirve para comprobar llamadas reales, emergencias ni el inicio predeterminado.

## Problemas frecuentes

| Problema | Solución |
|---|---|
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | El APK tiene otra firma. Hay que desinstalar la versión anterior, y se pierden los favoritos |
| `more than one device/emulator` | Indique el equipo con `adb -s NUMERO_DE_SERIE` |
| Al llamar se abre el marcador en vez de llamar | Falta el permiso: **Ajustes para familiares → Permitir llamar con un toque**. Con números de emergencia es lo normal |
| WhatsApp no aparece en «Más opciones» | No está instalada. Aparece sola al instalarla, salvo que ya haya elegido las aplicaciones a mano |
