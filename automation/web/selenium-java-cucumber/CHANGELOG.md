# Changelog

Los cambios relevantes de este proyecto se documentan en este archivo.

El formato sigue [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/) y el proyecto usa [versionado semántico](https://semver.org/lang/es/).

## [1.2.0] - 2026-12-30

Escenarios de pestañas y ventanas, y ejecución secuencial para dar resultados estables.

### Added

- `windows.feature`, con el tag `@windows` y dos escenarios: compra con productos de tres categorías usando dos pestañas, y carrito compartido entre dos ventanas. La suite pasa de 9 a 11 escenarios activos.
- `WindowUtils`: abre, cierra y cambia pestañas y ventanas, y guarda por hilo la anterior para poder volver a ella.
- `WindowsSteps`: steps de pestañas y ventanas.
- Steps para seleccionar una categoría, navegar a la página principal o al carrito, recargar la página, validar varios productos o un carrito vacío, y cerrar la confirmación y el formulario de compra.
- `ScenarioContext`: `setWindowHandle()` y `getWindowHandle()`.
- `WaitUtils.waitForUrlContains()` con tiempo de espera configurable.

### Changed

- Los escenarios se ejecutan de uno en uno: `TestRunner` usa `parallel = false` y `testng.xml`, un solo hilo.
- El navegador usa un tamaño fijo de 1920x1080 en lugar de maximizarse, también en las pestañas y ventanas nuevas.
- `Hooks` limpia el estado de `WindowUtils` al terminar cada escenario.
- `HomePage.clickOnLink()` falla a los 3 segundos si el enlace no existe, con un mensaje que incluye la URL y la ventana actuales.

### Removed

- `testdata/static/credentials.json`, que estaba vacío.

### Fixed

- `BasePage.click()` reintenta una vez si el elemento queda obsoleto (`StaleElementReferenceException`), por ejemplo al cambiar de categoría.
- El step `va al carrito` recarga la página si ya está en `cart.html`, donde el enlace "Cart" no tiene el mismo identificador.

## [1.1.0] - 2026-12-28

Aislamiento entre escenarios paralelos y estabilización de las pruebas.

### Added

- `ScenarioContext`: contexto por hilo (`ThreadLocal<Map>`) que guarda el usuario del escenario en curso, con `setUser()`, `getUser()`, `hasUser()` y `clear()`.
- Step `Given que existe un usuario nuevo registrado` en `CommonSteps`: registra un usuario, valida `Sign up successful.` y solo entonces lo guarda en `GeneratedUserStore` y en `ScenarioContext`.
- Perfil de navegador único por hilo en `DriverManager`: `--user-data-dir` en Chrome (local y Grid) y `-profile` en Firefox y Edge (local). El perfil temporal se borra al cerrar el navegador.
- Locator `CART_TABLE` en `CartLocators`, para esperar a que la tabla del carrito sea visible.

### Changed

- `SignupSteps` y `LoginSteps` guardan y leen el usuario del escenario en `ScenarioContext`, en lugar de usar `GeneratedUserStore.getLastCreated()`.
- `Hooks` limpia el `ScenarioContext` antes y después de cada escenario.
- `cart.feature`: cada escenario registra su propio usuario en el `Background` y trabaja con su propio carrito.
- `login.feature`: el escenario E2E "Login exitoso tras crear cuenta nueva" deja de estar marcado con `@ignore`. La suite pasa de 8 a 9 escenarios activos.
- `AlertUtils`: la espera por defecto de una alerta pasa de 10 a 20 segundos. Se puede cambiar con `-DalertTimeout`.

### Fixed

- Carrito con productos de otros escenarios, causado por compartir usuario en la ejecución paralela.
- Conteo de productos prematuro: `CartPage.getProductCount()` espera a que la tabla sea visible y a que el número de filas se estabilice, con un máximo de 3 segundos.
- Login con contraseña incorrecta: el step ya no exige una sesión iniciada, una comprobación que no correspondía a un login fallido.
- Errores de compilación: un espacio de no separación (`\u00a0`) en `SignupSteps` y un nombre de constante mal escrito (`PROFILE_DIR_THREAD_LOCAL`) en `DriverManager`.

## [1.0.0]

Versión inicial del framework: Page Object Model, escenarios de login, registro y carrito en DemoBlaze, ejecución local, en Codespaces y en Selenium Grid, reportes de Allure y Cucumber, e integración con GitHub Actions.
