# Fractal Explorer

App Android de ejemplo generada **aplicando el framework Android Agentic Forge** (ver
`../../forge/`) mediante su cascada de agentes. Muestra un listado de fractales; al
seleccionar uno se abre su detalle con el fractal dibujado y controles en vivo.

Fractales disponibles: **árbol binario recursivo**, **triángulo de Sierpinski**, **alfombra de
Sierpinski**, **helecho de Barnsley** y **curva de Koch**.

## Qué hace
- **Lista de fractales**: catálogo con los cinco fractales.
- **Detalle**: título centrado, descripción breve, representación del fractal y, en la parte
  inferior, los controles que declara cada fractal (p. ej. el árbol: **ángulo**, **grosor** y
  **longitud**, además de la profundidad; el helecho: **profundidad** y **grosor**).
- El árbol usa la **fórmula natural** de los árboles: cada rama se divide en dos y la
  longitud de cada generación es la anterior por un factor constante (autosemejanza).

## Stack
Jetpack Compose · MVI · Clean Architecture (módulo único, slicing vertical) · Coroutines +
Flow · Koin 4.2 · Navigation Compose type-safe · JUnit5 + MockK + Turbine · Compose UI Test.
Versiones fijadas en `gradle/libs.versions.toml`. Detalle en `steering/tech-stack.md`.

## Cómo se construyó (cascada del framework)
Artefactos producidos por cada agente, trazados en `pipeline/binary-tree-fractal.md`:

| Agente | Artefacto |
|--------|-----------|
| Arquitecto | `steering/`, `gradle/libs.versions.toml`, `core/` |
| Product Owner | `specs/binary-tree-fractal/{requirements,design,tasks}.md` |
| Developer (TDD) | `app/**` (código + tests unit/flow/UI) |
| Pair Reviewer | loop registrado en el pipeline |
| QA | `qa/binary-tree-fractal-report.md` (los `e2e/` de Maestro se retiraron por ahora) |
| PR Reviewer | `reviews/binary-tree-fractal.md` |

## Estructura (Kotlin Multiplatform + Compose Multiplatform)
Tres módulos Gradle. Todo el código de la app es común; los módulos de plataforma solo
hospedan la UI.

```
shared/                  KMP: Android + Desktop (JVM) + iOS declarado
├── src/commonMain/kotlin/com/force/fractals/
│   ├── core/            di · ui/theme · common (Outcome, AppError) · dispatchers · navigation
│   └── feature/fractals/
│       ├── domain/      Fractal, FractalParameters, Segment, generadores, use cases
│       ├── data/        catálogo en memoria + repository impl (mapeo de errores)
│       ├── plugin/      FractalPlugin + FractalPlugins (único registro)
│       ├── presentation/ MVI (list + detail), FractalCanvas, navegación type-safe
│       └── di/          módulo Koin de la feature
├── src/commonMain/composeResources/   strings es (base) + en
└── src/desktopTest/     tests JVM (JUnit5 + MockK + Turbine + Compose UI Test)
androidApp/              Activity, Application, manifest, iconos (color dinámico de Android 12+)
desktopApp/              main() con la ventana de Compose Desktop
```

### Estado de las plataformas
| Plataforma | Estado |
|------------|--------|
| Android | Implementada (`:androidApp`) |
| Desktop (JVM) | Implementada (`:desktopApp`) |
| iOS | **Declarada, no implementada**: `iosArm64` e `iosSimulatorArm64` en `shared`, sin `iosMain` ni punto de entrada. Compilar iOS requiere un Mac con Xcode. |

## Abrir y ejecutar
El wrapper (`gradle/wrapper/gradle-wrapper.jar`) ya está incluido. Requiere JDK 21 y, para
Android, el SDK con la plataforma 36.

1. Copia `local.properties.sample` a `local.properties` y ajusta `sdk.dir`.
2. Compila y corre los tests:
   ```bash
   export JAVA_HOME=/ruta/a/jdk-21      # p.ej. /usr/lib/jvm/java-21-openjdk
   ./gradlew :shared:desktopTest        # tests unitarios y de UI (JVM)
   ./gradlew :androidApp:assembleDebug  # APK Android
   ./gradlew :desktopApp:run            # abre la app de escritorio
   ```
3. O abre el proyecto en Android Studio / IntelliJ y ejecuta `androidApp` o `desktopApp`.

> Versiones: Compose Multiplatform 1.10.3, Navigation 2.9.2 y Lifecycle 2.9.6 (JetBrains).
> Las líneas 1.11+/1.12 exigen `compileSdk` 37 y AGP 9.1 (Gradle 9), una migración aparte.

## Añadir otro fractal
Cada fractal es un plugin (generador + textos) con un único punto de registro:

1. Implementa un `FractalGenerator` con `id` único y sus `ControlSpec` (como
   `BarnsleyFernGenerator`) en `domain/geometry`.
2. Añade sus strings `fractal_<nombre>_name` / `_description` / `_formula` (es + en).
3. Suma un `FractalPlugin` a `FractalPlugins.all` (`feature/fractals/plugin`).

Catálogo, registry y DI se derivan de esa lista. Detalle en
`.kiro/steering/adding-a-fractal.md`.
