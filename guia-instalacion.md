# Guia de instalacion — Stack de automatizacion TestNG

> **Stack:** Java 21 · Gradle (Kotlin DSL) · IntelliJ IDEA · Selenium 4 · Appium 2 · TestNG 7 · Allure · Spotless

---

## Resumen del entorno

| # | Herramienta | Para que sirve | Tipo |
|---|---|---|---|
| 1 | Java JDK 21 | Lenguaje base | Sistema |
| 2 | Gradle 8.x | Build tool, descarga dependencias y ejecuta tests | Sistema |
| 3 | IntelliJ IDEA Community | Editor de codigo | Sistema |
| 4 | Node.js LTS | Prerrequisito de Appium 2 | Sistema |
| 5 | Android Studio + SDK | Emulador y herramientas ADB | Sistema |
| 6 | Appium 2 + UIAutomator2 | Controla el APK Android | Sistema |
| 7 | TestNG + Selenium + Appium Java Client | Frameworks de testing | build.gradle.kts |
| 8 | Allure + Spotless | Reportes y formateo de codigo | build.gradle.kts |

> Los items **7 y 8** no se instalan manualmente — Gradle los descarga automaticamente al sincronizar el proyecto.

---

## Paso 1 — Java JDK 21 o superior

Verificar con:

```cmd
java -version
```

Salida esperada:
```
java version "21.0.x" ...
```

