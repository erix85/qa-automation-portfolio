# Selenium + Java + Cucumber

[![Selenium Tests](https://github.com/erix85/qa-automation-portfolio/actions/workflows/selenium-tests.yml/badge.svg)](https://github.com/erix85/qa-automation-portfolio/actions/workflows/selenium-tests.yml)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)](https://openjdk.org/)
[![Selenium](https://img.shields.io/badge/Selenium-4.20-green?logo=selenium)](https://www.selenium.dev/)
[![Cucumber](https://img.shields.io/badge/Cucumber-7.15-brightgreen?logo=cucumber)](https://cucumber.io/)
[![TestNG](https://img.shields.io/badge/TestNG-7.10-red)](https://testng.org/)

Framework BDD de pruebas end-to-end para [DemoBlaze](https://www.demoblaze.com/), una tienda en línea de práctica. Usa Page Object Model y se ejecuta en local, en GitHub Codespaces o en Selenium Grid con el mismo código.

Forma parte de [QA Automation Portfolio](../../../README.md) y su propósito es demostrativo.

## Contenido

- [Cobertura](#cobertura)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Tecnologías](#tecnologías)
- [Instalación](#instalación)
- [Ejecución](#ejecución)
- [Selenium Grid](#selenium-grid)
- [Reportes](#reportes)
- [Integración continua](#integración-continua)
- [Convenciones](#convenciones)
- [Roadmap](#roadmap)

## Cobertura

| Feature | Escenarios | Qué valida |
|---|---|---|
| `cart.feature` | 4 | Agregar un producto, agregarlo dos veces, eliminarlo y completar una compra |
| `login.feature` | 4 | Login exitoso, usuario inexistente, contraseña incorrecta y flujo E2E de registro seguido de login |
| `signup.feature` | 1 | Registro de un usuario nuevo |
| `windows.feature` | 2 | Compra con productos de tres categorías usando dos pestañas, y carrito compartido entre dos ventanas |

Son 11 escenarios, todos activos. Los de carrito, los de pestañas y ventanas y el E2E de login registran su propio usuario, así que no dependen de datos previos ni del orden de ejecución.

**Tags disponibles:** `@smoke`, `@positive`, `@negative`, `@e2e`, `@login`, `@signup`, `@cart` y `@windows`.

### Pestañas y ventanas

Los escenarios de `windows.feature` abren un segundo contexto en el mismo navegador, que conserva la sesión del usuario:

- **Pestaña (`WindowType.TAB`):** agrega productos en la pestaña A, completa la compra en la B, la cierra y comprueba que el carrito de A quedó vacío.
- **Ventana (`WindowType.WINDOW`):** agrega un producto en la ventana A y otro en la B, cierra la B y comprueba que A muestra los dos.

## Arquitectura

El framework está organizado en capas, cada una con una responsabilidad:

| Capa | Componentes | Responsabilidad |
|---|---|---|
| Especificación | `features/` | Describir el comportamiento esperado en Gherkin |
| Orquestación | `TestRunner`, `Hooks`, `steps/` | Ejecutar los escenarios, controlar su ciclo de vida, traducir los pasos a acciones y validar |
| Páginas | `BasePage`, `pages/`, `locators/` | Interactuar con la interfaz |
| Datos | `User`, `TestDataReader`, `ScenarioContext`, `GeneratedUserStore` | Entregar usuarios estáticos, mantener el usuario del escenario en curso y registrar en disco los creados |
| Infraestructura | `DriverManager`, `WindowUtils`, `WaitUtils`, `AlertUtils`, `ConfigReader`, `ScreenshotUtils` | Gestionar navegador, pestañas y ventanas, esperas, alertas, configuración y capturas |

```mermaid
flowchart TD
    F["Features (Gherkin)"] --> R["TestRunner (Cucumber + TestNG)"]
    R --> H["Hooks"]
    R --> S["Step Definitions"]
    S --> P["Page Objects"]
    S --> T["Datos de prueba"]
    S --> SC["ScenarioContext"]
    H --> SC
    S --> WU["WindowUtils"]
    H --> WU
    WU --> D
    P --> L["Locators"]
    P --> W["WaitUtils"]
    W --> D["DriverManager"]
    H --> D
    D --> A["Local"]
    D --> B["Codespaces"]
    D --> C["Selenium Grid"]
    R --> X["Reportes Allure y Cucumber"]
```

### Ciclo de un escenario

1. `Hooks` limpia el `ScenarioContext` y abre un navegador para el hilo actual.
2. Los steps llaman a los Page Objects, que esperan cada elemento antes de usarlo.
3. Los steps comparan el resultado con lo esperado.
4. Si el escenario falla, `Hooks` adjunta una captura a Allure y a Cucumber, y la guarda en disco.
5. `Hooks` limpia el `ScenarioContext` y el estado de `WindowUtils`, cierra el navegador y borra su perfil temporal, tanto si el escenario pasó como si falló.

### Decisiones de diseño

- **Ejecución secuencial por defecto:** los escenarios se ejecutan de uno en uno para dar resultados estables contra un sitio público compartido.
- **Un navegador por hilo:** `DriverManager` usa `ThreadLocal`, de modo que cada escenario tiene su propia sesión y el diseño admite ejecución en paralelo.
- **Usuario único por escenario con `ScenarioContext`:** cada escenario que registra un usuario lo guarda en un `ThreadLocal` y lo lee desde ahí. Así ninguno toma el usuario de otro ni encuentra su carrito con productos ajenos.
- **Perfil de Chrome único por hilo:** en local y en Grid, cada sesión de Chrome recibe su propio `--user-data-dir`, para no compartir cookies, caché ni `localStorage`. En local, el perfil se borra al cerrar el navegador.
- **Modo de ejecución automático:** usa Grid si recibe `grid.url`, Codespaces si detecta ese entorno y local en los demás casos.
- **Locators separados:** un cambio en un selector no obliga a modificar el comportamiento de la página.
- **Esperas explícitas centralizadas:** `WaitUtils` reúne las condiciones de espera y no se usan esperas implícitas.
- **Reintento ante elementos obsoletos:** DemoBlaze vuelve a dibujar la lista de productos al cambiar de categoría. `BasePage.click()` reintenta una vez si recibe `StaleElementReferenceException`.
- **Tamaño de ventana fijo:** se usa 1920x1080 en lugar de maximizar, para que el resultado no dependa del equipo. Se aplica también a las pestañas y ventanas nuevas.
- **Aserciones en los steps:** los Page Objects solo actúan y consultan; no deciden si la prueba pasa.
- **Utilidades independientes de Cucumber:** las clases de `utils/` se pueden usar con otro runner.

## Estructura del proyecto

```
selenium-java-cucumber/
├── docker-compose.yml                  Selenium Grid: hub y 3 nodos
├── pom.xml                             Dependencias y plugins
├── testng.xml                          Suite de TestNG
├── scripts/                            Grid sin Docker (solo Windows)
└── src/
    ├── main/java/com/portafolio/
    │   ├── locators/demoblaze/         Home, Login, Signup, Product, Cart
    │   ├── models/                     User
    │   ├── pages/
    │   │   ├── BasePage.java           Operaciones comunes
    │   │   └── demoblaze/              Home, Login, Signup, Product, Cart
    │   └── utils/
    │       ├── DriverManager.java      Navegador y perfil por hilo
    │       ├── ScenarioContext.java    Usuario del escenario en curso, por hilo
    │       ├── WindowUtils.java        Pestañas y ventanas
    │       └── ...                     Esperas, alertas, datos, configuración, capturas
    └── test/
        ├── java/com/portafolio/
        │   ├── hooks/                  Ciclo de vida del escenario
        │   ├── runner/                 TestRunner
        │   └── steps/
        │       ├── CommonSteps.java    Pasos compartidos
        │       └── demoblaze/          Login, Signup, Product, Cart, Windows
        └── resources/
            ├── config/qa.properties    URLs y configuración
            ├── features/auth/demoblaze/
            ├── testdata/users.json     Usuarios de prueba
            ├── allure.properties
            └── logback.xml
```

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 17 | Lenguaje |
| Selenium WebDriver | 4.20.0 | Automatización del navegador |
| Cucumber | 7.15.0 | BDD |
| TestNG | 7.10.2 | Ejecución de pruebas |
| Maven | 3.9+ | Dependencias y build |
| WebDriverManager | 5.8.0 | Gestión de drivers en local y Codespaces |
| Allure | 2.29.1 | Reportes |
| Jackson | 2.17.1 | Lectura y escritura de JSON |
| SLF4J / Logback | 2.0.13 / 1.5.6 | Logs |
| Selenium Grid (Docker) | 4.20.0 | Ejecución distribuida |

## Instalación

El proyecto funciona en Windows y macOS. Requisitos:

- Git
- Java 17
- Maven 3.9 o superior
- Chrome, Firefox o Edge
- Docker Desktop, solo para Selenium Grid

### 1. Preparar el equipo

#### Windows

En PowerShell, con [winget](https://learn.microsoft.com/windows/package-manager/winget/):

```powershell
winget install Git.Git
winget install EclipseAdoptium.Temurin.17.JDK
```

Maven se puede instalar con [Chocolatey](https://chocolatey.org/install), desde PowerShell como administrador:

```powershell
choco install maven
```

Sin Chocolatey, descarga el ZIP desde [maven.apache.org](https://maven.apache.org/download.cgi), descomprímelo y agrega su carpeta `bin` a la variable `Path`.

#### macOS

En la Terminal, con [Homebrew](https://brew.sh/):

```bash
xcode-select --install          # Incluye Git; omitir si ya está instalado
brew install --cask temurin@17
brew install maven
```

Homebrew puede instalar otra versión de Java junto con Maven. Para que el proyecto use Java 17, define `JAVA_HOME`:

```bash
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
source ~/.zshrc
```

### 2. Verificar las versiones

Abre una terminal nueva y ejecuta:

```bash
git --version
java -version
mvn -version
```

`mvn -version` también debe indicar Java 17.

### 3. Descargar y compilar

Igual en ambos sistemas:

```bash
git clone https://github.com/erix85/qa-automation-portfolio.git
cd qa-automation-portfolio/automation/web/selenium-java-cucumber
mvn clean install -DskipTests
```

## Ejecución

```bash
# Todos los escenarios activos
mvn clean test

# Por tag
mvn clean test "-Dcucumber.filter.tags=@smoke"
mvn clean test "-Dcucumber.filter.tags=@windows"

# Sin interfaz gráfica
mvn clean test "-Dheadless=true"

# Otro navegador: chrome (por defecto), firefox o edge
mvn clean test "-Dbrowser=firefox"

# Más margen para las alertas si DemoBlaze responde lento (por defecto, 20 segundos)
mvn clean test "-DalertTimeout=30"
```

Estos comandos son iguales en Windows y macOS. Las comillas en los argumentos `-D` son necesarias en PowerShell y también funcionan en la Terminal de macOS.

### Modos de ejecución

| Modo | Cómo se activa | Navegador |
|---|---|---|
| Local | Por defecto | Chrome, Firefox o Edge |
| Codespaces | Automático al abrir el repositorio en GitHub Codespaces | Chromium headless |
| Grid | `"-Dgrid.url=http://localhost:4444"` | Chrome, Firefox o Edge |

### Opciones

| Propiedad | Por defecto | Descripción |
|---|---|---|
| `browser` | `chrome` | Navegador |
| `headless` | `false` | Ejecución sin interfaz gráfica |
| `grid.url` | vacío | URL de Selenium Grid |
| `explicitWait` | `15` | Espera máxima por elemento, en segundos |
| `alertTimeout` | `20` | Espera máxima por una alerta, en segundos |
| `pageLoadTimeout` | `30` | Carga máxima de página, en segundos |

Estas opciones se pasan con `-D`. Las URLs del sitio están en `config/qa.properties`.

## Selenium Grid

`docker-compose.yml` levanta un hub y tres nodos (Chrome, Firefox y Edge), con hasta 2 sesiones cada uno.

```bash
# Levantar el Grid y revisar su estado
docker compose up -d
docker compose ps

# Ejecutar las pruebas en el Grid
mvn clean test "-Dgrid.url=http://localhost:4444" "-Dbrowser=firefox"

# Apagar el Grid
docker compose down
```

La consola del Grid queda disponible en `http://localhost:4444/ui`.

### Diferencias por sistema

**Windows:** los comandos anteriores funcionan en PowerShell con Docker Desktop abierto. También se puede usar el Grid sin Docker: descarga `selenium-server-4.49.0.jar`, ajusta su ruta en `scripts/start-grid.ps1` y ejecuta desde la carpeta del proyecto:

```powershell
# Iniciar
.\scripts\start-grid.ps1

# Detener
.\scripts\stop-grid.ps1
```

**macOS con Apple Silicon (M1 o posterior):** las imágenes 4.20.0 de Selenium solo existen para `amd64`, por lo que Docker las ejecuta con emulación y pueden ser más lentas. Indica la plataforma antes de levantar el Grid:

```bash
export DOCKER_DEFAULT_PLATFORM=linux/amd64
docker compose up -d
```

**macOS con Intel:** no requiere configuración adicional. Los scripts `.ps1` son solo para Windows; en macOS se usa Docker.

## Reportes

Para abrir el reporte de Allure después de una ejecución:

```bash
mvn allure:serve "-Dallure.version=2.29.0"
```

La versión se indica porque `allure-commandline` 2.29.1, la que resolvería el `pom.xml`, no está publicada en Maven Central.

| Resumen | Escenarios | Pasos de un escenario |
|---|---|---|
| ![Resumen del reporte de Allure](docs/screenshots/allure-overview.png) | ![Lista de escenarios en Allure](docs/screenshots/allure-suites.png) | ![Pasos de un escenario en Allure](docs/screenshots/allure-steps.png) |

Para abrir el reporte HTML de Cucumber:

```powershell
# Windows
start target/cucumber-reports/cucumber.html
```

```bash
# macOS
open target/cucumber-reports/cucumber.html
```

| Resultado | Ubicación |
|---|---|
| Cucumber HTML, JSON y JUnit | `target/cucumber-reports/` |
| Datos de Allure | `target/allure-results/` |
| Capturas de fallos | `target/screenshots/` |
| Logs | `target/logs/automation.log` |

## Integración continua

El workflow [selenium-tests.yml](../../../.github/workflows/selenium-tests.yml) usa Chrome headless y se ejecuta cuando cambia este proyecto, en cada push a `main` o `develop` y en cada pull request a `main`. También se puede iniciar manualmente.

1. **Smoke:** escenarios con `@smoke`.
2. **Regresión:** todos los escenarios activos, solo si smoke pasa.

Cada etapa publica sus resultados de Allure como artifact durante 7 días.

## Convenciones

- Los pasos se escriben en español, con las palabras clave de Gherkin en inglés.
- El texto de cada paso debe coincidir exactamente con su definición en Java.
- Los pasos compartidos van en `CommonSteps`; los específicos, en la clase de su flujo.
- El usuario creado en un escenario se comparte entre steps con `ScenarioContext.setUser()` y `ScenarioContext.getUser()`. `GeneratedUserStore` solo deja registro en disco; no se usa para pasar datos entre steps.
- Un escenario que necesita un usuario nuevo empieza con `Given que existe un usuario nuevo registrado`.
- Los pasos de pestañas y ventanas van en `WindowsSteps` y delegan en `WindowUtils`. Tras cerrar una pestaña o ventana, el paso siguiente debe volver a la anterior.
- Cada página tiene su Page Object, que hereda de `BasePage`, y su clase de locators.

```gherkin
Scenario: Login exitoso con usuario registrado
  When hace click en el enlace "Log in"
  And el usuario "validUser" inicia sesión con sus credenciales
  Then debería ver el mensaje de bienvenida "Welcome qa_portfolio_demo"
```

### Mensajes de DemoBlaze que se validan

| Escenario | Mensaje |
|---|---|
| Registro exitoso | `Sign up successful.` |
| Usuario inexistente | `User does not exist.` |
| Contraseña incorrecta | `Wrong password.` |
| Compra completada | `Thank you for your purchase!` |

## Roadmap

Los cambios de cada versión están en el [CHANGELOG](CHANGELOG.md).

- [x] Usuario aislado por escenario
- [x] Perfil de navegador único por hilo en Chrome
- [x] Escenario E2E de registro y login activo
- [x] Escenarios de pestañas y ventanas en DemoBlaze
- [ ] Ejecución en paralelo estable
- [ ] Perfil único por hilo en Edge, y en Firefox y Edge sobre Grid
- [ ] Escenario de registro independiente del resto: su verificación final falla si ningún otro escenario ha guardado antes un usuario, por ejemplo al ejecutar solo `@signup`
- [ ] Escenario negativo de registro con un usuario existente
- [ ] Configuración por entorno (`dev` y `staging`)
- [ ] Escenarios de ventanas, iframes y alertas en DemoQA
- [ ] Ejecución con Selenium Grid en CI
- [ ] Pruebas de regresión visual

## Autor

**Erick Cuevas** — QA Automation Engineer · [GitHub](https://github.com/erix85) · [LinkedIn](https://www.linkedin.com/in/erick-cuevas-labra)

## Licencia

MIT
