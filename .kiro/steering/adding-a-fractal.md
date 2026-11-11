---
inclusion: fileMatch
fileMatchPattern: "**/feature/fractals/**"
---

# Agregar un nuevo fractal

Un fractal nuevo está **completo** solo cuando cumple todo este checklist. Rutas relativas a
`shared/src/commonMain/kotlin/com/force/fractals/feature/fractals/` (`F/`) salvo que se indique.
Todo el código del fractal es **común** (Android + Desktop); no se toca `androidApp` ni `desktopApp`.

Cada fractal es un **plugin** (`FractalPlugin`): un generador más sus textos. Hay un único
punto de registro y el resto (catálogo, registry, DI) se deriva de él.

## 1. Código (3 pasos)
1. `F/domain/geometry/<Nombre>Generator.kt`: implementa `FractalGenerator` (`id` en
   kebab-case, `controls`, `generate`). Kotlin puro, sin Android.
2. `shared/src/commonMain/composeResources/values/strings.xml` (es) y `values-en/strings.xml` (en):
   `fractal_<nombre>_name` y `fractal_<nombre>_description`.
3. `F/plugin/FractalPlugins.kt`: añadir un `FractalPlugin(generator, nameRes, descriptionRes)` (`nameRes` y `descriptionRes` son
   `StringResource` de `Res.string`, no `Int`)
   a `all`. El orden de la lista es el orden en pantalla.

No hay que tocar `FractalsModule`, el catálogo ni ningún `when`: se derivan de `FractalPlugins`.
El `id` debe ser único; `FractalPluginsTest` lo comprueba.

## 2. Tests (JUnit5, en `shared/src/desktopTest/kotlin/...`)
7. `<Nombre>GeneratorTest`: `id` declarado, controles expuestos, cantidad de segmentos o
   puntos, coordenadas dentro de [0, 1], determinismo y finitud.
8. `FractalGeneratorControlsTest`: recorte de rangos y comportamiento en el valor máximo.
9. `FractalPluginsTest`: actualizar la lista esperada de ids.
10. Correr `./gradlew :shared:desktopTest` (incluye `KoinGraphTest`). Debe quedar en verde.
    Si el cambio toca código común, compilar también `:androidApp:assembleDebug` y
    `:desktopApp:compileKotlin`.

## 3. Documentación
11. `F/README.md`: lista de fractales, tabla de controles, tabla de rangos, sección del modelo,
    sección de tests y nota de rendimiento.
12. `README.md` raíz del ejemplo: lista de fractales y pasos de "Añadir otro fractal".

## Reglas de diseño del generador
- **Salida**: `List<Segment>` en coordenadas normalizadas [0, 1], y hacia abajo, con margen y
  proporción conservada. El dominio no conoce píxeles.
- **Representación**: el renderer (`FractalCanvas`) solo dibuja segmentos. Puntos = segmentos
  degenerados (inicio == fin) con `StrokeCap.Round`. Cualquier extensión de `FractalCanvas`
  se consulta antes con el usuario.
- **Controles**: cada fractal declara sus propios `ControlSpec` (rango, default, discreto).
  No hay rangos compartidos. Reutiliza `ANGLE`, `THICKNESS`, `LENGTH` y `DEPTH` cuando sea
  posible. Un control nuevo obliga a tocar `FractalControl`, `FractalParameters.with`,
  los intents, `FractalDetailViewModel.changesGeometryComparedTo`, `FractalDetailScreen` y
  los strings `fractals_control_*`; hay que justificarlo.
- **Rendimiento**: el máximo del control de profundidad se fija según el crecimiento (2ⁿ, 3ⁿ,
  8ⁿ o lineal). Tope de referencia: unos 20 000 segmentos.
- **`depth` del segmento**: es la capa de color y de trazo. Define y documenta qué significa
  en el fractal (nivel de recursión, banda de altura, etc.).
- **Determinismo**: si hay aleatoriedad, usar `Random` con semilla fija.
- **Recursión**: siempre finita y acotada por un parámetro.

## Verificación antes de dar el fractal por terminado
- Compila y los tests unitarios pasan.
- Se informa qué no se pudo verificar. Los tests unitarios no prueban cómo se ve el dibujo;
  eso requiere emulador o dispositivo.
- Los E2E de Maestro se retiraron y se reincorporarán más adelante; hoy no hay que revisarlos.