Si no esta instalado: descargar desde [adoptium.net](https://adoptium.net) — elegir **Java 21 LTS**, instalador `.msi`.

### Variable de entorno

| Variable | Valor |
|---|---|
| `JAVA_HOME` | `C:\Program Files\Eclipse Adoptium\jdk-21.0.9.10-hotspot` |

---

## Paso 2 — Gradle 8.x

### Descarga

1. Ir a [gradle.org/releases](https://gradle.org/releases/)
2. Descargar **Binary-only** — ejemplo: `gradle-8.10-bin.zip`
3. Descomprimir en una ruta sin espacios:

```
C:\workspace\gradle-8.10\
```

### Variables de entorno (Windows)

Abrir `Win + R` → `sysdm.cpl` → Opciones avanzadas → Variables de entorno

**Crear nueva variable en "Variables del sistema":**

| Variable | Valor |
|---|---|
| `GRADLE_HOME` | `C:\workspace\gradle-8.10` |

**Editar variable `Path`** — agregar al final:

```
C:\workspace\gradle-8.10\bin
```

### Verificar

Abrir CMD nuevo (importante para tomar las variables):

```cmd
gradle --version
```

Salida esperada:
```
------------------------------------------------------------
Gradle 8.10
------------------------------------------------------------
Build time:   ...
JVM:          21.0.x
```

### Generar el wrapper

Dentro de la carpeta del proyecto ejecutar:

```cmd
gradle wrapper
```

Esto genera `gradlew`, `gradlew.bat` y la carpeta `gradle/wrapper/`. A partir de este momento se usa `gradlew` en vez de `gradle` para que todo el equipo use la misma version.

### Errores comunes

| Error | Solucion |
|---|---|
| `gradle` no se reconoce | El `Path` apunta a la raiz, no a la carpeta `bin` |
| `JAVA_HOME` no definido | Agregar la variable `JAVA_HOME` en Variables del sistema |
| Descarga lenta la primera vez | Normal — crea el cache local en `C:\Users\usuario\.gradle\` |

---

## Paso 3 — IntelliJ IDEA Community

1. Descargar desde [jetbrains.com/idea/download](https://www.jetbrains.com/idea/download)
2. Elegir **Community Edition** (gratis)
3. Instalar con opciones por defecto

### Plugin recomendado — google-java-format

`File → Settings → Plugins` → buscar `google-java-format` → instalar → reiniciar

Activar en `File → Settings → google-java-format → Enable`

Desde ese momento `Ctrl + Alt + L` formatea el archivo con el estilo Google.

### Atajos utiles

| Atajo | Accion |
|---|---|
| `Ctrl + Alt + L` | Formatear archivo actual |
| `Ctrl + Alt + Shift + L` | Formatear todo el proyecto |
| Clic derecho en `@Test` → Run | Ejecutar solo ese test |

---

## Paso 4 — Node.js LTS

Requerido por Appium 2.

1. Descargar desde [nodejs.org](https://nodejs.org) — elegir **LTS**
2. Instalar con opciones por defecto

Verificar:

```cmd
node -v
npm -v
```

---

## Paso 5 — Android Studio + SDK

Requerido para el emulador Android y las herramientas ADB.

1. Descargar desde [developer.android.com/studio](https://developer.android.com/studio)
2. Instalar con opciones por defecto
3. Al abrir por primera vez, completar el **SDK Setup Wizard**

### Variables de entorno adicionales

| Variable | Valor ejemplo |
|---|---|
| `ANDROID_HOME` | `C:\Users\usuario\AppData\Local\Android\Sdk` |

Agregar al `Path`:

```
%ANDROID_HOME%\emulator
%ANDROID_HOME%\platform-tools
%ANDROID_HOME%\tools
%ANDROID_HOME%\tools\bin
```

Verificar ADB:

```cmd
adb version
```

---

## Paso 6 — Appium 2 + UIAutomator2

Instalar Appium globalmente con npm:

```cmd
npm install -g appium
```

Instalar el driver para Android:

```cmd
appium driver install uiautomator2
```

Verificar:

```cmd
appium -v
appium driver list --installed
```

Iniciar el servidor Appium (para correr tests Android):

```cmd
appium
```

---

## Paso 7 — Clonar y sincronizar el proyecto

```cmd
git clone <url-del-repositorio>
cd aut_app_clientes
```

Abrir la carpeta en IntelliJ → aceptar importacion como proyecto Gradle. IntelliJ sincroniza y descarga todas las dependencias automaticamente.

Si se prefiere desde la terminal:

```cmd
gradlew build --dry-run
```

---

## Estructura del proyecto

```
aut-app-clientes/
├── build.gradle.kts              ← dependencias y plugins
├── settings.gradle.kts           ← nombre del proyecto
├── gradle.properties             ← JVM args
├── gradlew / gradlew.bat         ← wrapper (no requiere Gradle global)
├── apps/
│   └── app-clientes.apk
│
└── src/test/
    ├── resources/
    │   ├── config/
    │   │   └── qa.properties     ← config de entorno (appium, device, DB)
    │   └── log4j2.xml
    │
    └── java/com/ngtest/
        ├── core/
        │   ├── config/           ← AppiumConfig, DriverManager, EnvironmentConfig
        │   ├── constants/        ← Perfil, Timeout, enums compartidos
        │   ├── hooks/            ← TestHooks (@Before/@After), ScenarioContext
        │   ├── base/             ← BaseScreen (esperas, gestos, tap)
        │   ├── utils/            ← WaitUtil, AlertUtil, DbUtil
        │   └── screens/          ← Screens compartidos (login, busquedaCliente)
        │
        ├── modules/
        │   ├── creditos/         ← constants, data, models, screens
        │   ├── ahorros/
        │   └── caja/
        │
        └── runner/               ← TestRunner (si se necesita suite programatica)
```

---

## Comandos del dia a dia

```bash
# Correr todos los tests
gradlew test

# Correr solo un grupo
gradlew test -Pgroups=smoke
gradlew test -Pgroups=regresion

# Formatear el codigo
gradlew spotlessApply

# Verificar formato sin cambiar nada (util en CI)
gradlew spotlessCheck

# Generar y abrir reporte Allure
gradlew allureServe
```

---

## Verificacion final del entorno

Correr en CMD — todos deben responder sin errores:

```cmd
java -version
gradlew --version
node -v
appium -v
adb version
```

---

## Dependencias del build.gradle.kts — referencia rapida

| Dependencia | Version | Para que |
|---|---|---|
| `testng` | 7.10.2 | Test runner, anotaciones, grupos |
| `selenium-java` | 4.21.0 | Automatizacion web (browser) |
| `java-client` (Appium) | 9.2.2 | Automatizacion Android APK |
| `allure-testng` | 2.27.0 | Reporte HTML profesional |
| `assertj-core` | 3.26.0 | Assertions fluidas |
| `mssql-jdbc` | 12.6.1 | Conexion SQL Server (validaciones DB) |
| `log4j-core` | 2.23.1 | Logging de ejecucion |
| `spotless` (plugin) | 7.0.2 | Formateo automatico Google Style |
| `allure` (plugin) | 2.12.0 | Plugin para generar reporte Allure |
