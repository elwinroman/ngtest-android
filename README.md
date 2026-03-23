# ngtest — Arquitectura de automatización mobile

## Stack tecnológico

- **Lenguaje:** Java 17+
- **Build tool:** Gradle (Kotlin DSL)
- **Driver mobile:** Appium 2.x + UiAutomator2
- **BDD:** Cucumber-JVM 7.x + Gherkin
- **Reporting:** Allure 2.x
- **DB (opcional):** mssql-jdbc para validaciones contra SQL Server (CoreBank)
- **Target:** Android (emulador y dispositivo físico)

---

## Principios de diseño

### 1. Screaming architecture

La estructura de carpetas refleja el dominio de negocio, no la tecnología. Al abrir el proyecto, se debe entender inmediatamente qué se automatiza: créditos, ahorros, caja, etc.

### 2. Scope rule

- Código usado por **2+ módulos** → vive en `core/`
- Código usado por **1 solo módulo** → vive dentro de ese módulo
- Sin excepciones

### 3. Tríada Screen + Actions + Steps

Cada pantalla de la app tiene exactamente 3 archivos colocalizados:

| Archivo | Responsabilidad | Equivalente en AUT_COREBANK_FRONT |
|---|---|---|
| `*Screen.java` | Locators + interacciones elementales (tap, type, getText) | `*Page.py` |
| `*Actions.java` | Lógica de negocio, orquestación de flujos, validaciones | `*.py` (lógica) |
| `*Steps.java` | Glue entre Gherkin y Actions. Solo traduce, no contiene lógica | `*Step.py` |

**Regla clave:** un Step nunca llama directamente a un Screen. Siempre pasa por Actions.

### 4. BaseScreen como contrato

Todos los Screens heredan de `BaseScreen.java`, que provee:
- Esperas explícitas (waitForVisible, waitForClickable)
- Gestos mobile (swipeUp, swipeDown, scrollToElement)
- Tap con reintentos
- Screenshot on demand

### 5. ScenarioContext como estado compartido

Reemplaza el patrón de variables globales (`env.*`). Es un objeto inyectado por Cucumber (PicoContainer) que mantiene estado **aislado por escenario**:
- ID de solicitud
- Perfil del usuario activo
- Agencia
- Formulario de aprobación
- Flags de flujo E2E

Esto permite ejecución paralela sin contaminación entre tests.

---

## Estructura de carpetas

