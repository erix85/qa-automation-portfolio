# QA Automation Portfolio — Erick Cuevas

[![Selenium Tests](https://github.com/erix85/qa-automation-portfolio/actions/workflows/selenium-tests.yml/badge.svg)](https://github.com/erix85/qa-automation-portfolio/actions/workflows/selenium-tests.yml)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue)](https://www.linkedin.com/in/erick-cuevas-labra)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-black)](https://github.com/erix85)

Portafolio de automatización de pruebas. Reúne en un solo repositorio los frameworks que voy construyendo para mostrar cómo diseño, organizo y ejecuto pruebas automatizadas. Son proyectos demostrativos sobre sitios públicos de práctica.

## Sobre mí

QA Engineer con 7 años de experiencia en aseguramiento de calidad de software, especializado en el sector bancario y financiero. He trabajado en proyectos críticos para BancoEstado, Banco Chile, Scotiabank, BCI y Falabella.

### Logros destacados

- +30% de eficiencia en pruebas de regresión (Falabella)
- Certificación del portal CasaVerso (BancoEstado)
- Migración On-premises a Cloud (Falabella Colombia)
- Implementación de frameworks de automatización en Java, Python y Robot Framework

## Proyectos

| Tipo | Proyecto                                                                  | Stack                                          | Estado     |
| ---- | ------------------------------------------------------------------------- | ---------------------------------------------- | ---------- |
| Web  | [selenium-java-cucumber](automation/web/selenium-java-cucumber/README.md) | Java 17, Selenium 4, Cucumber 7, TestNG, Maven | Disponible |

### Web: Selenium + Java + Cucumber

Framework BDD con Page Object Model para la tienda de práctica [DemoBlaze](https://www.demoblaze.com/).

- **Cobertura:** login, registro, carrito y compra
- **Ejecución:** local, GitHub Codespaces o Selenium Grid con Docker
- **Navegadores:** Chrome, Firefox y Edge
- **Reportes:** Allure y Cucumber (HTML, JSON y JUnit)
- **CI:** GitHub Actions, con smoke y regresión

Funciona en Windows y macOS. Para ejecutar las pruebas smoke se necesitan Git, Java 17, Maven y Chrome ([instalación en cada sistema](automation/web/selenium-java-cucumber/README.md#instalación)). Los comandos son los mismos en PowerShell y en la Terminal de macOS:

```bash
git clone https://github.com/erix85/qa-automation-portfolio.git
cd qa-automation-portfolio/automation/web/selenium-java-cucumber
mvn clean test "-Dcucumber.filter.tags=@smoke"
```

La arquitectura y el resto de las opciones están en el [README del proyecto](automation/web/selenium-java-cucumber/README.md).

## Organización del repositorio

```
qa-automation-portfolio/
├── .devcontainer/                      Entorno para GitHub Codespaces
├── .github/workflows/                  Integración continua
└── automation/
    └── web/
        └── selenium-java-cucumber/
```

Los proyectos siguen la convención `automation/<tipo>/<herramienta>-<lenguaje>`. Cada uno es independiente, con su propia documentación, sus dependencias y sus pruebas.

## Roadmap

- [ ] Web: Selenium con Python y BDD
- [ ] API: REST Assured
- [ ] Base de datos: validación de datos con SQL
- [ ] Performance: JMeter
- [ ] Documentación de QA: plan de pruebas, casos de prueba y reportes de bugs

## Experiencia profesional

Tecnologías que he utilizado en proyectos profesionales. No todas tienen un proyecto demostrativo en este repositorio.

| Categoría              | Tecnologías                                           |
| ---------------------- | ----------------------------------------------------- |
| Lenguajes              | Java, Python, SQL                                     |
| Automatización web     | Selenium WebDriver, Cucumber, Behave, Robot Framework |
| Automatización mobile  | Appium (Android e iOS)                                |
| Pruebas de API         | Postman, Newman, SOAP UI, REST Assured                |
| Pruebas de performance | JMeter, Locust                                        |
| Pruebas de seguridad   | Fortify, BlackDuck                                    |
| Bases de datos         | PostgreSQL, MySQL, SQL Server                         |
| CI/CD                  | Jenkins, GitHub Actions                               |
| Gestión                | Jira, Confluence, ALM                                 |

## Contacto

- LinkedIn: [Erick Cuevas](https://www.linkedin.com/in/erick-cuevas-labra)
- GitHub: [@erix85](https://github.com/erix85)
- Email: erick.cuevas.labra@gmail.com

## Licencia

MIT
«
