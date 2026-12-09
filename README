# 🎙️ transcribere

![Plataforma](https://img.shields.io/badge/Plataforma-Android%208.0%2B-3DDC84?logo=android&logoColor=white)
![Lenguaje](https://img.shields.io/badge/Kotlin-100%25-7F52FF?logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white)
[![Release](https://img.shields.io/github/v/release/Sam5020-x/mi-app?label=Release)

---

## 📖 ¿Qué es transcribere?

transcribere es una aplicación móvil nativa para Android diseñada para **grabar audio y transcribirlo a texto en tiempo real**. 

Permite capturar notas de voz, clases, entrevistas o ideas habladas mientras visualizas la conversión a texto al instante, ofreciendo además opciones directas para almacenar o compartir tanto la grabación como la transcripción desde el teléfono.

---

## 💡 ¿Por qué se hizo esta idea y no otra?

Durante la planeación del proyecto se evaluaron distintas alternativas, eligiéndose esta aplicación por tres criterios prácticos:

* **Viabilidad en tiempos acotados:** Ante un plazo de desarrollo limitado, se descartaron propuestas de alta complejidad estructural para priorizar una solución concreta que pudiera diseñarse, implementarse y probarse de forma completa y estable.
* **Utilidad inmediata:** Convertir voz en texto en tiempo real resuelve una necesidad cotidiana sin requerir configuraciones previas ni curvas de aprendizaje para el usuario.
* **Enfoque ligero y funcional:** Al concentrar el desarrollo en un flujo claro —grabar, transcribir, guardar y compartir—, se logra una experiencia rápida y directa.

---

## ⚙️ ¿Cómo funciona?

El uso de la aplicación sigue un flujo sencillo de tres pasos:

1. **Inicio de grabación:** En la pantalla principal, el usuario presiona el **botón rojo** para comenzar a capturar audio de inmediato.
2. **Navegación entre Audio y Transcripción:** Una vez iniciada la sesión, la interfaz permite desplazarse entre dos vistas:
   * **Audio:** Control y seguimiento de la grabación en curso.
   * **Transcripción:** Visualización en tiempo real del texto generado a partir de lo que se va hablando.
3. **Guardado y exportación:** Al finalizar, el usuario puede guardar tanto el archivo de audio como el texto transcrito en la memoria del teléfono, o compartir cualquiera de los dos directamente con otras aplicaciones (mensajería, correo, notas, etc.).

---

## 🛠️ Stack Tecnológico

* **Lenguaje:** Kotlin (100%)
* **Interfaz de Usuario (UI):** Jetpack Compose con Material Design
* **Entorno de Desarrollo (IDE):** Android Studio 26.1.3 (Quail 3)
* **Sistema de Construcción:** Gradle 9.5.0 (Wrapper) & Android Gradle Plugin (AGP) 9.3.3
* **Entorno de Ejecución (JVM / JDK):** Java 25
* **Compatibilidad de SDK:** Min SDK 26 (Android 8.0 Oreo) — Target SDK 37 (Android 17.0)
* **Control de Versiones y CI/CD:** Git, GitHub y GitHub Actions (generación automática de Releases y APKs)

---

## 📋 Prerrequisitos

### Para usuarios (Instalación y uso)
* Dispositivo móvil con **Android 8.0 (API 26) o superior**.
* 18 MB de espacio de almacenamiento disponible.
* **Conexión a internet activa**, necesaria para procesar el reconocimiento de voz y mostrar la transcripción en tiempo real.
* Permiso de acceso al micrófono y habilitación de **"Instalar aplicaciones de orígenes desconocidos"** en los ajustes de Android.

### Para desarrolladores (Código fuente)
* **Android Studio 26.1.3 (Quail 3)** o superior.
* **JDK 25** instalado y configurado como *Gradle JVM*.
* **Android SDK API 37** descargado desde el *SDK Manager*.
* **Git** instalado para clonar el repositorio.

---

## 📲 Cómo instalarla

> **Nota sobre plataformas:** Esta aplicación está desarrollada de forma nativa exclusivamente para **Android**. No es compatible con iOS (iPhone/iPad), Windows ni macOS de forma nativa.

### Instalación directa en Android (Recomendado)

1. Descarga la última versión estable del archivo APK desde el enlace directo de Releases:
   👉 [https://github.com/Sam5020-x/transcribere/releases/latest/download/transcribere.apk]

(https://github.com/Sam5020-x/transcribere/releases/latest/download/transcribere.apk)
2. Abre el archivo `.apk` desde la barra de notificaciones o desde la app **Archivos / Descargas** de tu teléfono.
3. Si Android solicita permiso para instalar apps desde tu navegador o gestor de archivos, pulsa **Configuración** y activa **Confiar en esta fuente**.
4. Pulsa **Instalar** y espera a que finalice el proceso.

---

## 💻 Cómo desarrollar la app (Entorno local)

Si deseas modificar el código fuente o agregar nuevas funcionalidades en tu computadora:

1. **Clona el repositorio:**
   ```bash
   git clone https://github.com/Sam5020-x/transcribere.git
  
   ```
2. **Abre el proyecto en Android Studio:**
   * Inicia **Android Studio 26.1.3 (Quail 3)** y selecciona **Open**.
   * Selecciona la carpeta raíz del proyecto clonado y pulsa **OK**.
3. **Verifica el entorno de Gradle y JDK:**
   * Abre **Settings → Build, Execution, Deployment → Build Tools → Gradle** y confirma que **Gradle JVM** esté configurado en la versión **25**.
   * Espera a que **Gradle Wrapper (9.5.0)** descargue las dependencias automáticamente (si no inicia solo, haz clic en **File → Sync Project with Gradle Files**).
4. **Ejecuta la aplicación:**
   * Conecta un dispositivo Android físico (Android 8.0 o superior) con *Depuración USB* activada o inicia un emulador (AVD) con acceso a micrófono e internet.
   * Pulsa el botón **Run `app`** (triángulo verde en la barra superior) o presiona `Shift + F10`.

---

## 📦 Cómo compilarla (Generar el APK)

Puedes compilar el instalador `.apk` de tres maneras:

### Opción 1: Desde Android Studio (Interfaz gráfica)
1. En el menú superior, ve a **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
2. Al finalizar la compilación, haz clic en **`locate`** en la notificación inferior derecha para abrir la carpeta del archivo generado:
   ```text
   app/build/outputs/apk/debug/app-debug.apk
   ```

### Opción 2: Desde la terminal con Gradle Wrapper
Abre la terminal en la raíz del proyecto y ejecuta:
* **Linux / macOS:**
  ```bash
  ./gradlew assembleDebug
  ```
* **Windows (PowerShell / CMD):**
  ```bat
  gradlew.bat assembleDebug
  ```
El archivo resultante quedará guardado en `app/build/outputs/apk/debug/app-debug.apk`.

### Opción 3: Compilación automática en GitHub (CI/CD)
Cada vez que se realiza un `push` o `merge` hacia la rama `main`, el flujo de **GitHub Actions** (`.github/workflows/release.yml`) compila automáticamente el proyecto, estandariza el nombre del binario y publica un nuevo **Release** listo para descargar.