```
ngtest/
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── Jenkinsfile
├── apps/
│   └── corebank-mobile.apk
│
├── src/test/resources/
│   └── features/                          # Features Gherkin por dominio
│       ├── creditos/
│       │   ├── registro_solicitud.feature
│       │   ├── evaluacion_pyme.feature
│       │   └── aprobacion_credito.feature
│       ├── ahorros/
│       │   └── apertura_cuenta.feature
│       └── caja/
│           └── operacion_ventanilla.feature
│
└── src/test/java/com/ngtest/
    │
    ├── core/
    │   ├── config/
    │   │   ├── AppiumConfig.java           # Capabilities Android, server URL
    │   │   ├── EnvironmentConfig.java      # Entornos: QA, staging, preprod
    │   │   └── DriverManager.java          # Singleton AndroidDriver
    │   │
    │   ├── constants/
    │   │   ├── Perfil.java                 # enum: ASESOR_NEGOCIOS, JEFE_OFICINA, ADMINISTRADOR
    │   │   ├── MenuFormulario.java         # enum: rutas de navegación en la app
    │   │   └── Timeout.java                # constantes de espera en segundos
    │   │
    │   ├── hooks/
    │   │   ├── CucumberHooks.java          # @Before: init driver, login
    │   │   │                               # @After: screenshot on fail, quit driver
    │   │   └── ScenarioContext.java         # Estado compartido entre steps (inyectado)
    │   │
    │   ├── utils/
    │   │   ├── WaitUtil.java               # Wrappers: waitForVisible, waitForGone, etc.
    │   │   ├── SwipeUtil.java              # Gestos: swipeUp, swipeDown, scrollTo
    │   │   ├── AlertUtil.java              # Manejo de alertas y diálogos nativos
    │   │   ├── FormatUtil.java             # Formateo de fechas, montos, strings
    │   │   └── DbUtil.java                 # Conexión SQL Server via mssql-jdbc
    │   │
    │   ├── base/
    │   │   └── BaseScreen.java             # Clase padre de todos los screens
    │   │
    │   └── screens/                        # Screens compartidos (usados por 2+ módulos)
    │       ├── login/
    │       │   ├── LoginScreen.java
    │       │   ├── LoginActions.java
    │       │   └── LoginSteps.java
    │       ├── busquedaCliente/
    │       │   ├── BusquedaClienteScreen.java
    │       │   ├── BusquedaClienteActions.java
    │       │   └── BusquedaClienteSteps.java
    │       ├── cargaArchivos/
    │       │   ├── CargaArchivosScreen.java
    │       │   ├── CargaArchivosActions.java
    │       │   └── CargaArchivosSteps.java
    │       └── alertas/
    │           ├── alertaControlDps/
    │           │   ├── AlertaControlDpsScreen.java
    │           │   ├── AlertaControlDpsActions.java
    │           │   └── AlertaControlDpsSteps.java
    │           └── alertaGuardado/
    │               ├── AlertaGuardadoScreen.java
    │               ├── AlertaGuardadoActions.java
    │               └── AlertaGuardadoSteps.java
    │
    ├── modules/
    │   ├── creditos/
    │   │   ├── constants/                  # Constantes específicas de créditos
    │   │   │   └── TipoCredito.java        # enum: PYME, CONSUMO, AGRICOLA, RURAL
    │   │   ├── data/                       # Test data (JSON fixtures o builders)
    │   │   │   ├── solicitud_pyme.json
    │   │   │   └── SolicitudDataBuilder.java
    │   │   ├── models/                     # POJOs tipados
    │   │   │   ├── SolicitudCredito.java
    │   │   │   └── EvaluacionPyme.java
    │   │   └── screens/
    │   │       ├── registroSolicitud/
    │   │       │   ├── RegistroSolicitudScreen.java
    │   │       │   ├── RegistroSolicitudActions.java
    │   │       │   └── RegistroSolicitudSteps.java
    │   │       ├── evaluacionPyme/
    │   │       │   ├── EvaluacionPymeScreen.java
    │   │       │   ├── EvaluacionPymeActions.java
    │   │       │   ├── EvaluacionPymeSteps.java
    │   │       │   └── screens/            # Sub-screens anidados
    │   │       │       ├── estadosFinancieros/
    │   │       │       │   ├── EstadosFinancierosScreen.java
    │   │       │       │   ├── EstadosFinancierosActions.java
    │   │       │       │   └── EstadosFinancierosSteps.java
    │   │       │       └── cualitativaReferencias/
    │   │       │           ├── CualitativaReferenciasScreen.java
    │   │       │           ├── CualitativaReferenciasActions.java
    │   │       │           └── CualitativaReferenciasSteps.java
    │   │       └── aprobacionCredito/
    │   │           ├── AprobacionCreditoScreen.java
    │   │           ├── AprobacionCreditoActions.java
    │   │           └── AprobacionCreditoSteps.java
    │   │
    │   ├── ahorros/
    │   │   ├── constants/
    │   │   ├── data/
    │   │   ├── models/
    │   │   └── screens/
    │   │       └── aperturaCuenta/
    │   │           ├── AperturaCuentaScreen.java
    │   │           ├── AperturaCuentaActions.java
    │   │           └── AperturaCuentaSteps.java
    │   │
    │   └── caja/
    │       ├── constants/
    │       ├── data/
    │       ├── models/
    │       └── screens/
    │           └── operacionVentanilla/
    │               ├── OperacionVentanillaScreen.java
    │               ├── OperacionVentanillaActions.java
    │               └── OperacionVentanillaSteps.java
    │
    └── runner/
        └── TestRunner.java                 # @CucumberOptions: glue, features, tags, plugins
```

---

## Flujo de datos entre capas

```
.feature (Gherkin)
    │
    ▼
*Steps.java          ← Traduce Gherkin a llamadas Java
    │
    ▼
*Actions.java        ← Lógica de negocio, orquestación, validaciones
    │                   Usa ScenarioContext para estado entre steps
    │                   Usa models/ para datos tipados
    ▼
*Screen.java         ← Locators (By.accessibilityId, By.id, By.xpath)
    │                   Interacciones elementales heredadas de BaseScreen
    ▼
Appium Driver        ← AndroidDriver → UiAutomator2 → dispositivo/emulador
```

---

## Estrategia de locators

Orden de prioridad para localizar elementos:

1. **accessibilityId** — más estable, cross-platform ready
2. **resource-id** (Android) — estable si el dev lo define
3. **UiSelector** (Android) — para búsquedas complejas (scrollable, text contains)
4. **xpath** — último recurso, frágil

En BaseScreen, encapsular la estrategia:
```
// Pseudocódigo conceptual
findElement(accessibilityId) → si no existe → findElement(resourceId) → fallback xpath
```

Coordinar con el equipo de desarrollo para que la APK tenga accessibilityIds y resource-ids estables en elementos interactivos (botones, inputs, listas). Referencia: documento de buenas prácticas de testabilidad ya elaborado.

---

## Tags Cucumber

### Por tipo de ejecución
- `@smoke` — tests mínimos de sanity
- `@funcional` — tests completos de una funcionalidad
- `@regresion` — suite completa de regresión
- `@e2e` — flujos end-to-end cross-módulo

### Por módulo de negocio
- `@creditos`
- `@ahorros`
- `@caja`

### Por tipo de crédito (específicos)
- `@pyme`
- `@consumo`
- `@agricola`
- `@rural`

### Ejecución con Gradle
```bash
# Smoke tests solamente
./gradlew test -Dcucumber.filter.tags="@smoke"

# Regresión de créditos PYME
./gradlew test -Dcucumber.filter.tags="@regresion and @pyme"

# E2E completo excluyendo smoke
./gradlew test -Dcucumber.filter.tags="@e2e and not @smoke"
```

