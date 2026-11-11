---
inclusion: always
---

# Stack Técnico — Fractal Explorer

> Librerías aprobadas y versiones exactas. La fuente de verdad de versiones es el
> **version catalog** (`gradle/libs.versions.toml`). Este documento lo refleja y explica
> las decisiones. No se introducen dependencias fuera de esta lista sin aprobación del
> Arquitecto.

## Lenguaje y build
- Kotlin: `2.4.0`
- Android Gradle Plugin: `8.13.0`
- Gradle: `8.14`
- JDK objetivo: `21` (toolchain)

## UI y presentación
- Jetpack Compose (BOM): `2025.09.01` (Compose 1.9.2, compatible con AGP 8.13 / compileSdk 35)
- Patrón de presentación: **MVI** (State / Intent / Effect) + UDF
- Navegación: **Navigation Compose** `2.9.0` (type-safe, rutas serializables)
- Lifecycle / `collectAsStateWithLifecycle`: `2.9.0`

## Asincronía
- Coroutines: `1.9.0`
- `Flow` + `StateFlow`/`SharedFlow`
- `DispatcherProvider` inyectable (sin `Dispatchers.*` hardcodeados)

## Inyección de dependencias
- Koin (BOM): `4.2.0`
- `koin-androidx-compose` para `koinViewModel()` en Compose
- Verificación del grafo mediante test (`koin-test` + `checkModules`/`verify`)

## Testing
- JUnit5 (Jupiter): `5.11.3`
- MockK: `1.13.13` (prohibido Mockito en código nuevo)
- Turbine: `1.2.0`
- kotlinx-coroutines-test: alineado con `1.9.0`
- Compose UI Test: `runComposeUiTest` de Compose Multiplatform, corre en JVM (`desktopTest`)
- Cobertura: umbrales 80% global / 90% dominio (razonada en esta fase; sin ejecución real)
- E2E: **Maestro** (flows YAML, los define el QA). Retirados por ahora; se reincorporarán.
- Plataformas: **Kotlin Multiplatform + Compose Multiplatform**. Android y Desktop
  implementados; iOS declarado sin implementar (`shared`: `iosArm64`, `iosSimulatorArm64`).
- Compose Multiplatform `1.10.3`, Navigation `2.9.2` y Lifecycle `2.9.6` (JetBrains),
  Material3 `1.9.0`. Subir a 1.12 exige AGP 9.1 + Gradle 9 + `compileSdk` 37.

## Librerías prohibidas / restringidas
- Mockito (usar MockK).
- Inyección por campo / service locator dentro de dominio y data.
- Cualquier dependencia que fuerce al dominio a conocer Android/Compose.

## Reglas sobre el version catalog (MUST)
- **M1** — Toda versión se declara en `gradle/libs.versions.toml`; nada hardcodeado en los
  `build.gradle.kts`.
- **M2** — Dependencias con versión **fijada** (sin rangos abiertos).
- **M3** — Agregar o subir una dependencia requiere aprobación del Arquitecto y queda
  reflejado aquí.

## Política de actualización
- El Arquitecto confirma versiones estables vigentes al inicializar y en cada bump.
- Preferir BOMs (Compose, Koin) para mantener consistencia entre artefactos.
