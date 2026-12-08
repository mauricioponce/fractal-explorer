# Fractal Explorer

App multiplataforma (Android y Desktop) de ejemplo generada **aplicando el framework Android
Agentic Forge** mediante su cascada de agentes. Muestra un listado de fractales; al
seleccionar uno se abre su detalle con el fractal dibujado y controles en vivo.

## Fractales disponibles

| Fractal | Tipo | Controles |
|---------|------|-----------|
| Árbol binario recursivo | Recursivo (ramas) | ángulo, grosor, longitud, profundidad |
| Triángulo de Sierpinski | Recursivo (subdivisión) | profundidad, grosor |
| Alfombra de Sierpinski | Recursivo (subdivisión) | profundidad, grosor |
| Helecho de Barnsley | IFS (puntos aleatorios con semilla fija) | profundidad (nº de puntos), grosor |
| Curva de Koch | Recursivo (segmentos) | profundidad, grosor |
| Conjunto de Julia (`c = −0,835 − 0,2321i`) | Tiempo de escape (malla) | profundidad (resolución), grosor |
| Conjunto de Mandelbrot (`z² + c`) | Tiempo de escape (malla) | profundidad (resolución), grosor |
| Función de Weierstrass (`Σ aⁿ·cos(bⁿπx)`) | Serie (polilínea) | profundidad (nº de términos), grosor |

## Qué hace
- **Lista de fractales**: catálogo con los ocho fractales.
- **Detalle**: título centrado, descripción breve, representación del fractal y, en la parte
  inferior, los controles que declara cada fractal (p. ej. el árbol: **ángulo**, **grosor** y
  **longitud**, además de la profundidad; el helecho, Julia, Mandelbrot y Weierstrass: **profundidad** y **grosor**).
- El árbol usa la **fórmula natural** de los árboles: cada rama se divide en dos y la
  longitud de cada generación es la anterior por un factor constante (autosemejanza).
- El **conjunto de Julia** (relleno, `c = −0,835 − 0,2321i`) se calcula sobre una malla y se
  dibuja como puntos. Para ese `c` el conjunto es casi de medida cero, así que se muestra
  una vecindad (30 iteraciones). Aquí la profundidad es resolución, no recursión.
- El **conjunto de Mandelbrot** (`z → z² + c`, `z₀ = 0`) usa el mismo enfoque de malla y
  puntos, pero aquí sí tiene área: los puntos son `c`, no `z₀`.
- La **función de Weierstrass** (`f(x) = Σ aⁿ·cos(bⁿπx)`, `a = 0,5`, `b = 13`) se dibuja como
  una polilínea. Es continua y no derivable en ningún punto; cada término añade oscilaciones
  más rápidas y pequeñas, y la profundidad es el número de términos (1–4), no una recursión.
- Modelo, controles y rangos de cada fractal: `shared/src/commonMain/kotlin/com/force/fractals/feature/fractals/README.md`.

## Stack
Kotlin Multiplatform · Compose Multiplatform · MVI · Clean Architecture (módulo único, slicing vertical) · Coroutines +
Flow · Koin 4.2 · Navigation Compose type-safe · JUnit5 + MockK + Turbine · Compose UI Test
(`runComposeUiTest`, en JVM).
Versiones fijadas en `gradle/libs.versions.toml`. Detalle en `steering/tech-stack.md`.

## Cómo se construyó (cascada del framework)
Artefactos producidos por cada agente. El árbol binario (`pipeline/binary-tree-fractal.md`)
pasó por toda la cascada; el triángulo de Sierpinski tiene spec y pipeline
(`specs/sierpinski-triangle/`, `pipeline/sierpinski-triangle.md`) pero no informe de QA ni
review. La alfombra, el helecho, Koch, Julia, Mandelbrot y Weierstrass se añadieron siguiendo el checklist
`.kiro/steering/adding-a-fractal.md`, sin spec propia.

| Agente | Artefacto |
|--------|-----------|
| Arquitecto | `steering/`, `gradle/libs.versions.toml`, `core/` |
| Product Owner | `specs/<fractal>/{requirements,design,tasks}.md` |
| Developer (TDD) | `shared/**` (código + tests unit/flow/UI) |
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
4. Añade su `<Nombre>GeneratorTest`, actualiza `FractalPluginsTest` y documenta el fractal en
   el README de la feature.

Catálogo, registry y DI se derivan de esa lista. Detalle en
`.kiro/steering/adding-a-fractal.md`.
