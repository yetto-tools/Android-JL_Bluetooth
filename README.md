[tag download]:https://github.com/Jieli-Tech/Android-JL_Bluetooth/tags
[tag_badgen]:https://img.shields.io/github/v/tag/Jieli-Tech/Android-JL_Bluetooth?style=plastic&logo=android&labelColor=ffffff&color=informational&label=Tag&logoColor=blue

# Android-JL_Bluetooth  [![tag][tag_badgen]][tag download]

<div align="center">

**SDK de Jieli Home (Android): plataforma de desarrollo para el control Bluetooth de productos de altavoces y auriculares de Jieli**

[中文](./README_zh.md) · [English](./README_en.md) · [Español](./README.md) · [Centro de documentación](https://doc.zh-jieli.com/Apps/Android/jielihome/en-us/master/index.html) · [Historial de versiones del SDK](#8-historial-de-versiones) · [Reportar un problema](https://github.com/Jieli-Tech/Android-JL_Bluetooth/issues)

</div>

---

## 📋 Índice

- [1. Descripción general](#1-descripción-general)
- [2. Entorno de ejecución](#2-entorno-de-ejecución)
- [3. Inicio rápido](#3-inicio-rápido)
- [4. Estructura del proyecto](#4-estructura-del-proyecto)
- [5. Configuración](#5-configuración)
- [6. Consejos de depuración](#6-consejos-de-depuración)
- [7. Comunidad y soporte](#7-comunidad-y-soporte)
- [8. Historial de versiones](#8-historial-de-versiones)
- [9. Licencia](#9-licencia)

---



## 1. Descripción general

`Android-JL_Bluetooth` es la plataforma de desarrollo para el control Bluetooth de productos de altavoces y auriculares de **Zhuhai Jieli Technology Co., Ltd. (珠海市杰理科技股份有限公司)**. Este SDK se basa en el protocolo <strong style="color:red">RCSP (Remote Control System Protocol, protocolo de sistema de control remoto)</strong>, ofrece funciones completas de control Bluetooth y numerosos ejemplos de aplicación, y admite los siguientes escenarios:

| Tipo de aplicación | Productos típicos |
|---------|---------|
| **Productos de altavoz** | Altavoces inteligentes, altavoces Bluetooth, altavoces portátiles, altavoces Auracast |
| **Productos de auriculares** | Auriculares TWS, auriculares de diadema, auriculares de cuello, carcasas de carga con pantalla a color, auriculares traductores |
| **Dispositivos de audio** | Receptores de audio Bluetooth, decodificadores de audio, tarjetas de sonido, grabadoras de voz |

**El SDK de Jieli Home** ofrece una amplia gama de interfaces de funciones:

| Función | Descripción |
| -------------- | -------------------------------------------------------- |
| **Control de música** | Control de reproducción de música desde el teléfono y desde el dispositivo, visualización de información ID3 |
| **Ajustes del dispositivo** | Ajuste de volumen, consulta de estado, reinicio del dispositivo, etc. |
| **Exploración de archivos** | Ver la lista de archivos de música de tarjetas SD, memorias USB y otros almacenamientos |
| **Gestión de alarmas** | Crear, eliminar, modificar y consultar alarmas; configurar el tono de la alarma |
| **Control FM** | Función de radio FM y función de transmisión FM |
| **Control de luces** | Control del parpadeo, la frecuencia, el color (RGB) y los modos de las luces, para efectos llamativos |
| **Ajuste de sonido** | Ajuste del ecualizador para lograr fácilmente una gran calidad de audio; reverberación y ajuste de graves y agudos |
| **Ajuste de botones** | Configuración de las funciones de los botones de los auriculares, para ampliar sus prestaciones |
| **Búsqueda de dispositivos** | Buscar un dispositivo o buscar el teléfono |
| **Ajuste de ANC** | Configuración del modo de procesamiento de ruido: modo normal, cancelación activa de ruido, modo de transparencia, etc. |
| **Control de la carcasa con pantalla** | Ajuste de brillo, actualización del fondo de pantalla, actualización del protector de pantalla, etc. |
| **Traducción con IA** | Traducción de grabaciones, traducción cara a cara, traducción de audio y vídeo, traducción de llamadas, etc. |
| **Comandos personalizados** | Admite funciones de extensión para el cliente |

---



## 2. Entorno de ejecución

| Categoría | Requisito | Notas |
|------|------------|-----------|
| **Sistema operativo** | Android 5.1 o superior | Admite BLE |
| **Hardware** | SDK compatible con RCSP | AC701N, AC707N, AC697N, AC696N, AC695N, etc. |
| **Plataforma de desarrollo** | Android Studio | Se recomienda la versión más reciente |
| **Lenguajes** | Java/Kotlin | Ofrece soporte completo de API |

---

## 3. Inicio rápido

### 3.1 Clonar el repositorio

```bash
git clone https://github.com/Jieli-Tech/Android-JL_Bluetooth.git
cd Android-JL_Bluetooth
```

### 3.2 Importar el proyecto a Android Studio

1. Abra Android Studio
2. Seleccione «Open an existing project» (Abrir un proyecto existente)
3. Vaya al directorio `code/` descomprimido
4. Abra el proyecto `PiHome_V1.13.0_SDK_V4.2.0`

### 3.3 Añadir las bibliotecas de dependencias

- **jl_bluetooth_rcsp_Vxxx-release.aar**: control Bluetooth y procesamiento del protocolo RCSP
- **jldecryption_Vxxx-release.aar**: cifrado

**PS: xxx es el número de versión.**

Copie los archivos AAR del directorio `libs/` al directorio `libs` del proyecto y añada la dependencia en `build.gradle`:

```gradle
dependencies {
    // 1. Place the AAR files above in the lib folder of the corresponding module
    // 2. Add the following to the module's build.gradle
    implementation fileTree(include: ['*.aar'], dir: 'libs')

    implementation 'com.google.code.gson:gson:2.13.1'
}
```

### 3.4 Configuración de permisos

Al integrar el SDK, solicite los siguientes permisos en `AndroidManifest.xml`:

```xml
<!-- Bluetooth permissions -->
<uses-permission android:name="android.permission.BLUETOOTH"/>
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN"/>

<!-- Required by newer Android versions -->
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />

<!-- Location permissions: the official requirement is that Bluetooth or network development needs location information -->
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION"/>
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
```

### 3.5 Ejecutar la aplicación de ejemplo

Consulte los APK de prueba del directorio `apk/` para conocer las funciones del SDK y su forma de uso.

---

## 4. Estructura del proyecto

```
Android-JL_Bluetooth/
├── apk/                                     # Carpeta de APK de prueba
│   ├── btsmart-V1.13.0-202601231637-113126-debug.apk    # Versión de prueba de Jieli Home
│   ├── UpdateContent.txt                                # Notas de la versión
│   └── 杰理之家导出打印日志说明.pdf                          # Guía para exportar los registros de impresión de la app Jieli Home
├── code/                                    # Carpeta de código fuente de referencia
│   ├── PiHome_V1.13.0_SDK_V4.2.0                        # Código fuente del proyecto Jieli Home
│   └── 杰理音频编解码库开发资料_V2.1.0_Android               # Documentación de desarrollo de la biblioteca de códecs de audio de Jieli (OPUS)
├── doc/                                     # Carpeta de documentación de desarrollo
│   ├── JieLi_Home_SDK_V4.2.0_html_zh                    # Documentación del SDK de Jieli Home (versión en chino)
│   ├── JieLi_Home_SDK_V4.2.0_html_en                    # Documentación del SDK de Jieli Home (versión en inglés)
│   ├── 杰理开放平台接入说明文档.pdf                          # Documentación para conectarse al servidor de Jieli Home
│   ├── 杰理之家APP用户手册V1.2.pdf                         # Manual de usuario de la app Jieli Home
│   ├── 杰理OTA(Android)在线开发文档                        # Documentación de desarrollo de la biblioteca OTA
│   ├── 杰理之家SDK(Android)开发文档                        # Documentación del SDK de Jieli Home (versión en línea)
│   ├── 杰理音频编码库开发说明.pdf                           # Documentación del códec OPUS de Jieli
│   └── JLA_V2编解码库开发说明.pdf                          # Documentación del códec JLA_V2 de Jieli
├── libs/                                    # Carpeta de bibliotecas principales
│   ├── jl_bt_ota_V1.10.0_10931-release.aar              # OTA de Jieli
│   ├── jl_bluetooth_rcsp_V4.0.0_40015-release.aar       # SDK de Jieli Home
│   ├── jldecryption_v0.4-release.aar                    # Cifrado y descifrado
│   ├── BmpConvert_V1.6.0_10604-release.aar              # Conversión de imágenes estáticas (png, jpeg, bmp, etc.)
│   ├── GifConvert_V1.3.0_42-release.aar                 # Conversión de GIF (imágenes animadas)
│   ├── jl_eq_V1.1.0_10101-release.aar                   # Biblioteca de algoritmos de curvas del ecualizador de Jieli
│   ├── jl_audio_decode_V2.1.0_20012-release.aar         # Biblioteca de códec OPUS de Jieli
│   └── jl_audio_v2_V1.0.0_9-release.aar                 # Biblioteca de códec JLA_V2 de Jieli
├── 杰理之家SDK(Android)发布记录.pdf            # Registro de versiones del SDK
└── ReadMe.txt                               # Archivo de descripción
```

---

## 5. Configuración

### 5.1 Configuración del SDK

```java
BluetoothOption bluetoothOption = BluetoothOption.createDefaultOption(); // Create the default configuration
bluetoothOption.setPriority(BluetoothOption.PREFER_BLE) // Communication method; supports BLE and SPP
           .setUseMultiDevice(true) // Whether to support multi-device management
           .setTimeoutMs(2000) // Command timeout, default 2000 ms
           .setMtu(509) // Adjust the Bluetooth MTU
           .setUseDeviceAuth(true); // Whether to enable device authentication; confirm with the firmware engineer
    /**
     * Device scan strategies
     *  - BluetoothConstant#NONE_FILTER : do not filter devices
     *  - BluetoothConstant#ALL_FILTER : use all filter rules
     *  - BluetoothConstant#FLAG_FILTER : use only the flag filter rule (speakers)
     *  - BluetoothConstant#HASH_FILTER : use only the encrypted-hash filter rule (earphones, speakers, etc.)
     */
    //bluetoothOption.setBleScanStrategy(BluetoothConstant.ALL_FILTER);

    // Change the BLE communication UUIDs
    //bluetoothOption.setBleUUID(serviceUUID, writeCharacteristicUUID, notificationCharacteristicUUID);

    // Change the SPP communication UUID
    //bluetoothOption.setSppUUID(uuid);

// Configuration parameters
RCSPController.init(context, bluetoothOption);
//JL_BluetoothManager.getInstance(context).configure(bluetoothOption);
```

### 5.2 BluetoothOption

Configuración Bluetooth de la biblioteca del SDK.

| Campo | Descripción | Notas |
| --------------------- | ---------------------- | ------------------------------------------------------------ |
| **priority** | Método de comunicación | BluetoothOption.PREFER_BLE: método BLE, valor predeterminado<br />BluetoothOption.PREFER_SPP: método SPP |
| **reconnect** | Si es necesario volver a conectar | Vuelve a conectar el dispositivo tras una desconexión anómala. Valor predeterminado: true |
| **timeoutMs** | Tiempo de espera de comandos | BluetoothConstant.DEFAULT_SEND_CMD_TIMEOUT: 2000 ms |
| **enterLowPowerMode** | Si entrar en modo de bajo consumo | Modo de bajo consumo: solo mantiene el canal de comunicación. Valor predeterminado: false |
| **isUseMultiDevice** | Si usar la gestión multidispositivo | Gestión multidispositivo: mantiene varios canales de comunicación a la vez. Valor predeterminado: false |
| **isUseDeviceAuth** | Si habilitar la autenticación del dispositivo | Autenticación del dispositivo: los dispositivos verifican mutuamente su identidad. Valor predeterminado: true. Nota: acordar con el ingeniero de firmware |
| **isMandatoryUseBLE** | Si forzar el uso de BLE | Fuerza la conexión BLE. Valor predeterminado: false |
| **isSkipNoNameDev** | Si omitir dispositivos sin nombre | Valor predeterminado: true |
| **isSupportCTKD** | Si admite la función de conexión con un toque | Si está habilitada, el emparejamiento de dispositivos de modo dual usa obligatoriamente el emparejamiento Bluetooth clásico |
| **scanFilterData** | Identificador de filtrado de dispositivos | Valor de característica que identifica al dispositivo objetivo, para filtrar dispositivos. Valor predeterminado: null |
| **bleScanStrategy** | Estrategia de búsqueda de dispositivos | BluetoothConstant#NONE_FILTER: sin reglas de filtrado<br />BluetoothConstant#ALL_FILTER: todas las reglas de filtrado, valor predeterminado<br />BluetoothConstant#FLAG_FILTER: solo reglas de filtrado por identificador<br />BluetoothConstant#HASH_FILTER: solo reglas de filtrado por hash cifrado |
| **bleScanMode** | Modo de escaneo BLE | ScanSettings#SCAN_MODE_LOW_POWER: bajo consumo<br />ScanSettings#SCAN_MODE_BALANCED: equilibrado, valor predeterminado<br />ScanSettings#SCAN_MODE_LOW_LATENCY: baja latencia<br />(alto consumo, solo válido en primer plano). Se recomienda que las aplicaciones en primer plano usen el modo de baja latencia |
| **mtu** | MTU de comunicación BLE | Rango: [20, 514]. Valor predeterminado: 20 |
| **isUseBleBondWay** | Si usar el cifrado BLE | Valor predeterminado: false |
| **bleUUIDMap** | Conjunto de UUID de comunicación BLE | BluetoothConstant#KEY_BLE_SERVICE_UUID: UUID de servicio<br />BluetoothConstant#KEY_BLE_WRITE_CHARACTERISTIC_UUID: UUID de la característica de escritura<br />BluetoothConstant#KEY_BLE_NOTIFICATION_CHARACTERISTIC_UUID: UUID de la característica de notificación |
| **sppUUID** | UUID de comunicación SPP | BluetoothConstant.UUID_SPP |
| **cmdSnGenerator** | Generador de números de serie de comandos | Unifica los números de serie de comandos entre varias bibliotecas RCSP de Jieli |

---

## 6. Consejos de depuración

- **Salida de registros**: el SDK ofrece registros detallados, en los que puede consultar el estado de la conexión Bluetooth y el intercambio de datos
- **Depuración del dispositivo**: use **Logcat** de **Android Studio** para ver los registros en tiempo real
- **Solución de problemas**:
  - **SDK:** consulte la [Guía de depuración del SDK](https://doc.zh-jieli.com/Apps/Android/jielihome/en-us/master/other/debug.html)
  - **App Jieli Home:** consulte la [Guía para exportar los registros de impresión de la app Jieli Home](./apk/杰理之家导出打印日志说明.pdf)

---

## 7. Comunidad y soporte

### 7.1 Comunicación técnica

| Plataforma | Contacto | Estado |
|------|----------|------|
| **Sitio web oficial** | [Jieli Technology](https://www.zh-jieli.com/) | ✅ Activo |
| **GitHub Issues** | [Reportar problemas](https://github.com/Jieli-Tech/Android-JL_Bluetooth/issues) | ✅ Activo |

### 7.2 Recursos

| Recurso | Enlace |
|------|------|
| 📖 **Centro de documentación en línea** | [Documentación de desarrollo del SDK de Jieli Home](https://doc.zh-jieli.com/Apps/Android/jielihome/en-us/master/index.html) |
| 📄 **Hojas de datos** | [Documentación de desarrollo](./doc/) |
| 📚 **Historial de versiones** | [Historial de versiones](#8-historial-de-versiones) |
| 🐛 **Reportar problemas** | [GitHub Issues](https://github.com/Jieli-Tech/Android-JL_Bluetooth/issues) |

---

## 8. Historial de versiones

| Versión | Fecha | Cambios |
|------|------|----------|
| 4.2.0 | 2026/01/21 | 1. Nuevas funciones<br />1.1 Se añade la coexistencia de LE Audio y RCSP<br />1.2 Se añade la función de traducción con IA<br />1.3 Se añade Auracast Broadcast<br />1.4 Se añade compatibilidad con la conexión Gatt Over BR/EDR<br />2. Funciones optimizadas<br />2.1 Se añade la compatibilidad con Android 15<br />3. Problemas corregidos<br />3.1 Se modifican los recursos locales de la carcasa con pantalla<br />3.2 Se corrigen problemas conocidos |
| 4.1.0 | 2025/07/18 | 1. Se añade compatibilidad con las carcasas con pantalla 701N y 707N<br/>1.1 Se añade el control del brillo de pantalla<br/>1.2 Se añade el control del protector de pantalla<br/>1.3 Se añade la sincronización del clima<br/>1.4 Se añade la sincronización de mensajes |
| 4.0.0 | 2025/04/15 | 1. Se separan la implementación Bluetooth y la implementación de las funciones RCSP<br/>2. Se optimiza la salida de registros del SDK<br/>3. Se optimiza la función de exploración de archivos<br/>4. Se añade compatibilidad con Android 14 |
| 3.2.0 | 2023/11/23 | 1. Se añaden la función y la interfaz de un auricular TWS que conecta dos dispositivos a la vez (función «uno a dos»)<br />2. Se corrigen problemas conocidos |
| 3.0.8 | 2022/08/12 | 1. Se añade la función de ajuste auditivo (fitting) para auriculares de asistencia auditiva |
| 3.0.7 | 2022/07/20 | 1. Se añade la interfaz de usuario para auriculares de cuello |
| 2.9.1 | 2021/08/25 | 1. Se corrigen problemas de compatibilidad con teléfonos |
| 2.9.0 | 2021/05/18 | 1. Se añade el modo snooze de alarmas para el SDK de altavoces<br>2. Se añade la función de ajuste de cancelación activa de ruido (ANC) para el SDK de auriculares |

---

## 9. Licencia

Este proyecto se distribuye bajo la licencia de código abierto [Apache License 2.0](./LICENSE).

```
Copyright 2024 珠海市杰理科技股份有限公司

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

<div align="center">
**© 2024 珠海市杰理科技股份有限公司 | Distribuido bajo la licencia Apache 2.0**
</div>
