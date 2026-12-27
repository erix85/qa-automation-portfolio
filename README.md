# QA Automation Portfolio — Erick Cuevas

[![Selenium Tests](https://github.com/erix85/qa-automation-portfolio/actions/workflows/selenium-tests.yml/badge.svg)](https://github.com/erix85/qa-automation-portfolio/actions/workflows/selenium-tests.yml)
[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.java.com/)
[![Selenium](https://img.shields.io/badge/Selenium-4.20.0-green)](https://www.selenium.dev/)
[![Cucumber](https://img.shields.io/badge/Cucumber-7.15.0-brightgreen)](https://cucumber.io/)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-blue)](https://www.linkedin.com/in/erick-cuevas-labra)
[![GitHub](https://img.shields.io/badge/GitHub-Follow-black)](https://github.com/erix85)

## Sobre mí

QA Engineer con 7 años de experiencia en aseguramiento de calidad de software, especializado en el sector bancario y financiero. He trabajado en proyectos críticos para BancoEstado, Banco Chile, Scotiabank, BCI y Falabella.

### Logros destacados

- +30% de eficiencia en pruebas de regresión (Falabella)
- Certificación del portal CasaVerso (BancoEstado)
- Migración On-premises a Cloud (Falabella Colombia)
- Implementación de frameworks de automatización en Java, Python y Robot Framework

## Qué contiene este repositorio

Este repositorio es un portafolio **en construcción**. Solo un subproyecto está completo y verificado con CI. El resto del stack que aparece más abajo corresponde a experiencia profesional y **no está incluido aquí como proyecto demostrativo**.

| Subproyecto | Estado | Descripción |
|---|---|---|
| `automation/web/selenium-java-cucumber` | ✅ Completo | Framework BDD con Page Object Model, Selenium Grid, reportes Allure y CI en GitHub Actions |

## automation/web/selenium-java-cucumber

Framework BDD end-to-end para testing de aplicaciones web sobre DemoBlaze.

| Aspecto | Detalle |
|---|---|
| Stack | Java 17, Selenium 4.20, Cucumber 7.15, TestNG, Maven |
| Patrones | Page Object Model, DTOs, configuración centralizada |
| Modos de ejecución | Local y Selenium Grid |
| Reportes | Allure + Cucumber HTML/JSON/JUnit |
| CI/CD | GitHub Actions (smoke + regression) |
| Features | Login, Signup, Carrito de compras |

[Ver README completo](automation/web/selenium-java-cucumber/README.md)

### Ejecución local

```bash
cd automation/web/selenium-java-cucumber
mvn clean test "-Dcucumber.filter.tags=@smoke"
```

### Reporte Allure

```bash
cd automation/web/selenium-java-cucumber
mvn allure:serve
```

## Experiencia profesional (no demostrada en este repo)

Estas tecnologías se han utilizado en proyectos profesionales, pero **no están incluidas como proyectos demostrativos** en este repositorio:

| Categoría | Tecnologías |
|---|---|
| Lenguajes | Java, Python, SQL |
| Automatización Web | Selenium WebDriver, Cucumber, Behave, Robot Framework |
| Automatización Mobile | Appium (Android + iOS) |
| Pruebas de API | Postman, Newman, SOAP UI, REST Assured |
| Pruebas de Performance | JMeter, Locust |
| Pruebas de Seguridad | Fortify, BlackDuck |
| Bases de Datos | PostgreSQL, MySQL, SQL Server |
| CI/CD | Jenkins, GitHub Actions |
| Gestión | Jira, Confluence, ALM |

## Roadmap

En construcción:

- [ ] Framework de testing de API (REST Assured)
- [ ] Plan de pruebas de performance (JMeter)
- [ ] Documentación de QA: plan de pruebas, casos de prueba y reportes de bugs

## Contacto

- LinkedIn: [Erick Cuevas](https://www.linkedin.com/in/erick-cuevas-labra)
- GitHub: [@erix85](https://github.com/erix85)
- Email: erick.cuevas.labra@gmail.com

## Licencia

MIT — ver [LICENSE](LICENSE).