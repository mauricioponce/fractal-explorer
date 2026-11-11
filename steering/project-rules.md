---
inclusion: always
---

# Reglas del Proyecto — Fractal Explorer

> Reglas duras, siempre presentes. Cualquier agente que trabaje en este proyecto DEBE
> respetarlas. Generadas por el Arquitecto a partir del framework Android Agentic Forge.

## Identidad del proyecto
- **Nombre**: Fractal Explorer
- **Package base**: `com.force.fractals`
- **minSdk / targetSdk / compileSdk**: 24 / 36 / 36
- **Estructura**: módulo único, slicing vertical por feature, capas por paquete.

## Principios innegociables
1. **Clean Architecture**: regla de dependencia hacia el dominio. El dominio es Kotlin puro.
2. **Slicing vertical**: cada feature es autocontenida; nada de acoplamiento entre features.
3. **TDD**: test-first, red-green-refactor. No hay código de producción sin test previo.
4. **MVI + UDF**: un `State` inmutable por pantalla, entrada única `onIntent`, Effects one-shot.
5. **DI por constructor** con Koin; el dominio no conoce el contenedor.
6. **Errores tipados**: `Outcome`/`AppError`; las excepciones de infraestructura no cruzan capas.

## Orden de prioridad ante conflicto
`arquitectura > testing > código > proceso`

Si dos reglas chocan, gana la de mayor prioridad. Ante duda, se escala al Arquitecto.

## Índice de skills aplicables
Las reglas detalladas viven en las skills del framework. Este proyecto aplica:

- **Arquitectura**: clean-architecture, vertical-slicing, module-structure, dependency-injection-koin
- **Testing**: tdd-workflow, unit-testing, flow-testing-turbine, coverage-policy, compose-ui-testing, e2e-maestro
- **Código**: kotlin-clean-code, coroutines-flow, mvi-presentation, compose-ui, navigation-compose, error-handling, i18n-resources
- **Proceso**: git-pr-conventions, definition-of-done, code-review-checklist

## Referencias a documentos del proyecto
- Stack técnico: #[[file:steering/tech-stack.md]]
- Convenciones: #[[file:steering/conventions.md]]

## Definition of Done
Una feature está terminada solo si cumple la skill `definition-of-done` (funcionalidad,
arquitectura, tests + cobertura, QA, documentación y proceso). El PR Reviewer es el gate.

## Gobernanza
- Estas reglas solo las modifica el **Arquitecto**.
- Todo cambio de reglas/dependencias/estructura queda reflejado en este steering.