---

## Dependencias principales (build.gradle.kts)

```
// Appium
io.appium:java-client:9.x

// Cucumber
io.cucumber:cucumber-java:7.x
io.cucumber:cucumber-junit-platform-engine:7.x
io.cucumber:cucumber-picocontainer:7.x     // DI para ScenarioContext

// Allure
io.qameta.allure:allure-cucumber7-jvm:2.x

// SQL Server (validaciones DB)
com.microsoft.sqlserver:mssql-jdbc:12.x

// Assertions
org.assertj:assertj-core:3.x

// Logging
org.slf4j:slf4j-simple:2.x
```

---

## Configuración Allure

Usar anotaciones en Actions para generar reportes con estructura de negocio:

- `@Epic("Créditos")` — a nivel de módulo
- `@Feature("Registro solicitud")` — a nivel de screen/flujo
- `@Story("Otorgamiento PYME fecha fija")` — a nivel de escenario
- `@Step("Seleccionar operación {operacion}")` — a nivel de acción individual

Esto genera un reporte navegable por jerarquía de negocio, no por estructura técnica.

---

## Configuración del entorno

### AppiumConfig.java (conceptual)

```
platform: Android
automationName: UiAutomator2
deviceName: configurable (emulator / device)
app: ./apps/corebank-mobile.apk
noReset: false (o configurable)
newCommandTimeout: 300
```

### EnvironmentConfig.java

Configurable por sistema property o archivo `.properties`:

```
env.name=QA | STAGING | PREPROD
env.db.url=jdbc:sqlserver://...
env.db.user=...
env.db.password=...
env.appium.serverUrl=http://localhost:4723
```

---

## ScenarioContext — estado entre steps

Campos mínimos para los flujos E2E de CoreBank:

```
- solicitudId: int
- usuarioId: int
- perfil: String (enum Perfil)
- agenciaId: int
- formularioAprobacion: String (enum MenuFormulario)
- runningE2E: boolean
- moneda: String
- monto: String
- tipoCredito: String
```

Inyectado automáticamente por PicoContainer en cada step class que lo declare como parámetro de constructor. Aislado por escenario — no hay riesgo de contaminación en ejecución paralela.

---

## Convenciones de nomenclatura

| Elemento | Convención | Ejemplo |
|---|---|---|
| Paquetes | camelCase | `registroSolicitud`, `busquedaCliente` |
| Clases Screen | PascalCase + Screen | `RegistroSolicitudScreen` |
| Clases Actions | PascalCase + Actions | `RegistroSolicitudActions` |
| Clases Steps | PascalCase + Steps | `RegistroSolicitudSteps` |
| Métodos Screen | verbAccion | `tapBtnGrabar()`, `setMonto()`, `getSolicitudId()` |
| Métodos Actions | verbFlujo | `completarDatosOperacion()`, `grabarYConfirmar()` |
| Features | snake_case.feature | `registro_solicitud.feature` |
| Tags | @kebab o @camelCase | `@registro-solicitud`, `@pyme` |
| Constants (enum) | UPPER_SNAKE_CASE | `ASESOR_NEGOCIOS`, `PYME` |

---

## Migración desde AUT_COREBANK_FRONT

Mapeo directo de archivos:

| AUT_COREBANK_FRONT (Python) | ngtest (Java) |
|---|---|
| `Script/core/forms/login/loginPage.py` | `core/screens/login/LoginScreen.java` |
| `Script/core/forms/login/login.py` | `core/screens/login/LoginActions.java` |
| `Script/core/forms/login/loginStep.py` | `core/screens/login/LoginSteps.java` |
| `Script/modules/creditos/forms/registroSolicitudCredito/registroSolicitudCreditoPage.py` | `modules/creditos/screens/registroSolicitud/RegistroSolicitudScreen.java` |
| `Script/modules/creditos/forms/registroSolicitudCredito/registroSolicitudCredito.py` | `modules/creditos/screens/registroSolicitud/RegistroSolicitudActions.java` |
| `Script/modules/creditos/forms/registroSolicitudCredito/registroSolicitudCreditoStep.py` | `modules/creditos/screens/registroSolicitud/RegistroSolicitudSteps.java` |
| `Script/core/utils/procesarAlertaUtil.py` | `core/utils/AlertUtil.java` |
| `Script/core/utils/formatTimeUtil.py` | `core/utils/FormatUtil.java` |
| `environment.py` (env global) | `core/hooks/ScenarioContext.java` |
| `Feature/*.feature` | `src/test/resources/features/**/*.feature` |

---

## Notas para implementación

1. **Empezar con LoginScreen + LoginActions + LoginSteps** como prueba de concepto de la tríada.
2. Validar que BaseScreen cubre los gestos necesarios (scroll en listas largas de CoreBank).
3. Configurar Allure plugin en Gradle desde el inicio para no acumular deuda.
4. Los `.feature` se pueden trasladar casi tal cual desde AUT_COREBANK_FRONT — solo ajustar steps que dependan de WinForms.
5. Configurar Jenkins pipeline con stages: build → test (por tags) → allure report.